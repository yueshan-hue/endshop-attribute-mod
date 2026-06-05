package com.endshop.job.client.gui.scifi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Sci-Fi Style UI Rendering Utility - 明日方舟风格科技感UI */
public class SciFiUIStyle {
    // ═══════════════════════════════════════════════════════════════
    // 基础颜色
    // ═══════════════════════════════════════════════════════════════
    public static final int C_BG_DARK = 0xE0061628;      // 深色背景
    public static final int C_BG_PANEL = 0xF0081420;    // 面板背景
    public static final int C_BG_SECTION = 0xCC0A1A2E;   // 分区背景
    public static final int C_BG_PURPLE = 0xE01A0E35;   // 紫色背景
    public static final int C_BG_OLIVE = 0xE01A1A0A;    // 橄榄色背景
    
    // 边框颜色
    public static final int C_BORDER_CYAN = 0xFF00D4FF;   // 青色边框
    public static final int C_BORDER_ORANGE = 0xFFFF8800; // 橙色边框
    public static final int C_BORDER_GOLD = 0xFFFFD700;   // 金色边框
    public static final int C_BORDER_PURPLE = 0xFFAA55FF; // 紫色边框
    public static final int C_BORDER_GREEN = 0xFF00FF88;  // 绿色边框
    
    // 文字颜色
    public static final int C_TEXT_TITLE = 0xFF00FFFF;    // 标题-青色
    public static final int C_TEXT_NORMAL = 0xFFB8D4E8;  // 普通文字
    public static final int C_TEXT_HIGHLIGHT = 0xFFFFCC00; // 高亮文字
    public static final int C_TEXT_INFO = 0xFF88AACC;    // 信息文字
    public static final int C_TEXT_WHITE = 0xFFFFFFFF;    // 白色文字
    public static final int C_TEXT_GRAY = 0xFF888888;     // 灰色文字
    
    // 进度条颜色
    public static final int C_BAR_EMPTY = 0xFF1A2A3A;
    public static final int C_BAR_HP = 0xFF00FF88;
    public static final int C_BAR_SP = 0xFF0088FF;
    public static final int C_BAR_EXP = 0xFFFF8800;
    public static final int C_BAR_TRUST = 0xFFFF66AA;
    
    // 属性颜色
    public static final int C_ATTR_WISDOM = 0xFF00AAFF;   // 智识-蓝色
    public static final int C_ATTR_STRENGTH = 0xFFFF5555; // 力量-红色
    public static final int C_ATTR_AGILITY = 0xFF55FF55;  // 敏捷-绿色
    public static final int C_ATTR_WILL = 0xFFFFAA00;     // 意志-橙色

    // ═══════════════════════════════════════════════════════════════
    // 基础渲染方法
    // ═══════════════════════════════════════════════════════════════
    
    /** 渲染基础面板 */
    public static void renderPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, C_BG_PANEL);
        g.fill(x + 4, y + 4, x + w - 4, y + h - 4, C_BG_SECTION);
    }
    
    /** 渲染深色面板（用于属性界面等） */
    public static void renderDarkPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xE0101520);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xCC0A0F18);
    }

    // ═══════════════════════════════════════════════════════════════
    // 边框样式
    // ═══════════════════════════════════════════════════════════════
    
    /** 霓虹边框（发光效果） */
    public static void renderNeonBorder(GuiGraphics g, int x, int y, int w, int h, int c) {
        int t = 2;
        g.fill(x, y, x + w, y + t, c);
        g.fill(x, y + h - t, x + w, y + h, c);
        g.fill(x, y, x + t, y + h, c);
        g.fill(x + w - t, y, x + w, y + h, c);
        // 角落装饰
        g.fill(x - 3, y - 3, x + 3, y + 3, c);
        g.fill(x + w - 3, y - 3, x + w + 3, y + 3, c);
        g.fill(x - 3, y + h - 3, x + 3, y + h + 3, c);
        g.fill(x + w - 3, y + h - 3, x + w + 3, y + h + 3, c);
    }

    /** 斜面边框（3D效果） */
    public static void renderBevelBorder(GuiGraphics g, int x, int y, int w, int h, int c) {
        int b = 6;
        g.fill(x, y, x + w, y + h, C_BG_DARK);
        g.fill(x, y, x + w, y + 2, c);
        g.fill(x, y + 2, x + b, y + b, c);
        g.fill(x, y + h - 2, x + w, y + h, c);
        g.fill(x, y + h - b, x + b, y + h - 2, c);
        g.fill(x, y, x + 2, y + h, c);
        g.fill(x + w - 2, y, x + w, y + h, c);
        g.fill(x + w - b, y + b, x + w, y + 2, c);
        g.fill(x + w - b, y + h - b, x + w, y + h - 2, c);
    }

    /** 装饰性边框（明日方舟风格） */
    public static void renderDecoBorder(GuiGraphics g, int x, int y, int w, int h, int c) {
        int t = 2, corner = 8;
        g.fill(x, y, x + w, y + t, c);
        g.fill(x, y + h - t, x + w, y + h, c);
        g.fill(x, y, x + t, y + h, c);
        g.fill(x + w - t, y, x + w, y + h, c);
        // 角落装饰
        g.fill(x, y, x + corner, y + 2, c);
        g.fill(x, y, x + 2, y + corner, c);
        g.fill(x + w - corner, y, x + w, y + 2, c);
        g.fill(x + w - 2, y, x + w, y + corner, c);
        g.fill(x, y + h - 2, x + corner, y + h, c);
        g.fill(x, y + h - corner, x + 2, y + h, c);
        g.fill(x + w - corner, y + h - 2, x + w, y + h, c);
        g.fill(x + w - 2, y + h - corner, x + w, y + h, c);
    }
    
    /** 科技感边框（细线+角落点） */
    public static void renderTechBorder(GuiGraphics g, int x, int y, int w, int h, int c) {
        int t = 1;
        // 主边框
        g.fill(x, y, x + w, y + t, c);
        g.fill(x, y + h - t, x + w, y + h, c);
        g.fill(x, y, x + t, y + h, c);
        g.fill(x + w - t, y, x + w, y + h, c);
        // 角落装饰点
        int dot = 4;
        g.fill(x, y, x + dot, y + dot, c);
        g.fill(x + w - dot, y, x + w, y + dot, c);
        g.fill(x, y + h - dot, x + dot, y + h, c);
        g.fill(x + w - dot, y + h - dot, x + w, y + h, c);
    }
    
    /** 金色边框（经典风格） */
    public static void renderGoldBorder(GuiGraphics g, int x, int y, int w, int h) {
        int t = 3;
        g.fill(x, y, x + w, y + t, C_BORDER_GOLD);
        g.fill(x, y + h - t, x + w, y + h, C_BORDER_GOLD);
        g.fill(x, y, x + t, y + h, C_BORDER_GOLD);
        g.fill(x + w - t, y, x + w, y + h, C_BORDER_GOLD);
    }
    
    /** 双层边框（外框+内框） */
    public static void renderDoubleBorder(GuiGraphics g, int x, int y, int w, int h, int outer, int inner) {
        // 外框
        renderGoldBorder(g, x, y, w, h);
        // 内框
        int inset = 4;
        g.fill(x + inset, y + inset, x + w - inset, y + inset + 1, inner);
        g.fill(x + inset, y + h - inset - 1, x + w - inset, y + h - inset, inner);
        g.fill(x + inset, y + inset, x + inset + 1, y + h - inset, inner);
        g.fill(x + w - inset - 1, y + inset, x + w - inset, y + h - inset, inner);
    }

    // ═══════════════════════════════════════════════════════════════
    // 文字渲染
    // ═══════════════════════════════════════════════════════════════
    
    /** 渲染发光文字 */
    public static void renderGlowText(GuiGraphics g, String text, int x, int y, int tc, int gc) {
        var font = Minecraft.getInstance().font;
        // 发光效果不使用阴影，避免模糊
        g.drawString(font, text, x - 1, y, gc, false);
        g.drawString(font, text, x + 1, y, gc, false);
        g.drawString(font, text, x, y - 1, gc, false);
        g.drawString(font, text, x, y + 1, gc, false);
        // 主文字使用阴影增加可读性
        g.drawString(font, text, x, y, tc, true);
    }
    
    /** 渲染居中发光文字 */
    public static void renderCenteredGlowText(GuiGraphics g, String text, int centerX, int y, int tc, int gc) {
        int tw = Minecraft.getInstance().font.width(text);
        renderGlowText(g, text, centerX - tw / 2, y, tc, gc);
    }
    
    /** 渲染带描边的文字 */
    public static void renderOutlinedText(GuiGraphics g, String text, int x, int y, int textColor, int outlineColor) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, text, x - 1, y - 1, outlineColor, false);
        g.drawString(font, text, x + 1, y - 1, outlineColor, false);
        g.drawString(font, text, x - 1, y + 1, outlineColor, false);
        g.drawString(font, text, x + 1, y + 1, outlineColor, false);
        g.drawString(font, text, x, y, textColor, false);
    }

    // ═══════════════════════════════════════════════════════════════
    // 进度条渲染
    // ═══════════════════════════════════════════════════════════════
    
    /** 渲染渐变进度条 */
    public static void renderGradientBar(GuiGraphics g, int x, int y, int w, int h, float pct, int empty, int fill) {
        g.fill(x, y, x + w, y + h, empty);
        if (pct > 0) {
            int fw = (int)(w * Math.min(pct, 100f) / 100f);
            for (int fx = x; fx < x + fw; fx++) {
                float t = (float)(fx - x) / w;
                int r = (int)(((empty >> 16) & 0xFF) * (1 - t) + ((fill >> 16) & 0xFF) * t);
                int gr = (int)(((empty >> 8) & 0xFF) * (1 - t) + ((fill >> 8) & 0xFF) * t);
                int b = (int)(((empty) & 0xFF) * (1 - t) + ((fill) & 0xFF) * t);
                g.fill(fx, y, fx + 1, y + h, 0xFF000000 | (r << 16) | (gr << 8) | b);
            }
        }
        // 顶部高光
        g.fill(x, y, x + w, y + 1, 0x20FFFFFF);
    }
    
    /** 渲染发光进度条 */
    public static void renderGlowBar(GuiGraphics g, int x, int y, int w, int h, float pct, int fillColor) {
        // 背景
        g.fill(x, y, x + w, y + h, C_BAR_EMPTY);
        // 进度
        if (pct > 0) {
            int fw = (int)(w * pct / 100f);
            g.fill(x, y, x + fw, y + h, fillColor);
            // 发光效果
            g.fill(x, y - 1, x + fw, y, (fillColor & 0x00FFFFFF) | 0x80000000);
        }
        // 边框
        g.fill(x, y, x + w, y + 1, 0x40FFFFFF);
        g.fill(x, y + h - 1, x + w, y + h, 0x40000000);
    }
    
    /** 渲染带数值的进度条 */
    public static void renderLabeledBar(GuiGraphics g, String label, String value, int x, int y, int w, int h, 
                                        int barColor, int labelColor, int valueColor) {
        var font = Minecraft.getInstance().font;
        // 标签
        g.drawString(font, label, x, y + 2, labelColor);
        // 数值（右对齐）
        int vw = font.width(value);
        g.drawString(font, value, x + w - vw - 4, y + 2, valueColor);
        // 进度条
        renderGlowBar(g, x, y + h - 6, w, 4, 0, barColor);
    }

    // ═══════════════════════════════════════════════════════════════
    // 分隔线和装饰
    // ═══════════════════════════════════════════════════════════════
    
    /** 渲染装饰性分隔线 */
    public static void renderDivider(GuiGraphics g, int x, int y, int w, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y - 1, x + 2, y + 2, c);
        g.fill(x + w - 2, y - 1, x + w, y + 2, c);
    }
    
    /** 渲染点状分隔线 */
    public static void renderDottedDivider(GuiGraphics g, int x, int y, int w, int c) {
        int dotSize = 2;
        int gap = 6;
        for (int dx = x; dx < x + w; dx += gap) {
            g.fill(dx, y, dx + dotSize, y + dotSize, c);
        }
    }
    
    /** 渲染图标装饰 */
    public static void renderIconDeco(GuiGraphics g, int x, int y, int size, int color) {
        // 简单的三角形装饰
        g.fill(x, y + size, x + size / 2, y + size - 2, color);
        g.fill(x + size / 2, y + size - 2, x + size, y + size, color);
    }

    // ═══════════════════════════════════════════════════════════════
    // 工具方法
    // ═══════════════════════════════════════════════════════════════
    
    /** 获取稀有度颜色 */
    public static int getRarityColor(int r) {
        return switch (r) {
            case 6 -> 0xFFFFD700;
            case 5 -> 0xFFFF8844;
            case 4 -> 0xFFAA66FF;
            case 3 -> 0xFF88AACC;
            default -> 0xFF666666;
        };
    }
    
    /** 获取精英阶段颜色 */
    public static int getEliteColor(int e) {
        return switch (e) {
            case 0 -> 0xFF888888;
            case 1 -> 0xFF44AAFF;
            case 2 -> 0xFFFFCC00;
            case 3 -> 0xFFFF4444;
            default -> 0xFF666666;
        };
    }
    
    /** 获取职业颜色 */
    public static int getProfessionColor(String p) {
        return switch (p) {
            case "PIONEER" -> 0xFF88CC44;
            case "GUARD" -> 0xFFFF6644;
            case "TANK" -> 0xFF4488FF;
            case "SNIPER" -> 0xFFAAFF44;
            case "SPECIALIST" -> 0xFFFF44AA;
            case "MEDIC" -> 0xFF44FF88;
            case "CASTER" -> 0xFFAA44FF;
            case "SUPPORT" -> 0xFFFFFF44;
            default -> 0xFFAAAAAA;
        };
    }
    
    /** 获取属性颜色 */
    public static int getAttributeColor(String attr) {
        return switch (attr) {
            case "wisdom" -> C_ATTR_WISDOM;
            case "strength" -> C_ATTR_STRENGTH;
            case "agility" -> C_ATTR_AGILITY;
            case "willpower" -> C_ATTR_WILL;
            default -> C_TEXT_NORMAL;
        };
    }
}
