package com.endshop.job.item.gem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 宝石类型枚举
 * 每种宝石携带一类主词条 + 说明文本
 * 稀有度分4级：COMMON / UNCOMMON / RARE / LEGENDARY
 */
public enum GemType {

    // ===== 普通宝石 =====
    /** 红宝石 - 攻击力加成 */
    RUBY("ruby", "红宝石", ChatFormatting.RED, GemRarity.COMMON,
            GemStatType.ATTACK_DAMAGE, 0.05, 0.15,
            "§c攻击力 +{value}"),

    /** 蓝宝石 - 防御力加成 */
    SAPPHIRE("sapphire", "蓝宝石", ChatFormatting.BLUE, GemRarity.COMMON,
            GemStatType.ARMOR, 2.0, 6.0,
            "§9护甲值 +{value}"),

    /** 绿宝石 - 最大生命值加成 */
    EMERALD("emerald", "绿宝石", ChatFormatting.GREEN, GemRarity.COMMON,
            GemStatType.MAX_HEALTH, 4.0, 10.0,
            "§a生命上限 +{value}"),

    // ===== 不凡宝石 =====
    /** 紫水晶 - 技能冷却缩减 */
    AMETHYST("amethyst", "紫水晶", ChatFormatting.LIGHT_PURPLE, GemRarity.UNCOMMON,
            GemStatType.COOLDOWN_REDUCTION, 0.05, 0.12,
            "§d冷却缩减 +{value}"),

    /** 黄玉 - 移动速度加成 */
    TOPAZ("topaz", "黄玉", ChatFormatting.YELLOW, GemRarity.UNCOMMON,
            GemStatType.MOVE_SPEED, 0.03, 0.08,
            "§e移动速度 +{value}"),

    /** 白玉髓 - 生命回复加成 */
    CHALCEDONY("chalcedony", "白玉髓", ChatFormatting.WHITE, GemRarity.UNCOMMON,
            GemStatType.HEALTH_REGEN, 0.5, 2.0,
            "§f每秒回血 +{value}"),

    // ===== 稀有宝石 =====
    /** 黑曜石晶 - 暴击率加成 */
    OBSIDIAN_SHARD("obsidian_shard", "黑曜石晶", ChatFormatting.DARK_GRAY, GemRarity.RARE,
            GemStatType.CRIT_RATE, 0.05, 0.12,
            "§8暴击率 +{value}"),

    /** 星辰之眼 - 暴击伤害加成 */
    STAR_EYE("star_eye", "星辰之眼", ChatFormatting.AQUA, GemRarity.RARE,
            GemStatType.CRIT_DAMAGE, 0.1, 0.25,
            "§b暴击伤害 +{value}"),

    /** 深渊蓝晶 - 生命偷取 */
    ABYSS_CRYSTAL("abyss_crystal", "深渊蓝晶", ChatFormatting.DARK_AQUA, GemRarity.RARE,
            GemStatType.LIFE_STEAL, 0.03, 0.08,
            "§3生命偷取 +{value}"),

    // ===== 传说宝石 =====
    /** 混沌原石 - 全属性 +% */
    CHAOS_STONE("chaos_stone", "混沌原石", ChatFormatting.GOLD, GemRarity.LEGENDARY,
            GemStatType.ALL_STATS, 0.05, 0.1,
            "§6全属性 +{value}"),

    /** 虚空晶核 - 穿甲加成 */
    VOID_CORE("void_core", "虚空晶核", ChatFormatting.DARK_PURPLE, GemRarity.LEGENDARY,
            GemStatType.ARMOR_PENETRATION, 0.1, 0.2,
            "§5护甲穿透 +{value}"),

    /** 龙晶 - 技能伤害加成 */
    DRAGON_CRYSTAL("dragon_crystal", "龙晶", ChatFormatting.RED, GemRarity.LEGENDARY,
            GemStatType.SKILL_DAMAGE, 0.15, 0.30,
            "§c技能伤害 +{value}");

    // ─────────────────────── fields ───────────────────────
    private final String id;
    private final String displayName;
    private final ChatFormatting color;
    private final GemRarity rarity;
    private final GemStatType statType;
    /** 数值范围（有些是百分比，有些是绝对值，由 GemStatType 决定） */
    private final double minValue;
    private final double maxValue;
    /** Tooltip 模板，{value} 会被替换为实际值 */
    private final String tooltipTemplate;

    GemType(String id, String displayName, ChatFormatting color, GemRarity rarity,
            GemStatType statType, double minValue, double maxValue, String tooltipTemplate) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.rarity = rarity;
        this.statType = statType;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.tooltipTemplate = tooltipTemplate;
    }

    // ─────────────────────── getters ───────────────────────
    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public ChatFormatting getColor() { return color; }
    public GemRarity getRarity() { return rarity; }
    public GemStatType getStatType() { return statType; }
    public double getMinValue() { return minValue; }
    public double getMaxValue() { return maxValue; }

    /** 获取带颜色的显示名 */
    public Component getStyledName() {
        return Component.literal(color + displayName + " §7(" + rarity.getDisplayName() + ")");
    }

    /** 生成实际数值的 Tooltip 行 */
    public String buildTooltipLine(double value) {
        String formatted;
        if (statType.isPercent()) {
            formatted = String.format("%.1f", value * 100) + "%";
        } else {
            formatted = String.format("%.1f", value);
        }
        return tooltipTemplate.replace("{value}", formatted);
    }

    /** 从 id 反查 */
    public static GemType fromId(String id) {
        for (GemType g : values()) {
            if (g.id.equals(id)) return g;
        }
        return null;
    }
}
