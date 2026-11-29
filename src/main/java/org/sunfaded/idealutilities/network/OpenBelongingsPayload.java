package org.sunfaded.idealutilities.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.menu.BelongingsMenu;
import org.sunfaded.idealutilities.menu.PouchSource;
import org.sunfaded.idealutilities.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/** C->S: the B key was pressed. The server opens the pouch worn in the belt slot, if any. */
public record OpenBelongingsPayload() implements CustomPacketPayload {
    public static final OpenBelongingsPayload INSTANCE = new OpenBelongingsPayload();
    public static final Type<OpenBelongingsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "open_belongings"));
    public static final StreamCodec<ByteBuf, OpenBelongingsPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private static final String BELT = "belt";

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(OpenBelongingsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            CuriosApi.getCuriosInventory(player)
                    .flatMap(inv -> inv.findFirstCurio(ModItems.EVERYDAY_BELONGINGS.get()))
                    .filter(found -> BELT.equals(found.slotContext().identifier()))
                    .ifPresent(found -> BelongingsMenu.open(player,
                            new PouchSource.Curio(found.slotContext().identifier(), found.slotContext().index())));
        });
    }
}
