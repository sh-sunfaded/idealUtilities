package org.sunfaded.idealutilities.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModBlockEntities;
import org.sunfaded.idealutilities.registry.ModDataComponents;
import org.sunfaded.idealutilities.util.XpMath;

/**
 * Holds the XP points of a Pig Dream Piggy Bank (SPEC §5 #6).
 * The amount travels with the item as the {@code idealutilities:stored_xp} component: it is copied to the
 * drop by the loot table (copy_components from block_entity) and applied back when the block is placed.
 */
public class PiggyBankBlockEntity extends BlockEntity {
    private static final String TAG_STORED = "StoredXp";

    private int storedXp;

    public PiggyBankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PIGGY_BANK.get(), pos, state);
    }

    public int getStoredXp() {
        return storedXp;
    }

    public static int capacity() {
        int cap = ItemValues.PIGGY_BANK_CAPACITY_POINTS;
        return cap > 0 ? cap : Integer.MAX_VALUE;
    }

    /** Comparator signal 0-15; any stored XP gives at least 1. */
    public int comparatorSignal() {
        if (storedXp <= 0) {
            return 0;
        }
        return Math.max(1, (int) ((long) storedXp * 15 / capacity()));
    }

    /**
     * Takes one level from the player (Lv.N -> Lv.N-1, keeping the bar), or the partial bar at Lv.0,
     * limited by the remaining space. Returns the points moved.
     */
    public int deposit(Player player) {
        int space = capacity() - storedXp;
        int wanted = player.experienceLevel > 0
                ? XpMath.pointsForOneLevelDown(player.experienceLevel, player.experienceProgress)
                : XpMath.progressPoints(player);
        int amount = Math.min(wanted, Math.min(space, XpMath.totalPoints(player)));
        if (amount <= 0) {
            return 0;
        }
        player.giveExperiencePoints(-amount);
        setStoredXp(storedXp + amount);
        return amount;
    }

    /** Gives the player the points needed to reach the next level, limited by what is stored. */
    public int withdraw(Player player) {
        int need = XpMath.pointsToNextLevel(player);
        int amount = Math.min(need, storedXp);
        if (amount <= 0) {
            return 0;
        }
        player.giveExperiencePoints(amount);
        setStoredXp(storedXp - amount);
        return amount;
    }

    private void setStoredXp(int value) {
        storedXp = Math.max(0, value);
        setChanged();
    }

    // ---- persistence

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedXp = Math.max(0, tag.getInt(TAG_STORED));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_STORED, storedXp);
    }

    // ---- item <-> block (data components)

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        storedXp = Math.max(0, input.getOrDefault(ModDataComponents.STORED_XP.get(), 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (storedXp > 0) {
            components.set(ModDataComponents.STORED_XP.get(), storedXp);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(TAG_STORED);
    }
}
