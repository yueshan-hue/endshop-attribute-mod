package com.endshop.job.effect.reaction;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 燃烧异常效果
 * 由灼燃+电磁反应触发
 * 造成持续火焰伤害，并有概率引燃周围实体
 */
public class CombustionEffect extends MobEffect {
    
    public CombustionEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF8C00); // 深橙色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 每20tick(1秒)造成伤害
        if (entity.tickCount % 20 == 0) {
            float damage = 3.0f + amplifier * 1.5f;
            entity.hurt(entity.damageSources().onFire(), damage);
            
            // 播放燃烧音效
            if (entity.tickCount % 40 == 0) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.6f, 1.0f + amplifier * 0.1f);
            }
            
            // 生成火焰粒子
            spawnCombustionParticles(level, entity, amplifier);
            
            // 有概率引燃周围实体（每2秒检查一次）
            if (entity.tickCount % 40 == 0 && !level.isClientSide) {
                spreadFire(level, entity, amplifier);
            }
        }
        
        return true;
    }
    
    /**
     * 生成燃烧粒子效果
     */
    private void spawnCombustionParticles(Level level, LivingEntity entity, int amplifier) {
        int particleCount = 8 + amplifier * 2;
        
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.2;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.2;
            
            level.addParticle(
                ParticleTypes.FLAME,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.08, 0.0
            );
        }
        
        // 添加烟雾粒子
        if (level.random.nextFloat() < 0.3f) {
            level.addParticle(
                ParticleTypes.LARGE_SMOKE,
                entity.getX() + (level.random.nextDouble() - 0.5) * 0.8,
                entity.getY() + entity.getBbHeight(),
                entity.getZ() + (level.random.nextDouble() - 0.5) * 0.8,
                0.0, 0.15, 0.0
            );
        }
    }
    
    /**
     * 引燃周围实体
     */
    private void spreadFire(Level level, LivingEntity entity, int amplifier) {
        double radius = 3.0 + amplifier * 0.5;
        
        level.getEntitiesOfClass(LivingEntity.class, 
            entity.getBoundingBox().inflate(radius),
            e -> e != entity && e.isAlive()
        ).forEach(target -> {
            // 30%概率引燃
            if (level.random.nextFloat() < 0.3f) {
                target.setRemainingFireTicks((3 + amplifier) * 20); // 转换为tick
            }
        });
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
