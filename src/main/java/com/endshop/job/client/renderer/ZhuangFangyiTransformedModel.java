package com.endshop.job.client.renderer;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ZhuangFangyiTransformedModel extends GeoModel<ZhuangFangyiTransformedEntity> {

    @Override
    public ResourceLocation getModelResource(ZhuangFangyiTransformedEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID,
            "geo/entity/zhuang_fangyi_transformed.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ZhuangFangyiTransformedEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID,
            "textures/entity/zhuang_fangyi_transformed.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ZhuangFangyiTransformedEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID,
            "animations/entity/zhuang_fangyi_transformed.animation.json");
    }
}
