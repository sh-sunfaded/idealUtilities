package org.sunfaded.idealutilities.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets #13 set "last damage source" without dealing damage: goal-based PanicGoal reads
 * {@code getLastDamageSource()} (kept for 40 ticks after {@code lastDamageStamp}), and there is no setter.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastDamageSource")
    void idealutilities$setLastDamageSource(DamageSource source);

    @Accessor("lastDamageStamp")
    void idealutilities$setLastDamageStamp(long gameTime);
}
