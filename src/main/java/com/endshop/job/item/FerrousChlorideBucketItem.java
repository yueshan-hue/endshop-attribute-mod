package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 氯化亚铁流体桶
 */
public class FerrousChlorideBucketItem extends BucketItem {
    
    public FerrousChlorideBucketItem() {
        super(ModFluids.FERROUS_CHLORIDE_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
