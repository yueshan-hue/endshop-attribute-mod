package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 硫酸亚铁流体桶
 */
public class FerrousSulfateBucketItem extends BucketItem {
    
    public FerrousSulfateBucketItem() {
        super(ModFluids.FERROUS_SULFATE_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
