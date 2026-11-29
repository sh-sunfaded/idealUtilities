package org.sunfaded.idealutilities.menu;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Where an open Everyday Belongings pouch lives, so the menu can re-check it every tick. */
public sealed interface PouchSource {
    /** The stack currently at this place (EMPTY if the place no longer exists). */
    ItemStack fetch(Player player);

    /** Player-inventory index to lock while the menu is open, or -1. */
    int lockedInventorySlot(Player player);

    /** A Curios slot, e.g. ("belt", 0). */
    record Curio(String identifier, int index) implements PouchSource {
        @Override
        public ItemStack fetch(Player player) {
            return CuriosApi.getCuriosInventory(player)
                    .flatMap(inv -> inv.getStacksHandler(identifier))
                    .filter(handler -> index < handler.getSlots())
                    .map(handler -> handler.getStacks().getStackInSlot(index))
                    .orElse(ItemStack.EMPTY);
        }

        @Override
        public int lockedInventorySlot(Player player) {
            return -1; // Curios slots are not part of this menu
        }
    }

    /** Held in a hand (opened by right-click). */
    record Hand(InteractionHand hand) implements PouchSource {
        @Override
        public ItemStack fetch(Player player) {
            return player.getItemInHand(hand);
        }

        @Override
        public int lockedInventorySlot(Player player) {
            return hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
        }
    }
}
