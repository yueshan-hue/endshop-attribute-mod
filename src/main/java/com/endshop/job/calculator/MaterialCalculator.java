package com.endshop.job.calculator;

import java.util.*;

/**
 * 干员养成素材计算器
 * 计算从当前等级到目标等级所需的全部素材
 */
public class MaterialCalculator {
    
    /**
     * 干员养成配置
     */
    public static class OperatorConfig {
        public String operatorId;           // 干员ID
        public int currentLevel;            // 当前等级
        public int targetLevel;             // 目标等级
        public int currentElite;            // 当前精英阶段
        public int targetElite;             // 目标精英阶段
        public int currentPotential;        // 当前潜能
        public int targetPotential;         // 目标潜能
        public int trustLevel;              // 信赖等级(0-200)
        public Map<String, Integer> skillLevels;      // 技能等级 Map<skillId, level>
        public Map<String, Integer> skillMastery;     // 技能专精 Map<skillId, mastery>
        public String weaponId;             // 武器ID
        public int weaponLevel;             // 武器等级
        public int weaponElite;             // 武器精英阶段
        public boolean logisticsSkill;      // 是否激活后勤技能
        
        public OperatorConfig(String operatorId) {
            this.operatorId = operatorId;
            this.currentLevel = 1;
            this.targetLevel = 80;
            this.currentElite = 0;
            this.targetElite = 3;
            this.currentPotential = 0;
            this.targetPotential = 5;
            this.trustLevel = 0;
            this.skillLevels = new HashMap<>();
            this.skillMastery = new HashMap<>();
            this.weaponLevel = 1;
            this.weaponElite = 0;
            this.logisticsSkill = false;
        }
    }
    
    /**
     * 素材需求结果
     */
    public static class MaterialRequirement {
        public String materialId;       // 素材ID
        public String materialName;     // 素材名称
        public int quantity;            // 需求数量
        public String category;         // 分类(exp_book, elite_material, skill_material等)
        public String source;           // 来源
        
        public MaterialRequirement(String materialId, String materialName, int quantity, String category) {
            this.materialId = materialId;
            this.materialName = materialName;
            this.quantity = quantity;
            this.category = category;
            this.source = "";
        }
    }
    
    /**
     * 经验书配置
     */
    private static final Map<Integer, MaterialRequirement> EXP_BOOKS = new HashMap<>();
    static {
        EXP_BOOKS.put(1, new MaterialRequirement("endshopattribute:exp_book_low", "基础经验书·一", 0, "exp_book"));
        EXP_BOOKS.put(2, new MaterialRequirement("endshopattribute:exp_book_mid", "基础经验书·二", 0, "exp_book"));
        EXP_BOOKS.put(3, new MaterialRequirement("endshopattribute:exp_book_high", "高级经验书", 0, "exp_book"));
    }
    
    /**
     * 精英化材料配置
     */
    private static final Map<Integer, List<MaterialRequirement>> ELITE_MATERIALS = new HashMap<>();
    static {
        // 精英0→1
        List<MaterialRequirement> elite1 = new ArrayList<>();
        elite1.add(new MaterialRequirement("endshopattribute:chip_basic", "基础芯片", 4, "elite_material"));
        elite1.add(new MaterialRequirement("endshopattribute:orirock_cube", "源岩块", 5, "elite_material"));
        ELITE_MATERIALS.put(1, elite1);
        
        // 精英1→2
        List<MaterialRequirement> elite2 = new ArrayList<>();
        elite2.add(new MaterialRequirement("endshopattribute:chip_advanced", "进阶芯片", 8, "elite_material"));
        elite2.add(new MaterialRequirement("endshopattribute:orirock_cube", "源岩块", 15, "elite_material"));
        elite2.add(new MaterialRequirement("endshopattribute:ororiginium_derivative", "源石衍生物", 5, "elite_material"));
        ELITE_MATERIALS.put(2, elite2);
        
        // 精英2→3
        List<MaterialRequirement> elite3 = new ArrayList<>();
        elite3.add(new MaterialRequirement("endshopattribute:chip_supreme", "顶级芯片", 12, "elite_material"));
        elite3.add(new MaterialRequirement("endshopattribute:orirock_cube", "源岩块", 30, "elite_material"));
        elite3.add(new MaterialRequirement("endshopattribute:ororiginium_derivative", "源石衍生物", 15, "elite_material"));
        elite3.add(new MaterialRequirement("endshopattribute:potential_shard", "潜能碎片", 3, "elite_material"));
        ELITE_MATERIALS.put(3, elite3);
    }
    
    /**
     * 技能升级材料配置
     */
    private static final Map<Integer, List<MaterialRequirement>> SKILL_MATERIALS = new HashMap<>();
    static {
        // 技能1→2
        SKILL_MATERIALS.put(2, createSkillMaterials("战术手册·初级", 3, "基础芯片", 2));
        // 技能2→3
        SKILL_MATERIALS.put(3, createSkillMaterials("战术手册·初级", 5, "基础芯片", 4));
        // 技能3→4
        SKILL_MATERIALS.put(4, createSkillMaterials("战术手册·中级", 4, "进阶芯片", 3));
        // 技能4→5
        SKILL_MATERIALS.put(5, createSkillMaterials("战术手册·中级", 6, "进阶芯片", 5, "源石衍生物", 2));
        // 技能5→6
        SKILL_MATERIALS.put(6, createSkillMaterials("战术手册·高级", 5, "进阶芯片", 8, "源石衍生物", 4));
        // 技能6→7
        SKILL_MATERIALS.put(7, createSkillMaterials("战术手册·高级", 8, "顶级芯片", 5, "源石衍生物", 6));
        // 技能7→8
        SKILL_MATERIALS.put(8, createSkillMaterials("技能概要·1", 6, "顶级芯片", 8, "源石衍生物", 10));
        // 技能8→9
        SKILL_MATERIALS.put(9, createSkillMaterials("技能概要·2", 8, "顶级芯片", 12, "源石衍生物", 15));
        // 技能9→10
        SKILL_MATERIALS.put(10, createSkillMaterials("技能概要·3", 10, "顶级芯片", 15, "源石衍生物", 20));
    }
    
    /**
     * 创建技能材料
     */
    private static List<MaterialRequirement> createSkillMaterials(Object... items) {
        List<MaterialRequirement> materials = new ArrayList<>();
        for (int i = 0; i < items.length; i += 2) {
            String name = (String) items[i];
            int quantity = (Integer) items[i + 1];
            String id = nameToId(name);
            materials.add(new MaterialRequirement(id, name, quantity, "skill_material"));
        }
        return materials;
    }
    
    /**
     * 名称转ID
     */
    private static String nameToId(String name) {
        return switch (name) {
            case "战术手册·初级" -> "endshopattribute:tactical_manual_low";
            case "战术手册·中级" -> "endshopattribute:tactical_manual_mid";
            case "战术手册·高级" -> "endshopattribute:tactical_manual_high";
            case "技能概要·1" -> "endshopattribute:skill_summary_1";
            case "技能概要·2" -> "endshopattribute:skill_summary_2";
            case "技能概要·3" -> "endshopattribute:skill_summary_3";
            case "基础芯片" -> "endshopattribute:chip_basic";
            case "进阶芯片" -> "endshopattribute:chip_advanced";
            case "顶级芯片" -> "endshopattribute:chip_supreme";
            case "源岩块" -> "endshopattribute:orirock_cube";
            case "源石衍生物" -> "endshopattribute:ororiginium_derivative";
            case "潜能碎片" -> "endshopattribute:potential_shard";
            default -> "endshopattribute:" + name;
        };
    }
    
    /**
     * 计算干员养成所需素材
     */
    public static List<MaterialRequirement> calculateMaterials(OperatorConfig config) {
        List<MaterialRequirement> requirements = new ArrayList<>();
        
        // 1. 计算升级经验书
        requirements.addAll(calculateExpBooks(config));
        
        // 2. 计算精英化材料
        requirements.addAll(calculateEliteMaterials(config));
        
        // 3. 计算技能升级材料
        requirements.addAll(calculateSkillMaterials(config));
        
        // 4. 计算武器材料(如果配置了武器)
        if (config.weaponId != null && !config.weaponId.isEmpty()) {
            requirements.addAll(calculateWeaponMaterials(config));
        }
        
        // 5. 合并相同素材
        return mergeRequirements(requirements);
    }
    
    /**
     * 计算经验书需求
     */
    private static List<MaterialRequirement> calculateExpBooks(OperatorConfig config) {
        List<MaterialRequirement> books = new ArrayList<>();
        int totalExp = calculateTotalExp(config.currentLevel, config.targetLevel, config.currentElite, config.targetElite);
        
        // 经验书价值: 低级=200, 中级=500, 高级=1000
        int highBooks = totalExp / 1000;
        int remaining = totalExp % 1000;
        int midBooks = remaining / 500;
        remaining = remaining % 500;
        int lowBooks = (remaining + 199) / 200; // 向上取整
        
        if (highBooks > 0) {
            MaterialRequirement req = EXP_BOOKS.get(3);
            req.quantity = highBooks;
            books.add(new MaterialRequirement(req.materialId, req.materialName, highBooks, "exp_book"));
        }
        if (midBooks > 0) {
            MaterialRequirement req = EXP_BOOKS.get(2);
            req.quantity = midBooks;
            books.add(new MaterialRequirement(req.materialId, req.materialName, midBooks, "exp_book"));
        }
        if (lowBooks > 0) {
            MaterialRequirement req = EXP_BOOKS.get(1);
            req.quantity = lowBooks;
            books.add(new MaterialRequirement(req.materialId, req.materialName, lowBooks, "exp_book"));
        }
        
        return books;
    }
    
    /**
     * 计算总经验需求
     */
    private static int calculateTotalExp(int currentLevel, int targetLevel, int currentElite, int targetElite) {
        int totalExp = 0;
        
        // 简化计算: 每个等级需要的经验
        for (int elite = currentElite; elite <= targetElite; elite++) {
            int startLevel = (elite == currentElite) ? currentLevel : 1;
            int endLevel = (elite == targetElite) ? targetLevel : getLevelCap(elite);
            
            for (int level = startLevel; level < endLevel; level++) {
                totalExp += getExpForLevel(level, elite);
            }
        }
        
        return totalExp;
    }
    
    /**
     * 获取等级经验需求
     */
    private static int getExpForLevel(int level, int elite) {
        // 基础经验随等级递增
        int baseExp = 100 + (level - 1) * 50;
        // 精英阶段加成
        return baseExp * (1 + elite * 500);
    }
    
    /**
     * 获取精英阶段等级上限
     */
    private static int getLevelCap(int elite) {
        return switch (elite) {
            case 0 -> 20;
            case 1 -> 40;
            case 2 -> 60;
            case 3 -> 80;
            default -> 20;
        };
    }
    
    /**
     * 计算精英化材料
     */
    private static List<MaterialRequirement> calculateEliteMaterials(OperatorConfig config) {
        List<MaterialRequirement> materials = new ArrayList<>();
        
        for (int elite = config.currentElite + 1; elite <= config.targetElite; elite++) {
            List<MaterialRequirement> eliteMats = ELITE_MATERIALS.get(elite);
            if (eliteMats != null) {
                materials.addAll(eliteMats);
            }
        }
        
        return materials;
    }
    
    /**
     * 计算技能升级材料
     */
    private static List<MaterialRequirement> calculateSkillMaterials(OperatorConfig config) {
        List<MaterialRequirement> materials = new ArrayList<>();
        
        // 每个技能从当前等级升到目标等级(默认10级)
        int targetSkillLevel = 10;
        int numSkills = 4; // 假设4个技能
        
        for (int i = 0; i < numSkills; i++) {
            String skillId = "skill_" + i;
            int currentLevel = config.skillLevels.getOrDefault(skillId, 1);
            
            for (int level = currentLevel; level < targetSkillLevel; level++) {
                List<MaterialRequirement> skillMats = SKILL_MATERIALS.get(level + 1);
                if (skillMats != null) {
                    materials.addAll(skillMats);
                }
            }
        }
        
        return materials;
    }
    
    /**
     * 计算武器材料
     */
    private static List<MaterialRequirement> calculateWeaponMaterials(OperatorConfig config) {
        List<MaterialRequirement> materials = new ArrayList<>();
        
        // 武器升级和突破材料(简化版)
        int weaponExp = config.weaponLevel * 100;
        materials.add(new MaterialRequirement("endshopattribute:tactical_manual_mid", "战术手册·中级", weaponExp / 500, "weapon_material"));
        
        // 武器突破材料
        if (config.weaponElite > 0) {
            materials.add(new MaterialRequirement("endshopattribute:chip_advanced", "进阶芯片", config.weaponElite * 5, "weapon_material"));
        }
        
        return materials;
    }
    
    /**
     * 合并相同素材
     */
    private static List<MaterialRequirement> mergeRequirements(List<MaterialRequirement> requirements) {
        Map<String, MaterialRequirement> merged = new LinkedHashMap<>();
        
        for (MaterialRequirement req : requirements) {
            String key = req.materialId;
            if (merged.containsKey(key)) {
                merged.get(key).quantity += req.quantity;
            } else {
                merged.put(key, new MaterialRequirement(req.materialId, req.materialName, req.quantity, req.category));
            }
        }
        
        return new ArrayList<>(merged.values());
    }
    
    /**
     * 计算多个干员的总素材需求
     */
    public static List<MaterialRequirement> calculateBatchMaterials(List<OperatorConfig> configs) {
        List<MaterialRequirement> allRequirements = new ArrayList<>();
        
        for (OperatorConfig config : configs) {
            allRequirements.addAll(calculateMaterials(config));
        }
        
        return mergeRequirements(allRequirements);
    }
}
