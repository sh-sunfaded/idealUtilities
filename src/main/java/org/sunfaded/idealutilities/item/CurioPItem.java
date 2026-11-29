package org.sunfaded.idealutilities.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Base class for the Curios P-items. The slot comes from the {@code data/curios/tags/item/*} tags.
 * Effects are not implemented yet (SPEC §5).
 */
public class CurioPItem extends Item implements ICurioItem {
    public CurioPItem(Properties properties) {
        super(properties);
    }

    /** The same item cannot be worn twice (SPEC §3). Re-checking the slot it already sits in is allowed. */
    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return CuriosApi.getCuriosInventory(slotContext.entity())
                .flatMap(inv -> inv.findFirstCurio(this))
                .map(found -> found.slotContext().identifier().equals(slotContext.identifier())
                        && found.slotContext().index() == slotContext.index())
                .orElse(true);
    }
}
