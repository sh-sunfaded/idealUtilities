package org.sunfaded.idealutilities.registry;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.lifelog.LifeLog;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Idealutilities.MODID);

    /** #8: the player's Life Log. Saved with the player and kept on death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LifeLog>> LIFE_LOG = ATTACHMENTS.register(
            "life_log", () -> AttachmentType.builder(() -> LifeLog.EMPTY)
                    .serialize(LifeLog.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {
    }
}
