package com.endshop.job.affix;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.endshop.job.attribute.ModAttributes;

import java.util.function.Function;

public class AttributeAffix {
    private final Holder<Attribute> attributeHolder;
    private final double baseMin;
    private final double baseMax;
    private final Function<Double, Double> valueMapper;
    
    private AttributeAffix(Holder<Attribute> attributeHolder, double baseMin, double baseMax, 
                           Function<Double, Double> valueMapper) {
        this.attributeHolder = attributeHolder;
        this.baseMin = baseMin;
        this.baseMax = baseMax;
        this.valueMapper = valueMapper;
    }
    
    public static AttributeAffix create(Holder<Attribute> attribute, double min, double max) {
        return new AttributeAffix(attribute, min, max, null);
    }
    
    public static AttributeAffix createWithMapper(Holder<Attribute> attribute, double min, double max,
                                                  Function<Double, Double> mapper) {
        return new AttributeAffix(attribute, min, max, mapper);
    }
    
    public static AttributeAffix attackDamage(double min, double max) {
        return create(Attributes.ATTACK_DAMAGE, min, max);
    }
    
    public static AttributeAffix attackSpeed(double min, double max) {
        return createWithMapper(Attributes.ATTACK_SPEED, min, max, v -> v * 0.1);
    }
    
    public static AttributeAffix armor(double min, double max) {
        return create(Attributes.ARMOR, min, max);
    }
    
    public static AttributeAffix movementSpeed(double min, double max) {
        return createWithMapper(Attributes.MOVEMENT_SPEED, min, max, v -> v * 0.1);
    }
    
    public static AttributeAffix maxHealth(double min, double max) {
        return create(Attributes.MAX_HEALTH, min, max);
    }
    
    public static AttributeAffix armorToughness(double min, double max) {
        return create(Attributes.ARMOR_TOUGHNESS, min, max);
    }
    
    public static AttributeAffix knockbackResistance(double min, double max) {
        return createWithMapper(Attributes.KNOCKBACK_RESISTANCE, min, max, v -> v * 0.01);
    }
    
    public static AttributeAffix luck(double min, double max) {
        return create(Attributes.LUCK, min, max);
    }

    public static AttributeAffix critRate(double min, double max) {
        return create(ModAttributes.CRITICAL_HIT_CHANCE, min, max);
    }

    public static AttributeAffix critDamage(double min, double max) {
        return create(ModAttributes.CRITICAL_HIT_DAMAGE, min, max);
    }

    public Holder<Attribute> getAttributeHolder() {
        return attributeHolder;
    }
    
    public double getMinValue() {
        return baseMin;
    }
    
    public double getMaxValue() {
        return baseMax;
    }
    
    public double getMappedValue(double baseValue) {
        if (valueMapper != null) {
            return valueMapper.apply(baseValue);
        }
        return baseValue;
    }
}
