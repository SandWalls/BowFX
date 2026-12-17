package com.sandwalls.bowfx.item;

import com.sandwalls.bowfx.entity.BowFxArrow;
import com.sandwalls.bowfx.util.BowFxConstants;
import com.sandwalls.bowfx.util.ChargeProfile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class BowFxItem extends BowItem
{
    public static final int USE_DURATION = 72000;

    public BowFxItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack)
    {
        return false;
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer)
    {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions()
        {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer()
            {
                return com.sandwalls.bowfx.client.BowItemRenderer.INSTANCE;
            }
        });
    }

    @Override
    public int getUseDuration(ItemStack stack)
    {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack)
    {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity shooter, int timeLeft)
    {
        if (level.isClientSide() || !(shooter instanceof Player player))
        {
            return;
        }

        int charge = this.getUseDuration(stack) - timeLeft;

        if (charge < ChargeProfile.FULL_DRAW_TICKS)
        {
            return;
        }

        double range = ChargeProfile.rangeFor(charge);
        double speed = ChargeProfile.velocityFor(range);
        Vec3 look = player.getLookAngle();

        Entity locked = com.sandwalls.bowfx.event.LockManager.resolve(player);
        if (locked == null)
        {
            locked = findLockOnTarget(player);
        }

        BowFxArrow arrow = new BowFxArrow(level, player);

        arrow.shoot(look.x, look.y, look.z, (float) speed, 0.0F);

        arrow.setLaunchRange(ChargeProfile.powerFor(charge));
        if (locked != null)
        {
            arrow.lockOnto(locked, speed);
        }
        level.addFreshEntity(arrow);

        boolean overcharged = ChargeProfile.inOvercharge(charge);

        float volume = overcharged ? 2.4F : 1.8F;
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, volume, 1.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, volume * 0.45F, 1.35F);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                com.sandwalls.bowfx.registry.ModSounds.THUMP.get(),
                SoundSource.PLAYERS, overcharged ? 2.6F : 1.8F, overcharged ? 0.85F : 1.0F);

        double power = ChargeProfile.powerFor(charge);

        if (overcharged)
        {
            float pitch = (float) Math.min(1.6D, 1.0D + power / 600000.0D);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.sandwalls.bowfx.registry.ModSounds.CHIME.get(),
                    SoundSource.PLAYERS, 2.0F, pitch);
        }

        if (level instanceof ServerLevel server)
        {
            double bx = player.getX() + look.x * 0.9D;
            double by = player.getEyeY() - 0.1D + look.y * 0.9D;
            double bz = player.getZ() + look.z * 0.9D;

            float chargeT = net.minecraft.util.Mth.clamp((float) (charge / 10000.0D), 0.0F, 1.0F);
            float ringScale = overcharged ? 3.0F
                    : net.minecraft.util.Mth.lerp(chargeT, 1.5F, 2.0F);

            int ringLife = overcharged ? 120000
                    : (int) Math.round(6000.0D + chargeT * 39000.0D);

            int trailLife = (int) Math.round(30000.0D + chargeT * 270000.0D);

            float shake;
            if (overcharged)
            {
                shake = 4.6F + (float) Math.min(6.5D, (charge - 10000.0D) / 10000.0D * 6.5D);
            }
            else
            {
                shake = 0.12F + chargeT * chargeT * 5.0F;
            }

            com.sandwalls.bowfx.network.RingPacket ringPacket =
                    new com.sandwalls.bowfx.network.RingPacket(bx, by, bz, power, ringScale,
                            ringLife, shake, trailLife, arrow.getId(), false,
                            (float) Math.random(), look.x, look.y, look.z);
            for (net.minecraft.server.level.ServerPlayer viewer : server.players())
            {
                com.sandwalls.bowfx.network.ModNetwork.CHANNEL.sendTo(ringPacket,
                        viewer.connection.connection,
                        net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT);
            }

            server.sendParticles(ParticleTypes.END_ROD, bx, by, bz, 24, 0.16D, 0.16D, 0.16D, 0.05D);
            server.sendParticles(ParticleTypes.FLASH, bx, by, bz, 1, 0.0D, 0.0D, 0.0D, 0.0D);

            server.sendParticles(ParticleTypes.CRIT, bx, by, bz, 28, 0.1D, 0.1D, 0.1D, overcharged ? 0.9D : 0.5D);
            server.sendParticles(ParticleTypes.ENCHANTED_HIT, bx, by, bz, 16, 0.1D, 0.1D, 0.1D, 0.6D);

            double blast = 1.8D + chargeT * 4.2D + (overcharged ? 2.5D : 0.0D);
            double pushPower = 0.55D + chargeT * 2.45D + (overcharged ? 1.2D : 0.0D);
            net.minecraft.world.phys.AABB blastArea =
                    new net.minecraft.world.phys.AABB(bx, by, bz, bx, by, bz).inflate(blast);
            for (net.minecraft.world.entity.Entity nearby : server.getEntities(player, blastArea))
            {

                if (nearby == player || nearby == locked
                        || !(nearby instanceof net.minecraft.world.entity.LivingEntity living))
                {
                    continue;
                }
                double dx2 = living.getX() - bx;
                double dy2 = living.getY() + living.getBbHeight() * 0.5D - by;
                double dz2 = living.getZ() - bz;
                double dist = Math.sqrt(dx2 * dx2 + dy2 * dy2 + dz2 * dz2);
                if (dist < 1.0E-3D || dist > blast)
                {
                    continue;
                }

                double falloff = 1.0D - dist / blast;
                double k = falloff * pushPower / dist;
                living.push(dx2 * k, dy2 * k * 0.55D + falloff * pushPower * 0.30D, dz2 * k);
                living.hurtMarked = true;
            }

            double recoil = 0.22D + chargeT * 1.05D + (overcharged ? 0.90D : 0.0D);
            player.push(-look.x * recoil,
                    -look.y * recoil * 0.30D + recoil * 0.20D,
                    -look.z * recoil);
            player.hurtMarked = true;

            float boomVol = 0.55F + chargeT * 1.90F + (overcharged ? 1.40F : 0.0F);
            float boomPitch = 1.45F - chargeT * 0.62F - (overcharged ? 0.30F : 0.0F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS,
                    boomVol, Math.max(0.40F, boomPitch));

            int sparks = (int) Math.round(10.0D + chargeT * 34.0D + (overcharged ? 20.0D : 0.0D));
            server.sendParticles(ParticleTypes.END_ROD, bx, by, bz, sparks,
                    0.35D + chargeT * 0.9D, 0.35D + chargeT * 0.9D, 0.35D + chargeT * 0.9D,
                    0.45D + chargeT * 0.75D);

            int layers = overcharged ? 3 : 2;
            double maxRadius = overcharged ? 1.35D : 0.85D;
            for (int layer = 0; layer < layers; layer++)
            {
                double radius = maxRadius * (layer + 1) / layers;
                int ring = (overcharged ? 36 : 20) + layer * 8;
                float lifeScale = 1.0F - layer * 0.22F;
                for (int i = 0; i < ring; i++)
                {
                    double angle = (Math.PI * 2.0D / ring) * i;
                    int rgb = com.sandwalls.bowfx.util.RainbowGradient.dream(
                            (float) i / ring + layer * 0.15F);
                    float rr = ((rgb >> 16) & 0xFF) / 255.0F;
                    float rg = ((rgb >> 8) & 0xFF) / 255.0F;
                    float rb = (rgb & 0xFF) / 255.0F;

                    double burst = overcharged ? 2.6D : 1.9D;
                    server.sendParticles(
                            new com.sandwalls.bowfx.particle.TrailParticleOptions(
                                    rr, rg, rb,
                                    (int) ((overcharged ? 70 : 32) * lifeScale),
                                    0.95F, 0.0F),
                            bx + Math.cos(angle) * radius * 0.35D,
                            by + Math.sin(angle) * radius * 0.3D,
                            bz + Math.sin(angle) * radius * 0.22D,
                            2,
                            Math.cos(angle) * burst,
                            Math.sin(angle) * burst * 0.85D,
                            Math.sin(angle) * burst * 0.6D,
                            overcharged ? 0.5D : 0.32D);
                }
            }
        }
    }

    private static Entity findLockOnTarget(Player player)
    {
        return com.sandwalls.bowfx.util.AimHelper.findAimed(player, BowFxConstants.LOCK_ON_RANGE);
    }
}
