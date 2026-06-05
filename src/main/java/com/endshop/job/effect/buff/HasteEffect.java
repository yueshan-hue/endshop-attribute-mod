package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 加速效果 - 移速提升
 */
public class HasteEffect extends MobEffect {
    
    private static final ResourceLocation HASTE_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "haste_speed_boost");
    
    public HasteEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x00FF00); // 绿色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 加速效果：提升移动速度
        double hasteMultiplier = 0.1 * (amplifier + 1); // 每级增加10%移速
        
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            // 移除旧的修改器
            speedAttr.removeModifier(HASTE_UUID);
            
            // 添加新的加速修改器
            AttributeModifier hasteModifier = new AttributeModifier(
                HASTE_UUID,
                hasteMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            speedAttr.addTransientModifier(hasteModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除加速效果
     */
    private void removeHasteModifiers(LivingEntity entity) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(HASTE_UUID);
        }
    }
}
