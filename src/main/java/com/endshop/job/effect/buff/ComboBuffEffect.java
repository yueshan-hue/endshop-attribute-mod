package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 连击增益 - 战技/终结技增伤
 */
public class ComboBuffEffect extends MobEffect {
    
    private static final ResourceLocation COMBO_BUFF_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "combo_buff_damage");
    
    public ComboBuffEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF8000); // 橙色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 连击增益：增加技能伤害
        double comboMultiplier = 0.2 * (amplifier + 1); // 每级增加20%技能伤害
        
        // 通过攻击伤害来实现增伤效果
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            // 移除旧的修改器
            attackAttr.removeModifier(COMBO_BUFF_UUID);
            
            // 添加新的连击增益修改器
            AttributeModifier comboModifier = new AttributeModifier(
                COMBO_BUFF_UUID,
                comboMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            attackAttr.addTransientModifier(comboModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除连击增益效果
     */
    private void removeComboBuffModifiers(LivingEntity entity) {
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(COMBO_BUFF_UUID);
        }
    }
}
