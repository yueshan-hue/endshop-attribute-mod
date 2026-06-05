package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 缓速效果 - 移速降低
 */
public class SlowEffect extends MobEffect {
    
    private static final ResourceLocation SLOW_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "slow_speed_reduction");
    
    public SlowEffect() {
        super(MobEffectCategory.HARMFUL, 0x4000FF); // 深蓝色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 缓速效果：降低移动速度
        double slowMultiplier = -0.1 * (amplifier + 1); // 每级降低10%移速
        
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            // 移除旧的修改器
            speedAttr.removeModifier(SLOW_UUID);
            
            // 添加新的缓速修改器
            AttributeModifier slowModifier = new AttributeModifier(
                SLOW_UUID,
                slowMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            speedAttr.addTransientModifier(slowModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除缓速效果
     */
    private void removeSlowModifiers(LivingEntity entity) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(SLOW_UUID);
        }
    }
}
