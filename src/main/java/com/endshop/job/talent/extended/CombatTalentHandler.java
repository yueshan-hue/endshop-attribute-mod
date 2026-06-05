package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 战斗天赋效果处理器
 * 处理暴击、反弹、护盾、突袭等战斗相关天赋效果
 */
public class CombatTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 护盾数据存储
    private static final Map<ResourceLocation, ShieldData> playerShields = new HashMap<>();
    
    /**
     * 护盾数据结构
     */
    public static class ShieldData {
        public double absorptionAmount;  // 吸收量
        public int duration;              // 持续时间（tick）
        public int cooldown;              // 冷却时间（tick）
        public String sourceNode;         // 天赋节点ID
        
        public ShieldData(double amount, int duration, int cooldown, String sourceNode) {
            this.absorptionAmount = amount;
            this.duration = duration;
            this.cooldown = cooldown;
            this.sourceNode = sourceNode;
        }
    }
    
    /**
     * 处理暴击效果
     */
    public static double processCriticalHit(Player player, double damage, String talentAttribute) {
        double critChance = 0.0;
        double critMultiplier = 1.0;
        
        // 根据天赋属性计算暴击率和暴击伤害
        switch (talentAttribute.toLowerCase()) {
            case "melee_crit" -> {
                critChance = 0.03;  // 3%暴击率
                critMultiplier = 1.5;  // 1.5倍暴击伤害
            }
            case "spell_crit" -> {
                critChance = 0.10;
                critMultiplier = 1.8;
            }
            case "crit_chance_god" -> {
                critChance = 0.15;
                critMultiplier = 2.0;
            }
        }
        
        // 检查是否暴击
        if (RANDOM.nextDouble() < critChance) {
            EndshopJob.LOGGER.debug("[战斗天赋] 暴击触发！伤害从 {} 提升至 {}", damage, damage * critMultiplier);
            return damage * critMultiplier;
        }
        
        return damage;
    }
    
    /**
     * 处理伤害反弹效果
     */
    public static double processDamageReflect(Player player, DamageSource source, double damage, String talentAttribute) {
        double reflectPercent = 0.0;
        boolean hasChainEffect = false;
        boolean hasStunEffect = false;
        
        // 根据天赋属性设置反弹比例
        switch (talentAttribute.toLowerCase()) {
            case "reflect" -> reflectPercent = 0.05;
            case "full_reflect" -> reflectPercent = 0.12;
            case "god_reflect" -> {
                reflectPercent = 0.20;
                hasChainEffect = true;
            }
            case "supreme_reflect" -> {
                reflectPercent = 0.30;
                hasChainEffect = true;
            }
            case "reflect_stun" -> {
                reflectPercent = 0.05;
                hasStunEffect = true;
            }
        }
        
        if (reflectPercent <= 0) return damage;
        
        // 计算反弹伤害
        double reflectDamage = damage * reflectPercent;
        
        // 对攻击者造成伤害
        if (source.getEntity() instanceof LivingEntity attacker) {
            attacker.hurt(player.damageSources().playerAttack(player), (float)reflectDamage);
            EndshopJob.LOGGER.debug("[战斗天赋] 伤害反弹：反弹 {} 伤害给 {}", reflectDamage, attacker.getName().getString());
            
            // 连锁反弹
            if (hasChainEffect) {
                processReflectChain(player, attacker, reflectDamage * 0.75);
            }
            
            // 反弹眩晕
            if (hasStunEffect && RANDOM.nextDouble() < 0.08) {
                // 这里需要应用眩晕效果，暂时记录
                EndshopJob.LOGGER.debug("[战斗天赋] 反弹眩晕触发！");
            }
        }
        
        return damage;
    }
    
    /**
     * 处理反弹连锁效果
     */
    private static void processReflectChain(Player player, LivingEntity primaryTarget, double baseDamage) {
        // 查找周围敌人
        AABB searchBox = primaryTarget.getBoundingBox().inflate(5.0);
        player.level().getEntitiesOfClass(LivingEntity.class, searchBox)
            .stream()
            .filter(entity -> entity != player && entity != primaryTarget && entity.isAlive())
            .limit(2)  // 最多连锁2个目标
            .forEach(entity -> {
                double chainDamage = baseDamage * 0.75;
                entity.hurt(player.damageSources().playerAttack(player), (float)chainDamage);
                EndshopJob.LOGGER.debug("[战斗天赋] 反弹连锁：对 {} 造成 {} 伤害", entity.getName().getString(), chainDamage);
            });
    }
    
    /**
     * 处理护盾生成
     */
    public static void processShieldGeneration(Player player, double defense, String talentAttribute) {
        ResourceLocation playerId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            player.getUUID().toString()
        );
        
        // 检查是否在冷却中
        if (playerShields.containsKey(playerId)) {
            ShieldData existingShield = playerShields.get(playerId);
            if (existingShield.cooldown > 0) return;
        }
        
        // 计算护盾吸收量
        double shieldAmount = 0.0;
        int duration = 0;
        int cooldown = 0;
        
        switch (talentAttribute.toLowerCase()) {
            case "shield" -> {
                if (RANDOM.nextDouble() < 0.08) {  // 8%触发概率
                    shieldAmount = defense * 0.15;
                    duration = 60;  // 3秒
                    cooldown = 100;
                }
            }
            case "shield_thick" -> {
                if (RANDOM.nextDouble() < 0.10) {
                    shieldAmount = defense * 0.30;
                    duration = 100;  // 5秒
                    cooldown = 120;
                }
            }
            case "shield_forever" -> {
                if (RANDOM.nextDouble() < 0.12) {
                    shieldAmount = defense * 0.50;
                    duration = 160;  // 8秒
                    cooldown = 300;  // 15秒
                }
            }
            case "god_shield" -> {
                if (RANDOM.nextDouble() < 0.15) {
                    shieldAmount = defense * 0.80;
                    duration = 200;  // 10秒
                    cooldown = 240;  // 12秒
                }
            }
            case "eternal_shield" -> {
                if (RANDOM.nextDouble() < 0.18) {
                    shieldAmount = defense * 1.0;
                    duration = 300;  // 15秒
                    cooldown = 160;  // 8秒
                }
            }
        }
        
        if (shieldAmount > 0) {
            playerShields.put(playerId, new ShieldData(shieldAmount, duration, cooldown, talentAttribute));
            EndshopJob.LOGGER.debug("[战斗天赋] 生成护盾：吸收量 {}, 持续 {} tick", shieldAmount, duration);
        }
    }
    
    /**
     * 处理护盾吸收伤害
     */
    public static double processShieldAbsorption(Player player, double damage) {
        ResourceLocation playerId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            player.getUUID().toString()
        );
        
        if (!playerShields.containsKey(playerId)) {
            return damage;
        }
        
        ShieldData shield = playerShields.get(playerId);
        
        // 护盾吸收伤害
        if (shield.absorptionAmount >= damage) {
            shield.absorptionAmount -= damage;
            EndshopJob.LOGGER.debug("[战斗天赋] 护盾吸收 {} 伤害，剩余 {}", damage, shield.absorptionAmount);
            return 0;  // 完全吸收
        } else {
            double remainingDamage = damage - shield.absorptionAmount;
            EndshopJob.LOGGER.debug("[战斗天赋] 护盾破碎！吸收了 {} 伤害，受到剩余 {} 伤害", shield.absorptionAmount, remainingDamage);
            
            // 护盾破碎效果
            processShieldBreak(player, shield);
            
            // 移除护盾
            playerShields.remove(playerId);
            return remainingDamage;
        }
    }
    
    /**
     * 处理护盾破碎效果
     */
    private static void processShieldBreak(Player player, ShieldData shield) {
        // 根据天赋属性触发护盾破碎效果
        switch (shield.sourceNode.toLowerCase()) {
            case "shield_counter" -> {
                // 护盾反击：爆发冲击波
                double counterDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue() * 0.2;
                processAreaDamage(player, counterDamage, 3.0);
                EndshopJob.LOGGER.debug("[战斗天赋] 护盾反击触发！造成 {} 范围伤害", counterDamage);
            }
            case "shield_kill" -> {
                // 护盾反杀：大范围伤害+眩晕
                double killDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue() * 0.4;
                processAreaDamage(player, killDamage, 5.0);
                // 应用眩晕效果（2秒）
                applyStunToEnemies(player, 40, 5.0);
                EndshopJob.LOGGER.debug("[战斗天赋] 护盾反杀触发！造成 {} 范围伤害", killDamage);
            }
            case "shield_domination" -> {
                // 护盾统治：更大范围伤害+眩晕
                double domDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue() * 0.6;
                processAreaDamage(player, domDamage, 7.0);
                // 应用眩晕效果（3秒）
                applyStunToEnemies(player, 60, 7.0);
                EndshopJob.LOGGER.debug("[战斗天赋] 护盾统治触发！造成 {} 范围伤害", domDamage);
            }
        }
    }
    
    /**
     * 处理范围伤害
     */
    private static void processAreaDamage(Player player, double damage, double radius) {
        AABB areaBox = player.getBoundingBox().inflate(radius);
        player.level().getEntitiesOfClass(LivingEntity.class, areaBox)
            .stream()
            .filter(entity -> entity != player && entity.isAlive())
            .forEach(entity -> {
                entity.hurt(player.damageSources().playerAttack(player), (float)damage);
            });
    }
    
    /**
     * 对范围内敌人应用眩晕效果
     */
    private static void applyStunToEnemies(Player player, int durationTicks, double radius) {
        if (player.level().isClientSide) return;
        
        AABB areaBox = player.getBoundingBox().inflate(radius);
        player.level().getEntitiesOfClass(LivingEntity.class, areaBox)
            .stream()
            .filter(entity -> entity != player && entity.isAlive())
            .forEach(entity -> {
                // 添加眩晕效果
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.endshop.job.effect.ModEffects.STUN,
                    durationTicks,
                    0,
                    false,  // 不显示粒子
                    true    // 显示图标
                ));
            });
    }
    
    /**
     * 更新护盾状态（每tick调用）
     */
    public static void updateShields(Player player) {
        ResourceLocation playerId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            player.getUUID().toString()
        );
        
        if (playerShields.containsKey(playerId)) {
            ShieldData shield = playerShields.get(playerId);
            
            // 减少持续时间
            shield.duration--;
            if (shield.cooldown > 0) {
                shield.cooldown--;
            }
            
            // 护盾到期
            if (shield.duration <= 0) {
                playerShields.remove(playerId);
                EndshopJob.LOGGER.debug("[战斗天赋] 护盾到期移除");
            }
        }
    }
    
    /**
     * 清除玩家护盾数据
     */
    public static void clearPlayerShields(Player player) {
        ResourceLocation playerId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            player.getUUID().toString()
        );
        playerShields.remove(playerId);
    }
}
