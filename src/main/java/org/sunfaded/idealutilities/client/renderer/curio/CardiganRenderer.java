package org.sunfaded.idealutilities.client.renderer.curio;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.sunfaded.idealutilities.Idealutilities;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Secret Training Cardigan as a clothing layer (SPEC §4.3): a HumanoidModel inflated by 0.25 with the
 * 64x32 armor-layout texture, body and both arms only. Sits under a chestplate (inflated 1.0).
 */
public class CardiganRenderer implements ICurioRenderer {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "secret_training_cardigan"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Idealutilities.MODID, "textures/models/curios/secret_training_cardigan.png");

    private HumanoidModel<LivingEntity> model;

    public static LayerDefinition createLayer() {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(0.25f), 0f), 64, 32);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext,
            PoseStack pose, RenderLayerParent<T, M> renderLayerParent, MultiBufferSource buffers, int light,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch) {
        LivingEntity entity = slotContext.entity();
        if (!CurioModelRenderer.shouldRender(entity)
                || !(renderLayerParent.getModel() instanceof HumanoidModel parent)) {
            return;
        }
        if (model == null) {
            model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER));
        }
        parent.copyPropertiesTo(model); // part poses, crouching, arm poses
        model.setAllVisible(false);
        model.body.visible = true;
        model.rightArm.visible = true;
        model.leftArm.visible = true;
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(TEXTURE)), light,
                OverlayTexture.NO_OVERLAY);
    }
}
