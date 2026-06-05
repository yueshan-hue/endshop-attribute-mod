package com.endshop.job.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 眩晕效果 - 使目标无法移动、攻击和使用技能
 */
public class StunEffect extends MobEffect {
    
    // 属性修改器UUID
    private static final ResourceLocation STUN_SPEED_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "stun_speed_reduction");
    
    private static final ResourceLocation STUN_ATTACK_SPEED_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "stun_attack_speed_reduction");
    
    public StunEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFA500); // 橙色表示眩晕
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 眩晕效果：完全禁止移动和攻击
        // 通过添加极端的属性修改器来实现
        
        // 移除旧的修改器（如果存在）
        removeStunModifiers(entity);
        
        // 添加新的修改器
        double stunMultiplier = -1.0; // 完全禁止
        
        // 禁止移动
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            AttributeModifier speedModifier = new AttributeModifier(
                STUN_SPEED_UUID,
                stunMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            speedAttr.addTransientModifier(speedModifier);
        }
        
        // 禁止攻击速度
        AttributeInstance attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            AttributeModifier attackSpeedModifier = new AttributeModifier(
                STUN_ATTACK_SPEED_UUID,
                stunMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            attackSpeedAttr.addTransientModifier(attackSpeedModifier);
        }
        
        return true;
    }
    
    /**
     * 移除眩晕相关的属性修改器
     */
    private void removeStunModifiers(LivingEntity entity) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(STUN_SPEED_UUID);
        }
        
        AttributeInstance attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(STUN_ATTACK_SPEED_UUID);
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要检查，确保效果持续生效
        return true;
    }
}
