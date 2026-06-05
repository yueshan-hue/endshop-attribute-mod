package com.endshop.job.client.gui;

import com.endshop.job.combat.element.ElementAttachmentHelper;
import com.endshop.job.combat.element.ElementType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 元素附着HUD显示
 * 在屏幕中央显示当前瞄准目标的元素附着状态
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = "endshopattribute")
public class ElementAttachmentHUD {
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode == null || mc.player == null) return;
        
        // 获取瞄准的实体
        var hitResult = mc.hitResult;
        if (hitResult == null || !(hitResult instanceof net.minecraft.world.phys.EntityHitResult entityHitResult)) return;
        
        Entity targetEntity = entityHitResult.getEntity();
        if (!(targetEntity instanceof LivingEntity livingEntity)) return;
        
        // 检查是否有元素附着
        ElementType elementType = ElementAttachmentHelper.getCurrentElement(livingEntity);
        if (elementType == null) return;
        
        // 获取附着详细信息
        var attachment = com.endshop.job.combat.element.ElementReactionRegistry.getInstance()
            .getAttachment(livingEntity);
        if (attachment == null) return;
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        
        // 在屏幕底部中央显示
        int x = screenWidth / 2;
        int y = screenHeight - 60;
        
        // 获取元素颜色和名称
        String elementName = getElementDisplayName(elementType);
        int color = getElementColor(elementType);
        
        // 计算强度条
        float intensity = attachment.getIntensity();
        float maxIntensity = 20.0f; // 最大强度
        int barWidth = 100;
        int filledWidth = (int) ((intensity / maxIntensity) * barWidth);
        
        // 渲染背景框
        guiGraphics.fill(x - 55, y - 15, x + 55, y + 5, 0x80000000);
        
        // 渲染元素名称
        Component elementText = Component.literal(elementName);
        int textWidth = mc.font.width(elementText);
        guiGraphics.drawString(mc.font, elementText, x - textWidth / 2, y - 12, color, true);
        
        // 渲染强度条背景
        guiGraphics.fill(x - barWidth / 2 - 1, y - 1, x + barWidth / 2 + 1, y + 4, 0xFF404040);
        
        // 渲染强度条填充
        int barColor = getBarColor(elementType, intensity / maxIntensity);
        guiGraphics.fill(x - barWidth / 2, y, x - barWidth / 2 + filledWidth, y + 3, barColor);
        
        // 渲染强度数值
        Component intensityText = Component.literal(String.format("%.1f", intensity));
        int intensityWidth = mc.font.width(intensityText);
        guiGraphics.drawString(mc.font, intensityText, x - intensityWidth / 2, y + 6, 0xFFFFFF, true);
    }
    
    /**
     * 获取元素显示名称
     */
    private static String getElementDisplayName(ElementType elementType) {
        return switch (elementType) {
            case BURNING -> "§c火元素";
            case ELECTROMAGNETIC -> "§e雷元素";
            case COLD -> "§b冰元素";
            case NATURE -> "§a草元素";
        };
    }
    
    /**
     * 获取元素颜色
     */
    private static int getElementColor(ElementType elementType) {
        return switch (elementType) {
            case BURNING -> 0xFF5555;      // 红色
            case ELECTROMAGNETIC -> 0xFFFF55; // 黄色
            case COLD -> 0x55FFFF;         // 青色
            case NATURE -> 0x55FF55;       // 绿色
        };
    }
    
    /**
     * 根据强度获取进度条颜色
     */
    private static int getBarColor(ElementType elementType, float ratio) {
        int baseColor = getElementColor(elementType);
        
        // 提取RGB分量
        int r = (baseColor >> 16) & 0xFF;
        int g = (baseColor >> 8) & 0xFF;
        int b = baseColor & 0xFF;
        
        // 根据强度调整亮度
        float brightness = 0.5f + (ratio * 0.5f);
        r = (int) (r * brightness);
        g = (int) (g * brightness);
        b = (int) (b * brightness);
        
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
