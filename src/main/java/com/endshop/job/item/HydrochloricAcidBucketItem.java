package com.endshop.job.item;

import com.endshop.job.fluid.ModFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;

/**
 * 工业盐酸流体桶
 */
public class HydrochloricAcidBucketItem extends BucketItem {
    
    public HydrochloricAcidBucketItem() {
        super(ModFluids.HYDROCHLORIC_ACID_SOURCE.get(), new Item.Properties().stacksTo(1));
    }
}
