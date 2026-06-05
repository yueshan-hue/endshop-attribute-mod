package com.endshop.job.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

/**
 * 盾牌模块物品类
 */
public class ShieldModuleItem extends Item {
    public ShieldModuleItem(Properties properties) {
        super(properties.stacksTo(1));
    }
}
