package org.sunfaded.idealutilities.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.sunfaded.idealutilities.entity.SoundWave;
import org.sunfaded.idealutilities.registry.ModSounds;

/**
 * #13 The Me Who Deserves It (SPEC §5): right-click fires a sound wave (entity/SoundWave) that makes the
 * mob it hits act as if this player had just hit it (entity/MegaphoneReactions). No damage.
 */
public class MegaphoneItem extends Item {
    public MegaphoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.MEGAPHONE_SHOUT.get(),
                SoundSource.PLAYERS, 1.0f, 0.9f + level.random.nextFloat() * 0.2f);
        if (!level.isClientSide()) {
            SoundWave wave = new SoundWave(level, player);
            wave.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f,
                    ItemValues.MEGAPHONE_PROJECTILE_SPEED, 0f);
            level.addFreshEntity(wave);
        }
        player.getCooldowns().addCooldown(this, ItemValues.MEGAPHONE_COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
