package com.sandwalls.bowfx.entity;

import com.sandwalls.bowfx.particle.TrailParticleOptions;
import com.sandwalls.bowfx.registry.ModDamageTypes;
import com.sandwalls.bowfx.registry.ModEntities;
import com.sandwalls.bowfx.util.CarveQueue;
import com.sandwalls.bowfx.util.DamageTiers;
import com.sandwalls.bowfx.util.ChargeProfile;
import com.sandwalls.bowfx.util.EraseUtil;
import com.sandwalls.bowfx.util.RainbowGradient;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public class BowFxArrow extends AbstractArrow
{

    private static final double GRAVITY = 0.05D;

    public static final double BASE_DAMAGE = 16180339.0D;

    private static final double TRAIL_SPACING = 0.16D;

    private static final double MAX_TRAIL_PARTICLES = 80000.0D;

    private static final double TRAIL_SCATTER = 0.16D;

    private static final int TRAIL_LIFE_MIN = 200;
    private static final int TRAIL_LIFE_MAX = 2800;

    private static final float TRAIL_PHASE_STEP = 0.035F;

    private static final double TRAIL_HUE_PER_BLOCK = 13.0D;

    private final float trailHueOffset = this.random.nextFloat() * 7.0F;

    private double travelled;

    private static final float TRAIL_ALPHA = 0.92F;

    private static final float TRAIL_FALL = 0.0F;

    private static final int LIGHT_LEVEL = 15;
    private static final int LIGHT_UPDATE_INTERVAL = 2;

    private BlockPos lightPos;

    private double launchRange;

    private static final double BASE_PENETRATION = 6.0D;

    private static final int MAX_CARVE_TARGETS = 8_000_000;

    private static final double MAX_CARVE_RADIUS = 128.0D;

    private static final double EDGE_JITTER = 0.85D;

    private int homingTargetId;

    private double homingSpeed;
    private boolean homing;

    public BowFxArrow(EntityType<? extends BowFxArrow> type, Level level)
    {
        super(type, level);
        this.setBaseDamage(BASE_DAMAGE);
    }

    public BowFxArrow(Level level, LivingEntity shooter)
    {
        this(ModEntities.SPECTRUM_ARROW.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    public void setLaunchRange(double range)
    {
        this.launchRange = range;
    }

    public void lockOnto(Entity target, double speed)
    {
        this.homingTargetId = target.getId();
        this.homingSpeed = speed;
        this.homing = true;
        this.setNoGravity(true);
        this.setNoPhysics(true);
    }

    @Override
    public void tick()
    {
        if (!this.level().isClientSide())
        {
            this.updateHoming();

            Entity swept = this.sweepEntities();
            if (swept != null)
            {

                if (this.level() instanceof ServerLevel server)
                {
                    this.carveAt(server, this.position());
                }
                this.strike(swept, this.getOwner());
                this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.0F);
                this.discard();
                return;
            }
        }

        Vec3 momentum = this.getDeltaMovement();
        super.tick();

        if (!this.isRemoved() && !this.inGround && !this.isNoGravity())
        {

            this.setDeltaMovement(momentum.x, momentum.y - GRAVITY, momentum.z);
        }

        if (!this.level().isClientSide())
        {
            this.updateLight();
            this.spawnTrail();

        this.graze();
        }
    }

    private Entity sweepEntities()
    {
        Vec3 motion = this.getDeltaMovement();
        if (motion.lengthSqr() < 1.0E-8D)
        {
            return null;
        }

        Vec3 from = this.position();
        Vec3 to = from.add(motion);
        AABB box = this.getBoundingBox().expandTowards(motion).inflate(1.0D);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(this.level(), this, from, to, box,
                candidate -> candidate != this
                        && candidate.isAlive()
                        && !candidate.isSpectator()

                        && !(candidate instanceof BowFxArrow)
                        && candidate != this.getOwner());
        return hit == null ? null : hit.getEntity();
    }

    private void updateHoming()
    {
        if (!this.homing)
        {
            return;
        }

        Entity target = this.level().getEntity(this.homingTargetId);
        if (target == null || !target.isAlive())
        {

            this.homing = false;
            this.homingTargetId = 0;
            this.setNoGravity(false);
            this.setNoPhysics(false);
            return;
        }

        Vec3 delta = target.getBoundingBox().getCenter().subtract(this.position());
        double distance = delta.length();
        if (distance > 1.0E-4D)
        {
            this.setDeltaMovement(delta.scale(this.homingSpeed / distance));
        }

        if (this.tickCount % 2 == 0 && this.level() instanceof ServerLevel server)
        {
            this.carveAt(server, this.position());
        }
    }

    private static final int SCREECH_INTERVAL = 6;

    private static final double GRAZE_RANGE = 3.0D;
    private static final float GRAZE_CAP = 2000.0F;

    private final java.util.Set<java.util.UUID> grazed = new java.util.HashSet<>();

    private static final double SOUND_TAN_MIN = 0.70D;
    private static final double SOUND_TAN_MAX = 1.30D;

    private void spawnScreech()
    {
        if (this.level().isClientSide() || this.tickCount % SCREECH_INTERVAL != 0)
        {
            return;
        }
        if (!(this.level() instanceof ServerLevel server))
        {
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        double speed = motion.length();
        if (speed < 4.0D)
        {
            return;
        }

        Vec3 dir = motion.scale(1.0D / speed);
        Vec3 here = this.position();

        double tanHalf = Math.max(SOUND_TAN_MIN, Math.min(SOUND_TAN_MAX, 12.0D / speed));

        float t = (float) Mth.clamp((this.launchRange - 10000.0D) / 490000.0D, 0.0D, 1.0D);

        for (net.minecraft.server.level.ServerPlayer viewer : server.players())
        {
            Vec3 toPlayer = viewer.position().subtract(here);
            double along = toPlayer.dot(dir);
            double perpSqr = toPlayer.lengthSqr() - along * along;

            if (along < 0.0D && perpSqr < along * along * tanHalf * tanHalf)
            {
                continue;
            }

            double dist = toPlayer.length();
            float vol = (float) Math.max(0.1D, Math.min(3.0D,
                    1.10D + t * 2.60D - dist / 256.0D));
            float pitch = (float) Math.max(0.55D, Math.min(1.80D,
                    1.25D - t * 0.45D + speed / 240.0D));

            viewer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
                    net.minecraft.core.Holder.direct(com.sandwalls.bowfx.registry.ModSounds.SCREECH.get()),
                    net.minecraft.sounds.SoundSource.PLAYERS,
                    here.x, here.y, here.z, vol, pitch, server.random.nextLong()));
        }
    }

    private void graze()
    {
        if (this.level().isClientSide())
        {
            return;
        }
        Vec3 here = this.position();
        net.minecraft.world.phys.AABB box =
                new net.minecraft.world.phys.AABB(here, here).inflate(GRAZE_RANGE);

        double ratio = Math.max(1.0D, this.launchRange / 10000.0D);
        float damage = (float) Math.min(GRAZE_CAP,
                DamageTiers.BASE_DAMAGE * ratio * ratio / 10000.0D);

        for (Entity entity : this.level().getEntities(this, box))
        {
            if (!(entity instanceof LivingEntity living) || entity == this.getOwner())
            {
                continue;
            }
            if (!this.grazed.add(entity.getUUID()))
            {
                continue;
            }
            living.invulnerableTime = 0;
            living.hurt(ModDamageTypes.source(this.level(), this, this.getOwner()), damage);
        }
    }

    private void spawnTrail()
    {
        if (!(this.level() instanceof ServerLevel server))
        {
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        double speed = motion.length();
        if (speed < 1.0E-4D)
        {
            return;
        }

        Vec3 to = this.position();
        Vec3 from = to.subtract(motion);

        double span = ChargeProfile.maxVelocity() - ChargeProfile.baseVelocity();
        float t = span <= 0.0D ? 0.0F : (float) ((speed - ChargeProfile.baseVelocity()) / span);
        int lifetime = (int) Mth.lerp(Mth.clamp(t, 0.0F, 1.0F), TRAIL_LIFE_MIN, TRAIL_LIFE_MAX);

        double spacing = TRAIL_SPACING;
        double estimated = speed * lifetime / spacing;
        if (estimated > MAX_TRAIL_PARTICLES)
        {
            spacing = speed * lifetime / MAX_TRAIL_PARTICLES;
        }
        int steps = Mth.clamp((int) Math.round(speed / spacing), 1, 256);

        this.travelled += speed;

        for (int i = 0; i < steps; i++)
        {
            double f = (i + 0.5D) / steps;

            double x = Mth.lerp(f, from.x, to.x) + (this.random.nextDouble() - 0.5D) * TRAIL_SCATTER;
            double y = Mth.lerp(f, from.y, to.y) + (this.random.nextDouble() - 0.5D) * TRAIL_SCATTER;
            double z = Mth.lerp(f, from.z, to.z) + (this.random.nextDouble() - 0.5D) * TRAIL_SCATTER;

            double along = this.travelled + speed * f;
            int rgb = RainbowGradient.trailGradient(along / TRAIL_HUE_PER_BLOCK + this.trailHueOffset);
            float r = ((rgb >> 16) & 0xFF) / 255.0F;
            float g = ((rgb >> 8) & 0xFF) / 255.0F;
            float b = (rgb & 0xFF) / 255.0F;

            net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket packet =
                    new net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket(
                            new TrailParticleOptions(r, g, b, lifetime, TRAIL_ALPHA, TRAIL_FALL),
                            true, x, y, z, 0.0F, 0.0F, 0.0F, 0.0F, 1);
            for (net.minecraft.server.level.ServerPlayer viewer : server.players())
            {
                viewer.connection.send(packet);
            }

            server.sendParticles(
                    new TrailParticleOptions(1.0F, 1.0F, 1.0F, 12, 1.0F, 0.0F),
                    this.getX(), this.getY(), this.getZ(), 2, 0.05D, 0.05D, 0.05D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result)
    {
        Entity target = result.getEntity();
        if (!this.level().isClientSide())
        {
            strike(target, this.getOwner());
        }
        this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.0F);
        this.discard();
    }

    private void strike(Entity target, Entity owner)
    {

        if (target instanceof net.minecraft.world.entity.player.Player player)
        {
            if (player == owner)
            {
                return;
            }
            player.hurt(ModDamageTypes.source(this.level(), this, owner), 2147483647.0F);
            return;
        }

        if (target instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity parent)
        {
            this.obliterate(parent, owner);
            return;
        }
        if (target instanceof LivingEntity living)
        {
            this.obliterate(living, owner);
            return;
        }

        target.hurt(ModDamageTypes.source(this.level(), this, owner), 2147483647.0F);
        if (!target.isRemoved())
        {
            EraseUtil.erase(target);
        }
    }

    private void obliterate(LivingEntity living, Entity owner)
    {

        DamageTiers.strike(living, this.level(), this, owner, this.launchRange);
    }

    private static void obliterate(LivingEntity target, DamageSource source)
    {
        target.hurt(source, 2147483647.0F);
        if (target.isAlive())
        {
            target.hurt(source, Float.MAX_VALUE);
        }
        if (target.isAlive())
        {
            target.setHealth(0.0F);
        }
        if (target.isAlive())
        {
            target.kill();
        }
        if (target.isAlive())
        {
            target.die(source);
            target.discard();
        }
    }

    private static final BlockPos[] ARROW_LIGHT_OFFSETS = {
            new BlockPos(0, 0, 0),
            new BlockPos(3, 0, 0), new BlockPos(-3, 0, 0),
            new BlockPos(0, 3, 0), new BlockPos(0, -3, 0),
            new BlockPos(0, 0, 3), new BlockPos(0, 0, -3),
    };

    private final java.util.List<BlockPos> lightSpots = new java.util.ArrayList<>();

    private void updateLight()
    {
        if (this.tickCount % LIGHT_UPDATE_INTERVAL != 0)
        {
            return;
        }

        BlockPos base = this.blockPosition();
        if (base.equals(this.lightPos))
        {
            return;
        }

        this.releaseLight();

        Level level = this.level();
        for (BlockPos offset : ARROW_LIGHT_OFFSETS)
        {
            BlockPos target = base.offset(offset);
            if (!level.hasChunkAt(target))
            {
                continue;
            }
            if (!level.getBlockState(target).isAir())
            {
                continue;
            }
            level.setBlock(target, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, LIGHT_LEVEL), 3);
            this.lightSpots.add(target);
        }
        this.lightPos = base;
    }

    private void releaseLight()
    {
        for (BlockPos pos : this.lightSpots)
        {
            if (this.level().getBlockState(pos).is(Blocks.LIGHT))
            {
                this.level().removeBlock(pos, false);
            }
        }
        this.lightSpots.clear();
        this.lightPos = null;
    }

    @Override
    public void remove(Entity.RemovalReason reason)
    {
        this.releaseLight();
        super.remove(reason);
    }

    @Override
    protected void onHitBlock(BlockHitResult result)
    {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel server)
        {
            this.carve(server, result);
        }
        super.onHitBlock(result);
        this.discard();
    }

    private void carve(ServerLevel level, BlockHitResult hit)
    {
        this.carveAt(level, hit.getLocation());
    }

    private void carveAt(ServerLevel level, Vec3 origin)
    {

        double penetration = Math.max(12.0D, BASE_PENETRATION + this.launchRange / 100.0D);
        double radius = Math.min(Math.max(0.5D, penetration / 5.0D), MAX_CARVE_RADIUS);
        double blastRadius = (float) Math.min(Math.max(0.5D, penetration / 3.0D), MAX_CARVE_RADIUS * 2.0D);

        Vec3 position = origin;
        Vec3 velocity = this.getDeltaMovement();
        double speed = velocity.length();
        if (speed < 1.0E-4D)
        {
            return;
        }

        double step = Math.max(0.5D, radius * 0.5D);
        int steps = (int) Math.min(512.0D, Math.ceil(penetration / step));

        java.util.List<BlockPos> targets = new java.util.ArrayList<>();
        java.util.Set<LivingEntity> swept = new java.util.LinkedHashSet<>();
        java.util.List<Vec3> path = new java.util.ArrayList<>();

        for (int i = 0; i < steps && targets.size() < MAX_CARVE_TARGETS; i++)
        {
            Vec3 direction = velocity.normalize();
            position = position.add(direction.scale(step));

            velocity = new Vec3(velocity.x, velocity.y - GRAVITY * (step / speed), velocity.z);
            collectSphere(level, position, radius, targets);
            path.add(position);

            AABB sweptBox = new AABB(position, position).inflate(radius + 1.0D);
            for (Entity entity : level.getEntities(this, sweptBox))
            {
                if (entity instanceof LivingEntity living && entity != this.getOwner())
                {
                    swept.add(living);
                }
            }
        }

        for (BlockPos pos : targets)
        {
            level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        }

        CarveQueue.submit(level, targets);

        if (blastRadius > 1.0D)
        {
            AABB blast = new AABB(origin, origin).inflate(blastRadius);
            int removed = 0;
            for (Entity entity : level.getEntities(this, blast))
            {
                if (entity == this || entity == this.getOwner() || entity instanceof net.minecraft.world.entity.player.Player)
                {
                    continue;
                }
                entity.discard();
                if (++removed >= 512)
                {
                    break;
                }
            }
        }

        if (!path.isEmpty())
        {

            double scale = Mth.clamp(radius / 64.0D, 0.10D, 1.0D);
            int nodes = (int) Math.min(path.size(), Math.round(6.0D + scale * 250.0D));
            int per = (int) Math.round(8.0D + scale * 392.0D);
            double glowRadius = Math.min(radius, 32.0D);
            for (int i = 0; i < nodes; i++)
            {
                this.tunnelGlow(level, path.get((int) ((long) i * path.size() / nodes)),
                        glowRadius, per);
            }
        }

        for (LivingEntity living : swept)
        {
            this.obliterate(living, this.getOwner());
        }

        int blasts = Mth.clamp((int) Math.round(penetration / 20.0D), 1, 6);
        for (int i = 0; i < blasts; i++)
        {
            double t = (i + 0.5D) / blasts;
            Vec3 at = origin.add(this.getDeltaMovement().normalize().scale(penetration * t));
            level.explode(this, null, null, at.x, at.y, at.z, (float) blastRadius, false, Level.ExplosionInteraction.NONE);

            double hitRadius = Math.max(blastRadius, radius) * 1.5D;
            AABB area = new AABB(at, at).inflate(hitRadius);
            for (Entity entity : level.getEntities(this, area))
            {
                if (entity instanceof LivingEntity living && entity != this.getOwner())
                {
                    this.obliterate(living, this.getOwner());
                }
            }
        }
    }

    private void tunnelGlow(ServerLevel level, Vec3 at, double radius, int count)
    {
        int rgb = RainbowGradient.trailGradient(this.random.nextDouble() * 7.0D);
        float cr = ((rgb >> 16) & 0xFF) / 255.0F;
        float cg = ((rgb >> 8) & 0xFF) / 255.0F;
        float cb = (rgb & 0xFF) / 255.0F;

        net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket packet =
                new net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket(
                        new TrailParticleOptions(cr, cg, cb,
                                900 + this.random.nextInt(900), 0.88F, 0.0F),
                        true,
                        (float) at.x, (float) at.y, (float) at.z,
                        (float) (radius * 0.85D), (float) (radius * 0.85D), (float) (radius * 0.85D),
                        0.0F, count);

        for (net.minecraft.server.level.ServerPlayer viewer : level.players())
        {
            viewer.connection.send(packet);
        }
    }

    private static void collectSphere(ServerLevel level, Vec3 center, double radius, java.util.List<BlockPos> out)
    {
        int limit = (int) Math.ceil(radius);
        BlockPos origin = BlockPos.containing(center);
        double radiusSqr = radius * radius;

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-limit, -limit, -limit),
                origin.offset(limit, limit, limit)))
        {
            if (out.size() >= MAX_CARVE_TARGETS)
            {
                return;
            }
            double distSqr = pos.distToCenterSqr(center.x, center.y, center.z);
            if (distSqr > radiusSqr)
            {
                continue;
            }
            if (!level.hasChunkAt(pos))
            {
                continue;
            }

            if (level.getBlockState(pos).isAir() && level.getFluidState(pos).isEmpty())
            {
                continue;
            }

            double ratio = Math.sqrt(distSqr) / radius;
            if (ratio > 0.7D)
            {
                double edge = (ratio - 0.7D) / 0.3D;
                if (level.random.nextDouble() < edge * EDGE_JITTER)
                {
                    continue;
                }
            }
            out.add(pos.immutable());
        }
    }

    @Override
    protected boolean canHitEntity(Entity target)
    {
        if (target == this || !target.isAlive() || target.isSpectator())
        {
            return false;
        }

        if (target instanceof BowFxArrow)
        {
            return false;
        }
        Entity owner = this.getOwner();
        return owner == null || !owner.isPassengerOfSameVehicle(target);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr)
    {
        return distanceSqr < 512.0D * 512.0D;
    }

    @Override
    protected float getWaterInertia()
    {
        return 1.0F;
    }

    @Override
    protected ItemStack getPickupItem()
    {
        return ItemStack.EMPTY;
    }
}
