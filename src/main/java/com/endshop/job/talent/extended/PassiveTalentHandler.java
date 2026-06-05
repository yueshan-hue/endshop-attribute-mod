package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 被动技能天赋处理器
 * 处理被动技能增幅、神级被动、被动叠加等效果
 */
public class PassiveTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家被动数据
    private static final Map<String, PassiveData> passiveDataMap = new HashMap<>();
    
    /**
     * 被动数据结构
     */
    public static class PassiveData {
        public double passiveBonus;         // 被动技能加成
        public int passiveLevel;            // 被动等级
        public boolean canStack;            // 是否可以叠加
        public int stackCount;              // 当前叠加层数
        
        public PassiveData() {
            this.passiveBonus = 0;
            this.passiveLevel = 0;
            this.canStack = false;
            this.stackCount = 0;
        }
    }
    
    /**
     * 应用被动技能天赋效果
     */
    public static void applyPassiveTalents(Player player) {
        String playerId = player.getUUID().toString();
        PassiveData data = passiveDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.passiveBonus > 0) {
            EndshopJob.LOGGER.debug("[被动天赋] 被动技能加成: +{}%", (int)(data.passiveBonus * 100));
        }
    }
    
    /**
     * 处理被动技能增幅
     */
    public static double processPassiveBoost(Player player, double baseValue, String talentAttribute) {
        String playerId = player.getUUID().toString();
        PassiveData data = passiveDataMap.computeIfAbsent(playerId, k -> new PassiveData());
        
        double boostMultiplier = 1.0;
        int level = 0;
        
        // 根据天赋属性设置被动增幅
        switch (talentAttribute.toLowerCase()) {
            case "passive_boost_1" -> { boostMultiplier += 0.05; level = 1; }
            case "passive_boost_2" -> { boostMultiplier += 0.10; level = 2; }
            case "passive_boost_3" -> { boostMultiplier += 0.15; level = 3; }
            case "passive_boost_4" -> { boostMultiplier += 0.20; level = 4; }
            case "passive_boost_5" -> { boostMultiplier += 0.25; level = 5; }
            case "passive_boost_6" -> { boostMultiplier += 0.30; level = 6; }
            case "passive_boost_7" -> { boostMultiplier += 0.35; level = 7; }
            case "passive_boost_8" -> { boostMultiplier += 0.40; level = 8; }
            case "passive_boost_9" -> { boostMultiplier += 0.45; level = 9; }
            case "passive_boost_10" -> { boostMultiplier += 0.50; level = 10; }
            case "passive_god" -> { boostMultiplier += 0.60; level = 11; }
        }
        
        data.passiveBonus = boostMultiplier - 1.0;
        data.passiveLevel = level;
        
        return baseValue * boostMultiplier;
    }
    
    /**
     * 处理被动叠加
     */
    public static double processPassiveStack(Player player, double baseValue, String talentAttribute) {
        String playerId = player.getUUID().toString();
        PassiveData data = passiveDataMap.computeIfAbsent(playerId, k -> new PassiveData());
        
        if (talentAttribute.toLowerCase().equals("passive_stack")) {
            data.canStack = true;
            data.stackCount++;
            
            // 每层叠加5%效果，最多10层
            int maxStacks = 10;
            int currentStacks = Math.min(data.stackCount, maxStacks);
            double stackMultiplier = 1.0 + (currentStacks * 0.05);
            
            EndshopJob.LOGGER.debug("[被动天赋] 被动叠加：第 {} 层，倍率 {}", currentStacks, stackMultiplier);
            
            return baseValue * stackMultiplier;
        }
        
        return baseValue;
    }
    
    /**
     * 处理战吼终极技
     */
    public static boolean processBattleCryUltimate(Player player, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("battle_cry_ultimate")) {
            // 战吼：提升周围队友的攻击力和防御力
            EndshopJob.LOGGER.debug("[被动天赋] 战吼终极技触发！");
            return true;
        }
        return false;
    }
    
    /**
     * 清除玩家被动数据
     */
    public static void clearPassiveData(Player player) {
        passiveDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家被动数据
     */
    public static PassiveData getPassiveData(Player player) {
        return passiveDataMap.get(player.getUUID().toString());
    }
}
