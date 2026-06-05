package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 职业精通天赋处理器
 * 处理职业增幅、武器大师、神级加成等效果
 */
public class ProfessionTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家职业数据
    private static final Map<String, ProfessionData> professionDataMap = new HashMap<>();
    
    /**
     * 职业数据结构
     */
    public static class ProfessionData {
        public double professionBonus;      // 职业增幅百分比
        public int professionLevel;         // 职业等级
        public double weaponMastery;        // 武器大师加成
        public double bonusGod;             // 神级加成
        
        public ProfessionData() {
            this.professionBonus = 0;
            this.professionLevel = 0;
            this.weaponMastery = 0;
            this.bonusGod = 0;
        }
    }
    
    /**
     * 应用职业精通天赋效果
     */
    public static void applyProfessionTalents(Player player) {
        String playerId = player.getUUID().toString();
        ProfessionData data = professionDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.professionBonus > 0) {
            EndshopJob.LOGGER.debug("[职业天赋] 职业增幅: +{}%", (int)(data.professionBonus * 100));
        }
        
        if (data.weaponMastery > 0) {
            EndshopJob.LOGGER.debug("[职业天赋] 武器大师: +{}%", (int)(data.weaponMastery * 100));
        }
    }
    
    /**
     * 处理职业增幅
     */
    public static double processProfessionBoost(Player player, double baseValue, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ProfessionData data = professionDataMap.computeIfAbsent(playerId, k -> new ProfessionData());
        
        double boostMultiplier = 1.0;
        int level = 0;
        
        // 根据天赋属性设置职业增幅
        switch (talentAttribute.toLowerCase()) {
            case "profession_boost_1" -> { boostMultiplier += 0.04; level = 1; }
            case "profession_boost_2" -> { boostMultiplier += 0.08; level = 2; }
            case "profession_boost_3" -> { boostMultiplier += 0.12; level = 3; }
            case "profession_boost_4" -> { boostMultiplier += 0.16; level = 4; }
            case "profession_boost_5" -> { boostMultiplier += 0.20; level = 5; }
            case "profession_boost_6" -> { boostMultiplier += 0.24; level = 6; }
            case "profession_boost_7" -> { boostMultiplier += 0.28; level = 7; }
            case "profession_boost_8" -> { boostMultiplier += 0.32; level = 8; }
            case "profession_boost_9" -> { boostMultiplier += 0.36; level = 9; }
            case "profession_boost_10" -> { boostMultiplier += 0.40; level = 10; }
        }
        
        data.professionBonus = boostMultiplier - 1.0;
        data.professionLevel = level;
        
        return baseValue * boostMultiplier;
    }
    
    /**
     * 处理武器大师
     */
    public static double processWeaponMaster(Player player, double baseDamage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ProfessionData data = professionDataMap.computeIfAbsent(playerId, k -> new ProfessionData());
        
        double masteryMultiplier = 1.0;
        
        // 根据天赋属性设置武器大师效果
        switch (talentAttribute.toLowerCase()) {
            case "weapon_master" -> masteryMultiplier += 0.15;
            case "weapon_master_god" -> masteryMultiplier += 0.30;
        }
        
        data.weaponMastery = masteryMultiplier - 1.0;
        
        return baseDamage * masteryMultiplier;
    }
    
    /**
     * 处理神级加成
     */
    public static double processBonusGod(Player player, double baseValue, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ProfessionData data = professionDataMap.computeIfAbsent(playerId, k -> new ProfessionData());
        
        double godMultiplier = 1.0;
        
        // 根据天赋属性设置神级加成
        switch (talentAttribute.toLowerCase()) {
            case "bonus_god" -> godMultiplier += 0.25;
            case "boost_god" -> godMultiplier += 0.30;
            case "stack_god" -> godMultiplier += 0.35;
        }
        
        data.bonusGod = godMultiplier - 1.0;
        
        return baseValue * godMultiplier;
    }
    
    /**
     * 清除玩家职业数据
     */
    public static void clearProfessionData(Player player) {
        professionDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家职业数据
     */
    public static ProfessionData getProfessionData(Player player) {
        return professionDataMap.get(player.getUUID().toString());
    }
}
