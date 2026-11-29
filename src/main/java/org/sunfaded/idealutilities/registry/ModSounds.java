package org.sunfaded.idealutilities.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;

/** Sound events defined in assets/idealutilities/sounds.json. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, Idealutilities.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MEGAPHONE_SHOUT = register("item.megaphone.shout");
    public static final DeferredHolder<SoundEvent, SoundEvent> PIGGY_BANK_DEPOSIT = register("block.piggy_bank.deposit");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, name)));
    }

    private ModSounds() {
    }
}
