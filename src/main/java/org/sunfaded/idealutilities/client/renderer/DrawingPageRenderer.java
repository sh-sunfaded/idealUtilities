package org.sunfaded.idealutilities.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.registry.ModDataComponents;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Draws the drawing page item: the 16x16 picture on paper with a 1px edge (18x18), as one quad covering
 * the whole item square. The model (models/item/drawing_page.json, parent builtin/entity) supplies the
 * per-context transforms; its "fixed" scale 1.5 makes the picture fill an item frame's inner 12/16.
 *
 * <p>Each distinct drawing becomes a small DynamicTexture, cached (least recently used first out, so the
 * textures of drawings no longer shown are released).
 */
public class DrawingPageRenderer extends BlockEntityWithoutLevelRenderer {
    private static final int SIZE = PixelArt.SIZE + 2;
    private static final int EDGE = 0xFFB88A58;
    private static final int PAPER = 0xFFFFFAF0;
    private static final int CACHE_LIMIT = 64;
    private static final PixelArt BLANK = PixelArt.of(new byte[PixelArt.CELLS]);

    private final Map<PixelArt, ResourceLocation> textures = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<PixelArt, ResourceLocation> eldest) {
            if (size() > CACHE_LIMIT) {
                Minecraft.getInstance().getTextureManager().release(eldest.getValue());
                return true;
            }
            return false;
        }
    };

    public DrawingPageRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        PixelArt art = stack.get(ModDataComponents.PIXEL_ART.get());
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(texture(art != null ? art : BLANK)));
        PoseStack.Pose last = pose.last();
        float z = 0.5f; // the middle of the item's 0..1 cube, like a flat item/generated sprite
        vertex(vc, last, 0, 0, z, 0, 1, light, overlay);
        vertex(vc, last, 1, 0, z, 1, 1, light, overlay);
        vertex(vc, last, 1, 1, z, 1, 0, light, overlay);
        vertex(vc, last, 0, 1, z, 0, 0, light, overlay);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v,
            int light, int overlay) {
        vc.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0, 0, 1);
    }

    private ResourceLocation texture(PixelArt art) {
        ResourceLocation cached = textures.get(art);
        if (cached != null) {
            return cached;
        }
        NativeImage image = new NativeImage(SIZE, SIZE, false);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                boolean edge = x == 0 || y == 0 || x == SIZE - 1 || y == SIZE - 1;
                int argb = edge ? EDGE : PAPER;
                if (!edge) {
                    int cell = PixelArt.argb(art.get(x - 1, y - 1));
                    if (cell != 0) {
                        argb = cell;
                    }
                }
                image.setPixelRGBA(x, y, toAbgr(argb)); // NativeImage stores ABGR
            }
        }
        ResourceLocation id = Minecraft.getInstance().getTextureManager()
                .register("idealutilities_drawing_page", new DynamicTexture(image));
        textures.put(art, id);
        return id;
    }

    private static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
    }
}
