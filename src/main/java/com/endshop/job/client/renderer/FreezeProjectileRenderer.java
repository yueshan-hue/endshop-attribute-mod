package com.endshop.job.client.renderer;

import com.endshop.job.entity.FreezeProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 冻结弹投射物渲染器
 */
public class FreezeProjectileRenderer extends GeoEntityRenderer<FreezeProjectileEntity> {
    
    public FreezeProjectileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new FreezeProjectileModel());
        
        // 设置阴影大小（投射物通常较小）
        this.shadowRadius = 0.3f;
    }
    
    @Override
    public void render(FreezeProjectileEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                      MultiBufferSource bufferSource, int packedLight) {
        // 缩放实体（根据模型实际大小调整）
        poseStack.scale(0.8f, 0.8f, 0.8f);
        
        // 根据飞行方向旋转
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
