package com.endshop.job.effect.reaction;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * 冻结异常效果
 * 由寒冷+灼燃反应触发
 * 造成持续冰霜伤害，并附加移动减速和攻击减速
 * 特殊机制：碎冰 - 对冻结目标施加高额物理伤害时，消耗冻结效果造成额外爆发伤害
 */
public class FreezeEffect extends MobEffect {
    
    public FreezeEffect() {
        super(MobEffectCategory.HARMFUL, 0x00FFFF); // 青色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        
        // 每20tick(1秒)造成伤害
        if (entity.tickCount % 20 == 0) {
            float damage = 2.5f + amplifier * 1.2f;
            entity.hurt(entity.damageSources().freeze(), damage);
            
            // 播放冰冻音效
            if (entity.tickCount % 40 == 0) {
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.3f, 0.8f + amplifier * 0.1f);
            }
            
            // 生成冰霜粒子
            spawnFreezeParticles(level, entity, amplifier);
            
            // 添加缓慢效果（移动减速）
            if (entity.tickCount % 40 == 0) {
                entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    50, // 2.5秒
                    2 + amplifier, // 等级3+
                    false,
                    false
                ));
                
                // 添加挖掘疲劳（攻击减速）
                entity.addEffect(new MobEffectInstance(
                    MobEffects.DIG_SLOWDOWN,
                    50,
                    1 + amplifier,
                    false,
                    false
                ));
            }
        }
        
        return true;
    }
    
    /**
     * 生成冻结粒子效果
     */
    private void spawnFreezeParticles(Level level, LivingEntity entity, int amplifier) {
        int particleCount = 10 + amplifier * 3;
        
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            level.addParticle(
                ParticleTypes.SNOWFLAKE,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.05, 0.0
            );
        }
        
        // 添加冰晶粒子
        if (level.random.nextFloat() < 0.4f) {
            level.addParticle(
                ParticleTypes.ITEM_SNOWBALL,
                entity.getX() + (level.random.nextDouble() - 0.5) * 0.8,
                entity.getY() + entity.getBbHeight() * 0.5,
                entity.getZ() + (level.random.nextDouble() - 0.5) * 0.8,
                0.0, 0.1, 0.0
            );
        }
    }
    
    /**
     * 碎冰机制：对冻结目标造成高额物理伤害时触发
     * 消耗冻结效果，造成额外的冰霜爆发伤害
     * 
     * @param entity 被冻结的目标
     * @param attacker 攻击者
     * @param baseDamage 基础物理伤害
     * @return 碎冰造成的额外伤害
     */
    public static float shatterIce(LivingEntity entity, LivingEntity attacker, float baseDamage) {
        // 检查是否有冻结效果
        if (!entity.hasEffect(com.endshop.job.effect.ModEffects.FREEZE)) {
            return 0;
        }
        
        // 只有当物理伤害超过阈值时才触发碎冰（至少10点伤害）
        if (baseDamage < 10.0f) {
            return 0;
        }
        
        Level level = entity.level();
        int freezeAmplifier = entity.getEffect(com.endshop.job.effect.ModEffects.FREEZE).getAmplifier();
        
        // 计算碎冰伤害（基于基础伤害和冻结等级）
        float shatterDamage = baseDamage * 0.5f + freezeAmplifier * 5.0f;
        
        // 移除冻结效果
        entity.removeEffect(com.endshop.job.effect.ModEffects.FREEZE);
        
        // 播放碎冰音效
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.2f);
        
        // 生成大量碎冰粒子
        spawnShatterParticles(level, entity);
        
        // 应用碎冰伤害
        entity.hurt(entity.damageSources().freeze(), shatterDamage);
        
        return shatterDamage;
    }
    
    /**
     * 生成碎冰爆发粒子
     */
    private static void spawnShatterParticles(Level level, LivingEntity entity) {
        // 爆炸粒子
        for (int i = 0; i < 30; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = level.random.nextDouble() * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                ParticleTypes.EXPLOSION,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                offsetX * 0.1,
                offsetY * 0.1,
                offsetZ * 0.1
            );
        }
        
        // 冰晶碎片
        for (int i = 0; i < 20; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.5;
            double offsetY = level.random.nextDouble() * 1.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.5;
            
            level.addParticle(
                ParticleTypes.ITEM_SNOWBALL,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                offsetX * 0.2,
                offsetY * 0.2 + 0.3,
                offsetZ * 0.2
            );
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
