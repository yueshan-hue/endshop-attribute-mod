package com.endshop.job.affix.set;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SetBonus {
    private final int requiredPieces;
    private final List<BonusEffect> effects;
    private final Component description;
    
    public SetBonus(int requiredPieces, List<BonusEffect> effects, Component description) {
        this.requiredPieces = requiredPieces;
        this.effects = effects;
        this.description = description;
    }
    
    public int getRequiredPieces() {
        return requiredPieces;
    }
    
    public List<BonusEffect> getEffects() {
        return effects;
    }
    
    public Component getDescription() {
        return description;
    }
    
    public Component getFormattedDescription() {
        return Component.translatable("set.endshopattribute.bonus.format",
                requiredPieces, description);
    }
    
    public static SetBonus create(int pieces, Component description, BonusEffect... effects) {
        return new SetBonus(pieces, List.of(effects), description);
    }
    
    public static SetBonus attribute(int pieces, String attrName, double value, net.minecraft.core.Holder<Attribute> attr) {
        List<BonusEffect> effects = new ArrayList<>();
        effects.add(BonusEffect.attribute(attr, value));
        
        return new SetBonus(pieces, effects,
            Component.translatable("set.endshopattribute.bonus.attribute",
                Component.translatable("attribute.endshopattribute." + attrName),
                String.format("%.1f", value)));
    }
    
    public static SetBonus damage(double value) {
        List<BonusEffect> effects = new ArrayList<>();
        effects.add(BonusEffect.attribute(Attributes.ATTACK_DAMAGE, value));
        
        return new SetBonus(0, effects,
            Component.translatable("set.endshopattribute.bonus.damage", String.format("%.1f", value)));
    }
    
    public static SetBonus defense(double value) {
        List<BonusEffect> effects = new ArrayList<>();
        effects.add(BonusEffect.attribute(Attributes.ARMOR, value));
        
        return new SetBonus(0, effects,
            Component.translatable("set.endshopattribute.bonus.defense", String.format("%.1f", value)));
    }
    
    public static SetBonus health(double value) {
        List<BonusEffect> effects = new ArrayList<>();
        effects.add(BonusEffect.attribute(Attributes.MAX_HEALTH, value));
        
        return new SetBonus(0, effects,
            Component.translatable("set.endshopattribute.bonus.health", String.format("%.0f", value)));
    }
    
    // 链式方法用于 SetBonusBuilder
    public SetBonus addDamage(double value) {
        this.effects.add(BonusEffect.attribute(Attributes.ATTACK_DAMAGE, value));
        return this;
    }
    
    public SetBonus addDefense(double value) {
        this.effects.add(BonusEffect.attribute(Attributes.ARMOR, value));
        return this;
    }
    
    public SetBonus addHealth(double value) {
        this.effects.add(BonusEffect.attribute(Attributes.MAX_HEALTH, value));
        return this;
    }
    
    public static SetBonus special(int pieces, Component description, Supplier<List<BonusEffect>> effectSupplier) {
        return new SetBonus(pieces, effectSupplier.get(), description);
    }
    
    public static class BonusEffect {
        public enum EffectType {
            ATTRIBUTE,
            DAMAGE_TYPE,
            STATUS_EFFECT,
            SKILL,
            SPECIAL
        }
        
        private final EffectType type;
        private final net.minecraft.core.Holder<Attribute> attribute;
        private final double value;
        private final Supplier<List<BonusEffect>> specialEffects;
        private final Component description;
        
        private BonusEffect(EffectType type, net.minecraft.core.Holder<Attribute> attribute, double value,
                           Supplier<List<BonusEffect>> specialEffects, Component description) {
            this.type = type;
            this.attribute = attribute;
            this.value = value;
            this.specialEffects = specialEffects;
            this.description = description;
        }
        
        public static BonusEffect attribute(net.minecraft.core.Holder<Attribute> attr, double value) {
            return new BonusEffect(EffectType.ATTRIBUTE, attr, value, null, null);
        }
        
        public static BonusEffect special(Supplier<List<BonusEffect>> effects, Component description) {
            return new BonusEffect(EffectType.SPECIAL, null, 0, effects, description);
        }
        
        public static BonusEffect statusEffect(String effectName, int duration, int amplifier) {
            // 创建状态效果奖励
            return new BonusEffect(EffectType.STATUS_EFFECT, null, 0, null,
                Component.translatable("set.endshopattribute.bonus.status", effectName, duration, amplifier));
        }
        
        public EffectType getType() {
            return type;
        }
        
        public net.minecraft.core.Holder<Attribute> getAttribute() {
            return attribute;
        }
        
        public double getValue() {
            return value;
        }
        
        /**
         * 获取属性类型名称（用于套装修改器）
         */
        public String getAttributeType() {
            if (attribute != null) {
                // 使用 unwrapKey() 替代已弃用的 is() 方法
                if (attribute.unwrapKey().equals(Attributes.ATTACK_DAMAGE.unwrapKey())) return "damage";
                if (attribute.unwrapKey().equals(Attributes.ARMOR.unwrapKey())) return "defense";
                if (attribute.unwrapKey().equals(Attributes.MAX_HEALTH.unwrapKey())) return "health";
                if (attribute.unwrapKey().equals(Attributes.MOVEMENT_SPEED.unwrapKey())) return "speed";
                if (attribute.unwrapKey().equals(Attributes.ATTACK_SPEED.unwrapKey())) return "attack_speed";
            }
            return "unknown";
        }
        
        public Component getDescription() {
            return description;
        }
        
        public List<BonusEffect> getSpecialEffects() {
            if (specialEffects != null) {
                return specialEffects.get();
            }
            return List.of();
        }
    }
}
