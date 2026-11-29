package org.sunfaded.idealutilities.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * #1 Towel That Fights with Me (SPEC §5): movement speed +10% and jump strength +0.05 while worn.
 * Curios adds the modifiers on equip and removes them on unequip, and lists them in the tooltip.
 */
public class TowelItem extends CurioPItem {
    public TowelItem(Properties properties) {
        super(properties);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext,
            ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
        modifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(id.withSuffix("/movement_speed"),
                ItemValues.TOWEL_MOVEMENT_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        modifiers.put(Attributes.JUMP_STRENGTH, new AttributeModifier(id.withSuffix("/jump_strength"),
                ItemValues.TOWEL_JUMP_STRENGTH_BONUS, AttributeModifier.Operation.ADD_VALUE));
        return modifiers;
    }
}
