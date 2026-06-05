package com.endshop.job.effect.buff;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 庇护效果 - 受伤减免
 */
public class SanctuaryEffect extends MobEffect {
    
    private static final ResourceLocation SANCTUARY_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "sanctuary_damage_reduction");
    
    public SanctuaryEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFB6C1); // 浅粉色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return true;
        }
        
        // 庇护效果：减少受到的伤害
        double sanctuaryMultiplier = -0.15 * (amplifier + 1); // 每级减少15%伤害
        
        AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            // 移除旧的修改器
            armorAttr.removeModifier(SANCTUARY_UUID);
            
            // 添加新的庇护修改器（增加护甲值）
            AttributeModifier sanctuaryModifier = new AttributeModifier(
                SANCTUARY_UUID,
                sanctuaryMultiplier * 10, // 转换为护甲值
                AttributeModifier.Operation.ADD_VALUE
            );
            armorAttr.addTransientModifier(sanctuaryModifier);
        }
        
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 每tick都需要更新
        return true;
    }
    
    /**
     * 移除庇护效果
     */
    private void removeSanctuaryModifiers(LivingEntity entity) {
        AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(SANCTUARY_UUID);
        }
    }
}
