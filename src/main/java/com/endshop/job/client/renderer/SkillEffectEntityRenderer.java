package com.endshop.job.client.renderer;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.SkillEffectEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * 技能特效实体渲染器
 */
public class SkillEffectEntityRenderer extends EntityRenderer<SkillEffectEntity> {
    
    public SkillEffectEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    
    @Override
    public void render(SkillEffectEntity entity, float entityYaw, float partialTick, 
                      PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        
        // 根据特效类型生成不同的粒子效果
        String effectType = entity.getEffectType();
        var level = entity.level();
        
        if (level.isClientSide) {
            // 生成粒子效果
            generateEffectParticles(entity, effectType);
        }
    }
    
    /**
     * 根据特效类型生成粒子
     */
    private void generateEffectParticles(SkillEffectEntity entity, String effectType) {
        var level = entity.level();
        double x = entity.getX();
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ();
        
        // 根据类型选择不同的粒子
        net.minecraft.core.particles.ParticleOptions particleType = switch (effectType) {
            case "ice_crystal" -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;
            case "fire" -> net.minecraft.core.particles.ParticleTypes.FLAME;
            case "lightning" -> net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK;
            case "poison" -> net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER;
            default -> net.minecraft.core.particles.ParticleTypes.ENCHANT;
        };
        
        // 生成环绕粒了
        for (int i = 0; i < 8; i++) {
            double angle = (entity.tickCount + i * 45) * Math.PI / 180.0;
            double radius = 0.5;
            
            double offsetX = Math.cos(angle) * radius;
            double offsetZ = Math.sin(angle) * radius;
            double offsetY = (level.random.nextDouble() - 0.5) * 0.5;
            
            level.addParticle(
                particleType,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                0.0, 0.05, 0.0
            );
        }
    }
    
    @Override
    public ResourceLocation getTextureLocation(SkillEffectEntity entity) {
        // 返回对应特效类型的纹理
        String effectType = entity.getEffectType();
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
            "textures/entity/skill_effects/" + effectType + ".png");
    }
}
