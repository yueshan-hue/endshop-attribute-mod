package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 增幅效果 - 属性增伤
 */
public class AmplifyEffect extends MobEffect {
    
    private static final ResourceLocation AMPLIFY_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "amplify_damage_boost");
    
    public AmplifyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFFF00); // 黄色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 增幅效果：增加攻击伤害
        double amplifyMultiplier = 0.15 * (amplifier + 1); // 每级增加15%伤害
        
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            // 移除旧的修改器
            attackAttr.removeModifier(AMPLIFY_UUID);
            
            // 添加新的增幅修改器
            AttributeModifier amplifyModifier = new AttributeModifier(
                AMPLIFY_UUID,
                amplifyMultiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            attackAttr.addTransientModifier(amplifyModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除增幅效果
     */
    private void removeAmplifyModifiers(LivingEntity entity) {
        AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(AMPLIFY_UUID);
        }
    }
}
