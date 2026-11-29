package org.sunfaded.idealutilities.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderItemInFrameEvent;
import org.joml.Matrix4f;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.registry.ModDataComponents;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * Draws a drawing page in an item frame the same way vanilla draws a map (ItemFrameRenderer + MapRenderer),
 * but with no frame and see-through unpainted cells, so only the painted cells show on the wall:
 * <ul>
 *   <li>the whole 1x1 face (128 map pixels at 1/128), same transform, vertices and render type
 *       ({@code RenderType.text}: no directional shading; transparent cells are discarded);</li>
 *   <li>flush with the wall, where vanilla puts the item of an invisible frame (the frame model is
 *       replaced by an empty one, {@link #EMPTY_FRAME}, by mixin/ItemFrameRendererMixin);</li>
 *   <li>rotation in 90-degree steps (a map uses {@code rotation % 4 * 2} eighths; the renderer has already
 *       turned the pose by {@code rotation} eighths for a non-map item, so the difference is undone here);</li>
 *   <li>full brightness in a glow item frame (vanilla's map value 15728850).</li>
 * </ul>
 */
@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class DrawingPageFrameRenderer {
    private static final int GLOW_MAP_LIGHT = 15728850;
    /** An empty model (models/frame/empty.json) used instead of the frame; registered in ClientSetup. */
    public static final ModelResourceLocation EMPTY_FRAME = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "frame/empty"));
    /** ItemFrameRenderer puts items 0.4375 out, or 0.5 (flush with the wall) for an invisible frame. */
    private static final float FLUSH_OFFSET = 0.5f - 0.4375f;

    private DrawingPageFrameRenderer() {
    }

    @SubscribeEvent
    public static void onRenderItemInFrame(RenderItemInFrameEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.DRAWING_PAGE.get())) {
            return;
        }
        event.setCanceled(true);
        ItemFrame frame = event.getItemFrameEntity();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (!frame.isInvisible()) {
            pose.translate(0.0f, 0.0f, FLUSH_OFFSET); // no frame is drawn: sit on the wall
        }
        int applied = frame.getRotation();
        int mapLike = frame.getRotation() % 4 * 2;
        pose.mulPose(Axis.ZP.rotationDegrees((mapLike - applied) * 360.0f / 8.0f));
        // same as the map branch of ItemFrameRenderer#render
        pose.mulPose(Axis.ZP.rotationDegrees(180.0f));
        pose.scale(0.0078125f, 0.0078125f, 0.0078125f);
        pose.translate(-64.0f, -64.0f, 0.0f);
        pose.translate(0.0f, 0.0f, -1.0f);
        int light = frame.getType() == EntityType.GLOW_ITEM_FRAME ? GLOW_MAP_LIGHT : event.getPackedLight();
        VertexConsumer vc = event.getMultiBufferSource().getBuffer(RenderType.text(
                DrawingPageTextures.get(stack.get(ModDataComponents.PIXEL_ART.get()), false)));
        Matrix4f matrix = pose.last().pose();
        // same quad as MapRenderer
        vc.addVertex(matrix, 0.0f, 128.0f, -0.01f).setColor(-1).setUv(0.0f, 1.0f).setLight(light);
        vc.addVertex(matrix, 128.0f, 128.0f, -0.01f).setColor(-1).setUv(1.0f, 1.0f).setLight(light);
        vc.addVertex(matrix, 128.0f, 0.0f, -0.01f).setColor(-1).setUv(1.0f, 0.0f).setLight(light);
        vc.addVertex(matrix, 0.0f, 0.0f, -0.01f).setColor(-1).setUv(0.0f, 0.0f).setLight(light);
        pose.popPose();
    }
}
