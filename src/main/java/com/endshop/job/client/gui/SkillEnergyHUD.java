package com.endshop.job.client.gui;

import com.endshop.job.client.OperatorControlClientState;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.combat.energy.TacticalEnergySystem;
import com.endshop.job.combat.stamina.StaminaDataAttachment;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class SkillEnergyHUD {

    private static final int BATTERY_BODY_W = 18;
    private static final int BATTERY_BODY_H = 7;
    private static final int BATTERY_CAP_W = 2;
    private static final int BATTERY_CAP_H = 3;
    private static final int ROW_GAP = 2;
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

        StaminaDataAttachment staminaData = StaminaDataAttachment.get(mc.player);
        float currentStamina = staminaData.getStaminaSystem().getCurrentStamina();
        float maxStamina = staminaData.getStaminaSystem().getMaxStamina();
        float staminaPercent = currentStamina / maxStamina;

        int rows = 3;
        if (ultimateUi) rows++;
        if (OperatorControlClientState.isControlling()) rows++;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int hotbarY = sh - 22;
        int totalHeight = rows * (BATTERY_BODY_H + ROW_GAP) - ROW_GAP;
        int x = sw / 2 + 91 + 4;  // 物品栏右边
        int y = hotbarY - totalHeight +20;

        // 体力电池（橙色，带数字）
        drawBatteryWithText(g, x, y, staminaPercent, 0xFFE67E22, EMPTY, BORDER, (int) currentStamina);
        y += BATTERY_BODY_H + ROW_GAP;

        // 战术能量电池（蓝色，3段）
        drawBatterySegments(g, x, y, 3, system.getCurrentEnergy(), 0xFF55AAFF, EMPTY, BORDER);
        y += BATTERY_BODY_H + ROW_GAP;

        // 终结技能量电池（紫色/金色）
        float ultPct = system.getUltimateEnergyPercent();
        int ultFill = system.isUltimateReady() ? 0xFFFFCC44 : 0xFFBB66FF;
        drawBatteryIcon(g, x, y, ultPct, ultFill, EMPTY, BORDER);
        y += BATTERY_BODY_H + ROW_GAP;

        if (ultimateUi) {
            drawBatteryIcon(g, x, y, ultimateData.getConductionResource() / 10.0f, 0xFF55DD88, EMPTY, BORDER);
            y += BATTERY_BODY_H + ROW_GAP;
        }

        if (OperatorControlClientState.isControlling()) {
            g.fill(x + 6, y + 2, x + 14, y + 6, 0xCCFFD040);
        }
    }

    private static void drawBatteryIcon(GuiGraphics g, int x, int y, float percent, int fillColor, int emptyColor, int borderColor) {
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

    private static void drawBatteryWithText(GuiGraphics g, int x, int y, float percent, int fillColor, int emptyColor, int borderColor, int value) {
        drawBatteryIcon(g, x, y, percent, fillColor, emptyColor, borderColor);
        String text = String.valueOf(value);

        g.pose().pushPose();
        g.pose().translate(x + BATTERY_BODY_W / 2, y + BATTERY_BODY_H / 2 - 2, 0);
        g.pose().scale(0.7f, 0.7f, 1.0f);
        int textWidth = Minecraft.getInstance().font.width(text);
        g.drawString(Minecraft.getInstance().font, text, -textWidth / 2, 0, 0xFFFFFF, false);
        g.pose().popPose();
    }

    private static void drawBatterySegments(GuiGraphics g, int x, int y, int segments, float value, int fillColor, int emptyColor, int borderColor) {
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