package org.sunfaded.idealutilities.registry;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.block.PiggyBankBlock;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Idealutilities.MODID);

    public static final DeferredBlock<PiggyBankBlock> PIG_DREAM_PIGGY_BANK = BLOCKS.register("pig_dream_piggy_bank",
            () -> new PiggyBankBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(1.0f, 6.0f)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));

    private ModBlocks() {
    }
}
