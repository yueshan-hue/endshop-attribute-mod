package com.endshop.job.effect.reaction;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 导电异常效果
 * 由电磁+寒冷反应触发
 * 造成持续电击伤害，并有概率连锁到附近实体
 */
public class ConductionEffect extends MobEffect {
    
    public ConductionEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFD700); // 金色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 每10tick(0.5秒)造成伤害（导电频率更高）
        if (entity.tickCount % 10 == 0) {
            float damage = 2.0f + amplifier * 1.0f;
            entity.hurt(entity.damageSources().lightningBolt(), damage);
            
            // 播放电击音效
            if (entity.tickCount % 20 == 0) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.4f, 1.5f + amplifier * 0.1f);
            }
            
            // 生成电火花粒子
            spawnConductionParticles(level, entity, amplifier);
            
            // 有概率连锁到附近实体（每1秒检查一次）
            if (entity.tickCount % 20 == 0 && !level.isClientSide) {
                chainLightning(level, entity, amplifier);
            }
        }
        
        return true;
    }
    
    /**
     * 生成导电路径粒子效果
     */
    private void spawnConductionParticles(Level level, LivingEntity entity, int amplifier) {
        int particleCount = 6 + amplifier * 2;
        
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            // 电火花粒子
            level.addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                (level.random.nextDouble() - 0.5) * 0.3,
                level.random.nextDouble() * 0.2,
                (level.random.nextDouble() - 0.5) * 0.3
            );
        }
        
        // 添加闪电粒子
        if (level.random.nextFloat() < 0.4f) {
            level.addParticle(
                ParticleTypes.WITCH,
                entity.getX() + (level.random.nextDouble() - 0.5) * 0.6,
                entity.getY() + entity.getBbHeight() * 0.5,
                entity.getZ() + (level.random.nextDouble() - 0.5) * 0.6,
                0.0, 0.1, 0.0
            );
        }
    }
    
    /**
     * 连锁闪电到附近实体
     */
    private void chainLightning(Level level, LivingEntity entity, int amplifier) {
        double radius = 4.0 + amplifier * 0.8;
        
        var nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, 
            entity.getBoundingBox().inflate(radius),
            e -> e != entity && e.isAlive()
        );
        
        // 最多连锁3个目标
        int chainCount = Math.min(3, nearbyEntities.size());
        int chained = 0;
        
        for (LivingEntity target : nearbyEntities) {
            if (chained >= chainCount) break;
            
            // 40%概率连锁
            if (level.random.nextFloat() < 0.4f) {
                // 对连锁目标造成较低伤害
                float chainDamage = (1.5f + amplifier * 0.8f) * 0.6f;
                target.hurt(target.damageSources().lightningBolt(), chainDamage);
                
                // 在两个实体之间生成闪电路径粒子
                spawnLightningPath(level, entity, target);
                
                chained++;
            }
        }
    }
    
    /**
     * 在两个实体之间生成闪电路径
     */
    private void spawnLightningPath(Level level, LivingEntity from, LivingEntity to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        
        int steps = (int) (distance * 3); // 每格3个粒子
        
        for (int i = 0; i < steps; i++) {
            double t = (double) i / steps;
            double x = from.getX() + dx * t + (level.random.nextDouble() - 0.5) * 0.3;
            double y = from.getY() + dy * t + (level.random.nextDouble() - 0.5) * 0.3;
            double z = from.getZ() + dz * t + (level.random.nextDouble() - 0.5) * 0.3;
            
            level.addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                x, y, z,
                0.0, 0.0, 0.0
            );
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
