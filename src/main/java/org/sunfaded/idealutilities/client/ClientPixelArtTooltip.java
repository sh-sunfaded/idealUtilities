package org.sunfaded.idealutilities.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.notebook.PixelArtTooltip;

/** #7 tooltip preview: the drawing at 2px per cell on a paper-coloured frame. */
public class ClientPixelArtTooltip implements ClientTooltipComponent {
    private static final int SCALE = 2;
    private static final int SIDE = PixelArt.SIZE * SCALE + 2;
    private static final int FRAME = 0xFF3A2410;
    private static final int PAPER = 0xFFFFFAF0;

    private final PixelArt art;

    public ClientPixelArtTooltip(PixelArtTooltip data) {
        this.art = data.art();
    }

    @Override
    public int getHeight() {
        return SIDE + 2;
    }

    @Override
    public int getWidth(Font font) {
        return SIDE;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        g.fill(x, y, x + SIDE, y + SIDE, FRAME);
        g.fill(x + 1, y + 1, x + SIDE - 1, y + SIDE - 1, PAPER);
        for (int cy = 0; cy < PixelArt.SIZE; cy++) {
            for (int cx = 0; cx < PixelArt.SIZE; cx++) {
                int color = PixelArt.argb(art.get(cx, cy));
                if (color != 0) {
                    int px = x + 1 + cx * SCALE, py = y + 1 + cy * SCALE;
                    g.fill(px, py, px + SCALE, py + SCALE, color);
                }
            }
        }
    }
}
