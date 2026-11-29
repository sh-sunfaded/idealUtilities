package org.sunfaded.idealutilities.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModEntities;

/**
 * #13 sound wave: a straight, gravity-free, non-piercing projectile with no damage. Invisible itself
 * (NoopRenderer); the server sends note particles along the path and on impact, so clients only see
 * the result. Disappears after {@link ItemValues#MEGAPHONE_RANGE_BLOCKS} of travel and is never saved.
 */
public class SoundWave extends Projectile {
    private int age;

    public SoundWave(EntityType<? extends SoundWave> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public SoundWave(Level level, Player owner) {
        this(ModEntities.SOUND_WAVE.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    private static int lifetimeTicks() {
        return Mth.ceil(ItemValues.MEGAPHONE_RANGE_BLOCKS / ItemValues.MEGAPHONE_PROJECTILE_SPEED);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (++age > lifetimeTicks()) {
                discard();
                return;
            }
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                onHit(hit);
                if (isRemoved()) {
                    return;
                }
            }
        }
        Vec3 motion = getDeltaMovement();
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
        updateRotation();
        if (level() instanceof ServerLevel server) {
            // count 0: the x offset is the note colour (0..1)
            server.sendParticles(ParticleTypes.NOTE, getX(), getY(), getZ(), 0, (age % 24) / 24.0, 0, 0, 1);
        }
    }

    /** Villagers and players are passed through (not affected, 仮). */
    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && MegaphoneReactions.isTarget(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (level() instanceof ServerLevel server && getOwner() instanceof Player player) {
            Mob mob = MegaphoneReactions.provoke(result.getEntity(), player);
            if (mob != null) {
                server.sendParticles(ParticleTypes.NOTE, mob.getX(), mob.getEyeY() + 0.3, mob.getZ(), 6, 0.4, 0.3, 0.4, 1);
                server.sendParticles(ParticleTypes.ANGRY_VILLAGER, mob.getX(), mob.getEyeY() + 0.5, mob.getZ(), 1, 0, 0, 0, 0);
            }
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (level() instanceof ServerLevel server) {
            Vec3 at = result.getLocation();
            server.sendParticles(ParticleTypes.NOTE, at.x, at.y, at.z, 3, 0.2, 0.2, 0.2, 1);
        }
        discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
