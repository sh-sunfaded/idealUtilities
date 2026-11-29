package org.sunfaded.idealutilities.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * #3 Earrings of Inner Light (SPEC §5): permanent Night Vision while worn.
 * Re-applies a 400-tick effect every 100 ticks, so it never drops into the flashing range (< 200).
 * The effect is marked ambient, which lets {@link #onUnequip} remove only the earrings' own effect and
 * leave a Night Vision potion alone.
 */
public class EarringsItem extends CurioPItem {
    public EarringsItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (entity.tickCount % ItemValues.EARRINGS_REFRESH_TICKS == 0 || !entity.hasEffect(MobEffects.NIGHT_VISION)) {
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, ItemValues.EARRINGS_EFFECT_TICKS, 0,
                    true, false, true)); // ambient, no particles, show icon
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity.level().isClientSide() || newStack.is(this)) {
            return;
        }
        MobEffectInstance effect = entity.getEffect(MobEffects.NIGHT_VISION);
        if (effect != null && effect.isAmbient() && effect.getDuration() <= ItemValues.EARRINGS_EFFECT_TICKS) {
            entity.removeEffect(MobEffects.NIGHT_VISION);
        }
    }
}
