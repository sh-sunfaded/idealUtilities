package org.sunfaded.idealutilities.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

/**
 * #4 Arcade Prize (SPEC §5): Looting +1 and Fortune +1 while worn.
 * Curios adds these to the enchantment level seen by loot tables (via NeoForge's
 * EnchantedEntityLootEvent / EnchantedBlockLootEvent), on top of the tool's own enchantments.
 * Silk Touch loot branches never read Fortune, so the bonus does nothing there.
 */
public class ArcadePrizeItem extends CurioPItem {
    public ArcadePrizeItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext, ItemStack stack) {
        return ItemValues.ARCADE_PRIZE_LOOTING_BONUS;
    }

    @Override
    public int getFortuneLevel(SlotContext slotContext, @Nullable LootContext lootContext, ItemStack stack) {
        return ItemValues.ARCADE_PRIZE_FORTUNE_BONUS;
    }
}
