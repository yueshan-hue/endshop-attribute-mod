package com.endshop.job.item.chaos;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 混沌精华物品 - 从装备中提取的附魔精华
 */
public class ChaosEssenceItem extends Item {
    
    private final int essenceLevel;
    private final EssenceRarity rarity;
    
    public enum EssenceRarity {
        COMMON(0x888888, "普通"),
        UNCOMMON(0x55FF55, "优秀"),
        RARE(0x5555FF, "稀有"),
        LEGENDARY(0xFF55FF, "传说");
        
        public final int color;
        public final String name;
        
        EssenceRarity(int color, String name) {
            this.color = color;
            this.name = name;
        }
    }
    
    public ChaosEssenceItem(Properties properties, int essenceLevel, EssenceRarity rarity) {
        super(properties);
        this.essenceLevel = essenceLevel;
        this.rarity = rarity;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 显示精华等级
        tooltip.add(Component.literal("§7精华等级: §f" + essenceLevel));
        
        // 显示稀有度
        tooltip.add(Component.literal("§7稀有度: ").append(
            Component.literal(rarity.name).withStyle(style -> style.withColor(rarity.color))
        ));
        
        // 描述
        tooltip.add(Component.literal("§8可用于强化装备或兑换奖励"));
    }
    
    /**
     * 获取精华等级
     */
    public int getEssenceLevel() {
        return essenceLevel;
    }
    
    /**
     * 获取稀有度
     */
    public EssenceRarity getRarity() {
        return rarity;
    }
}
