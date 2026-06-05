package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 虚空侵蚀流体桶
 */
public class VoidErosionBucketItem extends BucketItem {
    
    public VoidErosionBucketItem() {
        super(ModFluids.VOID_EROSION_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
