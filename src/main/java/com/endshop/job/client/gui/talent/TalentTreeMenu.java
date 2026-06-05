package com.endshop.job.client.gui.talent;

import com.endshop.job.EndshopJob;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 天赋树菜单
 */
public class TalentTreeMenu extends AbstractContainerMenu {
    
    public static final DeferredRegister<MenuType<?>> MENUS = 
        DeferredRegister.create(Registries.MENU, EndshopJob.MODID);
    
    public static final Supplier<MenuType<TalentTreeMenu>> TYPE = 
        MENUS.register("talent_tree", () -> new MenuType<>(TalentTreeMenu::new, FeatureFlags.DEFAULT_FLAGS));
    
    private int stateId = 0;
    
    public TalentTreeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null);
    }

    public TalentTreeMenu(int containerId, Inventory playerInventory, @Nullable net.minecraft.network.FriendlyByteBuf extraData) {
        super(TYPE.get(), containerId);
        
        // 天赋树不需要显示物品栏，不添加槽位
        // 如果需要后续添加天赋树专用的槽位，可以在此处添加
    }
    
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
    
    /**
     * 获取菜单状态ID（用于网络同步）
     */
    public int getStateId() {
        return stateId;
    }
    
    /**
     * 设置菜单状态ID
     */
    public void setStateId(int stateId) {
        this.stateId = stateId;
    }
    
    /**
     * 发送操作失败消息到客户端
     */
    public void sendActionFailedMessage(String message) {
        // 消息会通过数据包发送到客户端
        // 客户端通过监听菜单更新的方式处理
        EndshopJob.LOGGER.debug("[天赋树菜单] 操作失败: {}", message);
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        // 天赋树没有物品槽位，不需要快速移动逻辑
        return ItemStack.EMPTY;
    }
    
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
