package com.endshop.job.combat.score;

import com.endshop.job.EndshopJob;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 战斗评分 HUD 覆盖层 - 显示当前评分和评级
 */
// @EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class CombatScoreOverlay implements LayeredDraw.Layer {

    // 客户端缓存的评分数据（由 CombatScoreSyncPacket 更新）
    private static int currentScore = 0;
    private static String currentRating = "D";
    private static int currentCombo = 0;
    private static int displayScore = 0; // 用于动画的显示分数
    private static int lastDisplayTime = 0;

    public static void updateScore(int score, String rating, int combo) {
        currentScore = score;
        currentRating = rating;
        currentCombo = combo;
        lastDisplayTime = Minecraft.getInstance().level != null 
            ? (int) Minecraft.getInstance().level.getGameTime() : 0;
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, 
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_score"), 
            new CombatScoreOverlay());
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.options.hideGui) return;

        // 如果超过5秒没有更新且分数为0，不显示
        int gameTime = (int) mc.level.getGameTime();
        if (currentScore <= 0 && gameTime - lastDisplayTime > 100) return;

        // 平滑动画分数
        if (displayScore < currentScore) {
            displayScore += Math.min(5, currentScore - displayScore);
        } else if (displayScore > currentScore) {
            displayScore -= Math.min(3, displayScore - currentScore);
        }

        // 计算评级颜色
        int ratingColor = getRatingColor(currentRating);

        // 渲染位置（屏幕右上方）
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int x = screenWidth - 120;
        int y = 10;

        // 评级文字（大号）
        graphics.drawCenteredString(mc.font, currentRating, x + 50, y, ratingColor);

        // 评分数字
        graphics.drawCenteredString(mc.font, String.valueOf(displayScore), x + 50, y + 16, 0xFFFFFF);

        // 连击数
        if (currentCombo > 1) {
            graphics.drawCenteredString(mc.font, currentCombo + " COMBO", x + 50, y + 30, 0xFFFF55);
        }
    }

    private static int getRatingColor(String rating) {
        return switch (rating) {
            case "S" -> 0xFF5555; // 红色
            case "A" -> 0xFF8800; // 橙色
            case "B" -> 0xFFFF00; // 黄色
            case "C" -> 0x55FF55; // 绿色
            default -> 0xAAAAAA; // 灰色
        };
    }
}
