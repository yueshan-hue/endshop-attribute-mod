package com.endshop.job.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;

/**
 * 寻访凭证物品 - 支持详细标签和描述显示
 */
public class GachaVoucherItem extends Item {
    
    private final String displayName;
    private final List<String> tags;  // 物品标签列表
    private final String description;  // 用途描述
    private final boolean isLimited;  // 是否为限时物品
    private final String expireNote;  // 过期说明（限时物品）
    
    /**
     * 基础构造函数（仅显示标签）
     */
    public GachaVoucherItem(Properties properties, String displayName, String... tags) {
        this(properties, displayName, "", false, "", tags);
    }
    
    /**
     * 完整构造函数（支持详细描述）
     */
    public GachaVoucherItem(Properties properties, String displayName, String description, 
                           boolean isLimited, String expireNote, String... tags) {
        super(properties);
        this.displayName = displayName;
        this.tags = List.of(tags);
        this.description = description;
        this.isLimited = isLimited;
        this.expireNote = expireNote;
    }
    
    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(displayName);
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        // 添加用途描述
        if (!description.isEmpty()) {
            tooltipComponents.add(Component.literal(""));
            tooltipComponents.add(Component.literal("§7用途描述:"));
            tooltipComponents.add(Component.literal("§8" + description));
        }
        
        // 添加标签提示
        if (!tags.isEmpty()) {
            tooltipComponents.add(Component.literal(""));
            tooltipComponents.add(Component.literal("§7━━━━━━━━━━━━━━━━━━━━"));
            tooltipComponents.add(Component.literal("§e物品标签:"));
            for (String tag : tags) {
                tooltipComponents.add(Component.literal("  §8• §f" + tag));
            }
            tooltipComponents.add(Component.literal("§7━━━━━━━━━━━━━━━━━━━━"));
        }
        
        // 限时物品警告
        if (isLimited && !expireNote.isEmpty()) {
            tooltipComponents.add(Component.literal(""));
            tooltipComponents.add(Component.literal("§c⚠ " + expireNote));
        }
    }
}
