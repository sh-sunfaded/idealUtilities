package org.sunfaded.idealutilities.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.food.FoodCap;

/**
 * Draws the extra food icons (points 21-24) left of the vanilla food row while the cap is above 20.
 * Copies Gui#renderFood: same sprites, Hunger variants and the shake when saturation is empty.
 * The row's y comes from Gui#rightHeight recorded before the vanilla layer; if the layer did not add
 * a row (riding a mob with health), nothing is drawn.
 */
@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class FoodHudOverlay {
    private static final ResourceLocation EMPTY = ResourceLocation.withDefaultNamespace("hud/food_empty");
    private static final ResourceLocation HALF = ResourceLocation.withDefaultNamespace("hud/food_half");
    private static final ResourceLocation FULL = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation EMPTY_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_empty_hunger");
    private static final ResourceLocation HALF_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
    private static final ResourceLocation FULL_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
    private static final RandomSource RANDOM = RandomSource.create();

    private static int rightHeightBefore = -1;

    private FoodHudOverlay() {
    }

    @SubscribeEvent
    public static void onLayerPre(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
            rightHeightBefore = Minecraft.getInstance().gui.rightHeight;
        }
    }

    @SubscribeEvent
    public static void onLayerPost(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Gui gui = mc.gui;
        if (rightHeightBefore < 0 || gui.rightHeight != rightHeightBefore + 10
                || !(mc.getCameraEntity() instanceof Player player)) {
            return;
        }
        FoodData food = player.getFoodData();
        int max = ((FoodCap) food).idealutilities$getMaxFood();
        if (max <= FoodCap.VANILLA_MAX) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int right = graphics.guiWidth() / 2 + 91;
        int y = graphics.guiHeight() - rightHeightBefore;
        int level = food.getFoodLevel();
        boolean hunger = player.hasEffect(MobEffects.HUNGER);

        RenderSystem.enableBlend();
        for (int i = FoodCap.VANILLA_MAX / 2; i < (max + 1) / 2; i++) {
            int iy = y;
            if (food.getSaturationLevel() <= 0f && gui.getGuiTicks() % (level * 3 + 1) == 0) {
                iy += RANDOM.nextInt(3) - 1;
            }
            int x = right - i * 8 - 9;
            graphics.blitSprite(hunger ? EMPTY_HUNGER : EMPTY, x, iy, 9, 9);
            if (i * 2 + 1 < level) {
                graphics.blitSprite(hunger ? FULL_HUNGER : FULL, x, iy, 9, 9);
            } else if (i * 2 + 1 == level) {
                graphics.blitSprite(hunger ? HALF_HUNGER : HALF, x, iy, 9, 9);
            }
        }
        RenderSystem.disableBlend();
    }
}
