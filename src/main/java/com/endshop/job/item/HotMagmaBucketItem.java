package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 灼热的岩浆流体桶
 */
public class HotMagmaBucketItem extends BucketItem {
    
    public HotMagmaBucketItem() {
        super(ModFluids.HOT_MAGMA_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
