package org.sunfaded.idealutilities.item;

/**
 * Numbers from docs/ideal_utilities_spec_v1.toml shared by effects and their displays.
 * Values marked 仮 there are provisional.
 */
public final class ItemValues {
    /** #1 Towel That Fights with Me: movement speed, add_multiplied_base (仮: +10%). */
    public static final double TOWEL_MOVEMENT_SPEED_BONUS = 0.10;

    /** #1 Towel That Fights with Me: jump strength, add_value (0.42 -> 0.47, peak about 1.54 blocks). */
    public static final double TOWEL_JUMP_STRENGTH_BONUS = 0.05;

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

    /** #10 Ever-Rolling Source of Energy: food / saturation cap while worn (12 icons). */
    public static final int ONIGIRI_MAX_FOOD = 24;

    /**
     * #11 A New Me, an upgrade over netherite (仮 marked): attack damage shown on the tooltip =
     * 1 (player) + 3 (sword) + this bonus.
     */
    public static final float A_NEW_ME_ATTACK_DAMAGE_BONUS = 5.0f; // -> 9 (仮; netherite 8)
    /** Attack speed modifier: 4.0 base - 2.4 = 1.6. */
    public static final float A_NEW_ME_ATTACK_SPEED = -2.4f;
    public static final int A_NEW_ME_DURABILITY = 2500; // 仮; netherite 2031
    /** Mining speed like netherite tools (the sword only uses it for cobwebs etc. via the tier). */
    public static final float A_NEW_ME_MINING_SPEED = 9.0f;
    public static final int A_NEW_ME_ENCHANTABILITY = 22;
    /** Highest anvil cost; 40 and above shows "Too Expensive!". */
    public static final int A_NEW_ME_ANVIL_COST_CAP = 39;

    /** #9 Secret Training Cardigan: picked-up XP multiplier (仮: 1.5). */
    public static final double CARDIGAN_XP_MULTIPLIER = 1.5;

    /** #7 Detour Research Notebook: number of pages (仮: 16). */
    public static final int NOTEBOOK_PAGES = 16;

    /**
     * #7 drawing pages: how many picture textures the client keeps (仮). Textures drawn in the current
     * frame are never released, so the cache may exceed this while more drawings are on screen.
     */
    public static final int DRAWING_PAGE_TEXTURE_CACHE = 256;

    /** #12 Everyday Belongings: number of slots (one hopper row). */
    public static final int BELONGINGS_SLOTS = 5;

    /** #13 The Me Who Deserves It (all 仮): range, projectile speed (blocks/tick), cooldown. No piercing. */
    public static final double MEGAPHONE_RANGE_BLOCKS = 32.0;
    public static final float MEGAPHONE_PROJECTILE_SPEED = 2.0f;
    public static final int MEGAPHONE_COOLDOWN_TICKS = 100;

    private ItemValues() {
    }
}
