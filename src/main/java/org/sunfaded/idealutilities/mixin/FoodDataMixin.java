package org.sunfaded.idealutilities.mixin;

import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.sunfaded.idealutilities.food.FoodCap;

/**
 * #10 Ever-Rolling Source of Energy: makes the food cap per player instead of the hard-coded 20.
 * Only the eating clamp ({@code add}) and {@code needsFood} use the cap; the regeneration checks
 * ({@code >= 20} / {@code >= 18} in {@code tick}) stay vanilla, so 20-24 behaves like a full bar.
 * Saturation is clamped to the food level by vanilla, so it can reach 24 as well.
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin implements FoodCap {
    @Shadow
    private int foodLevel;
    @Shadow
    private float saturationLevel;

    @Unique
    private int idealutilities$maxFood = FoodCap.VANILLA_MAX;

    @Override
    public int idealutilities$getMaxFood() {
        return idealutilities$maxFood;
    }

    @Override
    public void idealutilities$setMaxFood(int max, boolean trimExcess) {
        idealutilities$maxFood = max;
        if (!trimExcess) {
            return;
        }
        if (foodLevel > max) {
            foodLevel = max;
        }
        if (saturationLevel > foodLevel) {
            saturationLevel = foodLevel;
        }
    }

    @ModifyConstant(method = "add", constant = @Constant(intValue = 20))
    private int idealutilities$capOnEat(int vanillaMax) {
        return idealutilities$maxFood;
    }

    @ModifyConstant(method = "needsFood", constant = @Constant(intValue = 20))
    private int idealutilities$capNeedsFood(int vanillaMax) {
        return idealutilities$maxFood;
    }
}
