package com.endshop.job.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * 卡池系统配置文件
 * 
 * 配置文件位置: config/endshopattribute-gacha.toml
 * 游戏启动后可以在该文件中修改卡池设置
 */
public class GachaConfig {
    
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    
    // ========== 卡池概率设置 ==========
    
    public static final ModConfigSpec.IntValue SOFT_PITY;
    public static final ModConfigSpec.IntValue HARD_PITY;
    public static final ModConfigSpec.BooleanValue ENABLE_10_PITY;
    public static final ModConfigSpec.DoubleValue LEGENDARY_CHANCE;
    public static final ModConfigSpec.DoubleValue RARE_CHANCE;
    
    // ========== 卡池内容设置 ==========
    
    public static final ModConfigSpec.ConfigValue<String> STANDARD_POOL_OPERATORS;
    public static final ModConfigSpec.ConfigValue<String> LIMITED_POOL_OPERATORS;
    public static final ModConfigSpec.IntValue STANDARD_POOL_SIZE;
    public static final ModConfigSpec.IntValue LIMITED_POOL_SIZE;
    
    // ========== UI设置 ==========
    
    public static final ModConfigSpec.BooleanValue SHOW_PITY_COUNTER;
    public static final ModConfigSpec.BooleanValue SHOW_HISTORY;
    public static final ModConfigSpec.IntValue MAX_HISTORY_ENTRIES;
    
    static {
        BUILDER.push("gacha_settings");
        BUILDER.comment("卡池系统设置 - 修改后需要重启游戏生效");
        
        // 概率设置
        BUILDER.push("pity_settings");
        BUILDER.comment("保底系统设置");
        
        SOFT_PITY = BUILDER
            .comment("软保底抽数 (默认: 50)")
            .defineInRange("soft_pity", 50, 1, 100);
        
        HARD_PITY = BUILDER
            .comment("硬保底抽数 (默认: 89)")
            .defineInRange("hard_pity", 89, 1, 200);
        
        ENABLE_10_PITY = BUILDER
            .comment("10连保底 (默认: true)")
            .define("enable_10_pity", true);
        
        LEGENDARY_CHANCE = BUILDER
            .comment("传说干员基础概率 (默认: 0.02 = 2%)")
            .defineInRange("legendary_chance", 0.02, 0.0, 1.0);
        
        RARE_CHANCE = BUILDER
            .comment("稀有干员基础概率 (默认: 0.10 = 10%)")
            .defineInRange("rare_chance", 0.10, 0.0, 1.0);
        
        BUILDER.pop();
        
        // 卡池内容设置
        BUILDER.push("pool_content");
        BUILDER.comment("卡池内容设置 - 使用逗号分隔的干员ID列表");
        
        STANDARD_POOL_OPERATORS = BUILDER
            .comment("标准池干员列表 (逗号分隔)")
            .define("standard_pool_operators", "operator_amber,operator_crystal,operator_junwei,operator_aidera");
        
        LIMITED_POOL_OPERATORS = BUILDER
            .comment("限定池干员列表 (逗号分隔)")
            .define("limited_pool_operators", "operator_legend,operator_myth");
        
        STANDARD_POOL_SIZE = BUILDER
            .comment("标准池大小 (默认: 20)")
            .defineInRange("standard_pool_size", 20, 1, 100);
        
        LIMITED_POOL_SIZE = BUILDER
            .comment("限定池大小 (默认: 10)")
            .defineInRange("limited_pool_size", 10, 1, 100);
        
        BUILDER.pop();
        
        // UI设置
        BUILDER.push("ui_settings");
        BUILDER.comment("卡池UI设置");
        
        SHOW_PITY_COUNTER = BUILDER
            .comment("显示保底计数器 (默认: true)")
            .define("show_pity_counter", true);
        
        SHOW_HISTORY = BUILDER
            .comment("显示抽卡历史 (默认: true)")
            .define("show_history", true);
        
        MAX_HISTORY_ENTRIES = BUILDER
            .comment("最大历史记录条数 (默认: 50)")
            .defineInRange("max_history_entries", 50, 1, 1000);
        
        BUILDER.pop();
        
        BUILDER.pop();
        
        SPEC = BUILDER.build();
    }
    
    /**
     * 获取软保底抽数
     */
    public static int getSoftPity() {
        return SOFT_PITY.get();
    }
    
    /**
     * 获取硬保底抽数
     */
    public static int getHardPity() {
        return HARD_PITY.get();
    }
    
    /**
     * 是否启用10连保底
     */
    public static boolean is10PityEnabled() {
        return ENABLE_10_PITY.get();
    }
    
    /**
     * 获取传说干员概率
     */
    public static double getLegendaryChance() {
        return LEGENDARY_CHANCE.get();
    }
    
    /**
     * 获取稀有干员概率
     */
    public static double getRareChance() {
        return RARE_CHANCE.get();
    }
    
    /**
     * 获取标准池干员列表
     */
    public static String[] getStandardPoolOperators() {
        String configValue = STANDARD_POOL_OPERATORS.get();
        if (configValue == null || configValue.isEmpty()) {
            return new String[0];
        }
        return configValue.split(",");
    }
    
    /**
     * 获取限定池干员列表
     */
    public static String[] getLimitedPoolOperators() {
        String configValue = LIMITED_POOL_OPERATORS.get();
        if (configValue == null || configValue.isEmpty()) {
            return new String[0];
        }
        return configValue.split(",");
    }
    
    /**
     * 是否显示保底计数器
     */
    public static boolean isShowPityCounter() {
        return SHOW_PITY_COUNTER.get();
    }
    
    /**
     * 是否显示抽卡历史
     */
    public static boolean isShowHistory() {
        return SHOW_HISTORY.get();
    }
    
    /**
     * 获取最大历史记录条数
     */
    public static int getMaxHistoryEntries() {
        return MAX_HISTORY_ENTRIES.get();
    }
    
    /**
     * 检查卡池是否允许物品（从配置文件读取）
     * @param poolId 卡池ID
     * @return 是否允许物品
     */
    public static boolean isPoolAllowItems(String poolId) {
        // 根据卡池ID返回配置
        // 武器池默认允许物品，干员池默认不允许
        return poolId.startsWith("weapon_");
    }
    
    /**
     * 获取卡池物品列表（从配置文件读取）
     * @param poolId 卡池ID
     * @return 物品配置列表
     */
    public static List<String> getPoolItems(String poolId) {
        List<String> items = new ArrayList<>();
        
        // 根据卡池ID返回配置的物品列表
        if (poolId.equals("standard")) {
            // 标准池物品
            items.add("minecraft:iron_sword:4:1");
            items.add("minecraft:diamond_sword:5:1");
        } else if (poolId.equals("special")) {
            // 限定池物品
            items.add("minecraft:netherite_sword:6:1");
        } else if (poolId.startsWith("weapon_")) {
            // 武器池物品 - 从配置读取
            String[] weaponItems = getStandardPoolWeapons();
            for (String weapon : weaponItems) {
                items.add(weapon + ":4:1");
            }
        }
        
        return items;
    }
    
    /**
     * 解析物品配置字符串
     * 格式: "item_id:rarity:count"
     * @return [itemId, rarity, count] 或 null
     */
    public static String[] parseItemConfig(String itemConfig) {
        if (itemConfig == null || itemConfig.isEmpty()) {
            return null;
        }
        
        String[] parts = itemConfig.split(":");
        if (parts.length == 3) {
            return parts;
        }
        
        return null;
    }
    
    /**
     * 获取标准池武器列表（辅助方法）
     */
    private static String[] getStandardPoolWeapons() {
        // 可以从配置读取，这里返回默认值
        return new String[] {
            "endshopattribute:basic_sword",
            "endshopattribute:iron_sword_ender"
        };
    }
}
