package com.endshop.job.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * 伤害计算工具类
 * 在伤害计算时检查状态效果等级并调整伤害
 */
public class DamageCalculator {
    
    /**
     * 计算考虑破防效果后的最终伤害
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @return 调整后的最终伤害
     */
    public static float calculateDamageWithDefenseBreak(LivingEntity target, float baseDamage) {
        float finalDamage = baseDamage;
        
        // 检查是否有破防效果
        MobEffectInstance defenseBreak = target.getEffect(ModEffects.DEFENSE_BREAK);
        if (defenseBreak != null) {
            int amplifier = defenseBreak.getAmplifier();
            // 破防效果每等级增加10%伤害
            float damageMultiplier = 1.0f + (0.10f * (amplifier + 1));
            finalDamage *= damageMultiplier;
        }
        
        return finalDamage;
    }
    
    /**
     * 计算考虑碎甲效果后的最终伤害
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @return 调整后的最终伤害
     */
    public static float calculateDamageWithArmorCrush(LivingEntity target, float baseDamage) {
        float finalDamage = baseDamage;
        
        // 检查是否有碎甲效果
        MobEffectInstance armorCrush = target.getEffect(ModEffects.ARMOR_CRUSH);
        if (armorCrush != null) {
            int amplifier = armorCrush.getAmplifier();
            // 碎甲效果每等级增加25%伤害（比破防更强）
            float damageMultiplier = 1.0f + (0.25f * (amplifier + 1));
            finalDamage *= damageMultiplier;
        }
        
        return finalDamage;
    }
    
    /**
     * 计算同时考虑破防和碎甲的最终伤害
     * 两种效果可以叠加，但碎甲效果优先级更高
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @return 调整后的最终伤害
     */
    public static float calculateFinalDamage(LivingEntity target, float baseDamage) {
        float finalDamage = baseDamage;
        
        // 先应用破防效果
        MobEffectInstance defenseBreak = target.getEffect(ModEffects.DEFENSE_BREAK);
        if (defenseBreak != null) {
            int amplifier = defenseBreak.getAmplifier();
            float damageMultiplier = 1.0f + (0.10f * (amplifier + 1));
            finalDamage *= damageMultiplier;
        }
        
        // 再应用碎甲效果（可以与破防叠加）
        MobEffectInstance armorCrush = target.getEffect(ModEffects.ARMOR_CRUSH);
        if (armorCrush != null) {
            int amplifier = armorCrush.getAmplifier();
            float damageMultiplier = 1.0f + (0.25f * (amplifier + 1));
            finalDamage *= damageMultiplier;
        }
        
        return finalDamage;
    }
    
    /**
     * 检查目标是否处于被击飞状态
     * 
     * @param entity 实体
     * @return 是否被击飞
     */
    public static boolean isKnockedUp(LivingEntity entity) {
        return entity.hasEffect(ModEffects.KNOCKUP);
    }
}
