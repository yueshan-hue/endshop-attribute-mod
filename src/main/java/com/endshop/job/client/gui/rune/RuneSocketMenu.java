package com.endshop.job.client.gui.rune;

import com.endshop.job.EndshopJob;
import com.endshop.job.item.weapon.WeaponItem;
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
 * 符文镶嵌菜单
 */
public class RuneSocketMenu extends AbstractContainerMenu {
    
    public static final DeferredRegister<MenuType<?>> MENUS = 
        DeferredRegister.create(Registries.MENU, EndshopJob.MODID);
    
    public static final Supplier<MenuType<RuneSocketMenu>> TYPE = 
        MENUS.register("rune_socket", () -> new MenuType<>(RuneSocketMenu::new, FeatureFlags.DEFAULT_FLAGS));
    
    public static final int SLOT_WEAPON = 0;
    public static final int SLOT_RUNE_INPUT = 1;
    public static final int SLOT_RUNE_OUTPUT = 2;
    
    private final Container container;
    private final Player player;
    private ItemStack weaponStack = ItemStack.EMPTY;
    
    public RuneSocketMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(3));
    }
    
    public RuneSocketMenu(int containerId, Inventory playerInventory, Container container) {
        super(TYPE.get(), containerId);
        this.container = container;
        this.player = playerInventory.player;
        
        // 武器槽
        this.addSlot(new Slot(container, SLOT_WEAPON, 180, 60) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof WeaponItem;
            }
            
            @Override
            public void setChanged() {
                super.setChanged();
                weaponStack = getItem();
            }
        });
        
        // 符文输入槽
        this.addSlot(new Slot(container, SLOT_RUNE_INPUT, 220, 30) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true; // 暂时允许所有物品
            }
        });
        
        // 符文输出槽（提取结果）
        this.addSlot(new Slot(container, SLOT_RUNE_OUTPUT, 220, 90) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false; // 输出槽不允许放置
            }
        });
        
        // 玩家背包槽
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 18 + col * 18, 120 + row * 18));
            }
        }
        
        // 玩家快捷栏槽
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 18 + col * 18, 178));
        }
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        
        if (slot != null && slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            itemstack = slotItem.copy();
            
            if (slotIndex == SLOT_WEAPON) {
                // 从武器槽移动到背包
                if (!this.moveItemStackTo(slotItem, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotItem, itemstack);
            } else if (slotIndex == SLOT_RUNE_INPUT) {
                // 从符文输入槽尝试镶嵌
                if (!this.moveItemStackTo(slotItem, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 3) {
                // 从背包移动到符文槽
                if (slotItem.getItem() instanceof WeaponItem) {
                    if (!this.moveItemStackTo(slotItem, SLOT_WEAPON, SLOT_WEAPON + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (!this.moveItemStackTo(slotItem, SLOT_RUNE_INPUT, SLOT_RUNE_INPUT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
            
            if (slotItem.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            
            if (slotItem.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }
            
            slot.onTake(player, slotItem);
        }
        
        return itemstack;
    }
    
    @Override
    public void removed(Player player) {
        super.removed(player);
        // 清理未取走的物品
        this.container.clearContent();
    }
    
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
    
    /**
     * 注册菜单类型
     */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
    
    /**
     * 尝试镶嵌符文
     */
    public boolean attemptSocketRune() {
        ItemStack weapon = this.container.getItem(SLOT_WEAPON);
        ItemStack rune = this.container.getItem(SLOT_RUNE_INPUT);
        
        if (weapon.isEmpty() || !(weapon.getItem() instanceof WeaponItem)) {
            return false;
        }
        
        if (rune.isEmpty()) {
            return false;
        }
        
        WeaponItem weaponItem = (WeaponItem) weapon.getItem();
        if (WeaponItem.getSocketedRunes(weapon).size() >= weaponItem.getSocketCount()) {
            return false; // 槽已满
        }
        
        // 消耗符文
        rune.shrink(1);
        this.container.setItem(SLOT_RUNE_INPUT, rune);
        
        return true;
    }
    
    /**
     * 尝试提取符文
     */
    public boolean attemptExtractRune(int slot) {
        ItemStack weapon = this.container.getItem(SLOT_WEAPON);
        ItemStack output = this.container.getItem(SLOT_RUNE_OUTPUT);

        if (weapon.isEmpty() || !(weapon.getItem() instanceof WeaponItem)) {
            return false;
        }

        if (!output.isEmpty()) {
            return false; // 输出槽有物品
        }

        WeaponItem.SocketResult result = WeaponItem.extractRune(weapon, slot);
        if (!result.success()) {
            return false;
        }

        // 生成符文物品
        ItemStack extractedRune = result.runeItem();
        if (extractedRune != null && !extractedRune.isEmpty()) {
            this.container.setItem(SLOT_RUNE_OUTPUT, extractedRune);
        }

        return true;
    }

    private ItemStack getRuneItemStack(String runeId) {
        return com.endshop.job.item.rune.RuneItem.createRuneItem(runeId);
    }
    
    /**
     * 简单容器实现
     */
    private static class SimpleContainer implements Container {
        private final NonNullList<ItemStack> items;
        
        public SimpleContainer(int size) {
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
            ItemStack item = items.get(slot);
            if (item.isEmpty()) {
                return ItemStack.EMPTY;
            }
            return item.split(count);
        }
        
        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack item = items.get(slot);
            items.set(slot, ItemStack.EMPTY);
            return item;
        }
        
        @Override
        public void setItem(int slot, ItemStack stack) {
            items.set(slot, stack);
        }
        
        @Override
        public void setChanged() {}
        
        @Override
        public void clearContent() {
            items.clear();
        }
        
        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }
}
