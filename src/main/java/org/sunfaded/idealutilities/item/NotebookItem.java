package org.sunfaded.idealutilities.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.sunfaded.idealutilities.client.ClientAccess;
import org.sunfaded.idealutilities.notebook.NotebookPages;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.notebook.PixelArtTooltip;
import org.sunfaded.idealutilities.registry.ModDataComponents;

import java.util.Optional;

/**
 * #7 Detour Research Notebook (SPEC §5): right-click opens the drawing screen on the client.
 * {@link NotebookPages#PAGES} pages in {@code idealutilities:notebook_pages}; each page is saved by
 * network/SavePixelArtPayload when the page is turned or on "Done". A page can be copied onto a
 * drawing page item (network/CopyNotebookPagePayload) to hang in an item frame.
 * The tooltip previews the first drawn page.
 */
public class NotebookItem extends Item {
    public NotebookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            ClientAccess.openNotebook(hand, pages(stack)); // never runs on a server
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * The notebook's pages. A notebook saved before pages existed (single {@code idealutilities:pixel_art})
     * reads as that drawing on page 1.
     */
    public static NotebookPages pages(ItemStack stack) {
        NotebookPages pages = stack.get(ModDataComponents.NOTEBOOK_PAGES.get());
        if (pages != null) {
            return pages;
        }
        PixelArt legacy = stack.get(ModDataComponents.PIXEL_ART.get());
        return legacy == null ? NotebookPages.EMPTY : NotebookPages.EMPTY.with(0, legacy);
    }

    /** Writes one page (blank clears it) and drops the pre-pages component if it was there. */
    public static void setPage(ItemStack stack, int page, PixelArt art) {
        NotebookPages pages = pages(stack).with(page, art);
        stack.remove(ModDataComponents.PIXEL_ART.get());
        if (pages.isEmpty()) {
            stack.remove(ModDataComponents.NOTEBOOK_PAGES.get());
        } else {
            stack.set(ModDataComponents.NOTEBOOK_PAGES.get(), pages);
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        PixelArt first = pages(stack).firstDrawn();
        return first == null ? Optional.empty() : Optional.of(new PixelArtTooltip(first));
    }
}
