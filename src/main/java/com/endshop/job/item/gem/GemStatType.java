package com.endshop.job.item.gem;

/**
 * 宝石词条类型
 * isPercent() == true  → value 是乘数（0.05 = +5%）
 * isPercent() == false → value 是绝对加值
 */
public enum GemStatType {
    ATTACK_DAMAGE(true, "攻击力"),
    ARMOR(false, "护甲值"),
    MAX_HEALTH(false, "最大生命值"),
    COOLDOWN_REDUCTION(true, "冷却缩减"),
    MOVE_SPEED(true, "移动速度"),
    HEALTH_REGEN(false, "生命回复"),
    CRIT_RATE(true, "暴击率"),
    CRIT_DAMAGE(true, "暴击伤害"),
    LIFE_STEAL(true, "生命偷取"),
    ALL_STATS(true, "全属性"),
    ARMOR_PENETRATION(true, "护甲穿透"),
    SKILL_DAMAGE(true, "技能伤害");

    private final boolean percent;
    private final String displayName;

    GemStatType(boolean percent, String displayName) {
        this.percent = percent;
        this.displayName = displayName;
    }

    public boolean isPercent() { return percent; }
    public String getDisplayName() { return displayName; }
}
