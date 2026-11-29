package org.sunfaded.idealutilities.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.notebook.PixelArt;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Idealutilities.MODID);

    /** XP points stored in the piggy bank. Referenced by its loot table, so it must exist even before the effect. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_XP =
            COMPONENTS.register("stored_xp", () -> DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.NON_NEGATIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** #7 the notebook's drawing (16x16 colour numbers, validated by the codecs). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PixelArt>> PIXEL_ART =
            COMPONENTS.register("pixel_art", () -> DataComponentType.<PixelArt>builder()
                    .persistent(PixelArt.CODEC)
                    .networkSynchronized(PixelArt.STREAM_CODEC)
                    .build());

    private ModDataComponents() {
    }
}
