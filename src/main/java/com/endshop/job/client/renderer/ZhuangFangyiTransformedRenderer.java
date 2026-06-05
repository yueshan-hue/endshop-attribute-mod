package com.endshop.job.client.renderer;

import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 庄方宜天理合真 GeckoLib 渲染器
 */
public class ZhuangFangyiTransformedRenderer extends GeoEntityRenderer<ZhuangFangyiTransformedEntity> {

    public ZhuangFangyiTransformedRenderer(EntityRendererProvider.Context context) {
        super(context, new ZhuangFangyiTransformedModel());
        this.shadowRadius = 0.6f;
    }

    @Override
    public void render(
        ZhuangFangyiTransformedEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
