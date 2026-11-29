package org.sunfaded.idealutilities.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.entity.SoundWave;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Idealutilities.MODID);

    /** #13 megaphone projectile (invisible; note particles are sent by the server). */
    public static final DeferredHolder<EntityType<?>, EntityType<SoundWave>> SOUND_WAVE = ENTITIES.register("sound_wave",
            () -> EntityType.Builder.<SoundWave>of(SoundWave::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .noSave()
                    .build(Idealutilities.MODID + ":sound_wave"));

    private ModEntities() {
    }
}
