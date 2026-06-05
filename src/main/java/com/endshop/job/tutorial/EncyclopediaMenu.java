package com.endshop.job.tutorial;

import com.endshop.job.EndshopJob;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

/**
 * 教程百科菜单容器
 */
public class EncyclopediaMenu extends AbstractContainerMenu {
    
    public static final MenuType<EncyclopediaMenu> TYPE;
    
    static {
        // NeoForge 1.21.1 使用 FeatureFlags.DEFAULT_FLAGS
        TYPE = new MenuType<>(EncyclopediaMenu::new, FeatureFlags.DEFAULT_FLAGS);
    }
    
    private final Inventory playerInventory;
    
    public EncyclopediaMenu(int containerId, Inventory playerInventory) {
        super(TYPE, containerId);
        this.playerInventory = playerInventory;
    }
    
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        // 教程百科界面不需要物品转移
        return ItemStack.EMPTY;
    }
    
    public Inventory getPlayerInventory() {
        return playerInventory;
    }
}
