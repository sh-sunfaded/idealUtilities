package org.sunfaded.idealutilities.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.sunfaded.idealutilities.menu.BelongingsMenu;
import org.sunfaded.idealutilities.menu.PouchSource;

/**
 * #12 Everyday Belongings (SPEC §5): a 5-slot pouch. Opens from the belt slot with the B key
 * (network/OpenBelongingsPayload) or by right-clicking while held (open_by_right_click, 仮).
 */
public class BelongingsItem extends CurioPItem {
    public BelongingsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            BelongingsMenu.open(player, new PouchSource.Hand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
