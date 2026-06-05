package com.endshop.job.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 僵直效果 - 使目标无法移动和攻击,持续3秒
 */
public class StaggerEffect extends MobEffect {
    
    private static final ResourceLocation STAGGER_SPEED_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "stagger_speed_reduction");
    
    private static final ResourceLocation STAGGER_ATTACK_SPEED_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "stagger_attack_speed_reduction");
    
    public StaggerEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF6600); // 橙色表示僵直
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 移除旧的修改器（如果存在）
        removeStaggerModifiers(entity);
        
        // 添加新的修改器 - 完全禁止移动和攻击
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            AttributeModifier speedModifier = new AttributeModifier(
                STAGGER_SPEED_UUID,
                -1.0, // 完全禁止移动
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            speedAttr.addTransientModifier(speedModifier);
        }
        
        AttributeInstance attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            AttributeModifier attackSpeedModifier = new AttributeModifier(
                STAGGER_ATTACK_SPEED_UUID,
                -1.0, // 完全禁止攻击
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            attackSpeedAttr.addTransientModifier(attackSpeedModifier);
        }
        
        return true;
    }
    
    /**
     * 移除僵直相关的属性修改器
     */
    private void removeStaggerModifiers(LivingEntity entity) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(STAGGER_SPEED_UUID);
        }
        
        AttributeInstance attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(STAGGER_ATTACK_SPEED_UUID);
        }
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要检查，确保效果持续生效
        return true;
    }
}
