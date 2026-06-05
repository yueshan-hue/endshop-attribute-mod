package com.endshop.job.combat.rhythm;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * 战斗节奏系统 - 检测攻击节奏并给予奖励
 * 维持节奏可获得额外伤害加成，节奏断裂则重置
 */
public class CombatRhythmSystem {
    
    // ===== 节奏参数 =====
    private int lastAttackTick = 0;
    private int attackCount = 0;
    private boolean rhythmActive = false;
    private float rhythmMultiplier = 1.0f;
    
    // ===== 节奏检测参数 =====
    // 最佳攻击间隔（tick）- 假设每秒2次攻击 = 10 ticks per attack
    private static final int OPTIMAL_INTERVAL_TICKS = 10;
    // 可接受范围（最佳间隔的百分比）
    private static final float RHYTHM_WINDOW_MIN = 0.8f; // 80%
    private static final float RHYTHM_WINDOW_MAX = 1.2f; // 120%
    // 节奏断裂阈值（tick）- 3秒无攻击
    private static final int RHYTHM_BREAK_THRESHOLD = 60; // 3秒 = 60 ticks
    
    // ===== 节奏加成 =====
    private static final float RHYTHM_BONUS_MULTIPLIER = 0.10f; // 10% extra damage
    private static final float MAX_RHYTHM_MULTIPLIER = 1.5f; // 最多50%加成
    
    public CombatRhythmSystem() {}
    
    /**
     * 记录攻击（更新节奏状态）
     * @param currentTick 当前tick
     */
    public void recordAttack(int currentTick) {
        if (lastAttackTick == 0) {
            // 第一次攻击
            lastAttackTick = currentTick;
            attackCount = 1;
            rhythmActive = false;
            rhythmMultiplier = 1.0f;
            return;
        }
        
        int interval = currentTick - lastAttackTick;
        lastAttackTick = currentTick;
        attackCount++;
        
        // 检查是否在节奏窗口内
        int minWindow = (int)(OPTIMAL_INTERVAL_TICKS * RHYTHM_WINDOW_MIN);
        int maxWindow = (int)(OPTIMAL_INTERVAL_TICKS * RHYTHM_WINDOW_MAX);
        
        if (interval >= minWindow && interval <= maxWindow) {
            // 命中节奏窗口
            if (!rhythmActive) {
                rhythmActive = true;
                rhythmMultiplier = 1.0f;
            }
            
            // 增加节奏加成（每3次节奏攻击增加10%）
            int rhythmStacks = attackCount / 3;
            rhythmMultiplier = Math.min(1.0f + rhythmStacks * RHYTHM_BONUS_MULTIPLIER, MAX_RHYTHM_MULTIPLIER);
            
            EndshopJob.LOGGER.debug("[战斗节奏] 节奏命中！攻击#{}/间隔{}tick，加成: {}x", 
                attackCount, interval, rhythmMultiplier);
        } else {
            // 超出节奏窗口，但不断裂
            if (rhythmActive && interval <= RHYTHM_BREAK_THRESHOLD) {
                // 节奏变弱
                rhythmMultiplier = Math.max(1.0f, rhythmMultiplier - 0.05f);
                EndshopJob.LOGGER.debug("[战斗节奏] 节奏偏离，加成降至: {}x", rhythmMultiplier);
            }
        }
    }
    
    /**
     * 每tick更新（检查节奏断裂）
     * @param currentTick 当前tick
     */
    public void tick(int currentTick) {
        if (lastAttackTick == 0) {
            return;
        }
        
        int timeSinceLastAttack = currentTick - lastAttackTick;
        
        // 检查是否超过断裂阈值
        if (timeSinceLastAttack > RHYTHM_BREAK_THRESHOLD && rhythmActive) {
            breakRhythm();
        }
    }
    
    /**
     * 打破节奏
     */
    public void breakRhythm() {
        if (rhythmActive) {
            EndshopJob.LOGGER.debug("[战斗节奏] 节奏断裂！攻击数: {}", attackCount);
        }
        rhythmActive = false;
        rhythmMultiplier = 1.0f;
        attackCount = 0;
    }
    
    /**
     * 节奏是否激活
     */
    public boolean isRhythmActive() {
        return rhythmActive;
    }
    
    /**
     * 获取节奏加成倍率
     */
    public float getRhythmMultiplier() {
        return rhythmMultiplier;
    }
    
    /**
     * 获取攻击次数
     */
    public int getAttackCount() {
        return attackCount;
    }
    
    /**
     * 获取上次攻击距今的时间
     */
    public int getTimeSinceLastAttack(int currentTick) {
        if (lastAttackTick == 0) {
            return Integer.MAX_VALUE;
        }
        return currentTick - lastAttackTick;
    }
    
    /**
     * 重置节奏系统
     */
    public void reset() {
        lastAttackTick = 0;
        attackCount = 0;
        rhythmActive = false;
        rhythmMultiplier = 1.0f;
    }
    
    // ===== NBT序列化 =====
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("lastAttackTick", lastAttackTick);
        tag.putInt("attackCount", attackCount);
        tag.putBoolean("rhythmActive", rhythmActive);
        tag.putFloat("rhythmMultiplier", rhythmMultiplier);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        lastAttackTick = tag.getInt("lastAttackTick");
        attackCount = tag.getInt("attackCount");
        rhythmActive = tag.getBoolean("rhythmActive");
        rhythmMultiplier = tag.getFloat("rhythmMultiplier");
    }
    
    /**
     * 节奏类型
     */
    public enum RhythmType {
        NONE("无节奏", 1.0f),
        BUILDING("积累中", 1.0f),
        ACTIVE("节奏激活", 1.10f),
        STRONG("强节奏", 1.20f),
        PERFECT("完美节奏", 1.30f);
        
        public final String name;
        public final float multiplier;
        
        RhythmType(String name, float multiplier) {
            this.name = name;
            this.multiplier = multiplier;
        }
    }
    
    /**
     * 获取当前节奏状态描述
     */
    public RhythmType getRhythmType() {
        if (!rhythmActive) {
            return RhythmType.NONE;
        }
        if (rhythmMultiplier >= 1.30f) {
            return RhythmType.PERFECT;
        } else if (rhythmMultiplier >= 1.20f) {
            return RhythmType.STRONG;
        } else if (rhythmMultiplier >= 1.10f) {
            return RhythmType.ACTIVE;
        } else {
            return RhythmType.BUILDING;
        }
    }
}
