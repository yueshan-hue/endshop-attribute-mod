package com.endshop.job.combat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 倒地系统 - 管理破防、倒地和击倒效果
 * @deprecated 倒地效果已由 {@link BreakDefenseManager} 统一管理。
 *             此系统无调用方，处于废弃状态，将在后续版本中移除。
 */
@Deprecated
public class KnockdownSystem {
    
    // 最大破防层数
    private static final int MAX_BREAK_DEFENSE = 4;
    // 弱小敌人的最大生命值阈值（用于判断是否击倒）
    private static final float WEAK_ENEMY_MAX_HEALTH = 50.0F;
    // 击倒持续时间（tick），4秒
    private static final int KNOCKDOWN_DURATION = 80;
    
    private int breakDefenseStacks = 0; // 破防层数
    private boolean isKnockedDown = false; // 是否处于击倒状态
    private int knockdownTimer = 0; // 击倒计时器
    
    /**
     * 尝试触发倒地
     * @param attacker 攻击者
     * @param target 目标
     * @param isForceKnockdown 是否为强制倒地
     * @param currentTick 当前tick
     * @return 是否成功触发倒地
     */
    public boolean attemptKnockdown(LivingEntity attacker, LivingEntity target, 
                                     boolean isForceKnockdown, int currentTick) {
        // 如果是强制倒地，直接触发
        if (isForceKnockdown) {
            return triggerKnockdown(attacker, target, currentTick);
        }
        
        // 普通倒地需要先破防
        if (breakDefenseStacks > 0) {
            // 已经破防，可以触发倒地
            return triggerKnockdown(attacker, target, currentTick);
        }
        
        // 未破防，只添加一层破防
        addBreakDefense();
        return false;
    }
    
    /**
     * 触发倒地效果
     */
    private boolean triggerKnockdown(LivingEntity attacker, LivingEntity target, int currentTick) {
        // 叠加一层破防（最多4层）
        addBreakDefense();
        
        // 造成物理伤害
        float damage = 5.0F + breakDefenseStacks * 2.0F; // 每层破防增加2点伤害
        target.hurt(target.damageSources().mobAttack(attacker), damage);
        
        // 检查是否为弱小敌人，如果是则击倒
        if (isWeakEnemy(target)) {
            startKnockdown(target);
        } else {
            // 非弱小敌人，施加击退速度并短暂硬直
            applyKnockbackVelocity(target);
        }
        
        return true;
    }
    
    /**
     * 添加破防层数
     */
    public void addBreakDefense() {
        if (breakDefenseStacks < MAX_BREAK_DEFENSE) {
            breakDefenseStacks++;
        }
    }
    
    /**
     * 获取破防层数
     */
    public int getBreakDefenseStacks() {
        return breakDefenseStacks;
    }
    
    /**
     * 清除破防状态
     */
    public void clearBreakDefense() {
        breakDefenseStacks = 0;
    }
    
    /**
     * 开始击倒
     */
    private void startKnockdown(LivingEntity entity) {
        isKnockedDown = true;
        knockdownTimer = KNOCKDOWN_DURATION;
        
        // 设置向下的初始速度，使实体趴在地上
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x * 0.1, -0.1, motion.z * 0.1);
        
        // 播放音效
        if (!entity.level().isClientSide) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                entity.getSoundSource(), 0.8F, 0.8F);
        }
    }
    
    /**
     * 应用击退速度（非弱小敌人）
     */
    private void applyKnockbackVelocity(LivingEntity entity) {
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(
            motion.x * 0.5,
            0.2,  // 轻微向上
            motion.z * 0.5
        );
        
        // 施加短暂的移动减速效果
        if (!entity.level().isClientSide) {
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                40,  // 2秒
                2,   // 等级2
                false,
                false
            ));
        }
    }
    
    /**
     * 判断是否为弱小敌人
     */
    private boolean isWeakEnemy(LivingEntity entity) {
        return entity.getMaxHealth() <= WEAK_ENEMY_MAX_HEALTH;
    }
    
    /**
     * 更新击倒状态（每tick调用）
     */
    public void tick(LivingEntity entity, int currentTick) {
        if (isKnockedDown) {
            knockdownTimer--;
            
            // 保持击倒状态
            if (knockdownTimer > 0) {
                // 禁止移动和AI
                if (entity instanceof net.minecraft.world.entity.Mob mob) {
                    mob.setNoAi(true);
                }
                
                // 保持趴在地上的姿态
                Vec3 motion = entity.getDeltaMovement();
                entity.setDeltaMovement(motion.x * 0.5, -0.05, motion.z * 0.5);
                
                // 降低高度，模拟趴在地上
                if (entity.onGround()) {
                    entity.setPos(entity.getX(), entity.getY() - 0.3, entity.getZ());
                }
            } else {
                // 击倒结束
                endKnockdown(entity);
            }
        }
    }
    
    /**
     * 结束击倒
     */
    private void endKnockdown(LivingEntity entity) {
        isKnockedDown = false;
        knockdownTimer = 0;
        
        // 恢复AI
        if (entity instanceof net.minecraft.world.entity.Mob mob) {
            mob.setNoAi(false);
        }
        
        // 恢复正常高度
        if (entity.onGround()) {
            entity.setPos(entity.getX(), entity.getY() + 0.3, entity.getZ());
        }
    }
    
    /**
     * 是否处于击倒状态
     */
    public boolean isKnockedDown() {
        return isKnockedDown;
    }
    
    /**
     * 获取击倒剩余时间
     */
    public int getKnockdownRemainingTime() {
        return knockdownTimer;
    }
    
    /**
     * 重置倒地系统
     */
    public void reset() {
        breakDefenseStacks = 0;
        isKnockedDown = false;
        knockdownTimer = 0;
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.putInt("BreakDefenseStacks", breakDefenseStacks);
        tag.putBoolean("IsKnockedDown", isKnockedDown);
        tag.putInt("KnockdownTimer", knockdownTimer);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        breakDefenseStacks = tag.getInt("BreakDefenseStacks");
        isKnockedDown = tag.getBoolean("IsKnockedDown");
        knockdownTimer = tag.getInt("KnockdownTimer");
    }
}
