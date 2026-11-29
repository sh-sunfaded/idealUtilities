package org.sunfaded.idealutilities.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.sunfaded.idealutilities.Idealutilities;

import java.util.List;

/**
 * Adds the effect description lines {@code tooltip.idealutilities.<id>.1}, {@code .2}, ... under the
 * item name for every item of this mod. Lines are added while the key exists in the current language,
 * so the lang files alone decide how many lines an item has.
 */
@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class TooltipHandler {
    private static final int MAX_LINES = 9;

    private TooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!Idealutilities.MODID.equals(id.getNamespace())) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        int insertAt = Math.min(1, tooltip.size()); // right below the item name
        for (int n = 1; n <= MAX_LINES; n++) {
            String key = "tooltip." + Idealutilities.MODID + "." + id.getPath() + "." + n;
            if (!I18n.exists(key)) {
                break;
            }
            tooltip.add(insertAt++, Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }
}
