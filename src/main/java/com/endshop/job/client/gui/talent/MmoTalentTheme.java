package com.endshop.job.client.gui.talent;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * 网游风天赋树配色与装饰绘制。
 */
public final class MmoTalentTheme {

    public static final int OVERLAY = 0xB0000000;
    public static final int PANEL_BG = 0xF0100C14;
    public static final int PANEL_INNER = 0xFF16121C;
    public static final int GOLD = 0xFFC9A227;
    public static final int GOLD_BRIGHT = 0xFFFFD700;
    public static final int GOLD_DIM = 0xFF6B5416;
    public static final int TAB_BG = 0xFF1A161F;
    public static final int TAB_SELECTED = 0xFF252030;
    public static final int TEXT = 0xFFE8E0D0;
    public static final int TEXT_DIM = 0xFF8A8278;
    public static final int DETAIL_BG = 0xF0181614;
    public static final int TIER_LABEL = 0xFF9A9080;

    public static final int NODE_SIZE = 36;
    /** 九层树（T1~T9）每层行高 */
    public static final int TIER_ROW_HEIGHT = 46;
    public static final int TIER_LABEL_WIDTH = 36;
    /** 固定显示 T1~T9（tier 0~8） */
    public static final int DISPLAY_TIER_COUNT = 9;

    public static final int LINE_ACTIVE = 0xFFC9A227;
    public static final int LINE_AVAILABLE = 0xFF8B6914;
    public static final int LINE_LOCKED = 0xFF2E2E34;

    private MmoTalentTheme() {}

    /** 绘制带双层金边的面板框 */
    public static void drawPanelFrame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PANEL_BG);
        g.renderOutline(x, y, w, h, GOLD_DIM);
        g.renderOutline(x + 2, y + 2, w - 4, h - 4, GOLD);
        g.fill(x + 4, y + 4, x + w - 4, y + 7, 0xFF2A2218);
    }

    public static void drawTab(GuiGraphics g, Font font, String label, int x, int y, int w, int h, boolean selected) {
        int bg = selected ? TAB_SELECTED : TAB_BG;
        g.fill(x, y, x + w, y + h, bg);
        if (selected) {
            g.fill(x, y + h - 2, x + w, y + h, GOLD_BRIGHT);
        } else {
            g.renderOutline(x, y, w, h, 0xFF353040);
        }
        int color = selected ? GOLD_BRIGHT : TEXT_DIM;
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, color);
    }

    public static void drawPointsBar(GuiGraphics g, Font font, int x, int y, int w, int available, int spent) {
        g.fill(x, y, x + w, y + 22, 0xFF121018);
        g.renderOutline(x, y, w, 22, GOLD_DIM);
        g.drawString(font, "剩余天赋点", x + 8, y + 7, TEXT_DIM, false);
        g.drawString(font, String.valueOf(available), x + 72, y + 5, GOLD_BRIGHT, false);
        g.drawString(font, "已投入 " + spent, x + w - 68, y + 7, TEXT_DIM, false);
    }

    public static void drawDetailPanel(GuiGraphics g, Font font, int x, int y, int w, int h,
                                       Component title, Component desc, Component status, boolean canAct) {
        g.fill(x, y, x + w, y + h, DETAIL_BG);
        g.renderOutline(x, y, w, h, GOLD_DIM);

        int cy = y + 8;
        g.drawString(font, title.getString(), x + 8, cy, GOLD_BRIGHT, false);
        cy += 14;

        for (String line : wrap(font, desc.getString(), w - 16)) {
            g.drawString(font, line, x + 8, cy, TEXT, false);
            cy += 10;
        }

        cy = Math.max(cy + 4, y + h - 28);
        int statusColor = canAct ? 0xFF88CC66 : 0xFFCC6666;
        g.drawString(font, status.getString(), x + 8, cy, statusColor, false);
        cy += 11;
        g.drawString(font, "左键: 学习  右键: 退还", x + 8, cy, TEXT_DIM, false);
    }

    public static void drawEmptyDetail(GuiGraphics g, Font font, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, DETAIL_BG);
        g.renderOutline(x, y, w, h, GOLD_DIM);
        g.drawCenteredString(font, "悬停或点击天赋", x + w / 2, y + h / 2 - 4, TEXT_DIM);
        g.drawCenteredString(font, "查看详情", x + w / 2, y + h / 2 + 8, TEXT_DIM);
    }

    public enum NodeVisual {
        LOCKED, AVAILABLE, LEARNED, MAXED
    }

    public static NodeVisual resolveVisual(TalentTreeViewModel vm, com.endshop.job.talent.extended.TalentNode node) {
        int rank = vm.getNodeRank(node.getId());
        if (rank >= node.getMaxRank()) return NodeVisual.MAXED;
        if (rank > 0) return NodeVisual.LEARNED;
        if (vm.canUnlock(node)) return NodeVisual.AVAILABLE;
        return NodeVisual.LOCKED;
    }

    public static void drawNode(GuiGraphics g, Font font, int cx, int cy, int size,
                                NodeVisual visual, String icon, int rank, int maxRank, boolean hovered) {
        int half = size / 2;
        int x = cx - half;
        int y = cy - half;

        int outer = switch (visual) {
            case MAXED -> GOLD_BRIGHT;
            case LEARNED -> GOLD;
            case AVAILABLE -> hovered ? GOLD_BRIGHT : GOLD_DIM;
            case LOCKED -> 0xFF404048;
        };
        int inner = switch (visual) {
            case MAXED -> 0xFF4A3A10;
            case LEARNED -> 0xFF243828;
            case AVAILABLE -> 0xFF2A2418;
            case LOCKED -> 0xFF1E1E24;
        };

        if (visual == NodeVisual.AVAILABLE && hovered) {
            g.fill(cx - half - 3, cy - half - 3, cx + half + 3, cy + half + 3, 0x40FFD700);
        }

        g.fill(cx - half - 2, cy - half - 2, cx + half + 2, cy + half + 2, outer);
        g.fill(x, y, x + size, y + size, inner);
        g.renderOutline(x + 2, y + 2, size - 4, size - 4, outer);

        int iconColor = visual == NodeVisual.LOCKED ? 0xFF555560 : GOLD_BRIGHT;
        g.drawCenteredString(font, icon, cx, cy - 5, iconColor);

        if (maxRank > 1 && rank > 0) {
            g.drawCenteredString(font, rank + "/" + maxRank, cx, cy + 8, GOLD_BRIGHT);
        }
    }

    private static java.util.List<String> wrap(Font font, String text, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        StringBuilder line = new StringBuilder();
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int cw = font.width(String.valueOf(c));
            if (width + cw > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder();
                width = 0;
            }
            line.append(c);
            width += cw;
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}
