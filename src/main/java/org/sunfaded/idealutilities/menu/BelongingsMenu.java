package org.sunfaded.idealutilities.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.item.ItemValues;
import org.sunfaded.idealutilities.registry.ModItems;
import org.sunfaded.idealutilities.registry.ModMenus;

/**
 * #12 Everyday Belongings: 5-slot menu laid out like the vanilla hopper.
 *
 * <p>The contents live in the pouch stack's {@code minecraft:container} component and are written back
 * on every change. Against duplication:
 * <ul>
 *   <li>{@link #stillValid} closes the menu as soon as the {@link PouchSource} no longer holds the very
 *       same stack object (unequipped, moved, dropped, replaced).</li>
 *   <li>When opened from a hand, that inventory slot is locked (no pick-up, no place, no number-key
 *       or offhand swap) while the menu is open.</li>
 * </ul>
 */
public class BelongingsMenu extends AbstractContainerMenu {
    public static final int SLOTS = ItemValues.BELONGINGS_SLOTS;
    private static final int OFFHAND_SWAP_BUTTON = 40;

    private final Container container;
    @Nullable
    private final PouchSource source; // server only
    @Nullable
    private final ItemStack pouch;    // server only: the stack object the contents are written to
    private final int lockedSlot;

    /** Server side. */
    private BelongingsMenu(int id, Inventory inventory, PouchSource source, ItemStack pouch) {
        this(id, inventory, new PouchContainer(pouch), source, pouch, source.lockedInventorySlot(inventory.player));
    }

    /** Client side (from the open-menu packet). */
    public static BelongingsMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new BelongingsMenu(id, inventory, new SimpleContainer(SLOTS), null, null, buf.readVarInt());
    }

    private BelongingsMenu(int id, Inventory inventory, Container container, @Nullable PouchSource source,
            @Nullable ItemStack pouch, int lockedSlot) {
        super(ModMenus.EVERYDAY_BELONGINGS.get(), id);
        this.container = container;
        this.source = source;
        this.pouch = pouch;
        this.lockedSlot = lockedSlot;
        container.startOpen(inventory.player);

        for (int i = 0; i < SLOTS; i++) { // same positions as HopperMenu
            addSlot(new Slot(container, i, 44 + i * 18, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return canStore(stack);
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addPlayerSlot(inventory, col + row * 9 + 9, 8 + col * 18, row * 18 + 51);
            }
        }
        for (int col = 0; col < 9; col++) {
            addPlayerSlot(inventory, col, 8 + col * 18, 109);
        }
    }

    private void addPlayerSlot(Inventory inventory, int index, int x, int y) {
        if (index == lockedSlot) {
            addSlot(new Slot(inventory, index, x, y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        } else {
            addSlot(new Slot(inventory, index, x, y));
        }
    }

    /**
     * The pouch itself and shulker boxes cannot go in (spec_v1 forbidden_contents). Vanilla 1.21.1 has
     * {@code minecraft:shulker_boxes} only as a block tag, so both the common item tag
     * {@code c:shulker_boxes} and items placing a block in that block tag are rejected.
     */
    public static boolean canStore(ItemStack stack) {
        if (stack.is(ModItems.EVERYDAY_BELONGINGS.get()) || stack.is(Tags.Items.SHULKER_BOXES)) {
            return false;
        }
        return !(stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock().defaultBlockState().is(BlockTags.SHULKER_BOXES));
    }

    /** Opens the menu for the pouch at {@code source} (server side). */
    public static void open(Player player, PouchSource source) {
        ItemStack pouch = source.fetch(player);
        if (!pouch.is(ModItems.EVERYDAY_BELONGINGS.get()) || player.containerMenu != player.inventoryMenu) {
            return;
        }
        int locked = source.lockedInventorySlot(player);
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new BelongingsMenu(id, inventory, source, pouch),
                Component.translatable("container.idealutilities.everyday_belongings")), buf -> buf.writeVarInt(locked));
    }

    @Override
    public boolean stillValid(Player player) {
        if (source == null) {
            return true; // client
        }
        return !pouch.isEmpty() && source.fetch(player) == pouch;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (clickType == ClickType.SWAP && lockedSlot >= 0
                && (button == lockedSlot || (button == OFFHAND_SWAP_BUTTON && lockedSlot == Inventory.SLOT_OFFHAND))) {
            return; // would move the open pouch out of its slot
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SLOTS) {
            if (!moveItemStackTo(stack, SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, SLOTS, false)) { // respects mayPlace
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    /** Server-side container backed by the pouch stack's minecraft:container component. */
    private static final class PouchContainer extends SimpleContainer {
        private final ItemStack pouch;
        private boolean loading;

        PouchContainer(ItemStack pouch) {
            super(SLOTS);
            this.pouch = pouch;
            loading = true;
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            pouch.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
            for (int i = 0; i < SLOTS; i++) {
                setItem(i, items.get(i));
            }
            loading = false;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (!loading && !pouch.isEmpty()) {
                pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
            }
        }
    }
}
