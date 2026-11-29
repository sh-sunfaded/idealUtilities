package org.sunfaded.idealutilities.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.block.PiggyBankBlockEntity;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Idealutilities.MODID);

    @SuppressWarnings("DataFlowIssue") // the data fixer type may be null for mods
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PiggyBankBlockEntity>> PIGGY_BANK =
            BLOCK_ENTITIES.register("pig_dream_piggy_bank", () -> BlockEntityType.Builder
                    .of(PiggyBankBlockEntity::new, ModBlocks.PIG_DREAM_PIGGY_BANK.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
