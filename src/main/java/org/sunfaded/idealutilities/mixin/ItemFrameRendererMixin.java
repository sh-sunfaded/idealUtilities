package org.sunfaded.idealutilities.mixin;

import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.sunfaded.idealutilities.client.renderer.DrawingPageFrameRenderer;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * Client: an item frame holding a drawing page draws no frame (an empty model,
 * {@code idealutilities:frame/empty}), so only the painted cells show on the wall. The page itself is
 * drawn by client/renderer/DrawingPageFrameRenderer.
 */
@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
    @Inject(method = "getFrameModelResourceLoc", at = @At("HEAD"), cancellable = true)
    private void idealutilities$hideFrameForDrawingPage(ItemFrame entity, ItemStack item,
            CallbackInfoReturnable<ModelResourceLocation> cir) {
        if (item.is(ModItems.DRAWING_PAGE.get())) {
            cir.setReturnValue(DrawingPageFrameRenderer.EMPTY_FRAME);
        }
    }
}
