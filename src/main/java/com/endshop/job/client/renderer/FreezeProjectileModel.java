package com.endshop.job.client.renderer;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.FreezeProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 冻结弹投射物模型
 */
public class FreezeProjectileModel extends GeoModel<FreezeProjectileEntity> {
    
    @Override
    public ResourceLocation getModelResource(FreezeProjectileEntity object) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "geo/entity/freeze_projectile.geo.json");
    }
    
    @Override
    public ResourceLocation getTextureResource(FreezeProjectileEntity object) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/entity/freeze_projectile.png");
    }
    
    @Override
    public ResourceLocation getAnimationResource(FreezeProjectileEntity animatable) {
        // 返回空动画文件（冻结弹没有动画）
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "animations/entity/freeze_projectile.animation.json");
    }
}
