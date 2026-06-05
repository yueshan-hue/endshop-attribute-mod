package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

import java.util.List;
import java.util.Map;

/**
 * 混沌词缀属性事件处理器
 * 监听装备变化，自动应用/移除词缀属性修改器
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ChaosAffixEventHandler {
    
    /**
     * 装备变化事件 - 应用或移除词缀属性
     */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player)) return;
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        ItemStack oldStack = event.getFrom();
        ItemStack newStack = event.getTo();
        
        EndshopJob.LOGGER.debug("[混沌词缀] 装备变化事件触发");
        
        // 移除旧物品的词缀属性
        if (!oldStack.isEmpty()) {
            EndshopJob.LOGGER.debug("[混沌词缀] 检查旧物品: {}", oldStack.getItem().getDescriptionId());
            if (ChaosModifier.hasChaosData(oldStack)) {
                EndshopJob.LOGGER.debug("[混沌词缀] 旧物品有词缀数据，开始移除属性");
                removeChaosAffixModifiers(entity, oldStack);
            } else {
                EndshopJob.LOGGER.debug("[混沌词缀] 旧物品没有词缀数据");
            }
        }
        
        // 添加新物品的词缀属性
        if (!newStack.isEmpty()) {
            EndshopJob.LOGGER.debug("[混沌词缀] 检查新物品: {}", newStack.getItem().getDescriptionId());
            if (ChaosModifier.hasChaosData(newStack)) {
                EndshopJob.LOGGER.debug("[混沌词缀] 新物品有词缀数据，开始应用属性");
                applyChaosAffixModifiers(entity, newStack);
            } else {
                EndshopJob.LOGGER.debug("[混沌词缀] 新物品没有词缀数据");
            }
        }
    }
    
    /**
     * 应用混沌词缀的属性修改器
     */
    private static void applyChaosAffixModifiers(LivingEntity entity, ItemStack stack) {
        Map<Attribute, List<AttributeModifier>> modifiers = ChaosModifier.getAttributeModifiers(stack);
        
        if (modifiers.isEmpty()) {
            EndshopJob.LOGGER.warn("[混沌词缀] 没有可应用的属性修改器！");
            return;
        }
        
        EndshopJob.LOGGER.info("[混沌词缀] 开始应用 {} 个属性的修改器", modifiers.size());
        
        for (Map.Entry<Attribute, List<AttributeModifier>> entry : modifiers.entrySet()) {
            Attribute attribute = entry.getKey();
            
            try {
                var attributeRegistry = entity.level().registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.ATTRIBUTE);
                var resourceKey = attributeRegistry.getResourceKey(attribute).orElse(null);
                
                if (resourceKey == null) {
                    EndshopJob.LOGGER.warn("[混沌词缀] 无法获取属性 {} 的ResourceKey", attribute.getDescriptionId());
                    continue;
                }
                
                var attributeHolder = attributeRegistry.getHolderOrThrow(resourceKey);
                
                var attributeInstance = entity.getAttribute(attributeHolder);
                if (attributeInstance == null) {
                    EndshopJob.LOGGER.warn("[混沌词缀] 实体没有属性实例: {}", attribute.getDescriptionId());
                    continue;
                }
                
                for (AttributeModifier modifier : entry.getValue()) {
                    // 创建新的修改器（使用原始ID）
                    AttributeModifier newModifier = new AttributeModifier(
                        modifier.id(),
                        modifier.amount(),
                        modifier.operation()
                    );
                    
                    // 添加修改器
                    attributeInstance.addTransientModifier(newModifier);
                    EndshopJob.LOGGER.info("[混沌词缀] 成功应用修改器: {} = {} ({})", 
                        attribute.getDescriptionId(), modifier.amount(), modifier.id());
                }
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[混沌词缀] 应用属性修改器时出错: {}", e.getMessage(), e);
            }
        }
    }
    
    /**
     * 移除混沌词缀的属性修改器
     */
    private static void removeChaosAffixModifiers(LivingEntity entity, ItemStack stack) {
        Map<Attribute, List<AttributeModifier>> modifiers = ChaosModifier.getAttributeModifiers(stack);
        
        for (Map.Entry<Attribute, List<AttributeModifier>> entry : modifiers.entrySet()) {
            Attribute attribute = entry.getKey();
            
            try {
                var attributeRegistry = entity.level().registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.ATTRIBUTE);
                var resourceKey = attributeRegistry.getResourceKey(attribute).orElse(null);
                
                if (resourceKey == null) continue;
                
                var attributeHolder = attributeRegistry.getHolderOrThrow(resourceKey);
                
                var attributeInstance = entity.getAttribute(attributeHolder);
                if (attributeInstance == null) continue;
                
                for (AttributeModifier modifier : entry.getValue()) {
                    // 找到对应的修改器并移除
                    var existingModifier = attributeInstance.getModifier(modifier.id());
                    if (existingModifier != null) {
                        attributeInstance.removeModifier(existingModifier);
                    }
                }
            } catch (Exception e) {
                // 忽略无法解析的属性
            }
        }
    }
}
