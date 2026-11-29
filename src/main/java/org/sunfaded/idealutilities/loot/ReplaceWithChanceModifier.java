package org.sunfaded.idealutilities.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * {@code idealutilities:replace_with_chance}: with probability {@code chance}, the generated loot becomes
 * exactly one {@code item}; otherwise it is left as it is.
 *
 * <p>For archaeology: suspicious sand / gravel keep only the first item of their loot table
 * (BrushableBlockEntity), so adding an item with {@code neoforge:add_table} would never show up.
 * Replacing the whole result keeps "one find per block" and the vanilla find is simply not dropped.
 * The probability lives in the JSON (data/idealutilities/loot_modifiers/archaeology/*), so a data pack
 * can tune it. Which tables it applies to is set with {@code neoforge:loot_table_id} conditions.
 */
public class ReplaceWithChanceModifier extends LootModifier {
    public static final MapCodec<ReplaceWithChanceModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst)
            .and(inst.group(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
                    Codec.floatRange(0.0f, 1.0f).fieldOf("chance").forGetter(m -> m.chance)))
            .apply(inst, ReplaceWithChanceModifier::new));

    private final Item item;
    private final float chance;

    public ReplaceWithChanceModifier(LootItemCondition[] conditions, Item item, float chance) {
        super(conditions);
        this.item = item;
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (context.getRandom().nextFloat() >= chance) {
            return generatedLoot;
        }
        ObjectArrayList<ItemStack> replaced = new ObjectArrayList<>();
        replaced.add(new ItemStack(item));
        return replaced;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
