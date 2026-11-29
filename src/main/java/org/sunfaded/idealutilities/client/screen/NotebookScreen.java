package org.sunfaded.idealutilities.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.network.CopyNotebookPagePayload;
import org.sunfaded.idealutilities.network.SavePixelArtPayload;
import org.sunfaded.idealutilities.notebook.NotebookPages;
import org.sunfaded.idealutilities.notebook.PixelArt;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * #7 drawing screen: 16x16 canvas, 16 dye colours + transparent, tools pen / eraser / fill / picker /
 * undo / clear, {@link NotebookPages#PAGES} pages, and "copy page" (a drawing page item for an item frame). Each page is saved ({@link SavePixelArtPayload}) when
 * the page is turned and on "Done"; Esc closes without saving the current page's unsaved edits.
 * Sprites from textures/gui/detour_research_notebook.png (coordinates: PARTS.md).
 */
public class NotebookScreen extends Screen {
    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "textures/gui/detour_research_notebook.png");
    private static final String KEY = "screen." + Idealutilities.MODID + ".notebook.";

    // atlas (PARTS.md)
    private static final int W = 212, H = 166;
    private static final int CANVAS_X = 21, CANVAS_Y = 21, CELL = 8;
    private static final int PALETTE_X = 158, PALETTE_Y = 21, SWATCH = 12, SWATCH_STEP = 13;
    private static final int ERASER_X = 158, ERASER_Y = 126, ERASER_W = 25, ERASER_H = 12;
    private static final int TOOL_X = 186, TOOL_Y = 21, TOOL_STEP = 20, BUTTON = 18;
    private static final int COPY_X = 166, DONE_X = 186, BOTTOM_Y = 143;
    private static final int ICON_BTN_V = 168, ICON_BTN_NORMAL_U = 0, ICON_BTN_HOVER_U = 18, ICON_BTN_PRESSED_U = 36;
    private static final int SELECTED_U = 0, HOVER_SWATCH_U = 14, FRAME_V = 188, FRAME = 14;
    private static final int CURSOR_U = 28, CURSOR_V = 188, CURSOR = 10;
    private static final int ICON_V = 188, ICON = 12, ICON_DONE_U = 88, ICON_COPY_U = 124;
    private static final int PAGE_BACK_X = 102, PAGE_FORWARD_X = 158, PAGE_BUTTON_Y = 5, TITLE_MAX_W = 78;
    private static final int TEXT = 0x3A2410;
    private static final int HIGHLIGHT = 0xFFE8C040;
    private static final int UNDO_LIMIT = 64;

    private enum Tool {
        PEN("pen", 40), ERASER("eraser", 52), FILL("fill", 64), PICKER("picker", 112), UNDO("undo", 100), CLEAR("clear", 76);

        final String key;
        final int iconU;

        Tool(String key, int iconU) {
            this.key = key;
            this.iconU = iconU;
        }

        boolean isMode() {
            return this == PEN || this == ERASER || this == FILL || this == PICKER;
        }
    }

    private final InteractionHand hand;
    private final byte[][] pages = new byte[NotebookPages.PAGES][];
    private int page;
    private byte[] pixels;     // the current page
    private boolean dirty;     // current page changed since it was loaded / saved
    private final Deque<byte[]> undo = new ArrayDeque<>();
    private Tool tool = Tool.PEN;
    private int color = 16; // black
    private boolean drawing;
    private int left, top;
    private PageButton backButton, forwardButton;

    public NotebookScreen(InteractionHand hand, NotebookPages saved) {
        super(Component.translatable(KEY + "title"));
        this.hand = hand;
        for (int i = 0; i < NotebookPages.PAGES; i++) {
            PixelArt art = saved.get(i);
            pages[i] = art != null ? art.toArray() : new byte[PixelArt.CELLS];
        }
        this.pixels = pages[0];
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        backButton = addRenderableWidget(new PageButton(left + PAGE_BACK_X, top + PAGE_BUTTON_Y, false, b -> turnPage(-1), true));
        forwardButton = addRenderableWidget(new PageButton(left + PAGE_FORWARD_X, top + PAGE_BUTTON_Y, true, b -> turnPage(1), true));
        updatePageButtons();
    }

    /** Like a vanilla book: no "back" on the first page, no "forward" on the last. */
    private void updatePageButtons() {
        backButton.visible = page > 0;
        forwardButton.visible = page < NotebookPages.PAGES - 1;
    }

    // ------------------------------------------------------------------ pages

    private void turnPage(int delta) {
        int next = page + delta;
        if (!NotebookPages.isValidPage(next)) {
            return;
        }
        saveCurrentPage();
        page = next;
        pixels = pages[page];
        undo.clear();
        drawing = false;
        updatePageButtons();
    }

    /** Saves the current page, then asks the server for a drawing page item of it (1 paper). */
    private void copyCurrentPage() {
        if (PixelArt.of(pixels).isBlank()) {
            if (minecraft != null && minecraft.player != null) {
                minecraft.player.displayClientMessage(Component.translatable("message." + Idealutilities.MODID
                        + ".notebook.blank_page"), true);
            }
            return;
        }
        saveCurrentPage(); // handled before the copy on the server: payloads keep their order
        PacketDistributor.sendToServer(new CopyNotebookPagePayload(hand, page));
    }

    /** Sends the current page to the server if it changed. */
    private void saveCurrentPage() {
        if (dirty) {
            PacketDistributor.sendToServer(new SavePixelArtPayload(hand, page, PixelArt.of(pixels)));
            dirty = false;
        }
    }

    // ------------------------------------------------------------------ drawing

    /** Panel under the widgets (page buttons), which Screen#render draws after the background. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.blit(TEX, left, top, 0, 0, W, H);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        String shownTitle = font.width(title) <= TITLE_MAX_W ? title.getString()
                : font.plainSubstrByWidth(title.getString(), TITLE_MAX_W - font.width("…")) + "…";
        g.drawString(font, shownTitle, left + 20, top + 8, TEXT, false);
        Component pageLabel = Component.translatable(KEY + "page", page + 1, NotebookPages.PAGES);
        int labelCenter = left + (PAGE_BACK_X + 23 + PAGE_FORWARD_X) / 2;
        g.drawString(font, pageLabel, labelCenter - font.width(pageLabel) / 2, top + 8, TEXT, false);

        // canvas
        for (int y = 0; y < PixelArt.SIZE; y++) {
            for (int x = 0; x < PixelArt.SIZE; x++) {
                int argb = PixelArt.argb(pixels[y * PixelArt.SIZE + x]);
                if (argb != 0) {
                    int px = left + CANVAS_X + x * CELL, py = top + CANVAS_Y + y * CELL;
                    g.fill(px, py, px + CELL, py + CELL, argb);
                }
            }
        }
        int[] cell = cellAt(mouseX, mouseY);
        if (cell != null) {
            g.blit(TEX, left + CANVAS_X + cell[0] * CELL - 1, top + CANVAS_Y + cell[1] * CELL - 1,
                    CURSOR_U, CURSOR_V, CURSOR, CURSOR);
        }

        // palette selection
        for (int c = 1; c <= PixelArt.COLORS; c++) {
            int x = swatchX(c), y = swatchY(c);
            if (c == color) {
                g.blit(TEX, x - 1, y - 1, SELECTED_U, FRAME_V, FRAME, FRAME);
            } else if (inside(mouseX, mouseY, x, y, SWATCH, SWATCH)) {
                g.blit(TEX, x - 1, y - 1, HOVER_SWATCH_U, FRAME_V, FRAME, FRAME);
            }
        }
        if (color == PixelArt.TRANSPARENT) {
            outline(g, left + ERASER_X - 1, top + ERASER_Y - 1, ERASER_W + 2, ERASER_H + 2, HIGHLIGHT);
        }

        // tool buttons
        Tool[] tools = Tool.values();
        for (int i = 0; i < tools.length; i++) {
            int x = left + TOOL_X, y = top + TOOL_Y + i * TOOL_STEP;
            boolean over = inside(mouseX, mouseY, x, y, BUTTON, BUTTON);
            int u = tools[i] == tool ? ICON_BTN_PRESSED_U : over ? ICON_BTN_HOVER_U : ICON_BTN_NORMAL_U;
            g.blit(TEX, x, y, u, ICON_BTN_V, BUTTON, BUTTON);
            g.blit(TEX, x + 3, y + 3, tools[i].iconU, ICON_V, ICON, ICON);
        }

        // copy page / done
        iconButton(g, mouseX, mouseY, COPY_X, ICON_COPY_U);
        iconButton(g, mouseX, mouseY, DONE_X, ICON_DONE_U);

        // tooltips
        for (int i = 0; i < tools.length; i++) {
            if (inside(mouseX, mouseY, left + TOOL_X, top + TOOL_Y + i * TOOL_STEP, BUTTON, BUTTON)) {
                g.renderTooltip(font, Component.translatable(KEY + "tool." + tools[i].key), mouseX, mouseY);
            }
        }
        if (inside(mouseX, mouseY, left + ERASER_X, top + ERASER_Y, ERASER_W, ERASER_H)) {
            g.renderTooltip(font, Component.translatable(KEY + "transparent"), mouseX, mouseY);
        }
        if (inside(mouseX, mouseY, left + COPY_X, top + BOTTOM_Y, BUTTON, BUTTON)) {
            g.renderTooltip(font, Component.translatable(KEY + "copy"), mouseX, mouseY);
        }
        if (inside(mouseX, mouseY, left + DONE_X, top + BOTTOM_Y, BUTTON, BUTTON)) {
            g.renderTooltip(font, Component.translatable(KEY + "done"), mouseX, mouseY);
        }
    }

    private void iconButton(GuiGraphics g, int mouseX, int mouseY, int x, int iconU) {
        int bx = left + x, by = top + BOTTOM_Y;
        boolean over = inside(mouseX, mouseY, bx, by, BUTTON, BUTTON);
        g.blit(TEX, bx, by, over ? ICON_BTN_HOVER_U : ICON_BTN_NORMAL_U, ICON_BTN_V, BUTTON, BUTTON);
        g.blit(TEX, bx + 3, by + 3, iconU, ICON_V, ICON, ICON);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int argb) {
        g.fill(x, y, x + w, y + 1, argb);
        g.fill(x, y + h - 1, x + w, y + h, argb);
        g.fill(x, y, x + 1, y + h, argb);
        g.fill(x + w - 1, y, x + w, y + h, argb);
    }

    private int swatchX(int c) {
        return left + PALETTE_X + SWATCH_STEP * ((c - 1) / 8);
    }

    private int swatchY(int c) {
        return top + PALETTE_Y + SWATCH_STEP * ((c - 1) % 8);
    }

    @Nullable
    private int[] cellAt(double mouseX, double mouseY) {
        int x = (int) Math.floor((mouseX - left - CANVAS_X) / CELL);
        int y = (int) Math.floor((mouseY - top - CANVAS_Y) / CELL);
        return x >= 0 && y >= 0 && x < PixelArt.SIZE && y < PixelArt.SIZE ? new int[]{x, y} : null;
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int[] cell = cellAt(mouseX, mouseY);
        if (cell != null) {
            if (tool == Tool.PICKER) {
                color = pixels[cell[1] * PixelArt.SIZE + cell[0]];
                tool = color == PixelArt.TRANSPARENT ? Tool.ERASER : Tool.PEN;
            } else if (tool == Tool.FILL) {
                pushUndo();
                fill(cell[0], cell[1], (byte) color);
                dirty = true;
            } else {
                pushUndo();
                drawing = true;
                dirty = true;
                paint(cell[0], cell[1]);
            }
            return true;
        }
        for (int c = 1; c <= PixelArt.COLORS; c++) {
            if (inside(mouseX, mouseY, swatchX(c), swatchY(c), SWATCH, SWATCH)) {
                selectColor(c);
                return true;
            }
        }
        if (inside(mouseX, mouseY, left + ERASER_X, top + ERASER_Y, ERASER_W, ERASER_H)) {
            selectColor(PixelArt.TRANSPARENT);
            return true;
        }
        Tool[] tools = Tool.values();
        for (int i = 0; i < tools.length; i++) {
            if (inside(mouseX, mouseY, left + TOOL_X, top + TOOL_Y + i * TOOL_STEP, BUTTON, BUTTON)) {
                useTool(tools[i]);
                return true;
            }
        }
        if (inside(mouseX, mouseY, left + COPY_X, top + BOTTOM_Y, BUTTON, BUTTON)) {
            copyCurrentPage();
            return true;
        }
        if (inside(mouseX, mouseY, left + DONE_X, top + BOTTOM_Y, BUTTON, BUTTON)) {
            saveCurrentPage();
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (drawing) {
            int[] cell = cellAt(mouseX, mouseY);
            if (cell != null) {
                paint(cell[0], cell[1]);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        drawing = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_Z && hasControlDown()) {
            useTool(Tool.UNDO);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void selectColor(int c) {
        color = c;
        if (tool == Tool.ERASER || tool == Tool.PICKER) {
            tool = c == PixelArt.TRANSPARENT ? Tool.ERASER : Tool.PEN;
        }
    }

    private void useTool(Tool t) {
        if (t.isMode()) {
            tool = t;
        } else if (t == Tool.UNDO) {
            if (!undo.isEmpty()) {
                System.arraycopy(undo.pop(), 0, pixels, 0, PixelArt.CELLS);
                dirty = true;
            }
        } else if (t == Tool.CLEAR) {
            pushUndo();
            java.util.Arrays.fill(pixels, (byte) PixelArt.TRANSPARENT);
            dirty = true;
        }
    }

    private void paint(int x, int y) {
        pixels[y * PixelArt.SIZE + x] = (byte) (tool == Tool.ERASER ? PixelArt.TRANSPARENT : color);
    }

    /** 4-way flood fill of the region with the clicked cell's colour. */
    private void fill(int sx, int sy, byte to) {
        byte from = pixels[sy * PixelArt.SIZE + sx];
        if (from == to) {
            return;
        }
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sx, sy});
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            int x = p[0], y = p[1];
            if (x < 0 || y < 0 || x >= PixelArt.SIZE || y >= PixelArt.SIZE || pixels[y * PixelArt.SIZE + x] != from) {
                continue;
            }
            pixels[y * PixelArt.SIZE + x] = to;
            queue.add(new int[]{x + 1, y});
            queue.add(new int[]{x - 1, y});
            queue.add(new int[]{x, y + 1});
            queue.add(new int[]{x, y - 1});
        }
    }

    private void pushUndo() {
        undo.push(pixels.clone());
        while (undo.size() > UNDO_LIMIT) {
            undo.removeLast();
        }
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
