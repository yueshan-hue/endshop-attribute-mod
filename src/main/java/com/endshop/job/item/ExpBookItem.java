package com.endshop.job.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 经验书物品 - 给干员/玩家增加经验值
 */
public class ExpBookItem extends Item {

    /** 经验值数量 */
    private final int xpAmount;
    private final String grade;

    public ExpBookItem(Properties properties, int xpAmount, String grade) {
        super(properties);
        this.xpAmount = xpAmount;
        this.grade = grade;
    }

    public int getXpAmount() {
        return xpAmount;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.literal("§7[" + grade + "] 使用可获得 §e+" + xpAmount + " §7经验值"));
    }
}
