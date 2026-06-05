package com.endshop.job.block.machine.entity;

import com.endshop.job.block.machine.ModBlockEntities;
import com.endshop.job.client.gui.equipment.EquipmentRefineMenu;
import com.endshop.job.equipment.EquipmentRefineLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EquipmentRefineBlockEntity extends BaseContainerBlockEntity {

    private static final int REFINE_TIME = 40;

    private NonNullList<ItemStack> items = NonNullList.withSize(EquipmentRefineLogic.SLOT_COUNT, ItemStack.EMPTY);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            } else if (index == 1) {
                maxProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    private int progress;
    private int maxProgress = REFINE_TIME;

    public EquipmentRefineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EQUIPMENT_REFINE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EquipmentRefineBlockEntity entity) {
        if (level.isClientSide) {
            return;
        }

        ItemStack[] slots = entity.copySlots();
        if (EquipmentRefineLogic.canRefine(slots)) {
            entity.progress++;
            if (entity.progress >= entity.maxProgress) {
                EquipmentRefineLogic.performRefine(slots, level.getRandom());
                entity.writeSlots(slots);
                entity.progress = 0;
            }
            entity.setChanged();
        } else if (entity.progress != 0) {
            entity.progress = 0;
            entity.setChanged();
        }
    }

    private ItemStack[] copySlots() {
        ItemStack[] slots = new ItemStack[EquipmentRefineLogic.SLOT_COUNT];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = items.get(i).copy();
        }
        return slots;
    }

    private void writeSlots(ItemStack[] slots) {
        for (int i = 0; i < slots.length; i++) {
            items.set(i, slots[i]);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.endshopattribute.equipment_refine");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new EquipmentRefineMenu(containerId, playerInventory, this, data);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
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
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!ItemStack.matches(items.get(slot), stack)) {
            progress = 0;
        }
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(
            worldPosition.getX() + 0.5,
            worldPosition.getY() + 0.5,
            worldPosition.getZ() + 0.5
        ) <= 64.0;
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        progress = tag.getInt("Progress");
    }
}
