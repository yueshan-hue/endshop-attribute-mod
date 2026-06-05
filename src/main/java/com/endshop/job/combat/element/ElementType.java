package com.endshop.job.combat.element;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * 元素类型枚举（对应四种法术附着）
 */
public enum ElementType {
    BURNING("灼燃", "灼燃附着", ChatFormatting.RED),
    ELECTROMAGNETIC("电磁", "电磁附着", ChatFormatting.YELLOW),
    COLD("寒冷", "寒冷附着", ChatFormatting.AQUA),
    NATURE("自然", "自然附着", ChatFormatting.GREEN);
    
    private final String name;
    private final String description;
    private final ChatFormatting color;
    
    ElementType(String name, String description, ChatFormatting color) {
        this.name = name;
        this.description = description;
        this.color = color;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public Component getStyledName() {
        return Component.literal(name).withStyle(color);
    }
}
