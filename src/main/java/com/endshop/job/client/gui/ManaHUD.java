package com.endshop.job.client.gui;

import com.endshop.job.talent.extended.ManaDataAttachment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 魔力HUD - 在游戏界面上显示魔力条
 * 已暂时禁用
 */
// @EventBusSubscriber(value = Dist.CLIENT)
public class ManaHUD {
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return; // 不在游戏中或打开了GUI时不显示
        }
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        ManaDataAttachment manaData = ManaDataAttachment.get(mc.player);
        float currentMana = manaData.getCurrentMana();
        float maxMana = manaData.getMaxMana();
        float manaPercent = manaData.getManaPercent();
        float regenRate = manaData.getManaRegenRate();
        
        // 计算位置（左下角，体力HUD上方）
        int x = 10;
        int y = mc.getWindow().getGuiScaledHeight() - 100;
        
        // 绘制半透明背景
        guiGraphics.fill(x - 2, y - 2, x + 152, y + 22, 0x80000000);
        
        // 绘制魔力文字
        String manaText = "魔力: " + String.format("%.0f/%.0f", currentMana, maxMana);
        if (regenRate > 0) {
            manaText += " (+" + String.format("%.1f", regenRate) + "/s)";
        }
        guiGraphics.drawString(mc.font, manaText, x, y, 0xFFAA55FF, false);
        
        // 绘制魔力条背景
        int barX = x;
        int barY = y + 12;
        int barWidth = 150;
        int barHeight = 6;
        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF1A2A3A);
        
        // 绘制魔力条（紫色）
        int filledWidth = (int) (barWidth * manaPercent);
        int barColor = 0xFFAA55FF;
        
        // 魔力恢复时添加发光效果
        if (regenRate > 0 && currentMana < maxMana) {
            long time = System.currentTimeMillis();
            int glow = (int) ((Math.sin(time / 200.0) + 1) * 20);
            barColor = blendColors(0xFFAA55FF, 0xFFFFFFFF, glow);
        }
        
        guiGraphics.fill(barX, barY, barX + filledWidth, barY + barHeight, barColor);
        
        // 绘制边框
        guiGraphics.hLine(barX, barX + barWidth, barY, 0xFFFFFFFF);
        guiGraphics.hLine(barX, barX + barWidth, barY + barHeight - 1, 0xFFFFFFFF);
        guiGraphics.vLine(barX, barY, barY + barHeight - 1, 0xFFFFFFFF);
        guiGraphics.vLine(barX + barWidth - 1, barY, barY + barHeight - 1, 0xFFFFFFFF);
    }
    
    /**
     * 颜色混合工具方法
     */
    private static int blendColors(int color1, int color2, int alpha) {
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        float ratio = alpha / 255.0f;
        
        int r = (int) (r1 * (1 - ratio) + r2 * ratio);
        int g = (int) (g1 * (1 - ratio) + g2 * ratio);
        int b = (int) (b1 * (1 - ratio) + b2 * ratio);
        
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
