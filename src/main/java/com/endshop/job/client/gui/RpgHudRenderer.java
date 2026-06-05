package com.endshop.job.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mine and Slash 风格的 RPG HUD 绘制工具
 */
public final class RpgHudRenderer {

    private RpgHudRenderer() {}

    public static void drawPanel(GuiGraphics g, int x, int y, int width, int height, int fillColor, int borderColor) {
        g.fill(x, y, x + width, y + height, fillColor);
        g.fill(x, y, x + width, y + 1, borderColor);
        g.fill(x, y + height - 1, x + width, y + height, 0xFF1A1028);
        g.fill(x, y, x + 1, y + height, borderColor);
        g.fill(x + width - 1, y, x + width, y + height, 0xFF1A1028);
    }

    public static void drawResourceBar(GuiGraphics g, int x, int y, int width, int height,
                                       float percent, int fillColor, int bgColor) {
        g.fill(x, y, x + width, y + height, bgColor);
        int filled = (int) (width * Math.min(1.0f, Math.max(0.0f, percent)));
        if (filled > 0) {
            g.fill(x, y, x + filled, y + height, fillColor);
            g.fill(x, y, x + filled, y + 1, 0x55FFFFFF);
        }
        g.fill(x, y + height - 1, x + width, y + height, 0x88000000);
    }

    public static void drawSegmentBar(GuiGraphics g, int x, int y, int width, int height,
                                      float percent, int segments, int fillColor) {
        drawResourceBar(g, x, y, width, height, percent, fillColor, 0xFF141824);
        for (int i = 1; i < segments; i++) {
            int divX = x + (width * i / segments);
            g.fill(divX, y, divX + 1, y + height, 0xAA000000);
        }
    }

    public static void drawEnemyTargetFrame(GuiGraphics g, Minecraft mc, Font font,
                                            int centerX, int topY, String name, String subtitle,
                                            int nameColor, float health, float maxHealth,
                                            String healthText) {
        int barWidth = 148;
        int barHeight = 10;
        int panelWidth = barWidth + 28;
        int panelHeight = 54;
        int panelX = centerX - panelWidth / 2;
        int panelY = topY;

        drawPanel(g, panelX, panelY, panelWidth, panelHeight, 0xCC10131C, 0xFF8C6BFF);

        int nameWidth = font.width(name);
        g.drawString(font, name, centerX - nameWidth / 2, panelY + 5, nameColor, true);

        if (subtitle != null && !subtitle.isEmpty()) {
            int subWidth = font.width(subtitle);
            g.drawString(font, subtitle, centerX - subWidth / 2, panelY + 16, 0xFFB8B0D0, false);
        }

        int barX = centerX - barWidth / 2;
        int barY = panelY + 30;
        float pct = maxHealth > 0 ? health / maxHealth : 0;
        int fill = pct > 0.3f ? 0xFFE04B4B : (pct > 0.15f ? 0xFFE0A040 : 0xFFB03030);
        drawResourceBar(g, barX, barY, barWidth, barHeight, pct, fill, 0xFF1A1218);

        int textWidth = font.width(healthText);
        g.drawString(font, healthText, centerX - textWidth / 2, barY - 9, 0xFFF0E8FF, false);
    }

    /** 手机电量风格小图标 */
    public static final int BATTERY_BODY_W = 18;
    public static final int BATTERY_BODY_H = 7;
    public static final int BATTERY_CAP_W = 2;
    public static final int BATTERY_CAP_H = 3;

    public static void drawBatteryIcon(GuiGraphics g, int x, int y, float percent,
                                       int fillColor, int emptyColor, int borderColor) {
        float clamped = Math.min(1.0f, Math.max(0.0f, percent));
        g.fill(x, y, x + BATTERY_BODY_W, y + BATTERY_BODY_H, borderColor);
        g.fill(x + 1, y + 1, x + BATTERY_BODY_W - 1, y + BATTERY_BODY_H - 1, emptyColor);

        int capY = y + (BATTERY_BODY_H - BATTERY_CAP_H) / 2;
        g.fill(x + BATTERY_BODY_W, capY, x + BATTERY_BODY_W + BATTERY_CAP_W, capY + BATTERY_CAP_H, borderColor);

        int innerW = BATTERY_BODY_W - 2;
        int filled = Math.round(innerW * clamped);
        if (filled > 0) {
            g.fill(x + 1, y + 1, x + 1 + filled, y + BATTERY_BODY_H - 1, fillColor);
        }
    }

    /** 分段电量（技力 3 格） */
    public static void drawBatterySegments(GuiGraphics g, int x, int y, int segments,
                                           float value, int fillColor, int emptyColor, int borderColor) {
        int segW = 5;
        int gap = 1;
        for (int i = 0; i < segments; i++) {
            float segFill = Math.min(1.0f, Math.max(0.0f, value - i));
            int sx = x + i * (segW + gap);
            g.fill(sx, y, sx + segW, y + BATTERY_BODY_H, borderColor);
            g.fill(sx + 1, y + 1, sx + segW - 1, y + BATTERY_BODY_H - 1, emptyColor);
            int innerW = segW - 2;
            int filled = Math.round(innerW * segFill);
            if (filled > 0) {
                g.fill(sx + 1, y + 1, sx + 1 + filled, y + BATTERY_BODY_H - 1, fillColor);
            }
        }
        int capX = x + segments * (segW + gap);
        int capY = y + (BATTERY_BODY_H - BATTERY_CAP_H) / 2;
        g.fill(capX, capY, capX + BATTERY_CAP_W, capY + BATTERY_CAP_H, borderColor);
    }
}
