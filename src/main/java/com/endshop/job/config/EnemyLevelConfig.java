package com.endshop.job.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 敌人等级配置管理器
 * 允许通过JSON文件自定义不同生物类型的等级范围和稀有度概率
 */
public class EnemyLevelConfig {
    
    private static final String CONFIG_FILE_NAME = "enemy_level_config.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    private Map<String, EntityTypeConfig> entityTypeConfigs = new HashMap<>();
    private boolean loaded = false;
    
    // 默认配置
    private int defaultMinLevel = 1;
    private int defaultMaxLevel = 20;
    private float commonChance = 0.6f;      // 普通 60%
    private float eliteChance = 0.3f;       // 精英 30%
    private float bossChance = 0.1f;        // 首领 10%
    
    private static EnemyLevelConfig instance;
    
    public static EnemyLevelConfig getInstance() {
        if (instance == null) {
            instance = new EnemyLevelConfig();
        }
        return instance;
    }
    
    /**
     * 加载配置文件
     */
    public void loadConfig(Path configDir) {
        Path configFile = configDir.resolve(CONFIG_FILE_NAME);
        
        if (!Files.exists(configFile)) {
            // 创建默认配置文件
            createDefaultConfig(configFile);
        }
        
        try {
            String jsonContent = Files.readString(configFile);
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            
            entityTypeConfigs.clear();
            
            // 解析全局默认配置
            if (jsonObject.has("global_defaults")) {
                JsonObject defaults = jsonObject.getAsJsonObject("global_defaults");
                if (defaults.has("min_level")) {
                    defaultMinLevel = defaults.get("min_level").getAsInt();
                }
                if (defaults.has("max_level")) {
                    defaultMaxLevel = defaults.get("max_level").getAsInt();
                }
                if (defaults.has("rarity_chances")) {
                    JsonObject rarityChances = defaults.getAsJsonObject("rarity_chances");
                    if (rarityChances.has("common")) {
                        commonChance = rarityChances.get("common").getAsFloat();
                    }
                    if (rarityChances.has("elite")) {
                        eliteChance = rarityChances.get("elite").getAsFloat();
                    }
                    if (rarityChances.has("boss")) {
                        bossChance = rarityChances.get("boss").getAsFloat();
                    }
                }
            }
            
            // 解析各个生物类型的配置
            if (jsonObject.has("entity_types")) {
                JsonObject entityTypes = jsonObject.getAsJsonObject("entity_types");
                
                for (Map.Entry<String, com.google.gson.JsonElement> entry : entityTypes.entrySet()) {
                    String entityTypeId = entry.getKey();
                    JsonObject typeData = entry.getValue().getAsJsonObject();
                    
                    EntityTypeConfig config = parseEntityTypeConfig(typeData);
                    entityTypeConfigs.put(entityTypeId, config);
                }
            }
            
            loaded = true;
            System.out.println("[敌人等级配置] 成功加载 " + entityTypeConfigs.size() + " 个生物类型的配置");
            
        } catch (Exception e) {
            System.err.println("[敌人等级配置] 加载配置文件失败: " + e.getMessage());
            e.printStackTrace();
            // 使用默认配置
            useDefaultConfig();
        }
    }
    
    /**
     * 解析生物类型配置
     */
    private EntityTypeConfig parseEntityTypeConfig(JsonObject data) {
        EntityTypeConfig config = new EntityTypeConfig();
        
        // 等级范围
        if (data.has("level_range")) {
            JsonObject levelRange = data.getAsJsonObject("level_range");
            if (levelRange.has("min")) {
                config.minLevel = levelRange.get("min").getAsInt();
            }
            if (levelRange.has("max")) {
                config.maxLevel = levelRange.get("max").getAsInt();
            }
        } else {
            config.minLevel = defaultMinLevel;
            config.maxLevel = defaultMaxLevel;
        }
        
        // 稀有度概率
        if (data.has("rarity_chances")) {
            JsonObject rarityChances = data.getAsJsonObject("rarity_chances");
            if (rarityChances.has("common")) {
                config.commonChance = rarityChances.get("common").getAsFloat();
            }
            if (rarityChances.has("elite")) {
                config.eliteChance = rarityChances.get("elite").getAsFloat();
            }
            if (rarityChances.has("boss")) {
                config.bossChance = rarityChances.get("boss").getAsFloat();
            }
        } else {
            config.commonChance = commonChance;
            config.eliteChance = eliteChance;
            config.bossChance = bossChance;
        }
        
        // 是否启用等级系统
        if (data.has("enable_level_system")) {
            config.enableLevelSystem = data.get("enable_level_system").getAsBoolean();
        }
        
        return config;
    }
    
    /**
     * 创建默认配置文件
     */
    private void createDefaultConfig(Path configFile) {
        try {
            JsonObject defaultConfig = new JsonObject();
            
            // 全局默认配置
            JsonObject globalDefaults = new JsonObject();
            globalDefaults.addProperty("min_level", 1);
            globalDefaults.addProperty("max_level", 20);
            
            JsonObject rarityChances = new JsonObject();
            rarityChances.addProperty("common", 0.6f);
            rarityChances.addProperty("elite", 0.3f);
            rarityChances.addProperty("boss", 0.1f);
            globalDefaults.add("rarity_chances", rarityChances);
            
            defaultConfig.add("global_defaults", globalDefaults);
            
            // 生物类型配置示例
            JsonObject entityTypes = new JsonObject();
            
            // 僵尸配置示例
            JsonObject zombieConfig = new JsonObject();
            JsonObject zombieLevelRange = new JsonObject();
            zombieLevelRange.addProperty("min", 1);
            zombieLevelRange.addProperty("max", 15);
            zombieConfig.add("level_range", zombieLevelRange);
            zombieConfig.addProperty("enable_level_system", true);
            entityTypes.add("zombie", zombieConfig);
            
            // 骷髅配置示例
            JsonObject skeletonConfig = new JsonObject();
            JsonObject skeletonLevelRange = new JsonObject();
            skeletonLevelRange.addProperty("min", 1);
            skeletonLevelRange.addProperty("max", 15);
            skeletonConfig.add("level_range", skeletonLevelRange);
            skeletonConfig.addProperty("enable_level_system", true);
            entityTypes.add("skeleton", skeletonConfig);
            
            // 苦力怕配置示例
            JsonObject creeperConfig = new JsonObject();
            JsonObject creeperLevelRange = new JsonObject();
            creeperLevelRange.addProperty("min", 5);
            creeperLevelRange.addProperty("max", 20);
            creeperConfig.add("level_range", creeperLevelRange);
            entityTypes.add("creeper", creeperConfig);
            
            // 牛（中立生物）配置示例
            JsonObject cowConfig = new JsonObject();
            JsonObject cowLevelRange = new JsonObject();
            cowLevelRange.addProperty("min", 1);
            cowLevelRange.addProperty("max", 10);
            cowConfig.add("level_range", cowLevelRange);
            cowConfig.addProperty("enable_level_system", true);
            entityTypes.add("cow", cowConfig);
            
            defaultConfig.add("entity_types", entityTypes);
            
            // 写入文件
            String jsonContent = GSON.toJson(defaultConfig);
            Files.writeString(configFile, jsonContent);
            
            System.out.println("[敌人等级配置] 已创建默认配置文件: " + configFile);
            
        } catch (Exception e) {
            System.err.println("[敌人等级配置] 创建默认配置文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 使用默认配置
     */
    private void useDefaultConfig() {
        System.out.println("[敌人等级配置] 使用默认硬编码配置");
        loaded = true;
    }
    
    /**
     * 获取生物类型的配置
     */
    public EntityTypeConfig getEntityTypeConfig(String entityTypeId) {
        if (!loaded) {
            return null;
        }
        return entityTypeConfigs.get(entityTypeId);
    }
    
    /**
     * 获取默认最小等级
     */
    public int getDefaultMinLevel() {
        return defaultMinLevel;
    }
    
    /**
     * 获取默认最大等级
     */
    public int getDefaultMaxLevel() {
        return defaultMaxLevel;
    }
    
    /**
     * 获取默认普通概率
     */
    public float getDefaultCommonChance() {
        return commonChance;
    }
    
    /**
     * 获取默认精英概率
     */
    public float getDefaultEliteChance() {
        return eliteChance;
    }
    
    /**
     * 获取默认首领概率
     */
    public float getDefaultBossChance() {
        return bossChance;
    }
    
    /**
     * 检查是否已加载配置
     */
    public boolean isLoaded() {
        return loaded;
    }
    
    /**
     * 重新加载配置
     */
    public void reload(Path configDir) {
        loaded = false;
        loadConfig(configDir);
    }
    
    // ==================== 数据类 ====================
    
    /**
     * 生物类型配置
     */
    public static class EntityTypeConfig {
        public int minLevel = 1;
        public int maxLevel = 20;
        public float commonChance = 0.6f;
        public float eliteChance = 0.3f;
        public float bossChance = 0.1f;
        public boolean enableLevelSystem = true;
    }
}
