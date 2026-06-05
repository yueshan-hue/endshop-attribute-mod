package com.endshop.job.effect;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * 状态效果事件监听器
 * 处理破防和碎甲效果的属性修改
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class StatusEffectEventHandler {
    
    // 破防效果的属性修改器UUID
    private static final ResourceLocation DEFENSE_BREAK_UUID = 
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "defense_break_armor_reduction");
    
    // 碎甲效果的属性修改器UUID
    private static final ResourceLocation ARMOR_CRUSH_UUID = 
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "armor_crush_armor_reduction");
    
    /**
     * 监听效果添加事件，自动应用属性修改
     */
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance effectInstance = event.getEffectInstance();
        
        if (effectInstance == null) return;
        
        // 处理破防效果
        if (effectInstance.getEffect().unwrapKey().equals(ModEffects.DEFENSE_BREAK.unwrapKey())) {
            applyDefenseBreak(entity, effectInstance.getAmplifier());
        }
        
        // 处理碎甲效果
        if (effectInstance.getEffect().unwrapKey().equals(ModEffects.ARMOR_CRUSH.unwrapKey())) {
            applyArmorCrush(entity, effectInstance.getAmplifier());
        }
    }
    
    /**
     * 应用破防效果 - 降低护甲值
     */
    private static void applyDefenseBreak(LivingEntity entity, int amplifier) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            removeDefenseBreak(entity);
            
            double reductionPercent = -(0.10 * (amplifier + 1));
            
            AttributeModifier modifier = new AttributeModifier(
                DEFENSE_BREAK_UUID,
                reductionPercent,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            armorAttribute.addTransientModifier(modifier);
        }
    }
    
    /**
     * 移除破防效果的属性修改
     */
    private static void removeDefenseBreak(LivingEntity entity) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            armorAttribute.removeModifier(DEFENSE_BREAK_UUID);
        }
    }
    
    /**
     * 应用碎甲效果 - 大幅降低护甲值
     */
    private static void applyArmorCrush(LivingEntity entity, int amplifier) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            removeArmorCrush(entity);
            
            double reductionPercent = -(0.20 * (amplifier + 1));
            
            AttributeModifier modifier = new AttributeModifier(
                ARMOR_CRUSH_UUID,
                reductionPercent,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            armorAttribute.addTransientModifier(modifier);
        }
    }
    
    /**
     * 移除碎甲效果的属性修改
     */
    private static void removeArmorCrush(LivingEntity entity) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            armorAttribute.removeModifier(ARMOR_CRUSH_UUID);
        }
    }
}
