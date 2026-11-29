package org.sunfaded.idealutilities.food;

/**
 * Added to {@link net.minecraft.world.food.FoodData} by {@code mixin.FoodDataMixin}:
 * a per-player food cap (vanilla 20). Use {@code ((FoodCap) player.getFoodData())}.
 */
public interface FoodCap {
    int VANILLA_MAX = 20;

    int idealutilities$getMaxFood();

    /**
     * Sets the cap. With {@code trimExcess}, lowering it also trims the food level (and saturation, which
     * never exceeds food). Only the server trims: the server is authoritative for food and syncs it.
     */
    void idealutilities$setMaxFood(int max, boolean trimExcess);
}
