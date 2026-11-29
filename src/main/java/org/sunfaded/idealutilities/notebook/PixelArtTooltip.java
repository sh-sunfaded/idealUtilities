package org.sunfaded.idealutilities.notebook;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** Tooltip data for the notebook preview; drawn on the client by client/ClientPixelArtTooltip. */
public record PixelArtTooltip(PixelArt art) implements TooltipComponent {
}
