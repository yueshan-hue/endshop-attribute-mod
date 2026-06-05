package com.endshop.job.client.gui;

import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.OperatorListData;
import com.endshop.job.data.OperatorDataAttachment.OperatorSaveData;
import com.endshop.job.skill.SkillDataAttachment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import java.util.List;

@EventBusSubscriber(value = Dist.CLIENT)
public class OperatorTeamHUD {
    private static final int CW = 130;
    private static final int CH = 42;
    private static final int MARGIN = 6;
    private static final int RIGHT_OFFSET = 12;

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        GuiGraphics g = event.getGuiGraphics();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        renderTeamStatus(g, mc, sw, sh);
    }

    private static void renderTeamStatus(GuiGraphics g, Minecraft mc, int sw, int sh) {
        OperatorListData teamData = OperatorDataAttachment.getOperatorData(mc.player);
        List<String> team = teamData.getActiveTeam();
        int cx = sw - CW - RIGHT_OFFSET;
        int sy = 60;

        for (int i = 0; i < Math.min(team.size(), 4); i++) {
            String opId = team.get(i);
            if (opId == null || opId.isEmpty()) continue;
            OperatorSaveData opData = teamData.getOperator(opId);
            if (opData == null) continue;

            int cy = sy + i * (CH + MARGIN);
            
            // Card background
            g.fill(cx, cy, cx + CW, cy + CH, SciFiUIStyle.C_BG_PANEL);
            
            // Elite color bar
            int eliteColor = SciFiUIStyle.getEliteColor(opData.eliteStage);
            g.fill(cx, cy, cx + 3, cy + CH, eliteColor);
            
            // Operator name
            String name = opId.length() > 8 ? opId.substring(0, 7) + "." : opId;
            g.drawString(mc.font, name + " E" + opData.eliteStage, cx + 8, cy + 5, 0xFFFFCC44, false);
            
            // Level
            g.drawString(mc.font, "Lv." + opData.level, cx + 8, cy + 16, 0xFFB8D4E8, false);
            
            // Trust bar
            int tbw = CW - 16;
            int tx = cx + 8;
            int ty = cy + CH - 10;
            g.fill(tx, ty, tx + tbw, ty + 5, SciFiUIStyle.C_BAR_EMPTY);
            int tf = (int)(tbw * opData.trust / 200.0f);
            if (tf > 0) g.fill(tx, ty, tx + tf, ty + 5, SciFiUIStyle.C_BAR_TRUST);
        }
    }
}
