package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * 敌人词缀难度动态调整系统
 * 根据附近玩家的等级和装备动态调整词缀效果强度
 */
public class EnemyAffixDifficulty {
    
    /**
     * 根据玩家等级调整词缀难度
     */
    public static void adjustDifficultyForPlayer(LivingEntity enemy, Player player) {
        if (player == null || enemy.level().isClientSide) {
            return;
        }
        
        // 获取玩家等级（经验等级）
        int playerLevel = player.experienceLevel;
        
        // 获取敌人等级
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(enemy);
        int enemyLevel = enemyData.getLevel();
        
        // 计算等级差
        int levelDiff = enemyLevel - playerLevel;
        
        // 根据等级差调整难度系数
        float difficultyMultiplier = calculateDifficultyMultiplier(levelDiff);
        
        EndshopJob.LOGGER.debug("[难度调整] 玩家等级={}, 敌人等级={}, 等级差={}, 难度系数={}",
            playerLevel, enemyLevel, levelDiff, difficultyMultiplier);
        
        // 应用难度调整
        applyDifficultyAdjustment(enemy, difficultyMultiplier, levelDiff);
    }
    
    /**
     * 计算难度系数
     * 等级差越大，难度越高
     */
    private static float calculateDifficultyMultiplier(int levelDiff) {
        if (levelDiff <= -10) {
            // 敌人等级远低于玩家：降低70%难度
            return 0.3f;
        } else if (levelDiff <= -5) {
            // 敌人等级低于玩家：降低40%难度
            return 0.6f;
        } else if (levelDiff <= 0) {
            // 敌人等级略低于或等于玩家：降低20%难度
            return 0.8f;
        } else if (levelDiff <= 5) {
            // 敌人等级略高于玩家：标准难度
            return 1.0f;
        } else if (levelDiff <= 10) {
            // 敌人等级高于玩家：增加30%难度
            return 1.3f;
        } else if (levelDiff <= 20) {
            // 敌人等级远高于玩家：增加60%难度
            return 1.6f;
        } else {
            // 敌人等级极高：增加100%难度
            return 2.0f;
        }
    }
    
    /**
     * 应用难度调整
     */
    private static void applyDifficultyAdjustment(LivingEntity enemy, float multiplier, int levelDiff) {
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(enemy);
        
        // 只调整精英和首领
        if (enemyData.getRarity() < 1) {
            return;
        }
        
        // 调整攻击力 - 使用临时修改器
        AttributeInstance attackAttr = enemy.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null && multiplier != 1.0f) {
            double baseAttack = attackAttr.getBaseValue();
            double adjustedAttack = baseAttack * multiplier;
            
            // 清除所有临时的难度修改器
            attackAttr.getModifiers().stream()
                .filter(m -> m.id().toString().contains("difficulty"))
                .forEach(m -> attackAttr.removeModifier(m.id()));
            
            // 添加新的难度修改器
            var modifierId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                "endshopattribute", "difficulty_attack_" + enemy.getId()
            );
            var modifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                modifierId,
                adjustedAttack - baseAttack,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
            );
            attackAttr.addTransientModifier(modifier);
            
            EndshopJob.LOGGER.debug("[难度调整] 攻击力: {} -> {}", baseAttack, adjustedAttack);
        }
        
        // 调整生命值
        AttributeInstance healthAttr = enemy.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null && multiplier != 1.0f) {
            double baseHealth = healthAttr.getBaseValue();
            double adjustedHealth = baseHealth * multiplier;
            
            // 清除所有临时的难度修改器
            healthAttr.getModifiers().stream()
                .filter(m -> m.id().toString().contains("difficulty"))
                .forEach(m -> healthAttr.removeModifier(m.id()));
            
            // 添加新的难度修改器
            var modifierId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                "endshopattribute", "difficulty_health_" + enemy.getId()
            );
            var modifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                modifierId,
                adjustedHealth - baseHealth,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
            );
            healthAttr.addTransientModifier(modifier);
            
            // 更新当前血量
            enemy.setHealth((float) Math.min(enemy.getHealth(), adjustedHealth));
            
            EndshopJob.LOGGER.debug("[难度调整] 生命值: {} -> {}", baseHealth, adjustedHealth);
        }
        
        // 如果等级差超过15级，额外增强特殊词缀效果
        if (levelDiff > 15 && enemyData.getRarity() == 2) {
            enhanceSpecialAffixes(enemy);
        }
    }
    
    /**
     * 增强特殊词缀效果（高等级差时）
     */
    private static void enhanceSpecialAffixes(LivingEntity enemy) {
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(enemy);
        
        // 增强爆炸词缀 - 爆炸威力+50%
        if (enemyData.hasAffix("EXPLOSIVE")) {
            enemy.getPersistentData().putFloat("ExplosivePowerBonus", 1.5f);
            EndshopJob.LOGGER.debug("[难度调整] 爆炸威力增强50%");
        }
        
        // 增强剧毒词缀 - 中毒等级+1
        if (enemyData.hasAffix("POISONOUS")) {
            enemy.getPersistentData().putBoolean("PoisonEnhanced", true);
            EndshopJob.LOGGER.debug("[难度调整] 剧毒效果增强");
        }
        
        // 增强冰冻词缀 - 减速时间+50%
        if (enemyData.hasAffix("FREEZING")) {
            enemy.getPersistentData().putFloat("FreezingDurationBonus", 1.5f);
            EndshopJob.LOGGER.debug("[难度调整] 冰冻持续时间增强50%");
        }
        
        // 增强地狱火词缀 - 着火时间+50%
        if (enemyData.hasAffix("INFERNO")) {
            enemy.getPersistentData().putFloat("InfernoDurationBonus", 1.5f);
            EndshopJob.LOGGER.debug("[难度调整] 地狱火持续时间增强50%");
        }
    }
    
    /**
     * 获取难度调整后的危险等级文本
     */
    public static String getAdjustedDangerText(LivingEntity enemy, Player player) {
        if (player == null) {
            return "§7未知";
        }
        
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(enemy);
        int enemyLevel = enemyData.getLevel();
        int playerLevel = player.experienceLevel;
        int levelDiff = enemyLevel - playerLevel;
        
        if (levelDiff <= -10) {
            return "§a§l简单";
        } else if (levelDiff <= -5) {
            return "§a普通";
        } else if (levelDiff <= 0) {
            return "§e挑战";
        } else if (levelDiff <= 5) {
            return "§e§l困难";
        } else if (levelDiff <= 10) {
            return "§c§l极难";
        } else if (levelDiff <= 20) {
            return "§4§l致命";
        } else {
            return "§c§l§n不可能";
        }
    }
}
