package org.sunfaded.idealutilities.event;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * #2 Earphones That Shield Me (SPEC §5): cancels one hit of projectile damage, then recharges for
 * {@link ItemValues#EARPHONES_COOLDOWN_TICKS}. Cancelling the damage also cancels the hit's knockback,
 * and arrows bounce off as they do from an invulnerable target.
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class EarphonesHandler {
    private EarphonesHandler() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (event.getAmount() <= 0f || !event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            return; // snowballs etc. (0 damage) must not use up the shield
        }
        Item earphones = ModItems.EARPHONES_THAT_SHIELD_ME.get();
        if (player.getCooldowns().isOnCooldown(earphones) || !isWearing(player, earphones)) {
            return;
        }
        event.setCanceled(true);
        player.getCooldowns().addCooldown(earphones, ItemValues.EARPHONES_COOLDOWN_TICKS);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS, 1.0f, 0.8f + player.getRandom().nextFloat() * 0.4f);
        player.displayClientMessage(Component.translatable("message.idealutilities.earphones.blocked"), true);
    }

    private static boolean isWearing(Player player, Item item) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(item))
                .isPresent();
    }
}
