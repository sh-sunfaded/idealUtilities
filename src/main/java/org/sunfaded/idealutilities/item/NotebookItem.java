package org.sunfaded.idealutilities.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.sunfaded.idealutilities.client.ClientAccess;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.notebook.PixelArtTooltip;
import org.sunfaded.idealutilities.registry.ModDataComponents;

import java.util.Optional;

/**
 * #7 Detour Research Notebook (SPEC §5): right-click opens the 16x16 drawing screen on the client.
 * "Done" sends network/SavePixelArtPayload; the server validates it and writes idealutilities:pixel_art.
 * The tooltip shows a small preview.
 */
public class NotebookItem extends Item {
    public NotebookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            ClientAccess.openNotebook(hand, stack.get(ModDataComponents.PIXEL_ART.get())); // never runs on a server
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        PixelArt art = stack.get(ModDataComponents.PIXEL_ART.get());
        return art == null || art.isBlank() ? Optional.empty() : Optional.of(new PixelArtTooltip(art));
    }
}
