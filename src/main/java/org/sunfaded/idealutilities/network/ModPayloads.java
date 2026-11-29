package org.sunfaded.idealutilities.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.sunfaded.idealutilities.Idealutilities;

/** All custom payloads. Bump {@link #VERSION} when a payload's format changes. */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class ModPayloads {
    public static final String VERSION = "2"; // 2: notebook pages

    private ModPayloads() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(OpenBelongingsPayload.TYPE, OpenBelongingsPayload.STREAM_CODEC, OpenBelongingsPayload::handle);
        registrar.playToClient(LifeLogPayload.TYPE, LifeLogPayload.STREAM_CODEC, LifeLogPayload::handle);
        registrar.playToServer(SavePixelArtPayload.TYPE, SavePixelArtPayload.STREAM_CODEC, SavePixelArtPayload::handle);
        registrar.playToServer(CopyNotebookPagePayload.TYPE, CopyNotebookPagePayload.STREAM_CODEC, CopyNotebookPagePayload::handle);
    }
}
