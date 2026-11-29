package org.sunfaded.idealutilities.item;

/**
 * Numbers from docs/ideal_utilities_spec_v1.toml shared by effects and their displays.
 * Values marked 仮 there are provisional.
 */
public final class ItemValues {
    /** #4 Arcade Prize: added to Looting / Fortune while worn. */
    public static final int ARCADE_PRIZE_LOOTING_BONUS = 1;
    public static final int ARCADE_PRIZE_FORTUNE_BONUS = 1;

    /** #5 True-to-Self Lady Lipstick: discount equal to Hero of the Village of this level (仮: I). */
    public static final int LIPSTICK_HERO_LEVEL = 1;

    /** #6 Pig Dream Piggy Bank: max stored XP points (仮: level 30). 0 = unlimited. */
    public static final int PIGGY_BANK_CAPACITY_POINTS = 1395;

    /** #2 Earphones That Shield Me: cooldown after blocking a projectile (30 s). */
    public static final int EARPHONES_COOLDOWN_TICKS = 600;

    /** #3 Earrings of Inner Light: Night Vision length; kept above 200 so it never flashes. */
    public static final int EARRINGS_EFFECT_TICKS = 400;

    /** #3 Earrings of Inner Light: how often the effect is re-applied. */
    public static final int EARRINGS_REFRESH_TICKS = 100;

    private ItemValues() {
    }
}
