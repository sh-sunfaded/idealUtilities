package org.sunfaded.idealutilities.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.SimpleTier;
import org.sunfaded.idealutilities.item.ItemValues;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.ArcadePrizeItem;
import org.sunfaded.idealutilities.item.BelongingsItem;
import org.sunfaded.idealutilities.item.CurioPItem;
import org.sunfaded.idealutilities.item.DrawingPageItem;
import org.sunfaded.idealutilities.item.EarringsItem;
import org.sunfaded.idealutilities.item.LifeLogItem;
import org.sunfaded.idealutilities.item.MegaphoneItem;
import org.sunfaded.idealutilities.item.NotebookItem;
import org.sunfaded.idealutilities.item.TowelItem;

import java.util.List;

/** The 13 P-items (SPEC §3). Effects live in the item classes (item/) and event handlers (event/). */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Idealutilities.MODID);

    private static Item.Properties props() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC);
    }

    private static DeferredItem<CurioPItem> curio(String id) {
        return ITEMS.register(id, () -> new CurioPItem(props()));
    }

    public static final DeferredItem<TowelItem> TOWEL_THAT_FIGHTS_WITH_ME = ITEMS.register("towel_that_fights_with_me",
            () -> new TowelItem(props()));
    public static final DeferredItem<CurioPItem> EARPHONES_THAT_SHIELD_ME = curio("earphones_that_shield_me");
    public static final DeferredItem<EarringsItem> EARRINGS_OF_INNER_LIGHT = ITEMS.register("earrings_of_inner_light",
            () -> new EarringsItem(props()));
    public static final DeferredItem<ArcadePrizeItem> ARCADE_PRIZE = ITEMS.register("arcade_prize",
            () -> new ArcadePrizeItem(props()));
    public static final DeferredItem<CurioPItem> TRUE_TO_SELF_LADY_LIPSTICK = curio("true_to_self_lady_lipstick");
    public static final DeferredItem<BlockItem> PIG_DREAM_PIGGY_BANK = ITEMS.register("pig_dream_piggy_bank",
            () -> new BlockItem(ModBlocks.PIG_DREAM_PIGGY_BANK.get(), props()));
    public static final DeferredItem<NotebookItem> DETOUR_RESEARCH_NOTEBOOK = ITEMS.register("detour_research_notebook",
            () -> new NotebookItem(props()));
    public static final DeferredItem<LifeLogItem> LIFE_LOG_TO_THE_DREAM = ITEMS.register("life_log_to_the_dream",
            () -> new LifeLogItem(props()));
    public static final DeferredItem<CurioPItem> SECRET_TRAINING_CARDIGAN = curio("secret_training_cardigan");
    public static final DeferredItem<CurioPItem> EVER_ROLLING_SOURCE_OF_ENERGY = curio("ever_rolling_source_of_energy");
    /**
     * #11 A New Me: own tier above netherite (SPEC §5), repaired with netherite ingots, does not burn in
     * lava or fire. Anvil rules are in event/ANewMeHandler.
     */
    public static final Tier A_NEW_ME_TIER = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            ItemValues.A_NEW_ME_DURABILITY, ItemValues.A_NEW_ME_MINING_SPEED, ItemValues.A_NEW_ME_ATTACK_DAMAGE_BONUS,
            ItemValues.A_NEW_ME_ENCHANTABILITY, () -> Ingredient.of(Items.NETHERITE_INGOT));
    public static final DeferredItem<SwordItem> A_NEW_ME = ITEMS.register("a_new_me",
            () -> new SwordItem(A_NEW_ME_TIER, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(A_NEW_ME_TIER, 3, ItemValues.A_NEW_ME_ATTACK_SPEED))));
    public static final DeferredItem<BelongingsItem> EVERYDAY_BELONGINGS = ITEMS.register("everyday_belongings",
            () -> new BelongingsItem(props()));
    public static final DeferredItem<MegaphoneItem> THE_ME_WHO_DESERVES_IT = ITEMS.register("the_me_who_deserves_it",
            () -> new MegaphoneItem(props()));

    /**
     * A page copied out of the notebook (#7), for item frames. Not one of the 13 P-items and not in the
     * creative tab: it only makes sense with a drawing on it.
     */
    public static final DeferredItem<DrawingPageItem> DRAWING_PAGE = ITEMS.register("drawing_page",
            () -> new DrawingPageItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    /** SPEC §3 order, used for the creative tab. */
    public static List<DeferredItem<? extends Item>> all() {
        return List.of(TOWEL_THAT_FIGHTS_WITH_ME, EARPHONES_THAT_SHIELD_ME, EARRINGS_OF_INNER_LIGHT, ARCADE_PRIZE,
                TRUE_TO_SELF_LADY_LIPSTICK, PIG_DREAM_PIGGY_BANK, DETOUR_RESEARCH_NOTEBOOK, LIFE_LOG_TO_THE_DREAM,
                SECRET_TRAINING_CARDIGAN, EVER_ROLLING_SOURCE_OF_ENERGY, A_NEW_ME, EVERYDAY_BELONGINGS,
                THE_ME_WHO_DESERVES_IT);
    }

    private ModItems() {
    }
}
