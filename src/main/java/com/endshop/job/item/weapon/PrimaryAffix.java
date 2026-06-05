package com.endshop.job.item.weapon;

/**
 * 主词条 - 武器基础属性加成（固定值，不随机）
 *
 * <p>与副词条（AttributeAffix）的区别：
 * <ul>
 *   <li>主词条：固定值加成，所有同ID武器都相同（如"武器伤害+10%"）</li>
 *   <li>副词条：随机值范围，每把武器实际值不同（如"暴击率3%~6%"）</li>
 * </ul>
 */
public class PrimaryAffix {

    /** 主词条类型 */
    public enum Type {
        /** 武器伤害百分比加成 */
        WEAPON_DAMAGE_BONUS("武器伤害加成", "weapon_damage_bonus"),
        /** 元素伤害加成 */
        ELEMENTAL_DAMAGE("元素伤害", "elemental_damage"),
        /** 生命偷取 */
        LIFE_STEAL("生命偷取", "life_steal"),
        /** 技能冷却缩减 */
        COOLDOWN_REDUCTION("冷却缩减", "cooldown_reduction"),
        /** 技能伤害加成 */
        SKILL_DAMAGE_BONUS("技能伤害加成", "skill_damage_bonus"),
        /** 特殊效果 */
        SPECIAL_EFFECT("特殊效果", "special_effect");

        private final String displayName;
        private final String id;

        Type(String displayName, String id) {
            this.displayName = displayName;
            this.id = id;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getId() {
            return id;
        }
    }

    private final Type type;
    private final double value;
    private final String description;

    public PrimaryAffix(Type type, double value) {
        this(type, value, type.getDisplayName() + " +" + formatValue(value));
    }

    public PrimaryAffix(Type type, double value, String description) {
        this.type = type;
        this.value = value;
        this.description = description;
    }

    public Type getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    private static String formatValue(double value) {
        if (value >= 1.0) {
            return String.format("%.0f", value);
        }
        return String.format("%.1f%%", value * 100);
    }

    @Override
    public String toString() {
        return description;
    }

    // =================== 工厂方法 ===================

    public static PrimaryAffix weaponDamageBonus(double percent) {
        return new PrimaryAffix(Type.WEAPON_DAMAGE_BONUS, percent);
    }

    public static PrimaryAffix elementalDamage(double value) {
        return new PrimaryAffix(Type.ELEMENTAL_DAMAGE, value);
    }

    public static PrimaryAffix lifeSteal(double percent) {
        return new PrimaryAffix(Type.LIFE_STEAL, percent);
    }

    public static PrimaryAffix cooldownReduction(double percent) {
        return new PrimaryAffix(Type.COOLDOWN_REDUCTION, percent);
    }

    public static PrimaryAffix skillDamageBonus(double percent) {
        return new PrimaryAffix(Type.SKILL_DAMAGE_BONUS, percent);
    }

    public static PrimaryAffix specialEffect(String description) {
        return new PrimaryAffix(Type.SPECIAL_EFFECT, 0, description);
    }
}
