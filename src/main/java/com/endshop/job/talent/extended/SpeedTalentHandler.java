package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 速度机动天赋处理器
 * 处理移动速度、攻击速度、敏捷等效果
 */
public class SpeedTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家速度数据
    private static final Map<String, SpeedData> speedDataMap = new HashMap<>();
    
    /**
     * 速度数据结构
     */
    public static class SpeedData {
        public double movementSpeedBonus;   // 移动速度加成
        public double attackSpeedBonus;     // 攻击速度加成
        public double allSpeedBonus;        // 全属性速度加成
        
        public SpeedData() {
            this.movementSpeedBonus = 0;
            this.attackSpeedBonus = 0;
            this.allSpeedBonus = 0;
        }
    }
    
    /**
     * 应用速度天赋效果
     */
    public static void applySpeedTalents(Player player) {
        String playerId = player.getUUID().toString();
        SpeedData data = speedDataMap.get(playerId);
        
        if (data == null) return;
        
        // 应用移动速度加成
        if (data.movementSpeedBonus > 0) {
            AttributeInstance speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                    EndshopJob.MODID,
                    "talent_movement_speed"
                );
                
                // 移除旧的修饰符
                speed.removeModifier(modifierId);
                
                // 添加新的修饰符
                AttributeModifier modifier = new AttributeModifier(
                    modifierId,
                    data.movementSpeedBonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                );
                speed.addPermanentModifier(modifier);
                
                EndshopJob.LOGGER.debug("[速度天赋] 移动速度加成: +{}%", (int)(data.movementSpeedBonus * 100));
            }
        }
        
        // 应用攻击速度加成
        if (data.attackSpeedBonus > 0) {
            AttributeInstance attackSpeed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
            if (attackSpeed != null) {
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                    EndshopJob.MODID,
                    "talent_attack_speed"
                );
                
                attackSpeed.removeModifier(modifierId);
                
                AttributeModifier modifier = new AttributeModifier(
                    modifierId,
                    data.attackSpeedBonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                );
                attackSpeed.addPermanentModifier(modifier);
                
                EndshopJob.LOGGER.debug("[速度天赋] 攻击速度加成: +{}%", (int)(data.attackSpeedBonus * 100));
            }
        }
    }
    
    /**
     * 处理移动速度
     */
    public static double processMovementSpeed(Player player, double baseSpeed, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SpeedData data = speedDataMap.computeIfAbsent(playerId, k -> new SpeedData());
        
        double speedMultiplier = 1.0;
        
        // 根据天赋属性设置移动速度加成
        switch (talentAttribute.toLowerCase()) {
            case "movement_speed" -> speedMultiplier += 0.05;
            case "all_speed" -> speedMultiplier += 0.08;
            case "agile_warrior" -> speedMultiplier += 0.12;
            case "rush_dodge" -> speedMultiplier += 0.15;
            case "speed_master" -> speedMultiplier += 0.20;
            case "movement_speed_god" -> speedMultiplier += 0.30;
            case "universal_speed" -> speedMultiplier += 0.25;
        }
        
        data.movementSpeedBonus = speedMultiplier - 1.0;
        
        return baseSpeed * speedMultiplier;
    }
    
    /**
     * 处理攻击速度
     */
    public static double processAttackSpeed(Player player, double baseSpeed, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SpeedData data = speedDataMap.computeIfAbsent(playerId, k -> new SpeedData());
        
        double speedMultiplier = 1.0;
        
        // 根据天赋属性设置攻击速度加成
        switch (talentAttribute.toLowerCase()) {
            case "attack_speed" -> speedMultiplier += 0.08;
            case "rapid_strike" -> speedMultiplier += 0.15;
            case "attack_speed_god" -> speedMultiplier += 0.25;
        }
        
        data.attackSpeedBonus = speedMultiplier - 1.0;
        
        return baseSpeed * speedMultiplier;
    }
    
    /**
     * 处理冲刺击杀效果
     */
    public static boolean processRushKill(Player player, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("rush_kill")) {
            // 冲刺状态下击杀敌人刷新技能冷却
            EndshopJob.LOGGER.debug("[速度天赋] 冲刺击杀触发！刷新技能冷却");
            return true;
        }
        return false;
    }
    
    /**
     * 清除玩家速度数据
     */
    public static void clearSpeedData(Player player) {
        speedDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家速度数据
     */
    public static SpeedData getSpeedData(Player player) {
        return speedDataMap.get(player.getUUID().toString());
    }
}
