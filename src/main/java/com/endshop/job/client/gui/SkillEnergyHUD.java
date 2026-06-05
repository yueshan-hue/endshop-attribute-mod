package com.endshop.job.client.gui;

import com.endshop.job.client.OperatorControlClientState;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.combat.energy.TacticalEnergySystem;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 战斗资源 HUD - 右下角紧凑电量图标
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class SkillEnergyHUD {

    private static final int MARGIN_RIGHT = 6;
    private static final int MARGIN_ABOVE_HOTBAR = 3;
    private static final int ROW_GAP = 2;
    private static final int ICON_W = RpgHudRenderer.BATTERY_BODY_W + RpgHudRenderer.BATTERY_CAP_W;
    private static final int ICON_H = RpgHudRenderer.BATTERY_BODY_H;

    private static final int BORDER = 0xAA606080;
    private static final int EMPTY = 0xCC181820;

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!com.endshop.job.config.ModConfig.ENABLE_SKILL_ENERGY_HUD.get()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.options.hideGui) {
            return;
        }

        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(mc.player);
        if (energyData == null || energyData.getTacticalEnergySystem() == null) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        TacticalEnergySystem system = energyData.getTacticalEnergySystem();
        ZhuangFangyiUltimateData ultimateData = ZhuangFangyiUltimateData.get(mc.player);
        boolean ultimateUi = com.endshop.job.client.ZhuangFangyiUltimateClientState.isActive()
            || ultimateData.isUltimateActive();

        int rows = 2;
        if (ultimateUi) {
            rows++;
        }
        if (OperatorControlClientState.isControlling()) {
            rows++;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int x = sw - MARGIN_RIGHT - ICON_W;
        int baseY = sh - 22 - MARGIN_ABOVE_HOTBAR - rows * (ICON_H + ROW_GAP);

        int y = baseY;

        RpgHudRenderer.drawBatterySegments(g, x, y, 3, system.getCurrentEnergy(),
            0xFF55AAFF, EMPTY, BORDER);
        y += ICON_H + ROW_GAP;

        float ultPct = system.getUltimateEnergyPercent();
        int ultFill = system.isUltimateReady() ? 0xFFFFCC44 : 0xFFBB66FF;
        RpgHudRenderer.drawBatteryIcon(g, x, y, ultPct, ultFill, EMPTY, BORDER);
        y += ICON_H + ROW_GAP;

        if (ultimateUi) {
            RpgHudRenderer.drawBatteryIcon(g, x, y, ultimateData.getConductionResource() / 10.0f,
                0xFF55DD88, EMPTY, BORDER);
            y += ICON_H + ROW_GAP;
        }

        if (OperatorControlClientState.isControlling()) {
            g.fill(x + 6, y + 2, x + 14, y + 6, 0xCCFFD040);
        }
    }
}
