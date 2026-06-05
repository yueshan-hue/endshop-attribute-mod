package com.endshop.job.client.gui.scifi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * 科技感风格按钮
 */
public class SciFiButton extends Button {
    
    private final int borderColor;
    private final int hoverColor;
    private final int textColor;
    private final int hoverTextColor;
    
    public SciFiButton(int x, int y, int width, int height, 
                       Component message, 
                       OnPress onPress,
                       int borderColor, int hoverColor, int textColor, int hoverTextColor) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.borderColor = borderColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;
        this.hoverTextColor = hoverTextColor;
    }
    
    public static SciFiButton create(int x, int y, int width, int height, 
                                      String text, OnPress onPress) {
        return new SciFiButton(
            x, y, width, height,
            Component.literal(text),
            onPress,
            SciFiUIStyle.C_BORDER_CYAN,
            0x4000D4FF,
            SciFiUIStyle.C_TEXT_NORMAL,
            SciFiUIStyle.C_TEXT_TITLE
        );
    }
    
    public static SciFiButton createGold(int x, int y, int width, int height,
                                          String text, OnPress onPress) {
        return new SciFiButton(
            x, y, width, height,
            Component.literal(text),
            onPress,
            SciFiUIStyle.C_BORDER_GOLD,
            0x40FFD700,
            SciFiUIStyle.C_TEXT_HIGHLIGHT,
            0xFFFFFF00
        );
    }
    
    public static SciFiButton createOrange(int x, int y, int width, int height,
                                            String text, OnPress onPress) {
        return new SciFiButton(
            x, y, width, height,
            Component.literal(text),
            onPress,
            SciFiUIStyle.C_BORDER_ORANGE,
            0x40FF8800,
            SciFiUIStyle.C_TEXT_HIGHLIGHT,
            0xFFFFFFFF
        );
    }
    
    public static SciFiButton createGreen(int x, int y, int width, int height,
                                           String text, OnPress onPress) {
        return new SciFiButton(
            x, y, width, height,
            Component.literal(text),
            onPress,
            SciFiUIStyle.C_BORDER_GREEN,
            0x4000FF88,
            SciFiUIStyle.C_BAR_HP,
            0xFFFFFFFF
        );
    }
    
    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        boolean hovered = isHovered();
        
        int bgColor = hovered ? 0xCC152535 : 0xAA0A1520;
        int bc = hovered ? hoverColor : borderColor;
        
        // 按钮背景
        g.fill(getX(), getY(), getX() + width, getY() + height, bgColor);
        
        // 科技感边框
        int t = 2;
        g.fill(getX(), getY(), getX() + width, getY() + t, bc);
        g.fill(getX(), getY() + height - t, getX() + width, getY() + height, bc);
        g.fill(getX(), getY(), getX() + t, getY() + height, bc);
        g.fill(getX() + width - t, getY(), getX() + width, getY() + height, bc);
        
        // 角落装饰
        int dot = 3;
        g.fill(getX(), getY(), getX() + dot, getY() + dot, bc);
        g.fill(getX() + width - dot, getY(), getX() + width, getY() + dot, bc);
        g.fill(getX(), getY() + height - dot, getX() + dot, getY() + height, bc);
        g.fill(getX() + width - dot, getY() + height - dot, getX() + width, getY() + height, bc);
        
        // 悬停时的发光效果
        if (hovered) {
            g.fill(getX() + t, getY() + t, getX() + width - t, getY() + height - t, 0x15FFFFFF);
        }
        
        // 文字
        int textCol = hovered ? hoverTextColor : textColor;
        int textWidth = mc.font.width(getMessage());
        int textX = getX() + (width - textWidth) / 2;
        int textY = getY() + (height - 8) / 2;
        
        if (hovered) {
            // 悬停时文字发光
            SciFiUIStyle.renderGlowText(g, getMessage().getString(), textX, textY, textCol, textCol & 0x80FFFFFF);
        } else {
            g.drawString(mc.font, getMessage(), textX, textY, textCol, false);
        }
    }
    
    @Override
    public boolean isHovered() {
        return false; // 由 renderWidget 中使用 mouseX, mouseY 判断
    }
}
