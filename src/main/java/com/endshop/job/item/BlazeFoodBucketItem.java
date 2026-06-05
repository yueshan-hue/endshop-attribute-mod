package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 烈焰人的食物流体桶
 */
public class BlazeFoodBucketItem extends BucketItem {
    
    public BlazeFoodBucketItem() {
        super(ModFluids.BLAZE_FOOD_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
