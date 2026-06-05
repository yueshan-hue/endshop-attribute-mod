package com.endshop.job.combat;

import net.minecraft.world.entity.LivingEntity;

/**
 * 猛击系统 - 消耗破防层数造成爆发伤害
 * @deprecated 猛击效果已由 {@link ArmorBreakSystem} 统一管理。
 *             此系统无调用方，处于废弃状态，将在后续版本中移除。
 */
@Deprecated
public class SlamSystem {
    
    // 基础猛击伤害
    private static final float BASE_SLAM_DAMAGE = 10.0F;
    // 每层破防增加的额外伤害
    private static final float DAMAGE_PER_STACK = 8.0F;
    // 最大破防层数
    private static final int MAX_BREAK_DEFENSE = 4;
    
    /**
     * 执行猛击攻击
     * @param attacker 攻击者
     * @param target 目标
     * @param breakDefenseStacks 当前破防层数
     * @return 造成的总伤害
     */
    public float performSlam(LivingEntity attacker, LivingEntity target, int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            // 没有破防层数，无法触发猛击
            return 0.0F;
        }
        
        // 计算猛击伤害：基础伤害 + 破防层数 × 每层伤害
        float totalDamage = BASE_SLAM_DAMAGE + (breakDefenseStacks * DAMAGE_PER_STACK);
        
        // 造成伤害
        target.hurt(target.damageSources().mobAttack(attacker), totalDamage);
        
        // 播放猛击音效和粒子效果
        if (!target.level().isClientSide) {
            // 播放重击音效
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_STRONG,
                target.getSoundSource(), 1.0F, 0.8F);
            
            // 生成冲击波粒子效果
            spawnSlamParticles(target);
        }
        
        return totalDamage;
    }
    
    /**
     * 生成猛击粒子效果
     */
    private void spawnSlamParticles(LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() / 2.0;
        double z = target.getZ();
        
        // 生成爆炸粒子
        for (int i = 0; i < 20; i++) {
            double offsetX = (target.level().random.nextDouble() - 0.5) * 1.5;
            double offsetY = (target.level().random.nextDouble() - 0.5) * 1.5;
            double offsetZ = (target.level().random.nextDouble() - 0.5) * 1.5;
            
            target.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.CRIT,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                0.0,
                0.0,
                0.0
            );
        }
        
        // 生成冲击波特效
        for (int i = 0; i < 10; i++) {
            double angle = (Math.PI * 2 * i) / 10;
            double radius = 1.0;
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            
            target.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                px,
                y,
                pz,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 计算猛击伤害（不实际执行）
     * @param breakDefenseStacks 破防层数
     * @return 预期伤害值
     */
    public float calculateSlamDamage(int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            return 0.0F;
        }
        return BASE_SLAM_DAMAGE + (breakDefenseStacks * DAMAGE_PER_STACK);
    }
    
    /**
     * 获取基础猛击伤害
     */
    public float getBaseDamage() {
        return BASE_SLAM_DAMAGE;
    }
    
    /**
     * 获取每层破防的额外伤害
     */
    public float getDamagePerStack() {
        return DAMAGE_PER_STACK;
    }
    
    /**
     * 获取最大破防层数
     */
    public int getMaxBreakDefense() {
        return MAX_BREAK_DEFENSE;
    }
}
