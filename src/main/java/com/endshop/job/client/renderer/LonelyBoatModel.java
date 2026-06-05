package com.endshop.job.client.renderer;

import com.endshop.job.EndshopJob;
import com.endshop.job.item.weapon.LonelyBoatFangzhuangyiItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 孤舟·方庄宜专武 - GeckoLib武器模型
 */
public class LonelyBoatModel extends GeoModel<LonelyBoatFangzhuangyiItem> {
    
    @Override
    public ResourceLocation getModelResource(LonelyBoatFangzhuangyiItem item) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
            "geo/item/lonely_boat_fangzhuangyi.geo.json");
    }
    
    @Override
    public ResourceLocation getTextureResource(LonelyBoatFangzhuangyiItem item) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
            "textures/item/weapon/lonely_boat_fangzhuangyi.png");
    }
    
    @Override
    public ResourceLocation getAnimationResource(LonelyBoatFangzhuangyiItem item) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
            "animations/item/lonely_boat_fangzhuangyi.animation.json");
    }
}
