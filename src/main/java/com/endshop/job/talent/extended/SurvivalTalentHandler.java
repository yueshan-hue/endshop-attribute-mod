package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 生存恢复天赋处理器
 * 处理生命恢复、摔落保护、无损修复等效果
 */
public class SurvivalTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家生存数据
    private static final Map<String, SurvivalData> survivalDataMap = new HashMap<>();
    
    /**
     * 生存数据结构
     */
    public static class SurvivalData {
        public double regenBonus;           // 恢复加成
        public boolean fallProtection;      // 是否免疫摔落伤害
        public float fallDamageReduction;   // 摔落伤害减免
        
        public SurvivalData() {
            this.regenBonus = 0;
            this.fallProtection = false;
            this.fallDamageReduction = 1.0f;
        }
    }
    
    /**
     * 应用生存天赋效果
     */
    public static void applySurvivalTalents(Player player) {
        String playerId = player.getUUID().toString();
        SurvivalData data = survivalDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.regenBonus > 0) {
            EndshopJob.LOGGER.debug("[生存天赋] 生命恢复加成: +{}%", (int)(data.regenBonus * 100));
        }
        
        if (data.fallProtection) {
            EndshopJob.LOGGER.debug("[生存天赋] 摔落保护已激活");
        }
    }
    
    /**
     * 处理生命恢复
     */
    public static float processRegen(Player player, float baseRegen, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SurvivalData data = survivalDataMap.computeIfAbsent(playerId, k -> new SurvivalData());
        
        float regenMultiplier = 1.0f;
        
        // 根据天赋属性设置恢复加成
        switch (talentAttribute.toLowerCase()) {
            case "regen" -> regenMultiplier += 0.10f;
            case "regen_master" -> regenMultiplier += 0.25f;
            case "life_steal" -> regenMultiplier += 0.15f;
        }
        
        data.regenBonus = regenMultiplier - 1.0;
        
        return baseRegen * regenMultiplier;
    }
    
    /**
     * 处理摔落伤害
     */
    public static float processFallDamage(Player player, float baseDamage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SurvivalData data = survivalDataMap.computeIfAbsent(playerId, k -> new SurvivalData());
        
        float damageMultiplier = 1.0f;
        
        // 根据天赋属性设置摔落保护
        switch (talentAttribute.toLowerCase()) {
            case "fall_protection" -> {
                damageMultiplier = 0.5f;  // 减少50%摔落伤害
                data.fallProtection = true;
            }
            case "fall_damage_god" -> {
                damageMultiplier = 0.0f;  // 完全免疫摔落伤害
                data.fallProtection = true;
                data.fallDamageReduction = 0.0f;
            }
            case "feather_fall" -> damageMultiplier = 0.3f;  // 减少70%摔落伤害
        }
        
        data.fallDamageReduction = damageMultiplier;
        
        return baseDamage * damageMultiplier;
    }
    
    /**
     * 处理无损修复
     */
    public static boolean processLosslessRepair(Player player, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("lossless_repair")) {
            // 修复装备时不消耗材料
            EndshopJob.LOGGER.debug("[生存天赋] 无损修复触发！不消耗材料");
            return true;
        }
        return false;
    }
    
    /**
     * 处理转化加成
     */
    public static double processTransformBonus(Player player, double baseValue, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("transform_bonus")) {
            // 材料转化成功率提升
            double bonus = 0.15;  // +15%成功率
            EndshopJob.LOGGER.debug("[生存天赋] 转化加成触发！成功率+{}%", (int)(bonus * 100));
            return baseValue + bonus;
        }
        return baseValue;
    }
    
    /**
     * 清除玩家生存数据
     */
    public static void clearSurvivalData(Player player) {
        survivalDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家生存数据
     */
    public static SurvivalData getSurvivalData(Player player) {
        return survivalDataMap.get(player.getUUID().toString());
    }
}
