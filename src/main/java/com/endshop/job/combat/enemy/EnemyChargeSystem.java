package com.endshop.job.combat.enemy;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/**
 * 敌人蓄力与打断系统
 * 敌人蓄力时显示警示光圈（白→红），技能伤害可打断蓄力
 * 白色光圈（初期）不可打断，红色可打断
 */
public class EnemyChargeSystem {
    
    private static final int CHARGE_WARNING_TICKS = 60; // 3秒蓄力警告
    private static final int CHARGE_COMPLETE_TICKS = 100; // 5秒蓄力完成
    
    // 蓄力状态
    private boolean isCharging = false;
    private int chargeTicks = 0;
    private int maxChargeTicks = CHARGE_COMPLETE_TICKS;
    
    // 蓄力类型
    public enum ChargeType {
        ATTACK,    // 攻击蓄力
        DEFENSE,   // 防御蓄力
        SPECIAL    // 特殊技能蓄力
    }
    private ChargeType chargeType = ChargeType.ATTACK;
    
    /**
     * 开始蓄力
     */
    public void startCharge(ChargeType type, int durationTicks) {
        this.chargeType = type;
        this.maxChargeTicks = durationTicks;
        this.chargeTicks = 0;
        this.isCharging = true;
    }
    
    /**
     * 每tick更新蓄力状态
     * @return 是否蓄力完成
     */
    public boolean tick(LivingEntity entity) {
        if (!isCharging) {
            return false;
        }
        
        chargeTicks++;
        
        // 生成蓄力粒子效果
        spawnChargeParticles(entity);
        
        // 检查蓄力是否完成
        if (chargeTicks >= maxChargeTicks) {
            onChargeComplete(entity);
            return true;
        }
        
        return false;
    }
    
    /**
     * 尝试打断蓄力（技能伤害可打断）
     * @param damage 伤害值（伤害越高，打断概率越大）
     * @return 是否成功打断
     */
    public boolean tryInterrupt(float damage, LivingEntity attacker) {
        if (!isCharging) {
            return false;
        }
        
        // 白色光圈阶段（初期）不可打断
        if (!isInterruptable()) {
            return false;
        }
        
        // 计算打断概率（基于伤害值）
        float interruptChance = Math.min(0.8f, damage / 50.0f);
        
        if (Math.random() < interruptChance) {
            onChargeInterrupted(attacker);
            return true;
        }
        
        return false;
    }
    
    /**
     * 检查是否可打断（红色光圈阶段）
     */
    public boolean isInterruptable() {
        if (!isCharging) {
            return false;
        }
        
        // 超过60%蓄力后进入可打断阶段（红色光圈）
        return (float) chargeTicks / maxChargeTicks > 0.6f;
    }
    
    /**
     * 获取蓄力进度（0.0-1.0）
     */
    public float getChargeProgress() {
        if (!isCharging || maxChargeTicks <= 0) {
            return 0.0f;
        }
        return (float) chargeTicks / maxChargeTicks;
    }
    
    /**
     * 获取光圈颜色（白→红）
     * @return 0-1之间的颜色值（0=白色，1=红色）
     */
    public float getWarningColor() {
        if (!isCharging) {
            return 0.0f;
        }
        
        float progress = getChargeProgress();
        
        // 初期白色（0-0.6），后期逐渐变红（0.6-1.0）
        if (progress <= 0.6f) {
            return 0.0f;
        } else {
            return (progress - 0.6f) / 0.4f;
        }
    }
    
    /**
     * 生成蓄力粒子效果
     */
    private void spawnChargeParticles(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return;
        }
        
        Level level = entity.level();
        double x = entity.getX();
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ();
        
        // 根据蓄力阶段选择粒子类型
        if (!isInterruptable()) {
            // 白色光圈阶段
            level.addParticle(
                ParticleTypes.CLOUD,
                x + (Math.random() - 0.5) * 2.0,
                y,
                z + (Math.random() - 0.5) * 2.0,
                0.0,
                0.1,
                0.0
            );
        } else {
            // 红色光圈阶段
            level.addParticle(
                ParticleTypes.FLAME,
                x + (Math.random() - 0.5) * 2.0,
                y,
                z + (Math.random() - 0.5) * 2.0,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 蓄力完成
     */
    private void onChargeComplete(LivingEntity entity) {
        Level level = entity.level();
        
        // 播放蓄力完成音效
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0f, 1.0f);
        
        // 生成大量粒子
        for (int i = 0; i < 30; i++) {
            level.addParticle(
                ParticleTypes.EXPLOSION,
                entity.getX() + (Math.random() - 0.5) * 2.0,
                entity.getY() + entity.getBbHeight() * 0.5 + (Math.random() - 0.5) * 2.0,
                entity.getZ() + (Math.random() - 0.5) * 2.0,
                (Math.random() - 0.5) * 0.2,
                (Math.random() - 0.5) * 0.2,
                (Math.random() - 0.5) * 0.2
            );
        }
        
        // 发送提示消息（仅服务端）
        if (!level.isClientSide && entity instanceof Mob mob) {
            // 可以在这里触发蓄力完成后的特殊攻击
        }
        
        // 重置蓄力状态
        reset();
    }
    
    /**
     * 蓄力被打断
     */
    private void onChargeInterrupted(LivingEntity attacker) {
        LivingEntity entity = (LivingEntity) attacker; // 这里需要修正
        
        // 播放打断音效
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.GENERIC_HURT, SoundSource.HOSTILE, 0.8f, 1.5f);
        
        // 发送提示消息
        if (attacker instanceof net.minecraft.world.entity.player.Player player) {
            player.sendSystemMessage(
                Component.literal("§e§l⚡ 成功打断敌人蓄力！")
            );
        }
        
        // 重置蓄力状态
        reset();
    }
    
    /**
     * 重置蓄力状态
     */
    public void reset() {
        isCharging = false;
        chargeTicks = 0;
        chargeType = ChargeType.ATTACK;
    }
    
    /**
     * 检查是否正在蓄力
     */
    public boolean isCharging() {
        return isCharging;
    }
    
    /**
     * 获取当前蓄力类型
     */
    public ChargeType getChargeType() {
        return chargeType;
    }
    
    /**
     * 获取剩余蓄力时间（tick）
     */
    public int getRemainingChargeTicks() {
        if (!isCharging) {
            return 0;
        }
        return maxChargeTicks - chargeTicks;
    }
}
