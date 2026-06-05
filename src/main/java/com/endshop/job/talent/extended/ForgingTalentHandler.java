package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 锻造采矿天赋处理器
 * 处理采矿效率、锻造成功率、装备附魔、耐久等效果
 */
public class ForgingTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家锻造数据
    private static final Map<String, ForgingData> forgingDataMap = new HashMap<>();
    
    /**
     * 锻造数据结构
     */
    public static class ForgingData {
        public int miningSpeedBonus;      // 采矿速度加成
        public int craftSuccessBonus;     // 锻造成功率加成
        public int materialSaveBonus;     // 材料节约加成
        public int enchantChance;         // 附魔概率
        public int durabilityBonus;       // 耐久加成
        public int transformCount;        // 今日转化次数
        public long lastTransformDay;     // 上次转化日期
        
        public ForgingData() {
            this.miningSpeedBonus = 0;
            this.craftSuccessBonus = 0;
            this.materialSaveBonus = 0;
            this.enchantChance = 0;
            this.durabilityBonus = 0;
            this.transformCount = 0;
            this.lastTransformDay = 0;
        }
    }
    
    /**
     * 应用锻造天赋效果
     */
    public static void applyForgingTalents(Player player) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.get(playerId);
        
        if (data == null) return;
        
        // 应用采矿速度加成
        if (data.miningSpeedBonus > 0) {
            EndshopJob.LOGGER.debug("[锻造天赋] 采矿速度加成: +{}%", data.miningSpeedBonus);
        }
        
        // 应用锻造成功率加成
        if (data.craftSuccessBonus > 0) {
            EndshopJob.LOGGER.debug("[锻造天赋] 锻造成功率加成: +{}%", data.craftSuccessBonus);
        }
    }
    
    /**
     * 处理采矿效率
     */
    public static double processMiningSpeed(Player player, double baseSpeed, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        double speedMultiplier = 1.0;
        
        // 根据天赋属性设置采矿效率
        switch (talentAttribute.toLowerCase()) {
            case "mining_speed" -> speedMultiplier += 0.05;
            case "rare_ore_sense" -> speedMultiplier += 0.12;
            case "precise_mining" -> speedMultiplier += 0.20;
            case "ore_control" -> speedMultiplier += 0.30;
            case "ore_monopoly" -> speedMultiplier += 0.40;
            case "ore_god" -> speedMultiplier += 0.50;
        }
        
        data.miningSpeedBonus = (int)((speedMultiplier - 1.0) * 100);
        
        return baseSpeed * speedMultiplier;
    }
    
    /**
     * 处理锻造成功率
     */
    public static boolean processCraftSuccess(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        double successChance = 0.0;
        
        // 根据天赋属性设置成功率
        switch (talentAttribute.toLowerCase()) {
            case "craft_success" -> successChance = 0.08;
            case "master_crafter" -> successChance = 0.15;
            case "legendary" -> successChance = 0.20;
            case "artifact" -> successChance = 0.25;
            case "divine_craft" -> successChance = 0.30;
        }
        
        data.craftSuccessBonus = (int)(successChance * 100);
        
        // 检查是否成功
        return RANDOM.nextDouble() < successChance;
    }
    
    /**
     * 处理材料节约
     */
    public static boolean processMaterialSave(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        double saveChance = 0.0;
        
        // 根据天赋属性设置节约概率
        switch (talentAttribute.toLowerCase()) {
            case "material_save" -> saveChance = 0.08;
            case "smart_crafter" -> saveChance = 0.12;
            case "artisan" -> saveChance = 0.15;
        }
        
        data.materialSaveBonus = (int)(saveChance * 100);
        
        // 检查是否节约材料
        return RANDOM.nextDouble() < saveChance;
    }
    
    /**
     * 处理装备附魔
     */
    public static boolean processEnchant(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        double enchantChance = 0.0;
        
        // 根据天赋属性设置附魔概率
        switch (talentAttribute.toLowerCase()) {
            case "enchant" -> enchantChance = 0.08;
            case "advanced_enchant" -> enchantChance = 0.15;
            case "god_enchant" -> enchantChance = 0.25;
            case "top_enchant" -> enchantChance = 0.35;
            case "enchant_supreme" -> enchantChance = 0.50;
        }
        
        data.enchantChance = (int)(enchantChance * 100);
        
        // 检查是否附魔成功
        return RANDOM.nextDouble() < enchantChance;
    }
    
    /**
     * 处理装备耐久
     */
    public static double processDurability(Player player, double baseDurability, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        double durabilityMultiplier = 1.0;
        
        // 根据天赋属性设置耐久加成
        switch (talentAttribute.toLowerCase()) {
            case "durability" -> durabilityMultiplier = 1.30;
            case "armor_reinforce" -> durabilityMultiplier = 1.08;
            case "permanent_repair" -> durabilityMultiplier = 1.50;
            case "repair_boost" -> durabilityMultiplier = 1.20;
            case "repair_god" -> durabilityMultiplier = 2.00;
            case "repair_infinite" -> durabilityMultiplier = 999.0;  // 几乎无限
        }
        
        data.durabilityBonus = (int)((durabilityMultiplier - 1.0) * 100);
        
        return baseDurability * durabilityMultiplier;
    }
    
    /**
     * 处理材料转化
     */
    public static boolean processMaterialTransform(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ForgingData data = forgingDataMap.computeIfAbsent(playerId, k -> new ForgingData());
        
        // 检查每日限制
        long currentDay = System.currentTimeMillis() / (24 * 60 * 60 * 1000);
        if (data.lastTransformDay != currentDay) {
            data.transformCount = 0;
            data.lastTransformDay = currentDay;
        }
        
        // 检查是否超过每日限制
        int maxTransforms = switch (talentAttribute.toLowerCase()) {
            case "material_transform" -> 10;
            case "omni_transform" -> 20;
            default -> 0;
        };
        
        if (data.transformCount >= maxTransforms) {
            EndshopJob.LOGGER.debug("[锻造天赋] 今日材料转化次数已用尽！");
            return false;
        }
        
        double transformChance = 0.10;  // 10%转化率
        
        // 检查是否转化成功
        if (RANDOM.nextDouble() < transformChance) {
            data.transformCount++;
            EndshopJob.LOGGER.debug("[锻造天赋] 材料转化成功！今日剩余次数: {}", maxTransforms - data.transformCount);
            return true;
        }
        
        return false;
    }
    
    /**
     * 处理装备修复
     */
    public static boolean processRepair(Player player, String talentAttribute) {
        double bonusChance = 0.0;
        
        // 根据天赋属性设置修复加成
        switch (talentAttribute.toLowerCase()) {
            case "repair_boost" -> bonusChance = 0.15;
            case "repair_god" -> bonusChance = 0.30;
            case "repair_infinite" -> bonusChance = 1.0;
        }
        
        // 检查是否触发临时属性提升
        if (RANDOM.nextDouble() < bonusChance) {
            EndshopJob.LOGGER.debug("[锻造天赋] 修复触发临时属性提升！");
            return true;
        }
        
        return false;
    }
    
    /**
     * 处理装备传承
     */
    public static int processInherit(Player player, String talentAttribute) {
        int maxInherits = switch (talentAttribute.toLowerCase()) {
            case "inherit_god" -> 5;
            case "inherit_omni" -> 10;
            case "lossless_inherit" -> 3;
            default -> 1;
        };
        
        EndshopJob.LOGGER.debug("[锻造天赋] 装备传承：最多可传承 {} 件装备", maxInherits);
        return maxInherits;
    }
    
    /**
     * 清除玩家锻造数据
     */
    public static void clearForgingData(Player player) {
        forgingDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家锻造数据
     */
    public static ForgingData getForgingData(Player player) {
        return forgingDataMap.get(player.getUUID().toString());
    }
}
