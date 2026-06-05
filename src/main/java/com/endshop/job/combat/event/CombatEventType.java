package com.endshop.job.combat.event;

/**
 * 战斗事件类型枚举
 * 包含所有战斗相关的事件类型
 */
public enum CombatEventType {
    // ===== 攻击相关 =====
    ATTACK_HIT,              // 攻击命中
    HEAVY_ATTACK,            // 重攻击
    COMBO_COMPLETE,           // 连击完成
    COMBO_STEP,              // 连击步数
    
    // ===== 闪避相关 =====
    PERFECT_DODGE,           // 完美闪避
    DODGE,                   // 普通闪避
    
    // ===== 防御相关 =====
    PARRY_SUCCESS,           // 弹反成功
    PARRY_FAIL,              // 弹反失败
    
    // ===== 反击相关 =====
    COUNTER_ATTACK,          // 反击
    
    // ===== 处决相关 =====
    EXECUTION,               // 处决
    
    // ===== 元素相关 =====
    ELEMENTAL_REACTION,      // 元素反应
    
    // ===== 弱点相关 =====
    WEAK_POINT_HIT,          // 弱点命中
    
    // ===== 终极技能 =====
    ULTIMATE_ACTIVATED,      // 终极技能激活
    
    // ===== 节奏相关 =====
    RHYTHM_MAINTAINED,       // 节奏保持
    RHYTHM_BROKEN,           // 节奏断裂
    
    // ===== 失衡相关 =====
    IMBALANCE_TRIGGERED,     // 失衡触发
    ARMOR_BREAK,             // 护甲破碎
    
    // ===== 战斗开始/结束 =====
    COMBAT_START,            // 战斗开始
    COMBAT_END;              // 战斗结束
    
    /**
     * 获取事件描述
     */
    public String getDescription() {
        return switch (this) {
            case ATTACK_HIT -> "攻击命中";
            case HEAVY_ATTACK -> "重攻击";
            case COMBO_COMPLETE -> "连击完成";
            case COMBO_STEP -> "连击步数";
            case PERFECT_DODGE -> "完美闪避";
            case DODGE -> "闪避";
            case PARRY_SUCCESS -> "弹反成功";
            case PARRY_FAIL -> "弹反失败";
            case COUNTER_ATTACK -> "反击";
            case EXECUTION -> "处决";
            case ELEMENTAL_REACTION -> "元素反应";
            case WEAK_POINT_HIT -> "弱点命中";
            case ULTIMATE_ACTIVATED -> "终极技能激活";
            case RHYTHM_MAINTAINED -> "节奏保持";
            case RHYTHM_BROKEN -> "节奏断裂";
            case IMBALANCE_TRIGGERED -> "失衡触发";
            case ARMOR_BREAK -> "护甲破碎";
            case COMBAT_START -> "战斗开始";
            case COMBAT_END -> "战斗结束";
        };
    }
    
    /**
     * 获取事件分数（用于评分系统）
     */
    public int getScoreValue() {
        return switch (this) {
            case ATTACK_HIT -> 10;
            case HEAVY_ATTACK -> 15;
            case PERFECT_DODGE -> 25;
            case DODGE -> 5;
            case PARRY_SUCCESS -> 30;
            case COUNTER_ATTACK -> 20;
            case EXECUTION -> 50;
            case ELEMENTAL_REACTION -> 15;
            case WEAK_POINT_HIT -> 20;
            case ULTIMATE_ACTIVATED -> 100;
            case RHYTHM_MAINTAINED -> 5;
            default -> 0;
        };
    }
    
    /**
     * 是否是正面事件（影响评分）
     */
    public boolean isPositive() {
        return switch (this) {
            case PARRY_FAIL, RHYTHM_BROKEN, IMBALANCE_TRIGGERED -> false;
            default -> true;
        };
    }
}
