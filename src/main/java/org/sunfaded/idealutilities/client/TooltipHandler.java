package org.sunfaded.idealutilities.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.item.NotebookItem;
import org.sunfaded.idealutilities.notebook.NotebookPages;
import org.sunfaded.idealutilities.registry.ModDataComponents;
import org.sunfaded.idealutilities.registry.ModItems;

import java.util.List;

/**
 * Adds the effect description lines {@code tooltip.idealutilities.<id>.1}, {@code .2}, ... under the
 * item name for every item of this mod. Lines are added while the key exists in the current language,
 * so the lang files alone decide how many lines an item has. A status line follows for the piggy
 * bank (stored XP), the notebook (drawn pages) and the earphones (recharge time, only while on cooldown).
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
        Component status = statusLine(event.getItemStack(), event.getEntity());
        if (status != null) {
            tooltip.add(insertAt, status);
        }
    }

    /** Live state shown under the description: stored XP of a piggy bank, earphone recharge time. */
    private static Component statusLine(ItemStack stack, Player player) {
        if (stack.is(ModItems.PIG_DREAM_PIGGY_BANK.get())) {
            int stored = stack.getOrDefault(ModDataComponents.STORED_XP.get(), 0);
            int cap = ItemValues.PIGGY_BANK_CAPACITY_POINTS;
            return Component.translatable("tooltip.idealutilities.piggy_bank.stored", stored,
                    cap > 0 ? String.valueOf(cap) : "∞").withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        if (stack.is(ModItems.DETOUR_RESEARCH_NOTEBOOK.get())) {
            NotebookPages pages = NotebookItem.pages(stack);
            return Component.translatable("tooltip.idealutilities.notebook.pages", pages.drawnCount(), NotebookPages.PAGES)
                    .withStyle(ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.EARPHONES_THAT_SHIELD_ME.get()) && player != null) {
            float left = player.getCooldowns().getCooldownPercent(stack.getItem(), 0f);
            if (left > 0f) {
                int seconds = Mth.ceil(left * ItemValues.EARPHONES_COOLDOWN_TICKS / 20f);
                return Component.translatable("tooltip.idealutilities.earphones.cooldown", seconds)
                        .withStyle(ChatFormatting.RED);
            }
        }
        return null;
    }
}
