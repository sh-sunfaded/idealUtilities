package org.sunfaded.idealutilities.util;

import net.minecraft.world.entity.player.Player;

/** Vanilla experience arithmetic in points. */
public final class XpMath {
    private XpMath() {
    }

    /** Points needed to go from {@code level} to {@code level + 1} (same as Player#getXpNeededForNextLevel). */
    public static int pointsForLevelUp(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        if (level >= 15) {
            return 37 + (level - 15) * 5;
        }
        return 7 + level * 2;
    }

    /**
     * Points between "level L with bar fraction f" and "level L-1 with the same f":
     * N(L-1) + f * (N(L) - N(L-1)). Removing exactly this drops one level and keeps the bar.
     */
    public static int pointsForOneLevelDown(int level, float progress) {
        int lower = pointsForLevelUp(level - 1);
        int upper = pointsForLevelUp(level);
        return lower + Math.round(progress * (upper - lower));
    }

    /** Smallest whole number of points that takes the player to the next level (at least 1). */
    public static int pointsToNextLevel(Player player) {
        int needed = player.getXpNeededForNextLevel();
        return Math.max(1, (int) Math.ceil((1.0 - player.experienceProgress) * needed - 1e-4));
    }

    /** Points inside the player's current level (the filled part of the XP bar). */
    public static int progressPoints(Player player) {
        return Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
    }

    /** All points the player currently has. */
    public static int totalPoints(Player player) {
        long total = progressPoints(player);
        for (int l = 0; l < player.experienceLevel; l++) {
            total += pointsForLevelUp(l);
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }
}
