package com.endshop.job.tutorial;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.List;

/**
 * 教程百科书物品 - 玩家使用后可打开教程界面
 */
public class EncyclopediaBookItem extends Item {
    
    public static final String ITEM_ID = "encyclopedia_book";
    
    public EncyclopediaBookItem() {
        super(new Properties()
            .stacksTo(1)
            .durability(0)
        );
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, 
                                                   InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        if (!level.isClientSide) {
            openEncyclopediaScreen((ServerPlayer) player);
        }
        
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    
    /**
     * 打开教程百科界面
     */
    private void openEncyclopediaScreen(ServerPlayer player) {
        player.openMenu(
            new net.minecraft.world.MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("item." + 
                        com.endshop.job.EndshopJob.MODID + ".encyclopedia_book");
                }
                
                @Override
                public AbstractContainerMenu createMenu(int containerId, 
                                                        Inventory playerInventory,
                                                        Player player) {
                    return new EncyclopediaMenu(containerId, playerInventory);
                }
            }
        );
    }
    
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, 
                                 List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable(
            "item." + com.endshop.job.EndshopJob.MODID + ".encyclopedia_book.tooltip"));
    }
    
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
