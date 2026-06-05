package com.endshop.job.item.matrix;

import java.util.HashMap;
import java.util.Map;

/**
 * 基质类型枚举 - 对应不同的职业增强模块
 */
public enum MatrixType {
    // 攻击型基质
    STRIKER("突击者", "striker", new HashMap<>() {{
        put("attack", 15f);
        put("crit_rate", 3f);
    }}, "突击精通"),
    
    GUARDIAN("守护者", "guardian", new HashMap<>() {{
        put("defense", 20f);
        put("health", 100f);
    }}, "守护之力"),
    
    MAGE("秘术师", "mage", new HashMap<>() {{
        put("wisdom", 10f);
        put("skill_damage", 10f);
    }}, "秘术增幅"),
    
    HEALER("医疗者", "healer", new HashMap<>() {{
        put("healing", 15f);
        put("willpower", 8f);
    }}, "医疗专精"),
    
    SWIFT("疾风者", "swift", new HashMap<>() {{
        put("agility", 10f);
        put("attack_speed", 5f);
        put("move_speed", 2f);
    }}, "疾风步"),
    
    TANKER("铁壁者", "tanker", new HashMap<>() {{
        put("defense", 15f);
        put("health", 200f);
        put("willpower", 5f);
    }}, "铁壁守护"),
    
    ASSASSIN("刺客", "assassin", new HashMap<>() {{
        put("crit_rate", 8f);
        put("crit_damage", 25f);
        put("attack", 10f);
    }}, "刺客之道"),
    
    BERSERKER("狂战士", "berserker", new HashMap<>() {{
        put("attack", 25f);
        put("crit_damage", 15f);
        put("health", -50f);
    }}, "狂暴之力"),
    
    // 新基质类型 - 根据图片中的属性系统
    ELEMENTAL_MASTER("元素主宰", "elemental_master", new HashMap<>() {{
        put("scorching_damage", 15f);
        put("cold_damage", 15f);
        put("magic_damage", 10f);
    }}, "元素掌控"),
    
    NATURE_GUARDIAN("自然守护者", "nature_guardian", new HashMap<>() {{
        put("nature_damage", 20f);
        put("health", 150f);
        put("healing_efficiency", 10f);
    }}, "自然之力"),
    
    TECHNOLOGIST("科技专家", "technologist", new HashMap<>() {{
        put("electromagnetic_damage", 18f);
        put("ultimate_efficiency", 15f);
        put("attack_speed", 8f);
    }}, "科技赋能"),
    
    SOURCE_ARTIST("源石术师", "source_artist", new HashMap<>() {{
        put("source_stone_art", 25f);
        put("wisdom", 15f);
        put("skill_damage", 12f);
    }}, "源石精通");
    
    private final String name;
    private final String id;
    private final Map<String, Float> baseBonuses;
    private final String setBonus;
    
    MatrixType(String name, String id, Map<String, Float> baseBonuses, String setBonus) {
        this.name = name;
        this.id = id;
        this.baseBonuses = baseBonuses;
        this.setBonus = setBonus;
    }
    
    public String getName() {
        return name;
    }
    
    public String getId() {
        return id;
    }
    
    public Map<String, Float> getBaseBonuses() {
        return baseBonuses;
    }
    
    public String getSetBonus() {
        return setBonus;
    }
    
    public String getTranslationKey() {
        return "matrix_type.endshopattribute." + id;
    }
    
    /**
     * 根据ID获取基质类型
     */
    public static MatrixType fromId(String id) {
        for (MatrixType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return STRIKER;
    }
    
    /**
     * 获取指定等级的属性加成（等级越高加成越高）
     */
    public Map<String, Float> getBonusesForTier(int tier) {
        Map<String, Float> bonuses = new HashMap<>();
        float multiplier = 1f + (tier - 1) * 0.3f;
        
        for (Map.Entry<String, Float> entry : baseBonuses.entrySet()) {
            bonuses.put(entry.getKey(), entry.getValue() * multiplier);
        }
        
        return bonuses;
    }
}
