package com.endshop.job.combat.element;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * 元素反应类型枚举（对应四种附着之间的反应）
 */
public enum ElementReactionType {
    // === 爆发效果（同元素叠加）===
    BURNING_BURST("灼燃爆发", ElementType.BURNING, ElementType.BURNING, 2.0f, ChatFormatting.RED),
    ELECTROMAGNETIC_BURST("电磁爆发", ElementType.ELECTROMAGNETIC, ElementType.ELECTROMAGNETIC, 2.0f, ChatFormatting.YELLOW),
    COLD_BURST("寒冷爆发", ElementType.COLD, ElementType.COLD, 2.0f, ChatFormatting.AQUA),
    NATURE_BURST("自然爆发", ElementType.NATURE, ElementType.NATURE, 2.0f, ChatFormatting.GREEN),
    
    // === 异常效果（跨元素反应）===
    COMBUSTION("燃烧", ElementType.BURNING, ElementType.ELECTROMAGNETIC, 1.5f, ChatFormatting.GOLD),
    CONDUCTION("导电", ElementType.ELECTROMAGNETIC, ElementType.COLD, 1.3f, ChatFormatting.YELLOW),
    FREEZE("冻结", ElementType.COLD, ElementType.BURNING, 1.4f, ChatFormatting.AQUA),
    CORROSION("腐蚀", ElementType.NATURE, ElementType.BURNING, 1.2f, ChatFormatting.DARK_GREEN);
    
    private final String name;
    private final ElementType element1;
    private final ElementType element2;
    private final float damageMultiplier;
    private final ChatFormatting color;
    
    ElementReactionType(String name, ElementType element1, ElementType element2, 
                       float damageMultiplier, ChatFormatting color) {
        this.name = name;
        this.element1 = element1;
        this.element2 = element2;
        this.damageMultiplier = damageMultiplier;
        this.color = color;
    }
    
    public String getName() {
        return name;
    }
    
    public ElementType getElement1() {
        return element1;
    }
    
    public ElementType getElement2() {
        return element2;
    }
    
    public float getDamageMultiplier() {
        return damageMultiplier;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public Component getStyledName() {
        return Component.literal(name).withStyle(color);
    }
    
    /**
     * 根据两个元素获取反应类型
     */
    public static ElementReactionType fromElements(ElementType element1, ElementType element2) {
        if (element1 == null || element2 == null) return null;
        
        for (ElementReactionType reaction : values()) {
            if ((reaction.element1 == element1 && reaction.element2 == element2) ||
                (reaction.element1 == element2 && reaction.element2 == element1)) {
                return reaction;
            }
        }
        return null;
    }
    
    /**
     * 判断是否为爆发效果
     */
    public boolean isBurst() {
        return element1 == element2;
    }
    
    /**
     * 判断是否为异常效果
     */
    public boolean isAbnormal() {
        return element1 != element2;
    }
}
