package org.sunfaded.idealutilities.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.sunfaded.idealutilities.event.LifeLogHandler;
import org.sunfaded.idealutilities.network.LifeLogPayload;

/**
 * #8 Life Log to the Dream (SPEC §5): right-click shows your own records. Recording itself happens in
 * event/LifeLogHandler for every player; this item is only the window onto it.
 */
public class LifeLogItem extends Item {
    public LifeLogItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new LifeLogPayload(LifeLogHandler.log(player).entries()));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
