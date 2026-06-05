package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 智慧魔法天赋处理器
 * 处理智慧增幅、神级智慧、不朽智慧等效果
 */
public class WisdomTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家智慧数据
    private static final Map<String, WisdomData> wisdomDataMap = new HashMap<>();
    
    /**
     * 智慧数据结构
     */
    public static class WisdomData {
        public double wisdomBonus;          // 智慧加成百分比
        public int wisdomLevel;             // 智慧等级
        public double manaEfficiency;       // 魔力效率
        
        public WisdomData() {
            this.wisdomBonus = 0;
            this.wisdomLevel = 0;
            this.manaEfficiency = 1.0;
        }
    }
    
    /**
     * 应用智慧天赋效果
     */
    public static void applyWisdomTalents(Player player) {
        String playerId = player.getUUID().toString();
        WisdomData data = wisdomDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.wisdomBonus > 0) {
            EndshopJob.LOGGER.debug("[智慧天赋] 智慧加成: +{}%", (int)(data.wisdomBonus * 100));
        }
        
        if (data.manaEfficiency > 1.0) {
            EndshopJob.LOGGER.debug("[智慧天赋] 魔力效率: x{}", data.manaEfficiency);
        }
    }
    
    /**
     * 处理智慧增幅
     */
    public static double processWisdomBoost(Player player, double baseValue, String talentAttribute) {
        String playerId = player.getUUID().toString();
        WisdomData data = wisdomDataMap.computeIfAbsent(playerId, k -> new WisdomData());
        
        double boostMultiplier = 1.0;
        int level = 0;
        
        // 根据天赋属性设置智慧增幅
        switch (talentAttribute.toLowerCase()) {
            case "wisdom_boost_1" -> { boostMultiplier += 0.03; level = 1; }
            case "wisdom_boost_2" -> { boostMultiplier += 0.06; level = 2; }
            case "wisdom_boost_3" -> { boostMultiplier += 0.09; level = 3; }
            case "wisdom_boost_4" -> { boostMultiplier += 0.12; level = 4; }
            case "wisdom_boost_5" -> { boostMultiplier += 0.15; level = 5; }
            case "wisdom_boost_6" -> { boostMultiplier += 0.18; level = 6; }
            case "wisdom_boost_7" -> { boostMultiplier += 0.21; level = 7; }
            case "wisdom_boost_8" -> { boostMultiplier += 0.24; level = 8; }
            case "wisdom_boost_9" -> { boostMultiplier += 0.27; level = 9; }
            case "wisdom_boost_10" -> { boostMultiplier += 0.30; level = 10; }
            case "wisdom_god" -> { boostMultiplier += 0.40; level = 11; }
            case "wisdom_immortal" -> { boostMultiplier += 0.50; level = 12; }
            case "wisdom_eternal" -> { boostMultiplier += 0.60; level = 13; }
            case "wisdom_supreme" -> { boostMultiplier += 0.75; level = 14; }
        }
        
        data.wisdomBonus = boostMultiplier - 1.0;
        data.wisdomLevel = level;
        
        return baseValue * boostMultiplier;
    }
    
    /**
     * 处理魔力效率
     */
    public static float processManaEfficiency(Player player, float baseCost, String talentAttribute) {
        String playerId = player.getUUID().toString();
        WisdomData data = wisdomDataMap.computeIfAbsent(playerId, k -> new WisdomData());
        
        float efficiency = 1.0f;
        
        // 根据天赋属性设置魔力效率（降低消耗）
        switch (talentAttribute.toLowerCase()) {
            case "wisdom_god" -> efficiency = 0.85f;  // 减少15%消耗
            case "wisdom_immortal" -> efficiency = 0.75f;  // 减少25%消耗
            case "wisdom_eternal" -> efficiency = 0.65f;  // 减少35%消耗
            case "wisdom_supreme" -> efficiency = 0.50f;  // 减少50%消耗
        }
        
        data.manaEfficiency = 1.0f / efficiency;
        
        return baseCost * efficiency;
    }
    
    /**
     * 清除玩家智慧数据
     */
    public static void clearWisdomData(Player player) {
        wisdomDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家智慧数据
     */
    public static WisdomData getWisdomData(Player player) {
        return wisdomDataMap.get(player.getUUID().toString());
    }
}
