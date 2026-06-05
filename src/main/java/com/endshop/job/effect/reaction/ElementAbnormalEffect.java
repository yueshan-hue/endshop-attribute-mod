package com.endshop.job.effect.reaction;

import com.endshop.job.combat.element.ElementReactionType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 元素异常效果基类
 * 跨元素反应时触发，造成持续伤害和特殊效果
 */
public class ElementAbnormalEffect extends MobEffect {
    
    private final ElementReactionType reactionType;
    
    public ElementAbnormalEffect(ElementReactionType reactionType) {
        super(MobEffectCategory.HARMFUL, 0xFF6347);
        this.reactionType = reactionType;
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 每20tick(1秒)造成伤害
        if (entity.tickCount % 20 == 0) {
            float damage = 2.0f + amplifier * 1.0f;
            float finalDamage = damage * reactionType.getDamageMultiplier();
            
            entity.hurt(entity.damageSources().magic(), finalDamage);
            
            // 播放音效
            if (entity.tickCount % 40 == 0) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.5f, 1.0f);
            }
            
            // 生成粒子
            spawnAbnormalParticles(level, entity);
        }
        
        return true;
    }
    
    /**
     * 生成异常效果粒子
     */
    private void spawnAbnormalParticles(Level level, LivingEntity entity) {
        for (int i = 0; i < 5; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            var particleType = getParticleType();
            level.addParticle(
                particleType,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.05, 0.0
            );
        }
    }
    
    /**
     * 根据反应类型获取粒子类型
     */
    private net.minecraft.core.particles.ParticleOptions getParticleType() {
        return switch (reactionType) {
            case COMBUSTION -> net.minecraft.core.particles.ParticleTypes.FLAME;
            case CONDUCTION -> net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK;
            case FREEZE -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;
            case CORROSION -> net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER;
            default -> net.minecraft.core.particles.ParticleTypes.FLAME;
        };
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
