package org.sunfaded.idealutilities.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.NotebookItem;
import org.sunfaded.idealutilities.notebook.NotebookPages;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * C->S: one notebook page, sent when the page is turned or on "Done". The drawing was already validated
 * while decoding ({@link PixelArt#STREAM_CODEC}); the server also checks the page number and that the
 * hand still holds a notebook. A blank drawing clears the page.
 */
public record SavePixelArtPayload(InteractionHand hand, int page, PixelArt art) implements CustomPacketPayload {
    public static final Type<SavePixelArtPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "save_pixel_art"));
    public static final StreamCodec<ByteBuf, InteractionHand> HAND_CODEC = ByteBufCodecs.BOOL.map(
            main -> main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
            hand -> hand == InteractionHand.MAIN_HAND);
    public static final StreamCodec<ByteBuf, SavePixelArtPayload> STREAM_CODEC = StreamCodec.composite(
            HAND_CODEC, SavePixelArtPayload::hand,
            ByteBufCodecs.VAR_INT, SavePixelArtPayload::page,
            PixelArt.STREAM_CODEC, SavePixelArtPayload::art,
            SavePixelArtPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(SavePixelArtPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack stack = player.getItemInHand(payload.hand());
            if (!stack.is(ModItems.DETOUR_RESEARCH_NOTEBOOK.get()) || !NotebookPages.isValidPage(payload.page())
                    || !PixelArt.isValid(payload.art().toArray())) {
                return;
            }
            NotebookItem.setPage(stack, payload.page(), payload.art());
        });
    }
}
