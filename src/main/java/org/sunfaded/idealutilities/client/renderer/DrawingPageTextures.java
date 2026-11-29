package org.sunfaded.idealutilities.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.notebook.PixelArt;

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
 * Cached with least-recently-used eviction; evicted textures are released. Render thread only.
 */
public final class DrawingPageTextures {
    private static final int EDGE = 0xFFB88A58;
    private static final int PAPER = 0xFFFFFAF0;
    private static final int CACHE_LIMIT = 128;
    private static final PixelArt BLANK = PixelArt.of(new byte[PixelArt.CELLS]);

    private record Key(PixelArt art, boolean edged) {
    }

    private static final Map<Key, ResourceLocation> TEXTURES = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, ResourceLocation> eldest) {
            if (size() > CACHE_LIMIT) {
                Minecraft.getInstance().getTextureManager().release(eldest.getValue());
                return true;
            }
            return false;
        }
    };

    private DrawingPageTextures() {
    }

    public static ResourceLocation get(@Nullable PixelArt art, boolean edged) {
        Key key = new Key(art != null ? art : BLANK, edged);
        ResourceLocation cached = TEXTURES.get(key);
        if (cached != null) {
            return cached;
        }
        int border = edged ? 1 : 0;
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
                    argb = cell != 0 ? cell : edged ? PAPER : 0; // 0 = fully transparent
                }
                image.setPixelRGBA(x, y, toAbgr(argb)); // NativeImage stores ABGR
            }
        }
        ResourceLocation id = Minecraft.getInstance().getTextureManager()
                .register("idealutilities_drawing_page", new DynamicTexture(image));
        TEXTURES.put(key, id);
        return id;
    }

    private static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
    }
}
