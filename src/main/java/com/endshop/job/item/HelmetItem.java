package com.endshop.job.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

/**
 * 头盔物品类
 */
public class HelmetItem extends Item {
    public HelmetItem(Properties properties) {
        super(properties.stacksTo(1));
    }
}
