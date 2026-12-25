package com.phoenixsword;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class PhoenixSwordItem extends SwordItem {
    public static final String CD_SLASH = "PhoenixSlashCooldown";
    public static final String CD_BURST = "FlameBurstCooldown";
    public static final String CD_PROTECTION = "PhoenixProtectionCooldown";
    public static final String CD_INFERNO = "PhoenixInfernoCooldown";

    public static final long SLASH_COOLDOWN_TICKS = 120L;       // 6 seconds
    public static final long BURST_COOLDOWN_TICKS = 200L;       // 10 seconds
    public static final long PROTECTION_COOLDOWN_TICKS = 300L;  // 15 seconds
    public static final long INFERNO_COOLDOWN_TICKS = 900L;     // 45 seconds

    public PhoenixSwordItem(IItemTier tier, int attackDamageIn, float attackSpeedIn, Properties properties) {
        super(tier, attackDamageIn, attackSpeedIn, properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Always has a subtle legendary glint
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.setSecondsOnFire(6);
        if (target.level instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld) target.level;
            sw.sendParticles(ParticleTypes.FLAME,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    14, 0.35, 0.45, 0.35, 0.04);
            sw.sendParticles(ParticleTypes.LAVA,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                    4, 0.25, 0.25, 0.25, 0.02);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (!selected && !(entity instanceof PlayerEntity && ((PlayerEntity) entity).getOffhandItem() == stack)) {
            return;
        }
        // Ambient flame particles constantly floating around the wielder
        if (world.isClientSide && world.random.nextInt(3) == 0) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double radius = 0.6 + world.random.nextDouble() * 0.4;
            double px = entity.getX() + Math.cos(angle) * radius;
            double py = entity.getY() + 0.4 + world.random.nextDouble() * 1.4;
            double pz = entity.getZ() + Math.sin(angle) * radius;
            world.addParticle(ParticleTypes.FLAME, px, py, pz, 0.0, 0.03, 0.0);
        }
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide) {
            return ActionResult.success(stack);
        }

        if (player.isShiftKeyDown()) {
            triggerFlameBurst((ServerWorld) world, player, stack);
        } else {
            triggerPhoenixSlash((ServerWorld) world, player, stack);
        }
        return ActionResult.success(stack);
    }

    private static long getRemainingTicks(ItemStack stack, World world, String key) {
        CompoundNBT tag = stack.getOrCreateTag();
        long readyAt = tag.getLong(key);
        return Math.max(0L, readyAt - world.getGameTime());
    }

    private static void setCooldown(ItemStack stack, World world, String key, long ticks) {
        stack.getOrCreateTag().putLong(key, world.getGameTime() + ticks);
    }

    private static void sendCooldownMessage(PlayerEntity player, String ability, long remainingTicks) {
        double secs = Math.ceil(remainingTicks / 2.0) / 10.0;
        player.displayClientMessage(
                new StringTextComponent(TextFormatting.RED + ability + " cooling down (" + secs + "s)"),
                true
        );
    }

    // Ability 1: Phoenix Slash (Right-Click) - wave of fire forward
    public static void triggerPhoenixSlash(ServerWorld world, PlayerEntity player, ItemStack stack) {
        long rem = getRemainingTicks(stack, world, CD_SLASH);
        if (rem > 0) {
            sendCooldownMessage(player, "Phoenix Slash", rem);
            return;
        }
        setCooldown(stack, world, CD_SLASH, SLASH_COOLDOWN_TICKS);

        Vector3d look = player.getLookAngle().normalize();
        Vector3d start = player.getEyePosition(1.0F).add(look.scale(0.8));

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 1.4F, 0.85F);

        for (int step = 1; step <= 10; step++) {
            Vector3d pos = start.add(look.scale(step * 1.0));
            world.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 12, 0.45, 0.35, 0.45, 0.05);
            world.sendParticles(ParticleTypes.LAVA, pos.x, pos.y, pos.z, 2, 0.25, 0.2, 0.25, 0.02);

            AxisAlignedBB box = new AxisAlignedBB(pos.x - 1.4, pos.y - 1.4, pos.z - 1.4,
                    pos.x + 1.4, pos.y + 1.4, pos.z + 1.4);
            List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != player && e instanceof IMob && e.isAlive());
            for (LivingEntity mob : targets) {
                mob.hurt(DamageSource.playerAttack(player).setIsFire(), 14.0F);
                mob.setSecondsOnFire(8);
                mob.push(look.x * 0.6, 0.25, look.z * 0.6);
            }
        }

        player.displayClientMessage(
                new StringTextComponent(TextFormatting.GOLD + "Phoenix Slash!"), true);
    }

    // Ability 2: Flame Burst (Shift + Right-Click) - circular fire blast & knockback
    public static void triggerFlameBurst(ServerWorld world, PlayerEntity player, ItemStack stack) {
        long rem = getRemainingTicks(stack, world, CD_BURST);
        if (rem > 0) {
            sendCooldownMessage(player, "Flame Burst", rem);
            return;
        }
        setCooldown(stack, world, CD_BURST, BURST_COOLDOWN_TICKS);

        double radius = 5.5;
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundCategory.PLAYERS, 1.5F, 0.7F);

        for (int i = 0; i < 48; i++) {
            double angle = (Math.PI * 2.0 / 48.0) * i;
            for (double r = 1.5; r <= radius; r += 1.3) {
                double px = player.getX() + Math.cos(angle) * r;
                double pz = player.getZ() + Math.sin(angle) * r;
                world.sendParticles(ParticleTypes.FLAME, px, player.getY() + 0.5, pz, 2, 0.1, 0.15, 0.1, 0.03);
            }
        }

        AxisAlignedBB box = player.getBoundingBox().inflate(radius, 3.0, radius);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e instanceof IMob && e.isAlive());
        for (LivingEntity mob : targets) {
            Vector3d away = mob.position().subtract(player.position()).normalize();
            mob.hurt(DamageSource.playerAttack(player).setIsFire(), 10.0F);
            mob.setSecondsOnFire(7);
            mob.push(away.x * 1.45, 0.45, away.z * 1.45);
        }

        player.displayClientMessage(
                new StringTextComponent(TextFormatting.GOLD + "Flame Burst!"), true);
    }

    // Ability 3: Phoenix Protection (Passive on damage)
    public static void triggerPhoenixProtection(ServerWorld world, PlayerEntity player, ItemStack stack) {
        long rem = getRemainingTicks(stack, world, CD_PROTECTION);
        if (rem > 0) {
            return;
        }
        setCooldown(stack, world, CD_PROTECTION, PROTECTION_COOLDOWN_TICKS);

        player.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 120, 0, false, true));
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0F, 1.3F);

        for (int i = 0; i < 36; i++) {
            double angle = (Math.PI * 2.0 / 36.0) * i;
            double px = player.getX() + Math.cos(angle) * 1.6;
            double pz = player.getZ() + Math.sin(angle) * 1.6;
            world.sendParticles(ParticleTypes.FLAME, px, player.getY() + 1.0, pz, 3, 0.05, 0.3, 0.05, 0.02);
        }

        player.displayClientMessage(
                new StringTextComponent(TextFormatting.YELLOW + "Phoenix Protection activated!"), true);
    }

    // Ability 4: Phoenix Inferno (Ultimate - press R)
    public static void triggerPhoenixInferno(ServerWorld world, PlayerEntity player, ItemStack stack) {
        long rem = getRemainingTicks(stack, world, CD_INFERNO);
        if (rem > 0) {
            sendCooldownMessage(player, "Phoenix Inferno", rem);
            return;
        }
        setCooldown(stack, world, CD_INFERNO, INFERNO_COOLDOWN_TICKS);

        double radius = 10.0;
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 2.0F, 0.65F);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundCategory.PLAYERS, 0.9F, 1.1F);

        for (int i = 0; i < 90; i++) {
            double angle = (Math.PI * 2.0 / 90.0) * i;
            double r = 1.5 + world.random.nextDouble() * radius;
            double px = player.getX() + Math.cos(angle) * r;
            double py = player.getY() + 0.3 + world.random.nextDouble() * 3.0;
            double pz = player.getZ() + Math.sin(angle) * r;
            world.sendParticles(ParticleTypes.FLAME, px, py, pz, 5, 0.4, 0.4, 0.4, 0.12);
            world.sendParticles(ParticleTypes.LAVA, px, py, pz, 1, 0.25, 0.25, 0.25, 0.05);
            if (i % 3 == 0) {
                world.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py + 0.5, pz, 1, 0.2, 0.3, 0.2, 0.03);
            }
        }

        AxisAlignedBB box = player.getBoundingBox().inflate(radius, 5.0, radius);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e instanceof IMob && e.isAlive());
        for (LivingEntity mob : targets) {
            Vector3d away = mob.position().subtract(player.position()).normalize();
            mob.hurt(DamageSource.playerAttack(player).setIsFire(), 25.0F);
            mob.setSecondsOnFire(12);
            mob.push(away.x * 2.0, 0.65, away.z * 2.0);
        }

        player.displayClientMessage(
                new StringTextComponent(TextFormatting.GOLD + "" + TextFormatting.BOLD + "PHOENIX INFERNO!"), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new StringTextComponent(TextFormatting.DARK_RED + "Legendary Molten Blade"));
        tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Right-Click: " + TextFormatting.GRAY + "Phoenix Slash (6s cd)"));
        tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Shift+Right-Click: " + TextFormatting.GRAY + "Flame Burst (10s cd)"));
        tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Passive: " + TextFormatting.GRAY + "Phoenix Protection on hit (15s cd)"));
        tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Press R: " + TextFormatting.GRAY + "Phoenix Inferno Ultimate (45s cd)"));
        tooltip.add(new StringTextComponent(TextFormatting.RED + "Immune to Fire & Lava"));
    }
}
