package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 快要冷却的熔岩流体桶
 */
public class CoolingLavaBucketItem extends BucketItem {
    
    public CoolingLavaBucketItem() {
        super(ModFluids.COOLING_LAVA_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
