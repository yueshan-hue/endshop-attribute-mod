package com.endshop.job.client.renderer;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.ElectricBoltProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 电磁弹投射物模型
 */
public class ElectricBoltModel extends GeoModel<ElectricBoltProjectileEntity> {

    @Override
    public ResourceLocation getModelResource(ElectricBoltProjectileEntity object) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "geo/entity/electric_bolt.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ElectricBoltProjectileEntity object) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/entity/electric_bolt.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ElectricBoltProjectileEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "animations/entity/electric_bolt.animation.json");
    }
}
