package org.sunfaded.idealutilities.event;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * #9 Secret Training Cardigan (SPEC §5): XP picked up from orbs x1.5, the fraction rounded up by chance.
 *
 * <p>The bonus is given as separate points instead of raising {@code ExperienceOrb.value}: a merged orb
 * hands out the same value {@code count} times, so changing it would compound on every pickup.
 * The orb's own value still goes through Mending first; the bonus always goes to the XP bar.
 * Only orb pickups count (not /xp, the piggy bank, etc.).
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class CardiganHandler {
    private CardiganHandler() {
    }

    /** Lowest priority so we only add the bonus when nothing else cancelled the pickup. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPickupXp(PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        int value = event.getOrb().value;
        if (value <= 0 || player.level().isClientSide() || !isWearing(player)) {
            return;
        }
        int bonus = bonusPoints(value, ItemValues.CARDIGAN_XP_MULTIPLIER, player.getRandom().nextDouble());
        if (bonus > 0) {
            player.giveExperiencePoints(bonus);
        }
    }

    /** value * (multiplier - 1), the fraction rounded up with that probability. */
    static int bonusPoints(int value, double multiplier, double roll) {
        double extra = value * (multiplier - 1.0);
        int whole = Mth.floor(extra);
        return whole + (roll < extra - whole ? 1 : 0);
    }

    private static boolean isWearing(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(ModItems.SECRET_TRAINING_CARDIGAN.get()))
                .isPresent();
    }
}
