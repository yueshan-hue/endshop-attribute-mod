package com.endshop.job.client.gui;

import com.endshop.job.config.ModConfig;
import com.endshop.job.data.ExperienceDataAttachment;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 经验值HUD - 在游戏界面上显示等级和经验条
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class ExperienceHUD {
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        // 检查配置是否开启HUD显示
        if (!ModConfig.ENABLE_XP_HUD.get()) {
            return; // 默认关闭，不渲染
        }
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return; // 不在游戏中或打开了GUI时不显示
        }
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        int level = ExperienceDataAttachment.getLevel(mc.player);
        int currentXP = ExperienceDataAttachment.getCurrentXP(mc.player);
        int requiredXP = ExperienceDataAttachment.getRequiredXP(mc.player);
        float progress = ExperienceDataAttachment.getProgress(mc.player);
        
        // 计算位置（左下角）
        int x = 10;
        int y = mc.getWindow().getGuiScaledHeight() - 40;
        
        // 绘制半透明背景
        guiGraphics.fill(x - 2, y - 2, x + 152, y + 22, 0x80000000);
        
        // 绘制等级文字
        String levelText = "Lv." + level;
        guiGraphics.drawString(mc.font, levelText, x, y, 0xFFFFAA00, false);
        
        // 绘制经验值文字
        String xpText = currentXP + " / " + requiredXP;
        guiGraphics.drawString(mc.font, xpText, x + 60, y, 0xFFFFFF, false);
        
        // 绘制经验条背景
        int barX = x;
        int barY = y + 12;
        int barWidth = 150;
        int barHeight = 8;
        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF333333);
        
        // 绘制经验条进度
        int filledWidth = (int) (barWidth * progress);
        if (filledWidth > 0) {
            // 经验条颜色渐变（根据进度变化）
            int color = progress < 0.3F ? 0xFF55FF55 : (progress < 0.7F ? 0xFFFFFF55 : 0xFFFF5555);
            guiGraphics.fill(barX, barY, barX + filledWidth, barY + barHeight, color);
        }
        
        // 绘制经验条边框
        guiGraphics.renderOutline(barX, barY, barWidth, barHeight, 0xFFFFFFFF);
    }
}
