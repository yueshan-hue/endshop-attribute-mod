package com.endshop.job.client.gui;

import com.endshop.job.client.gui.scifi.SciFiButton;
import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.gacha.*;
import com.endshop.job.operators.OperatorProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

public class GachaScreen extends Screen {
    private static final int PW = 360;  // 缩小宽度以便完整显示
    private static final int PH = 280;  // 缩小高度
    private final String ticketType;
    private String poolId;
    private int px, py;
    private final List<ResultEntry> results = new ArrayList<>();

    public GachaScreen(String ticketType) {
        super(Component.literal("寻访"));
        this.ticketType = ticketType;
        this.poolId = "standard".equals(ticketType) ? "standard" : "special";
    }

    @Override
    protected void init() {
        super.init();
        px = (width - PW) / 2;
        py = (height - PH) / 2;
        
        // 抽卡按钮 - 科技感样式
        addRenderableWidget(SciFiButton.createOrange(px + 30, py + PH - 50, 100, 32, "[ 单 抽 ]", b -> performGacha(1)));
        addRenderableWidget(SciFiButton.createGold(px + PW - 130, py + PH - 50, 100, 32, "[ 十 连 ]", b -> performGacha(10)));
        addRenderableWidget(SciFiButton.create(px + PW / 2 - 35, py + PH - 20, 70, 20, "[ 返回 ]", b -> onClose()));
    }

    private void performGacha(int count) {
        com.endshop.job.network.GachaPullPayload.send(poolId, count);
        results.clear();
        results.add(new ResultEntry("正在寻访...", 0xFFAAAAAA));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        
        // ═══════════════════════════════════════════════════════════
        // 渲染主面板
        // ═══════════════════════════════════════════════════════════
        SciFiUIStyle.renderDarkPanel(g, px, py, PW, PH);
        SciFiUIStyle.renderDecoBorder(g, px, py, PW, PH, SciFiUIStyle.C_BORDER_CYAN);
        
        var fc = Minecraft.getInstance().font;
        
        // 先渲染按钮（放在底层）
        super.render(g, mx, my, pt);
        
        // ═══════════════════════════════════════════════════════════
        // 渲染标题
        // ═══════════════════════════════════════════════════════════
        GachaPool pool = GachaPoolRegistry.getPool(poolId);
        String poolName = pool != null ? pool.getPoolName() : poolId;
        String titleText = "「 " + poolName + " 」";
        SciFiUIStyle.renderCenteredGlowText(g, titleText, px + PW / 2, py + 20, 
                SciFiUIStyle.C_TEXT_HIGHLIGHT, 0x60808000);
        
        // ══════════════════════════════════════════════════════════
        // 渲染概率信息
        // ═══════════════════════════════════════════════════════════
        int infoY = py + 45;
        g.drawString(fc, "★★★6星: 1.2%  ★★5星: 8%  ★4星: 48.8%", px + 20, infoY, SciFiUIStyle.C_TEXT_INFO, false);
        g.drawString(fc, "★3星: 42%", px + 20, infoY + 14, SciFiUIStyle.C_TEXT_INFO, false);
        g.drawString(fc, "50抽后6星概率提升  |  89抽硬保底", px + 20, infoY + 28, SciFiUIStyle.C_TEXT_GRAY, false);
        
        SciFiUIStyle.renderDivider(g, px + 15, infoY + 42, PW - 30, SciFiUIStyle.C_BORDER_CYAN);
        
        // ═══════════════════════════════════════════════════════════
        // 渲染寻访结果标题
        // ═══════════════════════════════════════════════════════════
        int resultTitleY = py + 100;
        SciFiUIStyle.renderCenteredGlowText(g, "─ 寻访记录 ─", px + PW / 2, resultTitleY, 
                SciFiUIStyle.C_TEXT_TITLE, 0x6000A0B0);
        
        // ═══════════════════════════════════════════════════════════
        // 渲染结果区域背景
        // ═══════════════════════════════════════════════════════════
        int resultBgY = resultTitleY + 20;
        int resultBgH = 90;  // 缩小结果区域高度
        g.fill(px + 15, resultBgY, px + PW - 15, resultBgY + resultBgH, 0x800A1525);
        SciFiUIStyle.renderTechBorder(g, px + 15, resultBgY, PW - 30, resultBgH, 0x4000D4FF);
        
        int ry = resultBgY + 15;
        if (results.isEmpty()) {
            String hint = "选择上方按钮进行寻访";
            g.drawCenteredString(fc, hint, px + PW / 2, ry + 50, SciFiUIStyle.C_TEXT_GRAY);
        } else {
            // 结果网格显示
            int cols = 5;
            int slotW = (PW - 50) / cols;
            int slotH = 28;
            
            for (int i = 0; i < Math.min(results.size(), 10); i++) {
                ResultEntry e = results.get(i);
                int col = i % cols;
                int row = i / cols;
                int ex = px + 25 + col * slotW;
                int ey = ry + row * (slotH + 4);
                
                // 结果卡片背景
                int cardBg = e.color & 0xFF000000 | 0x15000000;
                g.fill(ex, ey, ex + slotW - 4, ey + slotH, cardBg);
                
                // 卡片边框
                g.fill(ex, ey, ex + slotW - 4, ey + 1, e.color & 0x80FFFFFF);
                g.fill(ex, ey + slotH - 1, ex + slotW - 4, ey + slotH, 0x40000000);
                
                // 稀有度星星 - 简化显示
                String stars = e.display.length() > 0 && e.display.charAt(0) == '*' 
                    ? e.display.substring(0, Math.min(2, e.display.indexOf(' '))) 
                    : "";
                if (!stars.isEmpty()) {
                    g.drawString(fc, stars, ex + 3, ey + 4, e.color, false);
                    // 名称 - 缩短显示
                    String name = e.display.contains(" ") ? e.display.substring(e.display.indexOf(' ') + 1) : e.display;
                    if (name.length() > 6) name = name.substring(0, 6) + "..";
                    g.drawString(fc, name, ex + 3, ey + 16, SciFiUIStyle.C_TEXT_NORMAL, false);
                } else {
                    g.drawCenteredString(fc, e.display, ex + (slotW - 4) / 2, ey + 10, e.color);
                }
            }
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }

    public void showResults(List<String> ids, Map<String, Integer> rarityMap) {
        results.clear();
        for (String opId : ids) {
            int r = rarityMap.getOrDefault(opId, 3);
            int c = switch (r) {
                case 6 -> 0xFFFFD700;
                case 5 -> 0xFFFF8844;
                case 4 -> 0xFFAA66FF;
                default -> 0xFF88AACC;
            };
            String stars = "★".repeat(r);
            // 获取干员中文名称
            String chineseName = OperatorProfileManager.getOperatorName(opId);
            if (chineseName == null || chineseName.isEmpty()) {
                chineseName = opId; // 如果找不到中文名，使用ID
            }
            // 如果名称太长，截断显示
            String displayName = chineseName.length() > 6 ? chineseName.substring(0, 6) + ".." : chineseName;
            results.add(new ResultEntry(stars + " " + displayName, c));
        }
    }

    private record ResultEntry(String display, int color) {}
}
