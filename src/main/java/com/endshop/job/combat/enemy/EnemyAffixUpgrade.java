package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 敌人词缀升级系统
 * 当敌人从精英升级为首领时，词缀效果会得到强化
 */
public class EnemyAffixUpgrade {
    
    /**
     * 升级敌人的词缀效果（从精英到首领）
     */
    public static void upgradeAffixes(LivingEntity entity, int oldRarity, int newRarity) {
        // 只有从精英(1)升级为首领(2)时才强化
        if (oldRarity != 1 || newRarity != 2) {
            return;
        }
        
        EndshopJob.LOGGER.info("[词缀升级] {} 的词缀正在强化为Boss级别！", entity.getName().getString());
        
        // 强化所有已有的属性修改器
        upgradeAttributeModifiers(entity);
        
        // 强化状态效果
        upgradeStatusEffects(entity);
        
        // 生成升级粒子效果
        spawnUpgradeParticles(entity);
        
        // 播放升级音效
        com.endshop.job.combat.enemy.EnemyAffixSound.playUpgradeSound(entity);
    }
    
    /**
     * 强化属性修改器
     */
    private static void upgradeAttributeModifiers(LivingEntity entity) {
        // 强化攻击力
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            double currentValue = attackAttr.getValue();
            double baseValue = attackAttr.getBaseValue();
            
            // 额外增加25%攻击力
            double bonus = baseValue * 0.25;
            attackAttr.setBaseValue(baseValue + bonus);
            
            EndshopJob.LOGGER.debug("[词缀升级] 攻击力强化: {} -> {}", currentValue, attackAttr.getValue());
        }
        
        // 强化生命值
        AttributeInstance healthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            double currentValue = healthAttr.getValue();
            double baseValue = healthAttr.getBaseValue();
            
            // 额外增加30%生命值
            double bonus = baseValue * 0.30;
            healthAttr.setBaseValue(baseValue + bonus);
            entity.setHealth(entity.getMaxHealth());
            
            EndshopJob.LOGGER.debug("[词缀升级] 生命值强化: {} -> {}", currentValue, healthAttr.getValue());
        }
        
        // 强化移动速度
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            double currentValue = speedAttr.getValue();
            double baseValue = speedAttr.getBaseValue();
            
            // 额外增加15%速度
            double bonus = baseValue * 0.15;
            speedAttr.setBaseValue(baseValue + bonus);
            
            EndshopJob.LOGGER.debug("[词缀升级] 速度强化: {} -> {}", currentValue, speedAttr.getValue());
        }
    }
    
    /**
     * 强化状态效果
     */
    private static void upgradeStatusEffects(LivingEntity entity) {
        // 如果已有再生效果，提升等级
        var regenEffect = entity.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
        if (regenEffect != null) {
            int oldAmplifier = regenEffect.getAmplifier();
            int newAmplifier = Math.min(oldAmplifier + 1, 4); // 最高等级5
            
            entity.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.REGENERATION,
                Integer.MAX_VALUE,
                newAmplifier,
                false,
                false
            ));
            
            EndshopJob.LOGGER.debug("[词缀升级] 再生效果强化: 等级{} -> 等级{}", oldAmplifier + 1, newAmplifier + 1);
        }
        
        // 如果已有抗性提升，提升等级
        var resistanceEffect = entity.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
        if (resistanceEffect != null) {
            int oldAmplifier = resistanceEffect.getAmplifier();
            int newAmplifier = Math.min(oldAmplifier + 1, 3); // 最高等级4
            
            entity.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,
                Integer.MAX_VALUE,
                newAmplifier,
                false,
                false
            ));
            
            EndshopJob.LOGGER.debug("[词缀升级] 抗性提升强化: 等级{} -> 等级{}", oldAmplifier + 1, newAmplifier + 1);
        }
    }
    
    /**
     * 生成升级粒子效果
     */
    private static void spawnUpgradeParticles(LivingEntity entity) {
        // 生成金色升级粒子
        for (int i = 0; i < 50; i++) {
            entity.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                entity.getX() + (Math.random() - 0.5) * 2.0,
                entity.getY() + Math.random() * 3.0,
                entity.getZ() + (Math.random() - 0.5) * 2.0,
                0.0,
                0.3,
                0.0
            );
        }
        
        // 生成闪电粒子
        for (int i = 0; i < 30; i++) {
            entity.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                entity.getX() + (Math.random() - 0.5) * 2.5,
                entity.getY() + Math.random() * 3.5,
                entity.getZ() + (Math.random() - 0.5) * 2.5,
                0.0,
                0.4,
                0.0
            );
        }
        
        EndshopJob.LOGGER.debug("[词缀升级] 生成升级粒子效果");
    }
    
    /**
     * 获取升级后的危险等级加成
     */
    public static int getDangerLevelBonus(int baseDangerLevel, int rarity) {
        if (rarity == 2) {
            // 首领级别的敌人危险等级+1
            return Math.min(baseDangerLevel + 1, 5);
        }
        return baseDangerLevel;
    }
}
