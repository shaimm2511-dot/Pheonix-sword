package com.phoenixsword.network;

import com.phoenixsword.ModItems;
import com.phoenixsword.PhoenixSwordItem;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class PhoenixInfernoPacket {
    public PhoenixInfernoPacket() {}

    public static void encode(PhoenixInfernoPacket msg, PacketBuffer buf) {}

    public static PhoenixInfernoPacket decode(PacketBuffer buf) {
        return new PhoenixInfernoPacket();
    }

    public static void handle(PhoenixInfernoPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) return;
            ItemStack main = player.getMainHandItem();
            if (main.getItem() == ModItems.PHOENIX_SWORD.get() && player.level instanceof ServerWorld) {
                PhoenixSwordItem.triggerPhoenixInferno((ServerWorld) player.level, player, main);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
