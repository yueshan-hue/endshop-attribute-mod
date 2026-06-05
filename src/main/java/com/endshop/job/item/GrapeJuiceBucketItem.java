package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 葡萄汁流体桶
 */
public class GrapeJuiceBucketItem extends BucketItem {
    
    public GrapeJuiceBucketItem() {
        super(ModFluids.GRAPE_JUICE_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
