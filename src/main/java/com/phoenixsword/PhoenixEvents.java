package com.phoenixsword;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PhoenixEvents {
    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        if (!(player.level instanceof ServerWorld)) {
            return;
        }

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        ItemStack swordStack = ItemStack.EMPTY;

        if (main.getItem() == ModItems.PHOENIX_SWORD.get()) {
            swordStack = main;
        } else if (off.getItem() == ModItems.PHOENIX_SWORD.get()) {
            swordStack = off;
        }

        if (!swordStack.isEmpty()) {
            PhoenixSwordItem.triggerPhoenixProtection((ServerWorld) player.level, player, swordStack);
        }
    }
}
