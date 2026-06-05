package com.endshop.job.item.chaos;

import com.endshop.job.EndshopJob;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 混沌精华提取器 - 用于从混沌物品中提取精华
 * 注意：Minecraft 1.21 需要使用 DataComponents API
 */
public class ChaosExtractorItem extends Item {
    
    private static final int USES_PER_ITEM = 10;
    
    public ChaosExtractorItem(Properties properties) {
        super(properties.stacksTo(1).durability(USES_PER_ITEM));
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        // 检查手中是否有混沌物品
        ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (heldItem == stack) {
            heldItem = player.getItemInHand(InteractionHand.OFF_HAND);
        }
        
        if (heldItem.isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        
        // 检查是否为混沌物品
        if (!isChaosItem(heldItem)) {
            player.displayClientMessage(Component.literal("§c这不是混沌物品！"), true);
            return InteractionResultHolder.pass(stack);
        }
        
        // 提取精华
        int essenceAmount = calculateEssenceAmount(heldItem);
        ChaosEssenceItem.EssenceRarity rarity = getEssenceRarity(heldItem);
        
        // 创建精华物品
        ChaosEssenceItem essenceItem = new ChaosEssenceItem(
            new Item.Properties(),
            essenceAmount,
            rarity
        );
        
        ItemStack essenceStack = new ItemStack(essenceItem, 1);
        
        // 给予玩家精华
        if (!player.addItem(essenceStack)) {
            player.drop(essenceStack, false);
        }
        
        // 消耗提取器耐久度
        stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        
        // 清除原物品的附魔（简化版本）
        heldItem.remove(DataComponents.ENCHANTMENTS);
        
        player.displayClientMessage(
            Component.literal("§a成功提取 §f" + rarity.name + " §a精华！"),
            true
        );
        
        return InteractionResultHolder.success(stack);
    }
    
    private int calculateEssenceAmount(ItemStack chaosItem) {
        // 根据物品稀有度计算精华数量
        return switch (getEssenceRarity(chaosItem)) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 3;
            case LEGENDARY -> 5;
        };
    }
    
    private ChaosEssenceItem.EssenceRarity getEssenceRarity(ItemStack item) {
        // 根据物品的附魔等级判断稀有度
        var enchantments = item.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.isEmpty()) {
            return ChaosEssenceItem.EssenceRarity.COMMON;
        }
        
        int totalLevel = 0;
        for (var entry : enchantments.entrySet()) {
            totalLevel += entry.getIntValue();
        }
        
        if (totalLevel >= 10) {
            return ChaosEssenceItem.EssenceRarity.LEGENDARY;
        } else if (totalLevel >= 5) {
            return ChaosEssenceItem.EssenceRarity.RARE;
        } else if (totalLevel >= 2) {
            return ChaosEssenceItem.EssenceRarity.UNCOMMON;
        } else {
            return ChaosEssenceItem.EssenceRarity.COMMON;
        }
    }
    
    private boolean isChaosItem(ItemStack item) {
        // 检查物品是否有附魔（简化版本）
        var enchantments = item.get(DataComponents.ENCHANTMENTS);
        return enchantments != null && !enchantments.isEmpty();
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(Component.translatable("item.endshopattribute.chaos_extractor.tooltip.desc"));
        tooltipComponents.add(Component.translatable("item.endshopattribute.chaos_extractor.tooltip.usage"));
        
        // 显示剩余使用次数
        int uses = stack.getMaxDamage() - stack.getDamageValue();
        tooltipComponents.add(Component.translatable("item.endshopattribute.chaos_extractor.tooltip.uses", uses));
    }
    
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
    
    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 0;
    }
    
    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return false;
    }
}
