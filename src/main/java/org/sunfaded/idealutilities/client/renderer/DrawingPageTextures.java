package org.sunfaded.idealutilities.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.notebook.PixelArt;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small dynamic textures for drawing pages, shared by the item renderer and the item frame renderer.
 * Two looks:
 * <ul>
 *   <li>{@code edged}: 18x18, the picture on paper with a 1px brown edge (the item: icon, hand, ground).
 *       Unpainted cells show the paper.</li>
 *   <li>not edged: 16x16, only the painted cells (in an item frame). Unpainted cells are fully
 *       transparent, so the wall shows through.</li>
 * </ul>
 *
 * <p>Cache ({@link ItemValues#DRAWING_PAGE_TEXTURE_CACHE} textures, 仮): every texture remembers the last
 * frame it was drawn in. Over the limit, least-recently-used textures are released, but never one
 * drawn in the current frame: if more distinct drawings are on screen than the limit, the cache grows
 * past it for a while instead of rebuilding textures every frame, and shrinks back at the start of a
 * later frame once they are no longer drawn. Leaving the world releases everything. Render thread only.
 */
@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class DrawingPageTextures {
    private static final int EDGE = 0xFFB88A58;
    private static final int PAPER = 0xFFFFFAF0;
    private static final PixelArt BLANK = PixelArt.of(new byte[PixelArt.CELLS]);

    private record Key(PixelArt art, boolean edged) {
    }

    private static final class Entry {
        final ResourceLocation id;
        long lastFrame;

        Entry(ResourceLocation id, long frame) {
            this.id = id;
            this.lastFrame = frame;
        }
    }

    /** Access order: least recently used first. */
    private static final Map<Key, Entry> TEXTURES = new LinkedHashMap<>(16, 0.75f, true);
    private static long frame;

    private DrawingPageTextures() {
    }

    public static ResourceLocation get(@Nullable PixelArt art, boolean edged) {
        Key key = new Key(art != null ? art : BLANK, edged);
        Entry cached = TEXTURES.get(key);
        if (cached != null) {
            cached.lastFrame = frame;
            return cached.id;
        }
        ResourceLocation id = Minecraft.getInstance().getTextureManager()
                .register("idealutilities_drawing_page", new DynamicTexture(createImage(key)));
        TEXTURES.put(key, new Entry(id, frame));
        evict(frame); // never the ones drawn in this frame, including the new one
        return id;
    }

    /** Releases least-recently-used textures last drawn before {@code keepFrom} while over the limit. */
    private static void evict(long keepFrom) {
        Iterator<Entry> it = TEXTURES.values().iterator();
        while (TEXTURES.size() > ItemValues.DRAWING_PAGE_TEXTURE_CACHE && it.hasNext()) {
            Entry entry = it.next();
            if (entry.lastFrame >= keepFrom) {
                break; // access order: everything after this was drawn at least as recently
            }
            Minecraft.getInstance().getTextureManager().release(entry.id);
            it.remove();
        }
    }

    /** New frame: shrink back to the limit, keeping what the previous frame drew. */
    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        frame++;
        if (TEXTURES.size() > ItemValues.DRAWING_PAGE_TEXTURE_CACHE) {
            evict(frame - 1);
        }
    }

    /** Leaving the world (logout / disconnect): release everything. */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    public static void clear() {
        for (Entry entry : TEXTURES.values()) {
            Minecraft.getInstance().getTextureManager().release(entry.id);
        }
        TEXTURES.clear();
    }

    /** Number of cached textures (for checks). */
    public static int size() {
        return TEXTURES.size();
    }

    private static NativeImage createImage(Key key) {
        int border = key.edged() ? 1 : 0;
        int size = PixelArt.SIZE + border * 2;
        NativeImage image = new NativeImage(size, size, false);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int cx = x - border, cy = y - border;
                boolean edge = cx < 0 || cy < 0 || cx >= PixelArt.SIZE || cy >= PixelArt.SIZE;
                int argb;
                if (edge) {
                    argb = EDGE;
                } else {
                    int cell = PixelArt.argb(key.art().get(cx, cy));
                    argb = cell != 0 ? cell : key.edged() ? PAPER : 0; // 0 = fully transparent
                }
                image.setPixelRGBA(x, y, toAbgr(argb)); // NativeImage stores ABGR
            }
        }
        return image;
    }

    private static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
    }
}
