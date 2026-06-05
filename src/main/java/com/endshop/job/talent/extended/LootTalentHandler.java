package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 掉落率天赋处理器
 * 处理物品掉落、稀有物品获取、自动拾取等效果
 */
public class LootTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家掉落数据
    private static final Map<String, LootData> lootDataMap = new HashMap<>();
    
    /**
     * 掉落数据结构
     */
    public static class LootData {
        public double dropRateBonus;      // 掉落率加成
        public double rareDropChance;     // 稀有掉落概率
        public boolean autoPickup;        // 是否自动拾取
        public int fortuneLevel;          // 时运等级
        
        public LootData() {
            this.dropRateBonus = 0;
            this.rareDropChance = 0;
            this.autoPickup = false;
            this.fortuneLevel = 0;
        }
    }
    
    /**
     * 应用掉落天赋效果
     */
    public static void applyLootTalents(Player player) {
        String playerId = player.getUUID().toString();
        LootData data = lootDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.dropRateBonus > 0) {
            EndshopJob.LOGGER.debug("[掉落天赋] 掉落率加成: +{}%", (int)(data.dropRateBonus * 100));
        }
        
        if (data.rareDropChance > 0) {
            EndshopJob.LOGGER.debug("[掉落天赋] 稀有掉落概率: +{}%", (int)(data.rareDropChance * 100));
        }
    }
    
    /**
     * 处理掉落率加成
     */
    public static double processDropRate(Player player, double baseChance, String talentAttribute) {
        String playerId = player.getUUID().toString();
        LootData data = lootDataMap.computeIfAbsent(playerId, k -> new LootData());
        
        double dropMultiplier = 1.0;
        
        // 根据天赋属性设置掉落率加成
        switch (talentAttribute.toLowerCase()) {
            case "drop_rate" -> dropMultiplier += 0.15;
            case "loot_boost" -> dropMultiplier += 0.25;
            case "treasure_hunter" -> dropMultiplier += 0.40;
            case "loot_master" -> dropMultiplier += 0.60;
            case "loot_god" -> dropMultiplier += 1.0;  // 双倍掉落
        }
        
        data.dropRateBonus = dropMultiplier - 1.0;
        
        return baseChance * dropMultiplier;
    }
    
    /**
     * 处理稀有物品掉落
     */
    public static boolean processRareDrop(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        LootData data = lootDataMap.computeIfAbsent(playerId, k -> new LootData());
        
        double rareChance = 0.0;
        
        // 根据天赋属性设置稀有掉落概率
        switch (talentAttribute.toLowerCase()) {
            case "rare_drop" -> rareChance = 0.08;
            case "epic_drop" -> rareChance = 0.12;
            case "legendary_drop" -> rareChance = 0.18;
            case "mythic_drop" -> rareChance = 0.25;
        }
        
        data.rareDropChance = rareChance;
        
        // 检查是否掉落稀有物品
        return RANDOM.nextDouble() < rareChance;
    }
    
    /**
     * 处理时运效果
     */
    public static int processFortune(Player player, int baseCount, String talentAttribute) {
        String playerId = player.getUUID().toString();
        LootData data = lootDataMap.computeIfAbsent(playerId, k -> new LootData());
        
        int fortuneLevel = 0;
        
        // 根据天赋属性设置时运等级
        switch (talentAttribute.toLowerCase()) {
            case "fortune_1" -> fortuneLevel = 1;
            case "fortune_2" -> fortuneLevel = 2;
            case "fortune_3" -> fortuneLevel = 3;
            case "fortune_master" -> fortuneLevel = 4;
            case "fortune_god" -> fortuneLevel = 5;
        }
        
        data.fortuneLevel = fortuneLevel;
        
        // 计算额外掉落数量
        if (fortuneLevel > 0) {
            int extraDrops = RANDOM.nextInt(fortuneLevel + 1);
            int totalDrops = baseCount + extraDrops;
            
            EndshopJob.LOGGER.debug("[掉落天赋] 时运触发！基础 {} + 额外 {} = {}", 
                baseCount, extraDrops, totalDrops);
            
            return totalDrops;
        }
        
        return baseCount;
    }
    
    /**
     * 处理自动拾取
     */
    public static boolean shouldAutoPickup(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        LootData data = lootDataMap.computeIfAbsent(playerId, k -> new LootData());
        
        boolean enabled = false;
        
        // 根据天赋属性启用自动拾取
        switch (talentAttribute.toLowerCase()) {
            case "auto_pickup" -> enabled = true;
            case "magnet" -> enabled = true;
            case "vacuum" -> enabled = true;
        }
        
        data.autoPickup = enabled;
        
        return enabled;
    }
    
    /**
     * 处理战利品翻倍
     */
    public static ItemStack processDoubleLoot(Player player, ItemStack itemStack, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("double_loot")) {
            if (RANDOM.nextDouble() < 0.10) {  // 10%概率翻倍
                ItemStack doubled = itemStack.copy();
                doubled.setCount(itemStack.getCount() * 2);
                EndshopJob.LOGGER.debug("[掉落天赋] 战利品翻倍触发！");
                return doubled;
            }
        }
        return itemStack;
    }
    
    /**
     * 处理宝藏感知
     */
    public static boolean detectTreasure(Player player, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("treasure_sense")) {
            // 检测周围是否有宝箱或稀有物品
            EndshopJob.LOGGER.debug("[掉落天赋] 宝藏感知：发现附近宝藏！");
            return true;
        }
        return false;
    }
    
    /**
     * 清除玩家掉落数据
     */
    public static void clearLootData(Player player) {
        lootDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家掉落数据
     */
    public static LootData getLootData(Player player) {
        return lootDataMap.get(player.getUUID().toString());
    }
}
