package org.sunfaded.idealutilities.client.renderer.curio;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.sunfaded.idealutilities.Idealutilities;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a baked {@code models/curio/<id>.json} model on the player's head or body.
 *
 * <p>The models are authored on a standing player in Blockbench coordinates (feet y=0, centre x=z=8,
 * facing north, +X = player's right). The neck point (8,24,8) is the pivot of both the head and the
 * body ModelPart, so after {@link ModelPart#translateAndRotate} we only flip into model space
 * (y down) and move (8,24,8) onto the pivot. See PARTS.md "身体表示モデルの座標".
 *
 * <p>Using the parent model's own parts means sneaking, head turning and body bobbing are already
 * included, so {@code translateIfSneaking} / {@code followBodyRotations} are not needed.
 */
public class CurioModelRenderer implements ICurioRenderer {
    public enum Anchor { HEAD, BODY }

    /** Offsets (Blockbench px) per charm slot index; the models sit in slot 0 (front right hip). 仮. */
    private static final float[][] CHARM_OFFSETS = {
            {0f, 0f, 0f},      // 0: front right hip
            {-5f, 0f, 0f},     // 1: front left hip
            {-2.5f, -1f, -1f}, // 2: front centre, a little lower and in front
    };

    private final ModelResourceLocation model;
    private final Anchor anchor;
    private final boolean charm;
    /** Px to push outward (-Z, toward the front) while a chestplate is worn. */
    private final float chestplatePush;

    public CurioModelRenderer(String id, Anchor anchor, boolean charm, float chestplatePush) {
        this.model = modelLocation(id);
        this.anchor = anchor;
        this.charm = charm;
        this.chestplatePush = chestplatePush;
    }

    public static ModelResourceLocation modelLocation(String id) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "curio/" + id));
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext,
            PoseStack pose, RenderLayerParent<T, M> renderLayerParent, MultiBufferSource buffers, int light,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch) {
        LivingEntity entity = slotContext.entity();
        if (!shouldRender(entity) || !(renderLayerParent.getModel() instanceof HumanoidModel<?> humanoid)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        BakedModel baked = mc.getModelManager().getModel(model);

        pose.pushPose();
        (anchor == Anchor.HEAD ? humanoid.head : humanoid.body).translateAndRotate(pose);
        pose.mulPose(Axis.ZP.rotationDegrees(180f)); // Blockbench (y up, +x right) -> model space (y down)
        pose.translate(-0.5f, -1.5f, -0.5f);          // (8,24,8)/16 onto the part pivot
        if (charm) {
            float[] o = CHARM_OFFSETS[Math.floorMod(slotContext.index(), CHARM_OFFSETS.length)];
            pose.translate(o[0] / 16f, o[1] / 16f, o[2] / 16f);
        }
        if (chestplatePush != 0f && !entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            pose.translate(0f, 0f, -chestplatePush / 16f);
        }
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(Sheets.cutoutBlockSheet()), null, baked, 1f, 1f, 1f, light,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    /** Players only (no armor stands), hidden while invisible (SPEC §4.4). */
    static boolean shouldRender(LivingEntity entity) {
        return entity instanceof Player && !entity.isInvisible();
    }
}
