package com.endshop.job.combat.element;

import com.endshop.job.attribute.ModAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

/**
 * 法术伤害计算器
 * 在应用法术伤害时考虑目标的抗性
 */
public class SpellDamageCalculator {
    
    /**
     * 计算考虑法术抗性后的最终伤害
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @return 抗性减免后的伤害
     */
    public static float calculateWithSpellResistance(LivingEntity target, float baseDamage) {
        AttributeInstance resistance = target.getAttribute(ModAttributes.SPELL_RESISTANCE);
        if (resistance != null) {
            double resistancePercent = resistance.getValue();
            // 确保抗性不超过75%
            resistancePercent = Math.min(resistancePercent, 0.75);
            return baseDamage * (1.0f - (float)resistancePercent);
        }
        return baseDamage;
    }
    
    /**
     * 计算考虑元素抗性后的最终伤害（用于元素反应）
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @return 抗性减免后的伤害
     */
    public static float calculateWithElementResistance(LivingEntity target, float baseDamage) {
        AttributeInstance resistance = target.getAttribute(ModAttributes.ELEMENT_RESISTANCE);
        if (resistance != null) {
            double resistancePercent = resistance.getValue();
            resistancePercent = Math.min(resistancePercent, 0.75);
            return baseDamage * (1.0f - (float)resistancePercent);
        }
        return baseDamage;
    }
    
    /**
     * 根据反应类型计算对应的元素抗性
     * 
     * @param target 目标实体
     * @param baseDamage 基础伤害
     * @param reactionType 反应类型名称
     * @return 抗性减免后的伤害
     */
    public static float calculateWithSpecificResistance(LivingEntity target, float baseDamage, String reactionType) {
        // 先应用通用元素抗性
        float damage = calculateWithElementResistance(target, baseDamage);
        
        // 再应用特定元素抗性（如果存在）
        AttributeInstance specificResistance = getSpecificResistance(target, reactionType);
        if (specificResistance != null) {
            double resistancePercent = specificResistance.getValue();
            resistancePercent = Math.min(resistancePercent, 0.75);
            damage *= (1.0f - (float)resistancePercent);
        }
        
        return damage;
    }
    
    /**
     * 根据反应类型获取对应的特定抗性属性
     */
    private static AttributeInstance getSpecificResistance(LivingEntity entity, String reactionType) {
        return switch (reactionType) {
            case "灼燃爆发", "燃烧初始" -> entity.getAttribute(ModAttributes.BURNING_RESISTANCE);
            case "电磁爆发", "导电初始" -> entity.getAttribute(ModAttributes.ELECTROMAGNETIC_RESISTANCE);
            case "寒冷爆发", "冻结初始" -> entity.getAttribute(ModAttributes.COLD_RESISTANCE);
            case "自然爆发", "腐蚀初始" -> entity.getAttribute(ModAttributes.NATURE_RESISTANCE);
            default -> null;
        };
    }
}
