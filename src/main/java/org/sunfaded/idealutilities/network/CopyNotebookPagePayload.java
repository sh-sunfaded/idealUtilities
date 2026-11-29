package org.sunfaded.idealutilities.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.item.DrawingPageItem;
import org.sunfaded.idealutilities.item.NotebookItem;
import org.sunfaded.idealutilities.notebook.NotebookPages;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.registry.ModItems;

/**
 * C->S: copy a notebook page onto a drawing page item, for an item frame. Uses the page as saved on the
 * server (the client saves the current page first; payloads are handled in order). Costs one paper
 * from the inventory, free in Creative. The notebook keeps its drawing.
 */
public record CopyNotebookPagePayload(InteractionHand hand, int page) implements CustomPacketPayload {
    public static final Type<CopyNotebookPagePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Idealutilities.MODID, "copy_notebook_page"));
    public static final StreamCodec<ByteBuf, CopyNotebookPagePayload> STREAM_CODEC = StreamCodec.composite(
            SavePixelArtPayload.HAND_CODEC, CopyNotebookPagePayload::hand,
            ByteBufCodecs.VAR_INT, CopyNotebookPagePayload::page,
            CopyNotebookPagePayload::new);

    private static final String MESSAGE = "message." + Idealutilities.MODID + ".notebook.";

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(CopyNotebookPagePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack notebook = player.getItemInHand(payload.hand());
            if (!notebook.is(ModItems.DETOUR_RESEARCH_NOTEBOOK.get()) || !NotebookPages.isValidPage(payload.page())) {
                return;
            }
            PixelArt art = NotebookItem.pages(notebook).get(payload.page());
            if (art == null) {
                player.displayClientMessage(Component.translatable(MESSAGE + "blank_page"), true);
                return;
            }
            if (!player.getAbilities().instabuild && !takePaper(player.getInventory())) {
                player.displayClientMessage(Component.translatable(MESSAGE + "no_paper"), true);
                return;
            }
            ItemStack copy = DrawingPageItem.of(art, ModItems.DRAWING_PAGE.get());
            if (!player.getInventory().add(copy)) {
                player.drop(copy, false);
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0f, 1.0f);
            player.displayClientMessage(Component.translatable(MESSAGE + "copied", payload.page() + 1), true);
        });
    }

    private static boolean takePaper(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.PAPER)) {
                stack.shrink(1);
                inventory.setChanged();
                return true;
            }
        }
        return false;
    }
}
