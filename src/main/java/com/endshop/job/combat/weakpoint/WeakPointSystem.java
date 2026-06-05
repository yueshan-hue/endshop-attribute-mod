package com.endshop.job.combat.weakpoint;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 弱点系统 - 管理敌人的弱点状态
 * 当敌人失衡或护甲破碎时自动暴露弱点
 * 命中弱点造成2倍伤害并增加额外失衡
 */
public class WeakPointSystem {
    
    private static final WeakPointSystem INSTANCE = new WeakPointSystem();
    
    // 弱点暴露时间（tick）- 5秒
    private static final int EXPOSURE_DURATION = 100;
    
    // 弱点命中额外失衡值
    private static final int WEAK_POINT_IMBALANCE = 15;
    
    // 弱点命中伤害倍率
    private static final float WEAK_POINT_DAMAGE_MULTIPLIER = 2.0f;
    
    // 弱点暴露状态 <目标UUID, 暴露剩余时间>
    private final Map<UUID, Integer> exposedWeakPoints = new HashMap<>();
    
    private WeakPointSystem() {}
    
    public static WeakPointSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * 每tick更新（处理弱点恢复）
     * @param currentTick 当前tick
     */
    public void tick(int currentTick) {
        // 更新弱点暴露时间
        exposedWeakPoints.entrySet().removeIf(entry -> {
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                EndshopJob.LOGGER.debug("[弱点系统] {} 的弱点已隐藏", entry.getKey());
                return true;
            }
            entry.setValue(remaining);
            return false;
        });
    }
    
    /**
     * 暴露弱点（当敌人失衡或护甲破碎时调用）
     * @param target 目标实体
     */
    public void exposeWeakPoint(LivingEntity target) {
        if (target == null) return;
        
        exposedWeakPoints.put(target.getUUID(), EXPOSURE_DURATION);
        EndshopJob.LOGGER.debug("[弱点系统] {} 的弱点已暴露，持续 {} ticks", 
            target.getName().getString(), EXPOSURE_DURATION);
    }
    
    /**
     * 隐藏弱点
     * @param target 目标实体
     */
    public void hideWeakPoint(LivingEntity target) {
        if (target == null) return;
        
        exposedWeakPoints.remove(target.getUUID());
        EndshopJob.LOGGER.debug("[弱点系统] {} 的弱点已隐藏", target.getName().getString());
    }
    
    /**
     * 检查弱点是否暴露
     * @param target 目标实体
     * @return 是否暴露
     */
    public boolean isExposed(LivingEntity target) {
        if (target == null) return false;
        return exposedWeakPoints.containsKey(target.getUUID());
    }
    
    /**
     * 获取弱点命中伤害倍率
     * @return 弱点命中倍率
     */
    public float getWeakPointHitMultiplier() {
        return WEAK_POINT_DAMAGE_MULTIPLIER;
    }
    
    /**
     * 获取弱点暴露剩余时间
     * @param target 目标实体
     * @return 剩余tick数，如果未暴露返回0
     */
    public int getExposureRemaining(LivingEntity target) {
        if (target == null) return 0;
        return exposedWeakPoints.getOrDefault(target.getUUID(), 0);
    }
    
    /**
     * 检查并处理弱点命中
     * @param attacker 攻击者
     * @param target 目标实体
     * @param currentTick 当前tick
     * @return 弱点命中结果
     */
    public WeakPointHitResult checkWeakPointHit(LivingEntity attacker, LivingEntity target, int currentTick) {
        if (target == null) {
            return new WeakPointHitResult(false, 1.0f, 0);
        }
        
        boolean isExposed = isExposed(target);
        
        if (isExposed) {
            // 弱点命中！
            int imbalanceToAdd = WEAK_POINT_IMBALANCE;
            float damageMultiplier = WEAK_POINT_DAMAGE_MULTIPLIER;
            
            EndshopJob.LOGGER.debug("[弱点系统] {} 命中 {} 的弱点！伤害倍率: {}x, 失衡: {}", 
                attacker.getName().getString(), target.getName().getString(), 
                damageMultiplier, imbalanceToAdd);
            
            return new WeakPointHitResult(true, damageMultiplier, imbalanceToAdd);
        }
        
        return new WeakPointHitResult(false, 1.0f, 0);
    }
    
    /**
     * 自动暴露弱点（基于敌人状态）
     * @param target 目标实体
     * @param isImbalanced 是否失衡
     * @param isArmorBroken 是否护甲破碎
     */
    public void autoExposeIfNeeded(LivingEntity target, boolean isImbalanced, boolean isArmorBroken) {
        if (target == null || isExposed(target)) return;
        
        if (isImbalanced || isArmorBroken) {
            exposeWeakPoint(target);
        }
    }
    
    /**
     * 清除所有弱点暴露状态
     */
    public void clear() {
        exposedWeakPoints.clear();
    }
    
    // ===== NBT序列化 =====
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        
        // 保存暴露状态的实体ID（不保存UUID，只保存数量用于调试）
        tag.putInt("exposedCount", exposedWeakPoints.size());
        
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        // 弱点暴露状态是临时状态，不需要持久化
        exposedWeakPoints.clear();
    }
    
    /**
     * 弱点命中结果
     */
    public static class WeakPointHitResult {
        public final boolean hitWeakPoint;
        public final float damageMultiplier;
        public final int imbalanceToAdd;
        
        public WeakPointHitResult(boolean hitWeakPoint, float damageMultiplier, int imbalanceToAdd) {
            this.hitWeakPoint = hitWeakPoint;
            this.damageMultiplier = damageMultiplier;
            this.imbalanceToAdd = imbalanceToAdd;
        }
    }
    
    /**
     * 获取弱点暴露状态描述
     */
    public String getStatusDescription(LivingEntity target) {
        if (target == null) return "Unknown";
        if (isExposed(target)) {
            return "弱点暴露 (" + getExposureRemaining(target) + " ticks)";
        }
        return "弱点隐藏";
    }
}
