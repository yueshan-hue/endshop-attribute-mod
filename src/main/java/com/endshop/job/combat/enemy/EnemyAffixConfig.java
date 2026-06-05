package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.resources.ResourceLocation;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 敌人词缀配置系统
 * 允许通过JSON文件自定义词缀属性
 */
public class EnemyAffixConfig {
    
    private static final String CONFIG_FILE = "enemy_affix_config.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    // 词缀配置映射
    private Map<String, AffixConfigData> affixConfigs = new HashMap<>();
    
    /**
     * 加载配置文件
     */
    public static EnemyAffixConfig load() {
        EnemyAffixConfig config = new EnemyAffixConfig();
        
        File configFile = new File("config/endshopattribute", CONFIG_FILE);
        
        if (!configFile.exists()) {
            // 创建默认配置
            config.createDefaultConfig(configFile);
            return config;
        }
        
        try (Reader reader = new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8)) {
            Map<String, AffixConfigData> loadedConfigs = GSON.fromJson(reader, 
                new com.google.gson.reflect.TypeToken<Map<String, AffixConfigData>>(){}.getType());
            
            if (loadedConfigs != null) {
                config.affixConfigs = loadedConfigs;
                EndshopJob.LOGGER.info("[词缀配置] 成功加载 {} 个词缀配置", loadedConfigs.size());
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[词缀配置] 加载配置文件失败: {}", e.getMessage());
            config.createDefaultConfig(configFile);
        }
        
        return config;
    }
    
    /**
     * 创建默认配置文件
     */
    private void createDefaultConfig(File configFile) {
        EndshopJob.LOGGER.info("[词缀配置] 创建默认配置文件");
        
        // 添加所有词缀的默认配置
        addDefaultAffixConfig("BERSERKER", 1.3f, 0.0f, 0.0f, true);
        addDefaultAffixConfig("DEVASTATOR", 1.5f, -0.2f, 0.0f, true);
        addDefaultAffixConfig("PRECISION", 1.2f, 0.0f, 0.0f, true);
        addDefaultAffixConfig("ASSASSIN", 1.4f, 0.0f, 0.0f, true);
        addDefaultAffixConfig("VAMPIRE", 1.15f, 0.0f, 0.15f, true);
        
        addDefaultAffixConfig("TANK", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("ARMORED", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("REGENERATION", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("PHANTOM", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("UNDEAD", 0.0f, 0.0f, 0.0f, false);
        
        addDefaultAffixConfig("SWIFT", 0.0f, 0.35f, 0.0f, false);
        addDefaultAffixConfig("AGILE", 0.0f, 0.2f, 0.0f, false);
        addDefaultAffixConfig("TELEPORTER", 0.0f, 0.0f, 0.0f, false);
        
        addDefaultAffixConfig("INFERNO", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("STORM", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("VOID", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("CURSED", 0.0f, 0.0f, 0.0f, false);
        
        addDefaultAffixConfig("EXPLOSIVE", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("POISONOUS", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("FREEZING", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("SUMMONER", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("REFLECTOR", 0.0f, 0.0f, 0.0f, false);
        addDefaultAffixConfig("TIMEWARP", 0.0f, 0.0f, 0.0f, false);
        
        save(configFile);
    }
    
    /**
     * 添加默认词缀配置
     */
    private void addDefaultAffixConfig(String affixName, float attackBonus, 
                                       float speedBonus, float lifeSteal, boolean isAttackAffix) {
        AffixConfigData config = new AffixConfigData();
        config.attackMultiplier = attackBonus;
        config.speedMultiplier = speedBonus;
        config.lifeStealPercent = lifeSteal;
        config.isAttackAffix = isAttackAffix;
        config.enabled = true;
        
        affixConfigs.put(affixName, config);
    }
    
    /**
     * 保存配置文件
     */
    private void save(File configFile) {
        try {
            configFile.getParentFile().mkdirs();
            
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8)) {
                GSON.toJson(affixConfigs, writer);
            }
            
            EndshopJob.LOGGER.info("[词缀配置] 配置文件已保存");
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[词缀配置] 保存配置文件失败: {}", e.getMessage());
        }
    }
    
    /**
     * 获取词缀配置
     */
    public AffixConfigData getAffixConfig(String affixName) {
        return affixConfigs.getOrDefault(affixName.toUpperCase(), null);
    }
    
    /**
     * 检查词缀是否启用
     */
    public boolean isAffixEnabled(String affixName) {
        AffixConfigData config = getAffixConfig(affixName);
        return config != null && config.enabled;
    }
    
    /**
     * 获取攻击倍率
     */
    public float getAttackMultiplier(String affixName) {
        AffixConfigData config = getAffixConfig(affixName);
        return config != null ? config.attackMultiplier : 1.0f;
    }
    
    /**
     * 获取速度倍率
     */
    public float getSpeedMultiplier(String affixName) {
        AffixConfigData config = getAffixConfig(affixName);
        return config != null ? config.speedMultiplier : 0.0f;
    }
    
    /**
     * 获取吸血百分比
     */
    public float getLifeStealPercent(String affixName) {
        AffixConfigData config = getAffixConfig(affixName);
        return config != null ? config.lifeStealPercent : 0.0f;
    }
    
    /**
     * 词缀配置数据类
     */
    public static class AffixConfigData {
        public float attackMultiplier = 1.0f;    // 攻击倍率
        public float speedMultiplier = 0.0f;     // 速度倍率
        public float lifeStealPercent = 0.0f;    // 吸血百分比
        public boolean isAttackAffix = false;    // 是否为攻击词缀
        public boolean enabled = true;           // 是否启用
        
        @Override
        public String toString() {
            return String.format("攻击倍率:%.2f, 速度倍率:%.2f, 吸血:%.2f%%, 攻击词缀:%b, 启用:%b",
                attackMultiplier, speedMultiplier, lifeStealPercent * 100, isAttackAffix, enabled);
        }
    }
}
