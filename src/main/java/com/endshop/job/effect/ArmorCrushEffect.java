package com.endshop.job.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/**
 * 碎甲效果
 * 严重降低目标护甲值（比破防更严重）
 * 
 * 使用方式：
 * 1. 自动模式：通过事件监听器自动处理（推荐）
 * 2. 手动模式：调用 applyArmorCrush() 和 removeArmorCrush()
 */
public class ArmorCrushEffect extends MobEffect {
    
    // 护甲降低修改器UUID
    private static final ResourceLocation ARMOR_CRUSH_UUID = 
        ResourceLocation.fromNamespaceAndPath("endshopattribute", "armor_crush_armor_reduction");
    
    public ArmorCrushEffect() {
        super(MobEffectCategory.HARMFUL, 0x8B4513); // 棕色（代表破碎的盔甲）
    }
    
    /**
     * 手动应用碎甲效果（供技能系统调用）
     * 
     * @param entity 目标实体
     * @param amplifier 效果等级（0-based）
     */
    public static void applyArmorCrush(LivingEntity entity, int amplifier) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            // 先移除旧的修改器
            removeArmorCrush(entity);
            
            // 计算护甲降低百分比（每等级降低20%，比破防更严重）
            double reductionPercent = -(0.20 * (amplifier + 1));
            
            // 创建并添加新的修改器
            AttributeModifier modifier = new AttributeModifier(
                ARMOR_CRUSH_UUID,
                reductionPercent,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            armorAttribute.addTransientModifier(modifier);
        }
        
        // 播放盔甲破碎音效
        entity.level().playSound(
            null,
            entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.ARMOR_EQUIP_IRON.value(),
            SoundSource.PLAYERS,
            0.8F,
            0.5F + amplifier * 0.1F
        );
        
        // 生成盔甲破碎粒子效果
        if (entity.level().isClientSide) {
            for (int i = 0; i < 10 + amplifier * 5; i++) {
                double offsetX = (entity.level().random.nextDouble() - 0.5) * 1.5;
                double offsetY = entity.level().random.nextDouble() * 1.5;
                double offsetZ = (entity.level().random.nextDouble() - 0.5) * 1.5;
                
                entity.level().addParticle(
                    ParticleTypes.CRIT,
                    entity.getX() + offsetX,
                    entity.getY() + offsetY,
                    entity.getZ() + offsetZ,
                    0.0, 0.1, 0.0
                );
            }
        }
        
        // 有概率损坏穿戴的护甲（每等级增加10%概率）
        if (!entity.level().isClientSide) {
            double damageChance = 0.3 + amplifier * 0.1;
            if (entity.level().random.nextDouble() < damageChance) {
                damageWornArmor(entity);
            }
        }
    }
    
    /**
     * 手动移除碎甲效果（供技能系统调用）
     * 
     * @param entity 目标实体
     */
    public static void removeArmorCrush(LivingEntity entity) {
        AttributeInstance armorAttribute = entity.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            armorAttribute.removeModifier(ARMOR_CRUSH_UUID);
        }
    }
    
    /**
     * 损坏穿戴的护甲
     */
    private static void damageWornArmor(LivingEntity entity) {
        // 随机选择一个护甲槽位
        int slotIndex = entity.level().random.nextInt(4); // 0-3 对应靴子、护腿、胸甲、头盔
        var slot = switch (slotIndex) {
            case 0 -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case 1 -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case 2 -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case 3 -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            default -> net.minecraft.world.entity.EquipmentSlot.CHEST;
        };
        
        ItemStack armorStack = entity.getItemBySlot(slot);
        if (!armorStack.isEmpty() && armorStack.isDamageableItem()) {
            // 损坏护甲（5-15点耐久）
            int damageAmount = 5 + entity.level().random.nextInt(11);
            
            armorStack.hurtAndBreak(damageAmount, entity, slot);
            
            // 播放损坏音效
            entity.level().playSound(
                null,
                entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ITEM_BREAK,
                SoundSource.PLAYERS,
                0.5F,
                1.0F
            );
        }
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        // 碎甲效果不持续执行逻辑，属性修改由事件监听器或手动调用处理
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false; // 不需要每tick执行
    }
}
