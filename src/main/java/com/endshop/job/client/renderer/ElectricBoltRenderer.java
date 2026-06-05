package com.endshop.job.client.renderer;

import com.endshop.job.entity.ElectricBoltProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 电磁弹投射物渲染器
 */
public class ElectricBoltRenderer extends GeoEntityRenderer<ElectricBoltProjectileEntity> {

    public ElectricBoltRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ElectricBoltModel());
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(
        ElectricBoltProjectileEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        poseStack.scale(0.12f, 0.12f, 0.12f);

        if (entity.getDeltaMovement().lengthSqr() > 0.001) {
            var motion = entity.getDeltaMovement();
            double yaw = Math.atan2(motion.x, motion.z);
            double pitch = Math.atan2(motion.y, Math.sqrt(motion.x * motion.x + motion.z * motion.z));

            poseStack.mulPose(com.mojang.math.Axis.YP.rotation((float) (-yaw + Math.PI / 2)));
            poseStack.mulPose(com.mojang.math.Axis.XP.rotation((float) -pitch));
        }

        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
