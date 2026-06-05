package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 虚弱效果 - 降低伤害输出
 */
public class WeaknessEffect extends MobEffect {
    
    private static final ResourceLocation WEAKNESS_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "weakness_damage_reduction");
    
    public WeaknessEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF4040); // 深红色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 虚弱效果：降低攻击伤害
        double weaknessMultiplier = -0.1 * (amplifier + 1); // 每级降低10%
        
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            // 移除旧的修改器
            attackAttr.removeModifier(WEAKNESS_UUID);
            
            // 添加新的虚弱修改器
            AttributeModifier weaknessModifier = new AttributeModifier(
                WEAKNESS_UUID,
                weaknessMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            attackAttr.addTransientModifier(weaknessModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除虚弱效果
     */
    private void removeWeaknessModifiers(LivingEntity entity) {
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(WEAKNESS_UUID);
        }
    }
}
