package com.endshop.job.combat.dodge;

import com.endshop.job.EndshopJob;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Matrix4f;

/**
 * 攻击预警渲染器 - 在敌人身上显示逐渐缩小的圆环
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = EndshopJob.MODID)
public class AttackWarningRenderer {
    
    // 预警持续时间(tick)
    private static final int WARNING_DURATION = 20; // 1秒
    
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        
        // 检查该实体是否有攻击预警
        if (!PerfectDodgeDetector.getInstance().hasAttackWarning(entity)) {
            return;
        }
        
        // 获取当前tick和预警进度
        Minecraft mc = Minecraft.getInstance();
        int currentTick = (int) mc.level.getGameTime();
        float progress = PerfectDodgeDetector.getInstance().getWarningProgress(entity, currentTick);
        
        // 计算圆环半径(从大到小)
        float maxRadius = 1.5f;
        float minRadius = 0.3f;
        float currentRadius = maxRadius - (maxRadius - minRadius) * progress;
        
        // 计算颜色(从白色渐变到红色)
        // progress 0.0 = 白色, progress 1.0 = 红色
        float red = progress;
        float green = 1.0f - progress;
        float blue = 1.0f - progress;
        float alpha = 0.8f; // 透明度
        
        // 渲染圆环
        renderWarningRing(event.getPoseStack(), currentRadius, red, green, blue, alpha, entity);
        
        // 在接近红色时生成少量粒子效果作为补充
        if (progress > 0.85f) {
            spawnWarningParticles(entity, progress);
        }
    }
    
    /**
     * 渲染预警圆环(使用顶点缓冲绘制真正的圆环)
     */
    private static void renderWarningRing(PoseStack poseStack, float radius, 
                                          float r, float g, float b, float a,
                                          LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        
        // 保存当前的变换矩阵
        poseStack.pushPose();
        
        // 移动到实体位置,并在实体脚下上方一点
        double x = entity.getX();
        double y = entity.getY() + 0.1; // 略高于地面
        double z = entity.getZ();
        
        poseStack.translate(x - mc.gameRenderer.getMainCamera().getPosition().x, 
                           y - mc.gameRenderer.getMainCamera().getPosition().y, 
                           z - mc.gameRenderer.getMainCamera().getPosition().z);
        
        // 启用混合模式
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        
        // 设置着色器
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        
        // 创建Tesselator来绘制圆环
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        
        // 绘制圆环(使用内外两个圆)
        int segments = 64; // 圆环的分段数,越多越平滑
        float innerRadius = radius * 0.85f; // 内圆半径
        float outerRadius = radius; // 外圆半径
        
        // 绘制圆环的每一段
        for (int i = 0; i <= segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            
            // 外圆顶点
            buffer.addVertex(poseStack.last().pose(), 
                outerRadius * cos, 0.0f, outerRadius * sin)
                .setColor(r, g, b, a);
            
            // 内圆顶点
            buffer.addVertex(poseStack.last().pose(), 
                innerRadius * cos, 0.0f, innerRadius * sin)
                .setColor(r, g, b, a);
        }
        
        // 上传并绘制
        MeshData meshData = buffer.build();
        if (meshData != null) {
            BufferUploader.drawWithShader(meshData);
        }
        
        // 恢复状态
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        
        poseStack.popPose();
    }
    
    /**
     * 生成少量预警粒子效果(仅作为补充)
     */
    private static void spawnWarningParticles(LivingEntity entity, float progress) {
        var level = entity.level();
        
        // 只在非常接近红色时生成极少量粒子
        if (progress < 0.9f) return;
        
        // 生成2-3个粒子作为点缀
        for (int i = 0; i < 3; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * 0.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            level.addParticle(
                net.minecraft.core.particles.ParticleTypes.CRIT,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.05, 0.0
            );
        }
    }
}
