package com.endshop.job.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.*;

import java.util.*;

/**
 * 自定义词缀配置文件
 * 
 * 配置文件位置: config/endshopattribute-affix.toml
 * 游戏启动后可以在该文件中自定义词缀
 */
public class AffixConfig {
    
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    
    // ========== 内置词缀开关 ==========
    
    public static final Map<String, BooleanValue> AFFIX_ENABLED;
    public static final Map<String, DoubleValue> AFFIX_MIN_VALUE;
    public static final Map<String, DoubleValue> AFFIX_MAX_VALUE;
    
    // ========== 自定义词缀 ==========
    
    public static final ConfigValue<String> CUSTOM_AFFIXES;
    
    // ========== 词缀生成权重 ==========
    
    public static final DoubleValue STRENGTH_AFFIX_WEIGHT;
    public static final DoubleValue AGILITY_AFFIX_WEIGHT;
    public static final DoubleValue INTELLECT_AFFIX_WEIGHT;
    public static final DoubleValue WILL_AFFIX_WEIGHT;
    public static final DoubleValue CHAOS_AFFIX_WEIGHT;
    
    static {
        BUILDER.push("affix_settings");
        BUILDER.comment("词缀系统设置 - 修改后需要重启游戏生效");
        
        // 内置词缀配置
        BUILDER.push("builtin_affixes");
        BUILDER.comment("内置词缀设置 - 可以启用/禁用词缀，自定义数值范围");
        
        // 力量系词缀
        BUILDER.push("strength_affixes");
        
        Map<String, BooleanValue> affixEnabled = new HashMap<>();
        Map<String, DoubleValue> affixMinValue = new HashMap<>();
        Map<String, DoubleValue> affixMaxValue = new HashMap<>();
        
        // 力量伤害词缀
        affixEnabled.put("strength_damage", BUILDER
            .comment("启用力量伤害词缀")
            .define("strength_damage.enabled", true));
        affixMinValue.put("strength_damage", BUILDER
            .comment("力量伤害词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("strength_damage.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("strength_damage", BUILDER
            .comment("力量伤害词缀最大值 (默认: 0.5 = 50%)")
            .defineInRange("strength_damage.max_value", 0.5, 0.0, 10.0));
        
        // 力量暴击词缀
        affixEnabled.put("strength_crit", BUILDER
            .comment("启用力量暴击词缀")
            .define("strength_crit.enabled", true));
        affixMinValue.put("strength_crit", BUILDER
            .comment("力量暴击词缀最小值 (默认: 0.05 = 5%)")
            .defineInRange("strength_crit.min_value", 0.05, 0.0, 10.0));
        affixMaxValue.put("strength_crit", BUILDER
            .comment("力量暴击词缀最大值 (默认: 0.2 = 20%)")
            .defineInRange("strength_crit.max_value", 0.2, 0.0, 10.0));
        
        // 力量护甲穿透词缀
        affixEnabled.put("strength_armor_pen", BUILDER
            .comment("启用力量护甲穿透词缀")
            .define("strength_armor_pen.enabled", true));
        affixMinValue.put("strength_armor_pen", BUILDER
            .comment("力量护甲穿透词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("strength_armor_pen.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("strength_armor_pen", BUILDER
            .comment("力量护甲穿透词缀最大值 (默认: 0.3 = 30%)")
            .defineInRange("strength_armor_pen.max_value", 0.3, 0.0, 10.0));
        
        BUILDER.pop();
        
        // 敏捷系词缀
        BUILDER.push("agility_affixes");
        
        // 敏捷速度词缀
        affixEnabled.put("agility_speed", BUILDER
            .comment("启用敏捷速度词缀")
            .define("agility_speed.enabled", true));
        affixMinValue.put("agility_speed", BUILDER
            .comment("敏捷速度词缀最小值 (默认: 0.05 = 5%)")
            .defineInRange("agility_speed.min_value", 0.05, 0.0, 10.0));
        affixMaxValue.put("agility_speed", BUILDER
            .comment("敏捷速度词缀最大值 (默认: 0.2 = 20%)")
            .defineInRange("agility_speed.max_value", 0.2, 0.0, 10.0));
        
        // 敏捷暴击率词缀
        affixEnabled.put("agility_crit_rate", BUILDER
            .comment("启用敏捷暴击率词缀")
            .define("agility_crit_rate.enabled", true));
        affixMinValue.put("agility_crit_rate", BUILDER
            .comment("敏捷暴击率词缀最小值 (默认: 0.05 = 5%)")
            .defineInRange("agility_crit_rate.min_value", 0.05, 0.0, 10.0));
        affixMaxValue.put("agility_crit_rate", BUILDER
            .comment("敏捷暴击率词缀最大值 (默认: 0.15 = 15%)")
            .defineInRange("agility_crit_rate.max_value", 0.15, 0.0, 10.0));
        
        // 敏捷闪避词缀
        affixEnabled.put("agility_dodge", BUILDER
            .comment("启用敏捷闪避词缀")
            .define("agility_dodge.enabled", true));
        affixMinValue.put("agility_dodge", BUILDER
            .comment("敏捷闪避词缀最小值 (默认: 0.03 = 3%)")
            .defineInRange("agility_dodge.min_value", 0.03, 0.0, 10.0));
        affixMaxValue.put("agility_dodge", BUILDER
            .comment("敏捷闪避词缀最大值 (默认: 0.1 = 10%)")
            .defineInRange("agility_dodge.max_value", 0.1, 0.0, 10.0));
        
        BUILDER.pop();
        
        // 智识系词缀
        BUILDER.push("intellect_affixes");
        
        // 智识冷却缩减词缀
        affixEnabled.put("intellect_cooldown", BUILDER
            .comment("启用智识冷却缩减词缀")
            .define("intellect_cooldown.enabled", true));
        affixMinValue.put("intellect_cooldown", BUILDER
            .comment("智识冷却缩减词缀最小值 (默认: 0.05 = 5%)")
            .defineInRange("intellect_cooldown.min_value", 0.05, 0.0, 10.0));
        affixMaxValue.put("intellect_cooldown", BUILDER
            .comment("智识冷却缩减词缀最大值 (默认: 0.2 = 20%)")
            .defineInRange("intellect_cooldown.max_value", 0.2, 0.0, 10.0));
        
        // 智识技能伤害词缀
        affixEnabled.put("intellect_skill_damage", BUILDER
            .comment("启用智识技能伤害词缀")
            .define("intellect_skill_damage.enabled", true));
        affixMinValue.put("intellect_skill_damage", BUILDER
            .comment("智识技能伤害词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("intellect_skill_damage.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("intellect_skill_damage", BUILDER
            .comment("智识技能伤害词缀最大值 (默认: 0.4 = 40%)")
            .defineInRange("intellect_skill_damage.max_value", 0.4, 0.0, 10.0));
        
        // 智识最大法力词缀
        affixEnabled.put("intellect_max_mana", BUILDER
            .comment("启用智识最大法力词缀")
            .define("intellect_max_mana.enabled", true));
        affixMinValue.put("intellect_max_mana", BUILDER
            .comment("智识最大法力词缀最小值 (默认: 50)")
            .defineInRange("intellect_max_mana.min_value", 50.0, 0.0, 10000.0));
        affixMaxValue.put("intellect_max_mana", BUILDER
            .comment("智识最大法力词缀最大值 (默认: 200)")
            .defineInRange("intellect_max_mana.max_value", 200.0, 0.0, 10000.0));
        
        BUILDER.pop();
        
        // 意志系词缀
        BUILDER.push("will_affixes");
        
        // 意志抗性词缀
        affixEnabled.put("will_resistance", BUILDER
            .comment("启用意志抗性词缀")
            .define("will_resistance.enabled", true));
        affixMinValue.put("will_resistance", BUILDER
            .comment("意志抗性词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("will_resistance.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("will_resistance", BUILDER
            .comment("意志抗性词缀最大值 (默认: 0.3 = 30%)")
            .defineInRange("will_resistance.max_value", 0.3, 0.0, 10.0));
        
        // 意志回复词缀
        affixEnabled.put("will_regen", BUILDER
            .comment("启用意志回复词缀")
            .define("will_regen.enabled", true));
        affixMinValue.put("will_regen", BUILDER
            .comment("意志回复词缀最小值 (默认: 0.5)")
            .defineInRange("will_regen.min_value", 0.5, 0.0, 100.0));
        affixMaxValue.put("will_regen", BUILDER
            .comment("意志回复词缀最大值 (默认: 2.0)")
            .defineInRange("will_regen.max_value", 2.0, 0.0, 100.0));
        
        // 意志生命偷取词缀
        affixEnabled.put("will_life_steal", BUILDER
            .comment("启用意志生命偷取词缀")
            .define("will_life_steal.enabled", true));
        affixMinValue.put("will_life_steal", BUILDER
            .comment("意志生命偷取词缀最小值 (默认: 0.02 = 2%)")
            .defineInRange("will_life_steal.min_value", 0.02, 0.0, 10.0));
        affixMaxValue.put("will_life_steal", BUILDER
            .comment("意志生命偷取词缀最大值 (默认: 0.08 = 8%)")
            .defineInRange("will_life_steal.max_value", 0.08, 0.0, 10.0));
        
        BUILDER.pop();
        
        // 混沌特殊词缀
        BUILDER.push("chaos_affixes");
        
        // 混沌诅咒词缀
        affixEnabled.put("chaos_cursed", BUILDER
            .comment("启用混沌诅咒词缀")
            .define("chaos_cursed.enabled", true));
        
        // 混沌虚空词缀
        affixEnabled.put("chaos_void", BUILDER
            .comment("启用混沌虚空词缀")
            .define("chaos_void.enabled", true));
        affixMinValue.put("chaos_void", BUILDER
            .comment("混沌虚空词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("chaos_void.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("chaos_void", BUILDER
            .comment("混沌虚空词缀最大值 (默认: 0.3 = 30%)")
            .defineInRange("chaos_void.max_value", 0.3, 0.0, 10.0));
        
        // 混沌鲜血词缀
        affixEnabled.put("chaos_blood", BUILDER
            .comment("启用混沌鲜血词缀")
            .define("chaos_blood.enabled", true));
        affixMinValue.put("chaos_blood", BUILDER
            .comment("混沌鲜血词缀最小值 (默认: 0.1 = 10%)")
            .defineInRange("chaos_blood.min_value", 0.1, 0.0, 10.0));
        affixMaxValue.put("chaos_blood", BUILDER
            .comment("混沌鲜血词缀最大值 (默认: 0.3 = 30%)")
            .defineInRange("chaos_blood.max_value", 0.3, 0.0, 10.0));
        
        BUILDER.pop();
        
        AFFIX_ENABLED = Collections.unmodifiableMap(affixEnabled);
        AFFIX_MIN_VALUE = Collections.unmodifiableMap(affixMinValue);
        AFFIX_MAX_VALUE = Collections.unmodifiableMap(affixMaxValue);
        
        BUILDER.pop();
        
        // 自定义词缀
        BUILDER.push("custom_affixes");
        BUILDER.comment("自定义词缀 - 使用分号分隔多个词缀定义");
        BUILDER.comment("格式: 词缀名|最小值|最大值|属性(可选)");
        BUILDER.comment("示例: custom_fire_damage|0.1|0.5|attack_damage;custom_speed|0.05|0.2|movement_speed");
        
        CUSTOM_AFFIXES = BUILDER
            .comment("自定义词缀列表 (分号分隔)")
            .define("custom_affixes", "");
        
        BUILDER.pop();
        
        // 词缀生成权重
        BUILDER.push("affix_weights");
        BUILDER.comment("词缀生成权重 - 控制各类词缀出现的概率");
        
        STRENGTH_AFFIX_WEIGHT = BUILDER
            .comment("力量系词缀权重 (默认: 1.0)")
            .defineInRange("strength_affix_weight", 1.0, 0.0, 100.0);
        
        AGILITY_AFFIX_WEIGHT = BUILDER
            .comment("敏捷系词缀权重 (默认: 1.0)")
            .defineInRange("agility_affix_weight", 1.0, 0.0, 100.0);
        
        INTELLECT_AFFIX_WEIGHT = BUILDER
            .comment("智识系词缀权重 (默认: 1.0)")
            .defineInRange("intellect_affix_weight", 1.0, 0.0, 100.0);
        
        WILL_AFFIX_WEIGHT = BUILDER
            .comment("意志系词缀权重 (默认: 1.0)")
            .defineInRange("will_affix_weight", 1.0, 0.0, 100.0);
        
        CHAOS_AFFIX_WEIGHT = BUILDER
            .comment("混沌系词缀权重 (默认: 0.5)")
            .defineInRange("chaos_affix_weight", 0.5, 0.0, 100.0);
        
        BUILDER.pop();
        
        BUILDER.pop();
        
        SPEC = BUILDER.build();
    }
    
    /**
     * 检查词缀是否启用
     */
    public static boolean isAffixEnabled(String affixName) {
        BooleanValue value = AFFIX_ENABLED.get(affixName);
        return value != null && value.get();
    }
    
    /**
     * 获取词缀最小值
     */
    public static double getAffixMinValue(String affixName) {
        DoubleValue value = AFFIX_MIN_VALUE.get(affixName);
        return value != null ? value.get() : 0.0;
    }
    
    /**
     * 获取词缀最大值
     */
    public static double getAffixMaxValue(String affixName) {
        DoubleValue value = AFFIX_MAX_VALUE.get(affixName);
        return value != null ? value.get() : 1.0;
    }
    
    /**
     * 获取自定义词缀列表
     * @return 自定义词缀定义列表
     */
    public static List<CustomAffixEntry> getCustomAffixes() {
        String configValue = CUSTOM_AFFIXES.get();
        if (configValue == null || configValue.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<CustomAffixEntry> result = new ArrayList<>();
        String[] entries = configValue.split(";");
        
        for (String entry : entries) {
            try {
                CustomAffixEntry affix = CustomAffixEntry.parse(entry);
                if (affix != null) {
                    result.add(affix);
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他词缀
            }
        }
        
        return result;
    }
    
    /**
     * 获取力量系词缀权重
     */
    public static double getStrengthAffixWeight() {
        return STRENGTH_AFFIX_WEIGHT.get();
    }
    
    /**
     * 获取敏捷系词缀权重
     */
    public static double getAgilityAffixWeight() {
        return AGILITY_AFFIX_WEIGHT.get();
    }
    
    /**
     * 获取智识系词缀权重
     */
    public static double getIntellectAffixWeight() {
        return INTELLECT_AFFIX_WEIGHT.get();
    }
    
    /**
     * 获取意志系词缀权重
     */
    public static double getWillAffixWeight() {
        return WILL_AFFIX_WEIGHT.get();
    }
    
    /**
     * 获取混沌系词缀权重
     */
    public static double getChaosAffixWeight() {
        return CHAOS_AFFIX_WEIGHT.get();
    }
    
    /**
     * 自定义词缀条目
     */
    public static class CustomAffixEntry {
        public final String name;
        public final double minValue;
        public final double maxValue;
        public final String attribute;
        
        public CustomAffixEntry(String name, double minValue, double maxValue, String attribute) {
            this.name = name;
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.attribute = attribute;
        }
        
        /**
         * 解析自定义词缀定义
         * 格式: 词缀名|最小值|最大值|属性(可选)
         */
        public static CustomAffixEntry parse(String config) {
            if (config == null || config.isEmpty()) {
                return null;
            }
            
            String[] parts = config.split("\\|");
            if (parts.length < 3) {
                return null;
            }
            
            try {
                String name = parts[0].trim();
                double minValue = Double.parseDouble(parts[1].trim());
                double maxValue = Double.parseDouble(parts[2].trim());
                String attribute = parts.length > 3 ? parts[3].trim() : null;
                
                return new CustomAffixEntry(name, minValue, maxValue, attribute);
            } catch (Exception e) {
                return null;
            }
        }
    }
}
