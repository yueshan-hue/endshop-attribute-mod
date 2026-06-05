package com.endshop.job.client.gui.equipment;

import com.endshop.job.EndshopJob;
import com.endshop.job.equipment.EquipmentForgeLogic;
import com.endshop.job.item.equipment.EquipmentMachineItems;
import com.endshop.job.item.equipment.EquipmentTemplateItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class EquipmentForgeMenu extends AbstractContainerMenu {

    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, EndshopJob.MODID);

    public static final Supplier<MenuType<EquipmentForgeMenu>> TYPE =
        MENUS.register("equipment_forge",
            () -> new MenuType<>((id, inv) -> new EquipmentForgeMenu(id, inv), FeatureFlags.DEFAULT_FLAGS));

    private final Container container;
    private final ContainerData data;

    public EquipmentForgeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, createClientContainer(), createClientData());
    }

    public EquipmentForgeMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(TYPE.get(), containerId);
        this.container = container;
        this.data = data;

        addSlot(new Slot(container, EquipmentForgeLogic.SLOT_TEMPLATE, 26, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof EquipmentTemplateItem;
            }
        });
        addSlot(new Slot(container, EquipmentForgeLogic.SLOT_TICKET, 62, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(EquipmentMachineItems.DISPATCH_TICKET.get());
            }
        });
        for (int i = 0; i < EquipmentForgeLogic.SLOT_COMPONENT_COUNT; i++) {
            int slot = EquipmentForgeLogic.SLOT_COMPONENT_START + i;
            addSlot(new Slot(container, slot, 98 + i * 18, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(EquipmentMachineItems.EQUIPMENT_COMPONENT.get());
                }
            });
        }
        addSlot(new Slot(container, EquipmentForgeLogic.SLOT_OUTPUT, 134, 56) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = slots.get(slotIndex);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stackInSlot = slot.getItem();
        original = stackInSlot.copy();
        int machineSlots = EquipmentForgeLogic.SLOT_COUNT;
        int playerStart = machineSlots;
        int hotbarStart = playerStart + 27;

        if (slotIndex < machineSlots) {
            if (!moveItemStackTo(stackInSlot, playerStart, hotbarStart + 9, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stackInSlot.getItem() instanceof EquipmentTemplateItem) {
            if (!moveItemStackTo(stackInSlot, EquipmentForgeLogic.SLOT_TEMPLATE, EquipmentForgeLogic.SLOT_TEMPLATE + 1, false)
                && !moveItemStackTo(stackInSlot, playerStart, hotbarStart + 9, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stackInSlot.is(EquipmentMachineItems.DISPATCH_TICKET.get())) {
            if (!moveItemStackTo(stackInSlot, EquipmentForgeLogic.SLOT_TICKET, EquipmentForgeLogic.SLOT_TICKET + 1, false)
                && !moveItemStackTo(stackInSlot, playerStart, hotbarStart + 9, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stackInSlot.is(EquipmentMachineItems.EQUIPMENT_COMPONENT.get())) {
            if (!moveItemStackTo(stackInSlot, EquipmentForgeLogic.SLOT_COMPONENT_START,
                EquipmentForgeLogic.SLOT_COMPONENT_START + EquipmentForgeLogic.SLOT_COMPONENT_COUNT, false)
                && !moveItemStackTo(stackInSlot, playerStart, hotbarStart + 9, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stackInSlot, playerStart, hotbarStart + 9, false)) {
            return ItemStack.EMPTY;
        }

        if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    private static Container createClientContainer() {
        return new SimpleContainer(EquipmentForgeLogic.SLOT_COUNT);
    }

    private static ContainerData createClientData() {
        return new SimpleContainerData(2);
    }

    private static final class SimpleContainer implements Container {
        private final NonNullList<ItemStack> items;

        private SimpleContainer(int size) {
            items = NonNullList.withSize(size, ItemStack.EMPTY);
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

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return ItemStack.EMPTY;
        }
    }

    private static final class SimpleContainerData implements ContainerData {
        private final int[] values;

        private SimpleContainerData(int count) {
            values = new int[count];
        }

        @Override
        public int get(int index) {
            return values[index];
        }

        @Override
        public void set(int index, int value) {
            values[index] = value;
        }

        @Override
        public int getCount() {
            return values.length;
        }
    }
}
