package com.endshop.job.client.gui.operator;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.operator.OperatorInventoryContainer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 干员背包 + 玩家背包
 */
public class OperatorInventoryMenu extends AbstractContainerMenu {

    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, EndshopJob.MODID);

    public static final Supplier<MenuType<OperatorInventoryMenu>> TYPE =
        MENUS.register("operator_inventory",
            () -> new MenuType<>(OperatorInventoryMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final int OPERATOR_SLOTS = EndshopEntity.getInventorySlotCount();
    public static final int PLAYER_INV_START = OPERATOR_SLOTS;
    public static final int HOTBAR_START = PLAYER_INV_START + 27;

    private final Container operatorContainer;

    public OperatorInventoryMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, createClientPlaceholder());
    }

    public OperatorInventoryMenu(int containerId, Inventory playerInventory, Container operatorContainer) {
        super(TYPE.get(), containerId);
        this.operatorContainer = operatorContainer;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(operatorContainer, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public static OperatorInventoryMenu createServerMenu(int containerId, Inventory playerInventory, EndshopEntity operator) {
        return new OperatorInventoryMenu(containerId, playerInventory, new OperatorInventoryContainer(operator));
    }

    private static Container createClientPlaceholder() {
        return new SimpleContainer(OPERATOR_SLOTS);
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stackInSlot = slot.getItem();
        original = stackInSlot.copy();

        if (slotIndex < OPERATOR_SLOTS) {
            if (!this.moveItemStackTo(stackInSlot, PLAYER_INV_START, HOTBAR_START + 9, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stackInSlot, 0, OPERATOR_SLOTS, false)) {
            return ItemStack.EMPTY;
        }

        if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stackInSlot.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stackInSlot);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return operatorContainer.stillValid(player);
    }

    private static final class SimpleContainer implements Container {
        private final NonNullList<ItemStack> items;

        private SimpleContainer(int size) {
            this.items = NonNullList.withSize(size, ItemStack.EMPTY);
        }

        @Override
        public int getContainerSize() {
            return items.size();
        }

        @Override
        public boolean isEmpty() {
            return items.stream().allMatch(ItemStack::isEmpty);
        }

        @Override
        public ItemStack getItem(int slot) {
            return items.get(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            return stack.split(count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = items.get(slot);
            items.set(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            items.set(slot, stack);
        }

        @Override
        public void setChanged() {}

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            items.clear();
        }
    }
}
