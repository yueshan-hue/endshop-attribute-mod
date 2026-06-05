package com.endshop.job.affix.chaos;

import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import com.endshop.job.EndshopJob;
import com.endshop.job.affix.AttributeAffix;
import com.endshop.job.affix.AffixType;

public enum ChaosAffixType implements AffixType {
    // 力量系词缀
    STRENGTH_DAMAGE("strength_damage", 0.1, 0.5, AttributeAffix.create(Attributes.ATTACK_DAMAGE, 0.1, 0.5)),
    STRENGTH_CRIT("strength_crit", 0.05, 0.2, AttributeAffix.create(Attributes.ATTACK_DAMAGE, 0.05, 0.2)),
    STRENGTH_ARMOR_PEN("strength_armor_pen", 0.1, 0.3, null),
    
    // 敏捷系词缀
    AGILITY_SPEED("agility_speed", 0.05, 0.2, AttributeAffix.create(Attributes.MOVEMENT_SPEED, 0.05, 0.2)),
    AGILITY_CRIT_RATE("agility_crit_rate", 0.05, 0.15, AttributeAffix.create(Attributes.ATTACK_DAMAGE, 0.05, 0.15)),
    AGILITY_DODGE("agility_dodge", 0.03, 0.1, null),
    
    // 智识系词缀
    INTELLECT_COOLDOWN("intellect_cooldown", 0.05, 0.2, null),
    INTELLECT_SKILL_DAMAGE("intellect_skill_damage", 0.1, 0.4, null),
    INTELLECT_MAX_MANA("intellect_max_mana", 50, 200, AttributeAffix.create(Attributes.ARMOR_TOUGHNESS, 50, 200)),
    
    // 意志系词缀
    WILL_RESISTANCE("will_resistance", 0.1, 0.3, AttributeAffix.create(Attributes.ARMOR, 1, 5)),
    WILL_REGEN("will_regen", 0.5, 2.0, null),
    WILL_LIFE_STEAL("will_life_steal", 0.02, 0.08, null),
    
    // 混沌特殊词缀
    CHAOS_CURSED("chaos_cursed", 1.0, 1.0, null),
    CHAOS_VOID("chaos_void", 0.1, 0.3, null),
    CHAOS_BLOOD("chaos_blood", 0.1, 0.3, null);
    
    private final String name;
    private final double minValue;
    private final double maxValue;
    private final AttributeAffix attributeAffix;
    
    ChaosAffixType(String name, double minValue, double maxValue, AttributeAffix attributeAffix) {
        this.name = name;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.attributeAffix = attributeAffix;
    }
    
    public String getName() {
        return name;
    }
    
    public double getMinValue() {
        return minValue;
    }
    
    public double getMaxValue() {
        return maxValue;
    }
    
    public AttributeAffix getAttributeAffix() {
        return attributeAffix;
    }
    
    public Component getDisplayName(double value) {
        String prefix = value >= 0 ? "+" : "";
        return Component.translatable("affix.endshopattribute." + name, 
            String.format(prefix + "%.1f", value * 100) + "%");
    }
    
    public Component getLoreText(double value) {
        String prefix = value >= 0 ? "+" : "";
        return Component.translatable("affix.endshopattribute." + name + ".lore",
            String.format(prefix + "%.1f", value * 100) + "%");
    }
    
    @Override
    public boolean isPositive() {
        // 所有混沌词缀都是正向的
        return true;
    }
}
