package com.endshop.job.affix.chaos;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public enum ChaosRarity {
    COMMON(1, "普通", ChatFormatting.GRAY, 0.50),
    UNCOMMON(2, "不凡", ChatFormatting.GREEN, 0.30),
    RARE(3, "稀有", ChatFormatting.BLUE, 0.15),
    LEGENDARY(4, "传说", ChatFormatting.GOLD, 0.05);
    
    private final int level;
    private final String displayName;
    private final ChatFormatting color;
    private final double weight;
    
    ChaosRarity(int level, String displayName, ChatFormatting color, double weight) {
        this.level = level;
        this.displayName = displayName;
        this.color = color;
        this.weight = weight;
    }
    
    public int getLevel() {
        return level;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public double getWeight() {
        return weight;
    }
    
    public Component getStyledName() {
        return Component.translatable("chaos.endshopattribute.rarity." + this.name().toLowerCase())
                .withStyle(Style.EMPTY.withColor(color));
    }
    
    public static ChaosRarity fromWeight(double roll) {
        double cumulative = 0;
        for (ChaosRarity rarity : values()) {
            cumulative += rarity.weight;
            if (roll < cumulative) {
                return rarity;
            }
        }
        return COMMON;
    }
    
    public static ChaosRarity fromLevel(int level) {
        for (ChaosRarity rarity : values()) {
            if (rarity.level == level) {
                return rarity;
            }
        }
        return COMMON;
    }
}
