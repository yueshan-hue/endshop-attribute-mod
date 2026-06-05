package com.endshop.job.client.gui;

import com.endshop.job.combat.stamina.StaminaDataAttachment;
import com.endshop.job.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 体力HUD - 在游戏界面上显示体力条（MC原版风格）
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class StaminaHUD {
    
    // 平滑过渡变量
    private static float displayStamina = 100;
        
    // 闪烁计时器
    private static int staminaFlashTimer = 0;
        
    // 回复高光计时器
    private static int staminaRecoverTimer = 0;
        
    // 上一次体力值(用于检测是否正在回复)
    private static float lastStamina = 100;
        
    // 火焰体力条固定尺寸
    private static final int BAR_WIDTH = 120;
    private static final int BAR_HEIGHT = 10;
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        // 检查是否启用体力HUD
        if (!com.endshop.job.config.ModConfig.ENABLE_STAMINA_HUD.get()) {
            return;
        }
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return; // 不在游戏中或打开了GUI时不显示
        }
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        StaminaDataAttachment staminaData = StaminaDataAttachment.get(mc.player);
        float currentStamina = staminaData.getStaminaSystem().getCurrentStamina();
        float maxStamina = staminaData.getStaminaSystem().getMaxStamina();
        float staminaPercent = staminaData.getStaminaSystem().getStaminaPercent();
        
        // 平滑过渡处理（调整过渡速度为0.15，更丝滑）
        displayStamina += (currentStamina - displayStamina) * 0.15f;
        
        // 检测是否正在回复体力（当前值 > 上一次值）
        boolean isRecovering = currentStamina > lastStamina;
        lastStamina = currentStamina;
        
        // 更新计时器（只在非暂停状态更新）
        if (!mc.isPaused()) {
            staminaFlashTimer++;
            if (isRecovering) {
                staminaRecoverTimer++;
            }
        }
        
        // 计算位置(右下角,技力条上方)
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int marginRight = 5;  // 右边距
        int marginBottom = 105;  // 距底部距离(在技力条上方,加大间距)
                
        int x = screenWidth - BAR_WIDTH - marginRight;
        int y = screenHeight - BAR_HEIGHT - marginBottom;
        
        // 计算条的位置和尺寸(文字在条内左侧)
        int barX = x;
        int barY = y;
        int barWidth = BAR_WIDTH;
        int barHeight = BAR_HEIGHT;
                
        // 绘制火焰边框(使用红橙渐变)
        renderFlameBorder(guiGraphics, barX, barY, barWidth, barHeight);
                
        // 绘制深色背景
        guiGraphics.fill(barX + 2, barY + 2, barX + barWidth - 2, barY + barHeight - 2, 0xFF1A0A00);
        
        // 计算平滑后的填充宽度
        float displayProgress = displayStamina / maxStamina;
        int fillWidth = (int) ((barWidth - 4) * displayProgress);
                
        // 动态填充颜色(火焰渐变效果)
        int fillColor;
        if (currentStamina <= 0) {
            fillColor = 0xFF444444; // 灰色,体力耗尽
        } else if (currentStamina <= maxStamina * 0.2) {
            fillColor = 0xFFFF2200; // 深红色(<20%)
        } else if (currentStamina <= maxStamina * 0.5) {
            fillColor = 0xFFFF6600; // 橙色(<50%)
        } else {
            fillColor = 0xFFFFAA00; // 金黄色
        }
        
        // 低体力闪烁效果(<20%时闪烁警告)
        boolean isLowStamina = currentStamina / maxStamina <= 0.2f;
        boolean showBar = !isLowStamina || (staminaFlashTimer % 15) < 8;
                
        // 绘制填充条(使用平滑后的displayProgress)
        if (fillWidth > 0 && showBar) {
            // 火焰渐变填充(从左到右渐变)
            for (int i = 0; i < fillWidth; i++) {
                float ratio = (float) i / fillWidth;
                int alpha = (int) (200 + ratio * 55);
                int color = fillColor | (alpha << 24);
                guiGraphics.fill(barX + 2 + i, barY + 2, barX + 3 + i, barY + barHeight - 2, color);
            }
        }
        
        // 体力回复高光流动效果(白色高光从左向右流动)
        if (isRecovering && fillWidth > 0) {
            int highlightOffset = (staminaRecoverTimer / 2) % Math.max(fillWidth, 1);
            int highlightWidth = Math.min(8, fillWidth - highlightOffset);
            if (highlightWidth > 0) {
                // 白色高光带透明度
                guiGraphics.fill(
                    barX + 2 + highlightOffset, barY + 2,
                    barX + 2 + highlightOffset + highlightWidth, barY + barHeight - 2,
                    0xAAFFFFFF
                );
            }
        }
        
        // 动态文字颜色(与进度条颜色对应)
        int textColor;
        if (currentStamina <= 0) {
            textColor = 0xFFFF4444; // 深红
        } else if (currentStamina <= maxStamina * 0.2) {
            textColor = 0xFFFF6600; // 橙色 (<20%)
        } else if (currentStamina <= maxStamina * 0.5) {
            textColor = 0xFFFFAA00; // 金黄 (<50%)
        } else {
            textColor = 0xFFFFDD44; // 亮黄色
        }
                
        // 绘制文字(体力: xx/xx,在进度条内部左侧,使用阴影效果)
        String staminaText = "体力: " + String.format("%.0f/%.0f", currentStamina, maxStamina);
        guiGraphics.drawString(mc.font, Component.literal(staminaText), barX + 4, barY - 1, textColor, true);
    }
    
    /**
     * 绘制火焰边框
     */
    private static void renderFlameBorder(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        // 上边框 - 火焰渐变(红->橙->黄)
        for (int i = 0; i < width; i++) {
            float ratio = (float) i / width;
            int color;
            if (ratio < 0.33) {
                color = 0xFFFF4400; // 红色
            } else if (ratio < 0.66) {
                color = 0xFFFF8800; // 橙色
            } else {
                color = 0xFFFFCC00; // 黄色
            }
            guiGraphics.fill(x + i, y, x + i + 1, y + 2, color);
        }
        
        // 下边框 - 火焰渐变
        for (int i = 0; i < width; i++) {
            float ratio = (float) i / width;
            int color;
            if (ratio < 0.33) {
                color = 0xFFFF4400;
            } else if (ratio < 0.66) {
                color = 0xFFFF8800;
            } else {
                color = 0xFFFFCC00;
            }
            guiGraphics.fill(x + i, y + height - 2, x + i + 1, y + height, color);
        }
        
        // 左边框 - 火焰效果(更亮的橙色)
        guiGraphics.fill(x, y, x + 2, y + height, 0xFFFF6600);
        
        // 右边框 - 火焰效果(更亮的橙色)
        guiGraphics.fill(x + width - 2, y, x + width, y + height, 0xFFFF6600);
        
        // 四个角的火焰点缀
        guiGraphics.fill(x, y, x + 3, y + 3, 0xFFFFAA00);
        guiGraphics.fill(x + width - 3, y, x + width, y + 3, 0xFFFFAA00);
        guiGraphics.fill(x, y + height - 3, x + 3, y + height, 0xFFFFAA00);
        guiGraphics.fill(x + width - 3, y + height - 3, x + width, y + height, 0xFFFFAA00);
    }
}
