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
 * 元素爆发效果基类
 * 同元素叠加时触发，造成瞬间高额伤害
 */
public class ElementBurstEffect extends MobEffect {
    
    private final ElementReactionType reactionType;
    
    public ElementBurstEffect(ElementReactionType reactionType) {
        super(MobEffectCategory.HARMFUL, 0xFF4500);
        this.reactionType = reactionType;
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 只在第一tick执行视觉效果（伤害已由SpellDamageManager处理）
        if (entity.tickCount % 20 == 0) {
            // 播放音效
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f + amplifier * 0.1f);
            
            // 生成粒子效果
            spawnBurstParticles(level, entity, amplifier);
        }
        
        return true;
    }
    
    /**
     * 生成爆发粒子效果
     */
    private void spawnBurstParticles(Level level, LivingEntity entity, int amplifier) {
        int particleCount = 30 + amplifier * 10;
        
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.5;
            double offsetY = level.random.nextDouble() * 1.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.5;
            
            level.addParticle(
                ParticleTypes.EXPLOSION,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.1, 0.0
            );
        }
        
        // 添加彩色粒子（根据反应类型）
        for (int i = 0; i < 20; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = level.random.nextDouble() * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                ParticleTypes.FLAME,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.05, 0.0
            );
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 只在开始时执行
        return duration > 0 && duration <= 20;
    }
}
