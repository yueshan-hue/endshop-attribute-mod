package com.endshop.job.client.gui;

import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.elite.EliteManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EliteScreen extends Screen {
    private static final int PW = 380;
    private static final int PH = 280;
    private final String operatorId;
    private int px, py;

    public EliteScreen(String id) {
        super(Component.literal("ELITE"));
        this.operatorId = id;
    }

    @Override
    protected void init() {
        super.init();
        px = (width - PW) / 2;
        py = (height - PH) / 2;
        addRenderableWidget(Button.builder(Component.literal("EXECUTE"), b -> doElite())
                .pos(px + PW / 2 - 65, py + PH - 60).size(130, 24).build());
        addRenderableWidget(Button.builder(Component.literal("BACK"), b -> onClose())
                .pos(px + PW / 2 - 45, py + PH - 28).size(90, 20).build());
    }

    private void doElite() {
        if (Minecraft.getInstance().player == null) return;
        com.endshop.job.network.EliteOperatorPayload.send(operatorId);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        SciFiUIStyle.renderPanel(g, px, py, PW, PH);
        SciFiUIStyle.renderBevelBorder(g, px, py, PW, PH, SciFiUIStyle.C_BORDER_CYAN);
        var fc = Minecraft.getInstance().font;
        g.drawString(fc, "[ ELITE UPGRADE ]", px + 90, py + 12, SciFiUIStyle.C_TEXT_TITLE, false);

        var mc = Minecraft.getInstance();
        if (mc.player != null) {
            var data = OperatorDataAttachment.getOperatorData(mc.player);
            var op = data.getOperator(operatorId);
            if (op != null) {
                int cy = py + 40;
                int bc = SciFiUIStyle.getEliteColor(op.eliteStage);
                g.drawString(fc, "ELITE: E" + op.eliteStage, px + 20, cy, SciFiUIStyle.C_TEXT_NORMAL, false);
                cy += 22;
                g.drawString(fc, "LV: " + op.level + "/" + op.getLevelCap(), px + 20, cy, SciFiUIStyle.C_TEXT_HIGHLIGHT, false);
                cy += 22;
                float pct = (float) op.level / op.getLevelCap() * 100f;
                SciFiUIStyle.renderGradientBar(g, px + 20, cy, PW - 60, 12, pct, SciFiUIStyle.C_BAR_EMPTY, bc);
                cy += 30;
                if (op.eliteStage < 3) {
                    int next = op.eliteStage + 1;
                    int cap = OperatorDataAttachment.ELITE_LEVEL_CAPS[next];
                    g.drawString(fc, "NEXT: E" + next + " (CAP:" + cap + ")", px + 20, cy, SciFiUIStyle.C_TEXT_INFO, false);
                    cy += 20;
                    g.drawString(fc, "REQUIREMENTS:", px + 20, cy, SciFiUIStyle.C_TEXT_INFO, false);
                    cy += 18;
                    for (var e : EliteManager.getRequirements(next).entrySet()) {
                        String sid = e.getKey().contains(":") ? e.getKey().split(":")[1] : e.getKey();
                        g.drawString(fc, "  > " + sid + " x" + e.getValue(), px + 25, cy, SciFiUIStyle.C_TEXT_NORMAL, false);
                        cy += 14;
                    }
                    cy += 5;
                    int c = op.canElite() ? 0xFF00FF88 : 0xFFFF4444;
                    String msg = op.canElite() ? "[ READY ]" : "[ NOT MET ]";
                    g.drawString(fc, msg, px + 140, cy, c, false);
                } else {
                    g.drawString(fc, "[ MAX ELITE ]", px + 140, cy, SciFiUIStyle.C_BORDER_GOLD, false);
                }
            }
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
