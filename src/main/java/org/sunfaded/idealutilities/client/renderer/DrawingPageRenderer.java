package org.sunfaded.idealutilities.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.sunfaded.idealutilities.registry.ModDataComponents;

/**
 * Draws the drawing page item (icon, hand, ground, item display entities): the picture on paper with a
 * 1px edge, as one quad covering the item square. The model (models/item/drawing_page.json, parent
 * builtin/entity) supplies the per-context transforms. In an item frame the page is drawn like a map
 * instead, by {@link DrawingPageFrameRenderer}.
 */
public class DrawingPageRenderer extends BlockEntityWithoutLevelRenderer {
    public DrawingPageRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(
                DrawingPageTextures.get(stack.get(ModDataComponents.PIXEL_ART.get()), true)));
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
}
