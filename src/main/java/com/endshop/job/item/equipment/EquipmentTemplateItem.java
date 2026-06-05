package com.endshop.job.item.equipment;

import com.endshop.job.equipment.EquipmentTemplateRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 装备制造模板 */
public class EquipmentTemplateItem extends Item {
    public EquipmentTemplateItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EquipmentTemplateRegistry.find(stack.getItem()).ifPresent(recipe -> {
            tooltip.add(Component.translatable(
                "item.endshopattribute.template.tooltip.ticket",
                recipe.ticketCost()
            ));
            tooltip.add(Component.translatable(
                "item.endshopattribute.template.tooltip.component",
                recipe.componentCost()
            ));
        });
    }
}
