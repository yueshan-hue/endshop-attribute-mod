package com.endshop.job.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 破防效果
 * 降低目标防御力，增加受到的伤害
 * 
 * 使用方式：
 * 1. 自动模式：通过事件监听器自动处理（推荐）
 * 2. 手动模式：调用 applyDefenseBreak() 和 removeDefenseBreak()
 */
public class DefenseBreakEffect extends MobEffect {
    
    // 护甲降低修改器UUID
    private static final ResourceLocation ARMOR_REDUCTION_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "defense_break_armor_reduction");
    
    public DefenseBreakEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF6B6B); // 红色
    }
    
    /**
     * 手动应用破防效果（供技能系统调用）
     * 
     * @param entity 目标实体
     * @param amplifier 效果等级（0-based）
     */
    public static void applyDefenseBreak(LivingEntity entity, int amplifier) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            // 先移除旧的修改器
            removeDefenseBreak(entity);
            
            // 计算护甲降低百分比（每等级降低10%）
            double reductionPercent = -(0.10 * (amplifier + 1));
            
            // 创建并添加新的修改器
            AttributeModifier modifier = new AttributeModifier(
                ARMOR_REDUCTION_UUID,
                reductionPercent,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            armorAttribute.addTransientModifier(modifier);
        }
    }
    
    /**
     * 手动移除破防效果（供技能系统调用）
     * 
     * @param entity 目标实体
     */
    public static void removeDefenseBreak(LivingEntity entity) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            armorAttribute.removeModifier(ARMOR_REDUCTION_UUID);
        }
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        // 破防效果不持续执行逻辑，属性修改由事件监听器或手动调用处理
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false; // 不需要每tick执行
    }
}
