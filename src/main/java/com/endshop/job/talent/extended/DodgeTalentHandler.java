package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 闪避反击天赋处理器
 * 处理闪避、反击、残影、瞬移等敏捷系天赋效果
 */
public class DodgeTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 闪避数据（按玩家UUID）
    private static final Map<String, DodgeData> dodgeDataMap = new HashMap<>();
    
    /**
     * 闪避数据结构
     */
    public static class DodgeData {
        public int lastDodgeTick;       // 上次闪避tick
        public boolean canCounter;      // 是否可以反击
        public int counterDamage;       // 反击伤害加成
        
        public DodgeData() {
            this.lastDodgeTick = 0;
            this.canCounter = false;
            this.counterDamage = 0;
        }
    }
    
    /**
     * 处理闪避效果
     */
    public static boolean processDodge(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        DodgeData data = dodgeDataMap.computeIfAbsent(playerId, k -> new DodgeData());
        
        double dodgeChance = 0.0;
        
        // 根据天赋属性设置闪避率
        switch (talentAttribute.toLowerCase()) {
            case "dodge" -> dodgeChance = 0.08;
            case "flex" -> dodgeChance = 0.10;
            case "aoe_dodge" -> dodgeChance = 0.12;
            case "all_dodge" -> dodgeChance = 0.15;
            case "dodge_invincible" -> dodgeChance = 0.25;
            case "dodge_master" -> dodgeChance = 0.20;
            case "phantom" -> dodgeChance = 0.20;
        }
        
        // 检查是否闪避成功
        if (RANDOM.nextDouble() < dodgeChance) {
            data.lastDodgeTick = player.tickCount;
            data.canCounter = true;
            
            EndshopJob.LOGGER.debug("[战斗天赋] 闪避成功！闪避率: {}%", dodgeChance * 100);
            return true;
        }
        
        return false;
    }
    
    /**
     * 处理反击效果
     */
    public static double processCounterAttack(Player player, LivingEntity attacker, double baseDamage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        DodgeData data = dodgeDataMap.get(playerId);
        
        if (data == null || !data.canCounter) return baseDamage;
        
        // 消耗反击机会
        data.canCounter = false;
        
        double counterDamage = baseDamage;
        boolean shouldStun = false;
        
        // 根据天赋属性设置反击效果
        switch (talentAttribute.toLowerCase()) {
            case "counter" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.2;
            }
            case "counter_boost" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.35;
                if (RANDOM.nextDouble() < 0.03) {
                    shouldStun = true;
                }
            }
            case "counter_stun" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.3;
                if (RANDOM.nextDouble() < 0.05) {
                    shouldStun = true;
                }
            }
            case "counter_master" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.8;
                if (RANDOM.nextDouble() < 0.10) {
                    shouldStun = true;
                }
            }
            case "dodge_counter" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.3;
            }
            case "counter_teleport" -> {
                counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * 0.4;
                // 瞬移到敌人身后
                teleportBehindPlayer(player, attacker);
            }
        }
        
        // 对攻击者造成反击伤害
        if (counterDamage > 0) {
            attacker.hurt(player.damageSources().playerAttack(player), (float)counterDamage);
            EndshopJob.LOGGER.debug("[战斗天赋] 反击触发！造成 {} 伤害", counterDamage);
            
            // 眩晕效果
            if (shouldStun) {
                EndshopJob.LOGGER.debug("[战斗天赋] 反击眩晕触发！");
            }
        }
        
        return baseDamage;
    }
    
    /**
     * 处理残影效果
     */
    public static void processAfterimage(Player player, String talentAttribute) {
        double damagePercent = 0.0;
        int imageCount = 0;
        int duration = 40;  // 2秒
        
        // 根据天赋属性设置残影效果
        switch (talentAttribute.toLowerCase()) {
            case "afterimage" -> {
                if (RANDOM.nextDouble() < 0.08) {
                    imageCount = 1;
                    damagePercent = 0.05;
                }
            }
            case "multi_image" -> {
                if (RANDOM.nextDouble() < 0.10) {
                    imageCount = 2;
                    damagePercent = 0.08;
                    duration = 40;
                }
            }
            case "image_trap" -> {
                if (RANDOM.nextDouble() < 0.12) {
                    imageCount = 2;
                    damagePercent = 0.10;
                    // 残影会主动吸引敌人
                    EndshopJob.LOGGER.debug("[战斗天赋] 残影诱敌触发！");
                }
            }
            case "image_copy" -> {
                if (RANDOM.nextDouble() < 0.15) {
                    imageCount = 1;
                    damagePercent = 0.60;
                    duration = 60;
                    // 残影复制技能效果
                    EndshopJob.LOGGER.debug("[战斗天赋] 残影复制触发！");
                }
            }
            case "copy_boost" -> {
                imageCount = 1;
                damagePercent = 0.80;
                duration = 60;
            }
            case "image_master" -> {
                imageCount = 8;
                damagePercent = 0.35;
                duration = 80;
            }
            case "thousand_image" -> {
                imageCount = 3;
                damagePercent = 0.15;
                duration = 100;
            }
            case "ten_thousand_image" -> {
                imageCount = 5;
                damagePercent = 0.20;
                duration = 120;
            }
        }
        
        if (imageCount > 0) {
            // 这里应该生成残影实体，暂时用日志代替
            EndshopJob.LOGGER.debug("[战斗天赋] 残影生成！数量: {}, 伤害: {}%, 持续: {} tick", 
                imageCount, damagePercent * 100, duration);
        }
    }
    
    /**
     * 处理瞬移效果
     */
    public static boolean processTeleport(Player player, String talentAttribute) {
        // 根据天赋属性设置瞬移效果
        switch (talentAttribute.toLowerCase()) {
            case "teleport" -> {
                // 基础瞬移，需要在技能中调用
                return true;
            }
            case "space_teleport" -> {
                // 短距离瞬移，冷却8秒
                return true;
            }
            case "shadow_step_god" -> {
                // 影步·神，冷却8秒
                return true;
            }
            case "teleport_master" -> {
                // 瞬移大师，距离10米，冷却1秒
                return true;
            }
        }
        return false;
    }
    
    /**
     * 瞬移到玩家身后
     */
    private static void teleportBehindPlayer(Player player, LivingEntity target) {
        Vec3 direction = target.position().subtract(player.position()).normalize();
        Vec3 behindPos = target.position().add(direction.scale(-2.0));
        
        player.teleportTo(behindPos.x, behindPos.y, behindPos.z);
        EndshopJob.LOGGER.debug("[战斗天赋] 瞬移到敌人身后！");
    }
    
    /**
     * 处理冲刺效果
     */
    public static void processRush(Player player, String talentAttribute) {
        double speedBoost = 0.0;
        int duration = 0;
        
        // 根据天赋属性设置冲刺效果
        switch (talentAttribute.toLowerCase()) {
            case "rush" -> {
                speedBoost = 0.15;
                duration = 80;  // 4秒
            }
            case "instant_rush" -> {
                speedBoost = 0.25;
                duration = 100;  // 5秒
            }
            case "rush_speed" -> {
                speedBoost = 0.30;
                duration = 120;  // 6秒
            }
            case "rush_attack" -> {
                // 冲刺后发动突袭，在攻击事件中处理
                EndshopJob.LOGGER.debug("[战斗天赋] 冲刺突袭准备！");
            }
        }
        
        if (speedBoost > 0) {
            // 应用速度提升
            applySpeedBoost(player, speedBoost, duration);
            EndshopJob.LOGGER.debug("[战斗天赋] 冲刺触发！速度提升: {}%, 持续: {} tick", 
                speedBoost * 100, duration);
        }
    }
    
    /**
     * 应用速度提升
     */
    private static void applySpeedBoost(Player player, double boost, int duration) {
        // 这里应该添加临时速度修饰符，暂时用日志代替
        EndshopJob.LOGGER.debug("[战斗天赋] 速度提升应用：{}%, 持续 {} tick", boost * 100, duration);
    }
    
    /**
     * 清除玩家闪避数据
     */
    public static void clearDodgeData(Player player) {
        dodgeDataMap.remove(player.getUUID().toString());
    }
}
