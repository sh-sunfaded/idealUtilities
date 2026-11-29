package org.sunfaded.idealutilities.registry;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.loot.ReplaceWithChanceModifier;

/**
 * Global loot modifier types. Chests use NeoForge's built-in {@code neoforge:add_table}; archaeology uses
 * {@code idealutilities:replace_with_chance}. The modifiers themselves are data
 * (data/idealutilities/loot_modifiers, listed in data/neoforge/loot_modifiers/global_loot_modifiers.json).
 */
public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Idealutilities.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ReplaceWithChanceModifier>>
            REPLACE_WITH_CHANCE = SERIALIZERS.register("replace_with_chance", () -> ReplaceWithChanceModifier.CODEC);

    private ModLootModifiers() {
    }
}
