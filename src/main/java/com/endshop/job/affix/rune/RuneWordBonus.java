package com.endshop.job.affix.rune;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.function.Function;

public class RuneWordBonus {
    private final int requiredRunes;
    private final BonusType type;
    private final double value;
    private final Holder<Attribute> attribute;
    private final Component description;
    
    public enum BonusType {
        ATTRIBUTE,
        DAMAGE,
        DEFENSE,
        SPECIAL,
        SKILL
    }
    
    private RuneWordBonus(int requiredRunes, BonusType type, double value, 
                         Holder<Attribute> attribute, Component description) {
        this.requiredRunes = requiredRunes;
        this.type = type;
        this.value = value;
        this.attribute = attribute;
        this.description = description;
    }
    
    public static RuneWordBonus attribute(int runes, String name, double value, Holder<Attribute> attr) {
        return new RuneWordBonus(runes, BonusType.ATTRIBUTE, value, attr, 
            Component.translatable("rune.endshopattribute.bonus.attribute", 
                Component.translatable("attribute.endshopattribute." + name), 
                String.format("%.1f", value)));
    }
    
    public static RuneWordBonus damage(int runes, double value) {
        return new RuneWordBonus(runes, BonusType.DAMAGE, value, Attributes.ATTACK_DAMAGE,
            Component.translatable("rune.endshopattribute.bonus.damage", String.format("%.1f", value)));
    }
    
    public static RuneWordBonus defense(int runes, double value) {
        return new RuneWordBonus(runes, BonusType.DEFENSE, value, Attributes.ARMOR,
            Component.translatable("rune.endshopattribute.bonus.defense", String.format("%.1f", value)));
    }
    
    public static RuneWordBonus special(int runes, Component description) {
        return new RuneWordBonus(runes, BonusType.SPECIAL, 0, null, description);
    }
    
    public static RuneWordBonus speed(int runes, double value) {
        return new RuneWordBonus(runes, BonusType.ATTRIBUTE, value, Attributes.MOVEMENT_SPEED,
            Component.translatable("rune.endshopattribute.bonus.speed", String.format("%.0f%%", value * 100)));
    }
    
    public static RuneWordBonus health(int runes, double value) {
        return new RuneWordBonus(runes, BonusType.ATTRIBUTE, value, Attributes.MAX_HEALTH,
            Component.translatable("rune.endshopattribute.bonus.health", String.format("%.0f", value)));
    }
    
    public static RuneWordBonus crit(int runes, double value) {
        return new RuneWordBonus(runes, BonusType.ATTRIBUTE, value, Attributes.ATTACK_DAMAGE,
            Component.translatable("rune.endshopattribute.bonus.crit", String.format("%.0f%%", value * 100)));
    }
    
    public int getRequiredRunes() {
        return requiredRunes;
    }
    
    public BonusType getType() {
        return type;
    }
    
    public double getValue() {
        return value;
    }
    
    public Holder<Attribute> getAttribute() {
        return attribute;
    }
    
    public Component getDescription() {
        return description;
    }
    
    public Component getFormattedBonus() {
        return Component.translatable("rune.endshopattribute.bonus.format", 
                requiredRunes, description);
    }
}
