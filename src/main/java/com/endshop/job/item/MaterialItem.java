package com.endshop.job.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 养成材料基础物品类 - 经验书、芯片、技能教材、潜能碎片等
 */
public class MaterialItem extends Item {

    private final String tooltip;

    public MaterialItem(Properties properties, String tooltip) {
        super(properties);
        this.tooltip = tooltip;
    }

    public MaterialItem(Properties properties) {
        this(properties, null);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (tooltip != null && !tooltip.isEmpty()) {
            tooltipComponents.add(Component.literal("§7" + tooltip));
        }
    }
}
