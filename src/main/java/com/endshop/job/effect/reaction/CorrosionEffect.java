package com.endshop.job.effect.reaction;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 腐蚀异常效果
 * 由自然+灼燃反应触发
 * 造成持续毒素伤害，并降低目标护甲值
 */
public class CorrosionEffect extends MobEffect {
    
    public CorrosionEffect() {
        super(MobEffectCategory.HARMFUL, 0x228B22); // 森林绿
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 每20tick(1秒)造成伤害
        if (entity.tickCount % 20 == 0) {
            float damage = 2.0f + amplifier * 1.0f;
            entity.hurt(entity.damageSources().magic(), damage);
            
            // 播放腐蚀音效
            if (entity.tickCount % 40 == 0) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.SLIME_ATTACK, SoundSource.PLAYERS, 0.5f, 0.7f + amplifier * 0.1f);
            }
            
            // 生成腐蚀粒子
            spawnCorrosionParticles(level, entity, amplifier);
            
            // 降低护甲值（每2秒检查一次）
            if (entity.tickCount % 40 == 0 && !level.isClientSide) {
                reduceArmor(entity, amplifier);
            }
        }
        
        return true;
    }
    
    /**
     * 生成腐蚀粒子效果
     */
    private void spawnCorrosionParticles(Level level, LivingEntity entity, int amplifier) {
        int particleCount = 8 + amplifier * 2;
        
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            // 绿色气泡粒子
            level.addParticle(
                ParticleTypes.HAPPY_VILLAGER,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.08, 0.0
            );
        }
        
        // 添加毒液滴落粒子
        if (level.random.nextFloat() < 0.3f) {
            level.addParticle(
                ParticleTypes.DRIPPING_DRIPSTONE_WATER,
                entity.getX() + (level.random.nextDouble() - 0.5) * 0.6,
                entity.getY() + entity.getBbHeight(),
                entity.getZ() + (level.random.nextDouble() - 0.5) * 0.6,
                0.0, -0.1, 0.0
            );
        }
    }
    
    /**
     * 降低目标护甲值
     */
    private void reduceArmor(LivingEntity entity, int amplifier) {
        // 每等级降低1点护甲，最多降低到0
        float currentArmor = entity.getArmorValue();
        if (currentArmor > 0) {
            // 通过属性修改器临时降低护甲
            net.minecraft.resources.ResourceLocation armorReductionId = 
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    com.endshop.job.EndshopJob.MODID, "corrosion_armor_reduction");
            
            var attribute = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
            if (attribute != null) {
                // 移除旧的修改器（如果存在）
                var oldModifier = attribute.getModifier(armorReductionId);
                if (oldModifier != null) {
                    attribute.removeModifier(oldModifier);
                }
                
                // 添加新的护甲降低修改器
                double armorReduction = -(amplifier + 1);
                var modifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    armorReductionId,
                    armorReduction,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
                );
                
                attribute.addTransientModifier(modifier);
            }
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
