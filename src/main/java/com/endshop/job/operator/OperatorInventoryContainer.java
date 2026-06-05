package com.endshop.job.operator;

import com.endshop.job.entity.EndshopEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 干员 27 格背包的 Container 包装，供菜单槽位读写。
 */
public final class OperatorInventoryContainer implements Container {

    private final EndshopEntity operator;

    public OperatorInventoryContainer(EndshopEntity operator) {
        this.operator = operator;
    }

    public EndshopEntity getOperator() {
        return operator;
    }

    @Override
    public int getContainerSize() {
        return EndshopEntity.getInventorySlotCount();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return operator.getInventoryStack(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = operator.getInventoryStack(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = stack.split(count);
        if (stack.isEmpty()) {
            operator.setInventoryStack(slot, ItemStack.EMPTY);
        } else {
            operator.setInventoryStack(slot, stack);
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = operator.getInventoryStack(slot);
        operator.setInventoryStack(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        operator.setInventoryStack(slot, stack);
    }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) {
        if (operator == null || !operator.isAlive()) {
            return false;
        }
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            return true;
        }
        OperatorControlData data = OperatorControlData.get(serverPlayer);
        return data.isControllingOperator() && data.getControlledEntityId() == operator.getId();
    }

    @Override
    public void clearContent() {
        operator.clearInventory();
    }
}
