package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 深水流体桶
 */
public class DeepWaterBucketItem extends BucketItem {
    
    public DeepWaterBucketItem() {
        super(ModFluids.DEEP_WATER_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
