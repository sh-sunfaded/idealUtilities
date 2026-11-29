package org.sunfaded.idealutilities.event;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * #11 A New Me (SPEC §5): no limit on enchantment count or combinations at the anvil.
 *
 * <ul>
 *   <li>Sword + enchanted book / another A New Me: computed here instead of vanilla. Same rules as
 *       vanilla except that mutually exclusive enchantments are all applied. Enchantments that cannot
 *       go on the sword are skipped, levels are capped at the vanilla max, cost uses the vanilla
 *       formula and is capped at {@link ItemValues#A_NEW_ME_ANVIL_COST_CAP} (never "Too Expensive!").</li>
 *   <li>Every anvil result for this sword (also diamond repair / rename done by vanilla) has its
 *       prior-work penalty ({@code minecraft:repair_cost}) reset to 0 when taken.</li>
 * </ul>
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class ANewMeHandler {
    private ANewMeHandler() {
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!left.is(ModItems.A_NEW_ME.get()) || left.getCount() != 1) {
            return;
        }
        boolean book = right.is(Items.ENCHANTED_BOOK);
        boolean sameSword = right.is(ModItems.A_NEW_ME.get());
        if (!book && !sameSword) {
            return; // diamonds, rename only, etc.: vanilla (repair cost is reset on take)
        }

        ItemStack out = left.copy();
        long cost = right.getOrDefault(DataComponents.REPAIR_COST, 0); // left is always 0 (see onAnvilRepair)
        boolean changed = false;

        // durability merge, like vanilla
        if (sameSword && out.isDamaged()) {
            int leftUses = left.getMaxDamage() - left.getDamageValue();
            int rightUses = right.getMaxDamage() - right.getDamageValue();
            int total = leftUses + rightUses + out.getMaxDamage() * 12 / 100;
            out.setDamageValue(Math.max(0, out.getMaxDamage() - total));
            cost += 2;
            changed = true;
        }

        // enchantments: vanilla rules minus the exclusivity check
        ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(left));
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : EnchantmentHelper.getEnchantmentsForCrafting(right).entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            if (!left.supportsEnchantment(holder)) {
                continue; // allow_non_sword_enchantments = false
            }
            Enchantment enchantment = holder.value();
            int current = merged.getLevel(holder);
            int incoming = entry.getIntValue();
            int level = current == incoming ? incoming + 1 : Math.max(current, incoming);
            level = Math.min(level, Math.max(enchantment.getMaxLevel(), current)); // keep vanilla max level
            if (level != current) {
                merged.set(holder, level);
                changed = true;
            }
            int perLevel = enchantment.getAnvilCost();
            if (book) {
                perLevel = Math.max(1, perLevel / 2);
            }
            cost += (long) perLevel * level;
        }
        EnchantmentHelper.setEnchantments(out, merged.toImmutable());

        // rename, like vanilla
        String name = event.getName();
        if (name != null && !StringUtil.isBlank(name)) {
            if (!name.equals(left.getHoverName().getString())) {
                out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
                cost += 1;
                changed = true;
            }
        } else if (left.has(DataComponents.CUSTOM_NAME)) {
            out.remove(DataComponents.CUSTOM_NAME);
            cost += 1;
            changed = true;
        }

        if (!changed) {
            event.setCanceled(true); // nothing to apply: no result (vanilla would show none either)
            return;
        }
        out.set(DataComponents.REPAIR_COST, 0);
        event.setOutput(out);
        event.setCost(Math.max(1, Math.min(cost, ItemValues.A_NEW_ME_ANVIL_COST_CAP)));
        event.setMaterialCost(1);
    }

    /** Keeps the prior-work penalty at 0 for every anvil result of this sword (no_prior_work_penalty). */
    @SubscribeEvent
    public static void onAnvilRepair(AnvilRepairEvent event) {
        ItemStack output = event.getOutput();
        if (output.is(ModItems.A_NEW_ME.get())) {
            output.set(DataComponents.REPAIR_COST, 0);
        }
    }
}
