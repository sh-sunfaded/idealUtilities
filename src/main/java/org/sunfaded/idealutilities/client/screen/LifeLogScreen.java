package org.sunfaded.idealutilities.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.lifelog.LifeLogEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * #8 Life Log list: newest first, filter tabs (all / first spawn / death / bed), distance from here
 * (or the dimension name when elsewhere), scrolling. Sprites from textures/gui/life_log.png; the
 * coordinates are the table in PARTS.md "画面テクスチャの座標".
 */
public class LifeLogScreen extends Screen {
    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "textures/gui/life_log.png");
    private static final String KEY = "screen." + Idealutilities.MODID + ".life_log.";

    // atlas (PARTS.md)
    private static final int W = 224, H = 184;
    private static final int LIST_X = 12, LIST_Y = 32, ROW_W = 186, ROW_H = 22, ROWS = 6;
    private static final int ROW_V_NORMAL = 186, ROW_V_ALT = 208, ROW_V_HOVER = 230;
    private static final int ICON_U = 226, ICON = 16;
    private static final int TRACK_X = 202, TRACK_Y = 32, TRACK_H = 132;
    private static final int THUMB_U = 226, THUMB_U_HOVER = 236, THUMB_V = 64, THUMB_W = 8, THUMB_H = 15;
    private static final int TAB_X = 118, TAB_Y = 9, TAB_STEP = 24, TAB_W = 22, TAB_H = 20;
    private static final int TAB_U = 226, TAB_V = 82, TAB_V_SELECTED = 102;
    private static final int ICON_ALL = 3; // row index of the "all" icon in the atlas

    private static final int TEXT = 0x0F3A3A;
    private static final int TEXT_SUB = 0x3FA39A;

    private final List<LifeLogEntry> newestFirst;
    private final List<LifeLogEntry> shown = new ArrayList<>();
    @Nullable
    private LifeLogEntry.Type filter;
    private int scroll;
    private boolean dragging;
    private int left, top;

    public LifeLogScreen(List<LifeLogEntry> entries) {
        super(Component.translatable(KEY + "title"));
        newestFirst = new ArrayList<>(entries);
        java.util.Collections.reverse(newestFirst);
        applyFilter();
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    private void applyFilter() {
        shown.clear();
        for (LifeLogEntry e : newestFirst) {
            if (filter == null || e.type() == filter) {
                shown.add(e);
            }
        }
        scroll = 0;
    }

    private int maxScroll() {
        return Math.max(0, shown.size() - ROWS);
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick); // background blur + widgets (none)
        g.blit(TEX, left, top, 0, 0, W, H);
        g.drawString(font, title, left + 12, top + 13, TEXT, false);

        // tabs: all, first spawn, death, bed
        for (int i = 0; i < 4; i++) {
            LifeLogEntry.Type type = tabType(i);
            int x = left + TAB_X + i * TAB_STEP, y = top + TAB_Y;
            g.blit(TEX, x, y, TAB_U, filter == type ? TAB_V_SELECTED : TAB_V, TAB_W, TAB_H);
            g.blit(TEX, x + 3, y + 2, ICON_U, iconRow(type) * ICON, ICON, ICON);
        }

        // rows
        LifeLogEntry hovered = null;
        for (int r = 0; r < ROWS; r++) {
            int index = scroll + r;
            if (index >= shown.size()) {
                break;
            }
            LifeLogEntry entry = shown.get(index);
            int x = left + LIST_X, y = top + LIST_Y + r * ROW_H;
            boolean over = inside(mouseX, mouseY, x, y, ROW_W, ROW_H);
            if (over) {
                hovered = entry;
            }
            g.blit(TEX, x, y, 0, over ? ROW_V_HOVER : index % 2 == 0 ? ROW_V_NORMAL : ROW_V_ALT, ROW_W, ROW_H);
            g.blit(TEX, x + 3, y + 3, ICON_U, iconRow(entry.type()) * ICON, ICON, ICON);
            drawRow(g, entry, x, y);
        }
        if (shown.isEmpty()) {
            Component empty = Component.translatable(KEY + "empty");
            g.drawString(font, empty, left + LIST_X + (ROW_W - font.width(empty)) / 2, top + LIST_Y + 60, TEXT_SUB, false);
        }

        // scrollbar
        if (maxScroll() > 0) {
            int thumbY = thumbY();
            boolean over = dragging || inside(mouseX, mouseY, left + TRACK_X, thumbY, THUMB_W, THUMB_H);
            g.blit(TEX, left + TRACK_X, thumbY, over ? THUMB_U_HOVER : THUMB_U, THUMB_V, THUMB_W, THUMB_H);
        }

        // footer: count
        g.drawString(font, Component.translatable(KEY + "count", shown.size()), left + 12, top + 166, TEXT_SUB, false);

        // tooltips
        for (int i = 0; i < 4; i++) {
            if (inside(mouseX, mouseY, left + TAB_X + i * TAB_STEP, top + TAB_Y, TAB_W, TAB_H)) {
                g.renderTooltip(font, typeName(tabType(i)), mouseX, mouseY);
            }
        }
        if (hovered != null) {
            g.renderComponentTooltip(font, details(hovered), mouseX, mouseY);
        }
    }

    private void drawRow(GuiGraphics g, LifeLogEntry entry, int x, int y) {
        int textX = x + 24, right = x + ROW_W - 4;
        Component place = placeText(entry);
        int placeW = font.width(place);
        String line1 = typeName(entry.type()).getString() + "  " + Component.translatable(KEY + "day", entry.day()).getString();
        g.drawString(font, fit(line1, right - placeW - 6 - textX), textX, y + 3, TEXT, false);
        g.drawString(font, place, right - placeW, y + 3, TEXT_SUB, false);

        String line2 = coords(entry);
        if (entry.type() == LifeLogEntry.Type.DEATH) {
            line2 += "  " + deathMessage(entry).getString();
        }
        g.drawString(font, fit(line2, right - textX), textX, y + 12, TEXT_SUB, false);
    }

    private String fit(String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("…"))) + "…";
    }

    private int thumbY() {
        int range = TRACK_H - 2 - THUMB_H;
        return top + TRACK_Y + 1 + (maxScroll() == 0 ? 0 : range * scroll / maxScroll());
    }

    // ------------------------------------------------------------------ text

    private List<Component> details(LifeLogEntry entry) {
        List<Component> lines = new ArrayList<>();
        lines.add(typeName(entry.type()));
        lines.add(Component.translatable(KEY + "day", entry.day()));
        lines.add(dimensionName(entry));
        lines.add(Component.literal(coords(entry)));
        if (sameDimension(entry)) {
            lines.add(placeText(entry));
        }
        if (entry.type() == LifeLogEntry.Type.DEATH) {
            lines.add(deathMessage(entry));
        }
        return lines;
    }

    /** Distance from here in the same dimension, otherwise the dimension's name. */
    private Component placeText(LifeLogEntry entry) {
        Player player = minecraft != null ? minecraft.player : null;
        if (player == null || !sameDimension(entry)) {
            return dimensionName(entry);
        }
        int distance = Mth.floor(Math.sqrt(player.distanceToSqr(entry.pos().getCenter())));
        return Component.translatable(KEY + "distance", distance);
    }

    private boolean sameDimension(LifeLogEntry entry) {
        return minecraft != null && minecraft.player != null && minecraft.player.level().dimension().equals(entry.dimension());
    }

    private static Component dimensionName(LifeLogEntry entry) {
        ResourceLocation id = entry.dimension().location();
        return Component.translatableWithFallback(
                KEY + "dimension." + id.getNamespace() + "." + id.getPath().replace('/', '.'), id.toString());
    }

    private static String coords(LifeLogEntry entry) {
        return entry.pos().getX() + ", " + entry.pos().getY() + ", " + entry.pos().getZ();
    }

    private Component deathMessage(LifeLogEntry entry) {
        Component me = minecraft != null && minecraft.player != null ? minecraft.player.getDisplayName() : Component.empty();
        String key = entry.deathKey().orElse("death.attack.generic");
        return entry.killer().isPresent()
                ? Component.translatable(key, me, entry.killer().get())
                : Component.translatable(key, me);
    }

    private static Component typeName(@Nullable LifeLogEntry.Type type) {
        return Component.translatable(KEY + (type == null ? "all" : type.getSerializedName()));
    }

    private static LifeLogEntry.Type tabType(int tab) {
        return tab == 0 ? null : LifeLogEntry.Type.values()[tab - 1];
    }

    private static int iconRow(@Nullable LifeLogEntry.Type type) {
        return type == null ? ICON_ALL : type.ordinal();
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < 4; i++) {
                if (inside(mouseX, mouseY, left + TAB_X + i * TAB_STEP, top + TAB_Y, TAB_W, TAB_H)) {
                    filter = tabType(i);
                    applyFilter();
                    return true;
                }
            }
            if (maxScroll() > 0 && inside(mouseX, mouseY, left + TRACK_X, top + TRACK_Y, THUMB_W, TRACK_H)) {
                dragging = true;
                scrollTo(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            scrollTo(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
        return true;
    }

    private void scrollTo(double mouseY) {
        double f = (mouseY - (top + TRACK_Y + 1) - THUMB_H / 2.0) / (TRACK_H - 2 - THUMB_H);
        scroll = Mth.clamp((int) Math.round(f * maxScroll()), 0, maxScroll());
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
