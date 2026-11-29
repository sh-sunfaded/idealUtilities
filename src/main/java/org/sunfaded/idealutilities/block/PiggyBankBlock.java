package org.sunfaded.idealutilities.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModSounds;

/**
 * Pig Dream Piggy Bank (SPEC §5 #6).
 * Right-click: deposit one level. Sneak + right-click with empty hands: withdraw up to the next level.
 * (Vanilla skips block interaction when sneaking with an item in hand.)
 */
public class PiggyBankBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<PiggyBankBlock> CODEC = simpleCodec(PiggyBankBlock::new);
    /** Covers the model in every facing (body x4-12, z2-15 incl. snout/tail, height 12). */
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

    public PiggyBankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** The snout faces the player who placed it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PiggyBankBlockEntity(pos, state);
    }

    // ---- deposit / withdraw

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PiggyBankBlockEntity bank)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean withdraw = player.isShiftKeyDown();
        int moved = withdraw ? bank.withdraw(player) : bank.deposit(player);
        if (moved > 0) {
            if (withdraw) {
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f,
                        0.9f + level.random.nextFloat() * 0.3f);
            } else {
                level.playSound(null, pos, ModSounds.PIGGY_BANK_DEPOSIT.get(), SoundSource.BLOCKS, 1.0f,
                        0.9f + level.random.nextFloat() * 0.2f);
            }
            level.updateNeighbourForOutputSignal(pos, this);
            int cap = ItemValues.PIGGY_BANK_CAPACITY_POINTS;
            player.displayClientMessage(Component.translatable("tooltip.idealutilities.piggy_bank.stored",
                    bank.getStoredXp(), cap > 0 ? String.valueOf(cap) : "∞"), true);
        } else {
            String reason = withdraw ? "empty"
                    : bank.getStoredXp() >= PiggyBankBlockEntity.capacity() ? "full" : "no_xp";
            player.displayClientMessage(Component.translatable("message.idealutilities.piggy_bank." + reason), true);
        }
        return InteractionResult.CONSUME;
    }

    // ---- comparator

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PiggyBankBlockEntity bank ? bank.comparatorSignal() : 0;
    }
}
