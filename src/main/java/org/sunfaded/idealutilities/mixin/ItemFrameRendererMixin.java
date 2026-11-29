package org.sunfaded.idealutilities.mixin;

import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * Client: an item frame holding a drawing page uses the thin map-style frame model ({@code map=true}),
 * like a frame holding a map. The page itself is drawn by client/renderer/DrawingPageFrameRenderer.
 */
@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
    @Shadow
    @Final
    private static ModelResourceLocation MAP_FRAME_LOCATION;
    @Shadow
    @Final
    private static ModelResourceLocation GLOW_MAP_FRAME_LOCATION;

    @Inject(method = "getFrameModelResourceLoc", at = @At("HEAD"), cancellable = true)
    private void idealutilities$mapFrameForDrawingPage(ItemFrame entity, ItemStack item,
            CallbackInfoReturnable<ModelResourceLocation> cir) {
        if (item.is(ModItems.DRAWING_PAGE.get())) {
            cir.setReturnValue(entity.getType() == EntityType.GLOW_ITEM_FRAME ? GLOW_MAP_FRAME_LOCATION : MAP_FRAME_LOCATION);
        }
    }
}
