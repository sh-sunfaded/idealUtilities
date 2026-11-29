package org.sunfaded.idealutilities.event;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.food.FoodCap;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * #10 Ever-Rolling Source of Energy (SPEC §5): food cap 24 while worn, back to 20 (excess trimmed)
 * when removed. Runs every player tick on both sides: the client needs the cap too, otherwise it
 * refuses to start eating above 20. Also covers login, respawn and dimension changes (new FoodData /
 * new client player) without extra hooks.
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class OnigiriHandler {
    private OnigiriHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        FoodCap cap = (FoodCap) player.getFoodData();
        int wanted = isWearing(player) ? ItemValues.ONIGIRI_MAX_FOOD : FoodCap.VANILLA_MAX;
        if (cap.idealutilities$getMaxFood() != wanted) {
            // Trim only on the server. Right after login / respawn / dimension change the client has not
            // received the Curios contents yet; trimming there would show 20 until the food changes.
            cap.idealutilities$setMaxFood(wanted, !player.level().isClientSide());
        }
    }

    private static boolean isWearing(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(ModItems.EVER_ROLLING_SOURCE_OF_ENERGY.get()))
                .isPresent();
    }
}
