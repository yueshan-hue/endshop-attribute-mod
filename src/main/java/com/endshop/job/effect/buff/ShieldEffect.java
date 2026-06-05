package com.endshop.job.effect.buff;

import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 护盾效果 - 吸收伤害
 */
public class ShieldEffect extends MobEffect {
    
    private static final ResourceLocation SHIELD_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "shield_absorption");
    
    private static final float SHIELD_AMOUNT = 20.0f; // 基础护盾值
    
    public ShieldEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFD700); // 金色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 护盾效果：添加伤害吸收
        float shieldAmount = SHIELD_AMOUNT * (amplifier + 1);
        
        // 通过添加属性修改器来实现护盾效果
        // 实际项目中应该使用专门的护盾系统
        AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            // 移除旧的修改器
            armorAttr.removeModifier(SHIELD_UUID);
            
            // 添加新的护盾修改器
            AttributeModifier shieldModifier = new AttributeModifier(
                SHIELD_UUID,
                shieldAmount,
                AttributeModifier.Operation.ADD_VALUE
            );
            armorAttr.addTransientModifier(shieldModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每5tick更新一次护盾值
        return duration % 5 == 0;
    }
    
    /**
     * 移除护盾效果
     */
    private void removeShieldModifiers(LivingEntity entity) {
        AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(SHIELD_UUID);
        }
    }
}
