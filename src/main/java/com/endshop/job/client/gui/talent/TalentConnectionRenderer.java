package com.endshop.job.client.gui.talent;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 像素风格连线渲染 — 根据解锁状态变色。
 */
public final class TalentConnectionRenderer {

    private TalentConnectionRenderer() {}

    public static void drawConnection(GuiGraphics graphics, TalentConnection connection) {
        drawMmoConnection(graphics, connection);
    }

    /** 网游风连线：金色已激活、铜色可延伸、灰色锁定 */
    public static void drawMmoConnection(GuiGraphics graphics, TalentConnection connection) {
        int color = switch (connection.state()) {
            case ACTIVE -> MmoTalentTheme.LINE_ACTIVE;
            case AVAILABLE -> MmoTalentTheme.LINE_AVAILABLE;
            case LOCKED -> MmoTalentTheme.LINE_LOCKED;
        };
        int thickness = connection.state() == TalentConnection.State.ACTIVE ? 3 : 2;
        drawPixelLine(graphics, connection.x1(), connection.y1(), connection.x2(), connection.y2(), color, thickness);
        if (connection.state() == TalentConnection.State.ACTIVE) {
            drawPixelLine(graphics, connection.x1(), connection.y1(), connection.x2(), connection.y2(),
                0x60FFD700, 1);
        }
    }

    /**
     * Bresenham 像素线，支持粗细。
     */
    public static void drawPixelLine(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color, int thickness) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0;
        int y = y0;

        while (true) {
            drawThickPixel(graphics, x, y, color, thickness);
            if (x == x1 && y == y1) break;
            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    private static void drawThickPixel(GuiGraphics graphics, int x, int y, int color, int thickness) {
        int half = thickness / 2;
        graphics.fill(x - half, y - half, x + half + (thickness % 2), y + half + (thickness % 2), color);
    }
}
