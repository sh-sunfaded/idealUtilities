package org.sunfaded.idealutilities.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import org.sunfaded.idealutilities.mixin.LivingEntityAccessor;

/**
 * #13 The Me Who Deserves It (SPEC §5): puts a mob in the state "just hit by this player", without damage.
 * What each kind of mob actually reads (checked against 1.21.1):
 * <ul>
 *   <li>Neutral mobs (wolf, iron golem, bee, zombified piglin, enderman...): HurtByTargetGoal reads
 *       {@code lastHurtByMob} -> {@code setLastHurtByMob}; NeutralMob anger is set too.</li>
 *   <li>Goal-based animals: PanicGoal reads {@code getLastDamageSource()} (not lastHurtByMob), set via
 *       {@link LivingEntityAccessor} to a player_attack source.</li>
 *   <li>Brain-based mobs (goat, axolotl, piglin, hoglin...): memories HURT_BY / HURT_BY_ENTITY
 *       (animal panic), ATTACK_TARGET / ANGRY_AT (hostile brains) where the brain has them.</li>
 *   <li>Hostile mobs ({@link Enemy}, includes the elder guardian): {@code setTarget(player)}, replacing
 *       whatever they were chasing.</li>
 *   <li>Bosses: Wither all heads target the player; Ender Dragon switches to charging the player;
 *       Warden anger at the player set to the maximum.</li>
 * </ul>
 * Villagers and players are not affected (仮); the sound wave passes through them.
 */
public final class MegaphoneReactions {
    private static final int WARDEN_MAX_ANGER = 150;
    private static final int ANGRY_AT_TICKS = 600;

    private MegaphoneReactions() {
    }

    public static boolean isTarget(Entity entity) {
        return !(entity instanceof Player) && !(entity instanceof AbstractVillager)
                && (entity instanceof Mob || entity instanceof EnderDragonPart);
    }

    /** Applies the reaction; returns the mob that reacted (the dragon for a dragon part), or null. */
    public static Mob provoke(Entity hit, Player player) {
        Mob mob = hit instanceof EnderDragonPart part ? part.parentMob : hit instanceof Mob m ? m : null;
        if (mob == null || !isTarget(mob)) {
            return null;
        }
        DamageSource source = player.damageSources().playerAttack(player);
        mob.setLastHurtByMob(player);
        ((LivingEntityAccessor) mob).idealutilities$setLastDamageSource(source);
        ((LivingEntityAccessor) mob).idealutilities$setLastDamageStamp(mob.level().getGameTime());

        if (mob instanceof NeutralMob neutral) {
            neutral.setPersistentAngerTarget(player.getUUID());
            neutral.startPersistentAngerTimer();
            mob.setTarget(player);
        }
        if (mob instanceof Enemy) {
            mob.setTarget(player);
        }
        provokeBrain(mob.getBrain(), player, source);

        if (mob instanceof WitherBoss wither) {
            wither.setTarget(player);
            wither.setAlternativeTarget(1, player.getId());
            wither.setAlternativeTarget(2, player.getId());
        } else if (mob instanceof EnderDragon dragon) {
            dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
            dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(player.position());
        } else if (mob instanceof Warden warden) {
            warden.increaseAngerAt(player, WARDEN_MAX_ANGER, false);
        }
        return mob;
    }

    private static void provokeBrain(Brain<?> brain, Player player, DamageSource source) {
        if (brain.checkMemory(MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.HURT_BY, source);
        }
        if (brain.checkMemory(MemoryModuleType.HURT_BY_ENTITY, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.HURT_BY_ENTITY, (LivingEntity) player);
        }
        if (brain.checkMemory(MemoryModuleType.ANGRY_AT, MemoryStatus.REGISTERED)) {
            brain.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, player.getUUID(), ANGRY_AT_TICKS);
        }
        if (brain.checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)
                && !brain.checkMemory(MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.ATTACK_TARGET, (LivingEntity) player); // hostile brains only
        }
    }
}
