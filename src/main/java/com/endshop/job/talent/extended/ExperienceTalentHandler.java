package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 经验值天赋处理器
 * 处理经验值获取加成、等级提升等效果
 */
public class ExperienceTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家经验数据
    private static final Map<String, ExpData> expDataMap = new HashMap<>();
    
    /**
     * 经验数据结构
     */
    public static class ExpData {
        public double expBonus;           // 经验值加成百分比
        public int levelBonus;            // 等级加成
        public boolean doubleExpActive;   // 是否激活双倍经验
        
        public ExpData() {
            this.expBonus = 0;
            this.levelBonus = 0;
            this.doubleExpActive = false;
        }
    }
    
    /**
     * 应用经验天赋效果
     */
    public static void applyExperienceTalents(Player player) {
        String playerId = player.getUUID().toString();
        ExpData data = expDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.expBonus > 0) {
            EndshopJob.LOGGER.debug("[经验天赋] 经验值加成: +{}%", (int)(data.expBonus * 100));
        }
    }
    
    /**
     * 处理经验值获取
     */
    public static int processExpGain(Player player, int baseExp, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ExpData data = expDataMap.computeIfAbsent(playerId, k -> new ExpData());
        
        double expMultiplier = 1.0;
        
        // 根据天赋属性设置经验加成
        switch (talentAttribute.toLowerCase()) {
            case "exp_gain" -> expMultiplier += 0.10;
            case "exp_boost" -> expMultiplier += 0.20;
            case "exp_master" -> expMultiplier += 0.35;
            case "exp_god" -> expMultiplier += 0.50;
            case "double_exp" -> {
                expMultiplier += 1.0;  // 双倍经验
                data.doubleExpActive = true;
            }
        }
        
        data.expBonus = expMultiplier - 1.0;
        
        int finalExp = (int)(baseExp * expMultiplier);
        
        if (finalExp != baseExp) {
            EndshopJob.LOGGER.debug("[经验天赋] 经验值从 {} 提升至 {}", baseExp, finalExp);
        }
        
        return finalExp;
    }
    
    /**
     * 处理等级加成
     */
    public static int processLevelBonus(Player player, int baseLevel, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ExpData data = expDataMap.computeIfAbsent(playerId, k -> new ExpData());
        
        int levelBonus = 0;
        
        // 根据天赋属性设置等级加成
        switch (talentAttribute.toLowerCase()) {
            case "level_up" -> levelBonus = 1;
            case "level_boost" -> levelBonus = 2;
            case "level_master" -> levelBonus = 3;
        }
        
        data.levelBonus = levelBonus;
        
        return baseLevel + levelBonus;
    }
    
    /**
     * 检查是否有双倍经验
     */
    public static boolean hasDoubleExp(Player player) {
        String playerId = player.getUUID().toString();
        ExpData data = expDataMap.get(playerId);
        
        if (data == null) return false;
        return data.doubleExpActive;
    }
    
    /**
     * 清除玩家经验数据
     */
    public static void clearExpData(Player player) {
        expDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家经验数据
     */
    public static ExpData getExpData(Player player) {
        return expDataMap.get(player.getUUID().toString());
    }
}
