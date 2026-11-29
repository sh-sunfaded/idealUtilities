package org.sunfaded.idealutilities.item;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.notebook.PixelArtTooltip;
import org.sunfaded.idealutilities.registry.ModDataComponents;

import java.util.Optional;

/**
 * A page copied out of the Detour Research Notebook (network/CopyNotebookPagePayload). Carries one
 * drawing ({@code idealutilities:pixel_art}). Drawn by client/renderer/DrawingPageRenderer, which fills
 * an item frame with the picture; a vanilla item frame accepts it like any other item.
 */
public class DrawingPageItem extends Item {
    public DrawingPageItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(PixelArt art, Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.PIXEL_ART.get(), art);
        return stack;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        PixelArt art = stack.get(ModDataComponents.PIXEL_ART.get());
        return art == null || art.isBlank() ? Optional.empty() : Optional.of(new PixelArtTooltip(art));
    }
}
