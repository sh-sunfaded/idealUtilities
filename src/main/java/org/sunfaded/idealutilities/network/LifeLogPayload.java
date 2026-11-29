package org.sunfaded.idealutilities.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.client.ClientAccess;
import org.sunfaded.idealutilities.lifelog.LifeLogEntry;

import java.util.List;

/** S->C: the player's own Life Log, sent when they use the item; the client opens the list screen. */
public record LifeLogPayload(List<LifeLogEntry> entries) implements CustomPacketPayload {
    public static final Type<LifeLogPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "life_log"));
    public static final StreamCodec<ByteBuf, LifeLogPayload> STREAM_CODEC =
            LifeLogEntry.STREAM_CODEC.apply(ByteBufCodecs.list()).map(LifeLogPayload::new, LifeLogPayload::entries);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(LifeLogPayload payload, IPayloadContext context) {
        // lambda (not a method reference): ClientAccess is only loaded when this runs on a client
        context.enqueueWork(() -> ClientAccess.openLifeLog(payload.entries()));
    }
}
