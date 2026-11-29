package org.sunfaded.idealutilities.event;

import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * #5 True-to-Self Lady Lipstick (SPEC §5): trade discount equal to Hero of the Village I, no effect icon.
 *
 * <p>Applied when the trading menu opens: {@code Merchant#openTradingScreen} opens the menu (firing
 * {@link PlayerContainerEvent.Open}) before it sends the offers, so the client sees the discounted prices.
 * <ul>
 *   <li>Villager: vanilla has already applied reputation / Hero of the Village and resets every special
 *       price when trading stops, so the discount is only added (it stacks with the real effect).</li>
 *   <li>Wandering trader: vanilla never resets its special prices, so they are reset to 0 on every open
 *       and the discount is set fresh. Nothing can pile up, even if a player disconnects mid-trade.</li>
 * </ul>
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class LipstickHandler {
    private static final double SEARCH_RADIUS = 16.0;

    private LipstickHandler() {
    }

    @SubscribeEvent
    public static void onMenuOpen(PlayerContainerEvent.Open event) {
        if (!(event.getContainer() instanceof MerchantMenu)) {
            return;
        }
        Player player = event.getEntity();
        AbstractVillager trader = findTrader(player);
        if (trader == null) {
            return;
        }
        boolean wearing = isWearingLipstick(player);
        if (trader instanceof WanderingTrader) {
            for (MerchantOffer offer : trader.getOffers()) {
                offer.resetSpecialPriceDiff();
                if (wearing) {
                    offer.addToSpecialPriceDiff(-discount(offer));
                }
            }
        } else if (trader instanceof Villager && wearing) {
            for (MerchantOffer offer : trader.getOffers()) {
                offer.addToSpecialPriceDiff(-discount(offer));
            }
        }
    }

    /** Same formula as Villager#updateSpecialPrices for Hero of the Village. */
    private static int discount(MerchantOffer offer) {
        double rate = 0.3 + 0.0625 * (ItemValues.LIPSTICK_HERO_LEVEL - 1);
        return Math.max(1, (int) Math.floor(rate * offer.getBaseCostA().getCount()));
    }

    /** The merchant whose trading player is this player (set just before the menu opens). */
    private static AbstractVillager findTrader(Player player) {
        return player.level().getEntitiesOfClass(AbstractVillager.class,
                        player.getBoundingBox().inflate(SEARCH_RADIUS), v -> v.getTradingPlayer() == player)
                .stream().findFirst().orElse(null);
    }

    private static boolean isWearingLipstick(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(ModItems.TRUE_TO_SELF_LADY_LIPSTICK.get()))
                .isPresent();
    }
}
