package com.endshop.job.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(Dist.CLIENT)
public class HealthHUD {

    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 6;
    private static final int BORDER_SIZE = 1;
    private static final float TEXT_SCALE = 0.7f;

    @SubscribeEvent
    public static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
        String name = event.getName().toString();
        if (name.contains("health")) {
            renderCustomHealthBar(event.getGuiGraphics());
        }
    }

    private static boolean shouldRender() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return false;

        // 只在生存/冒险模式显示血量
        GameType gameMode = mc.gameMode.getPlayerMode();
        return gameMode == GameType.SURVIVAL || gameMode == GameType.ADVENTURE;
    }

    private static void renderCustomHealthBar(GuiGraphics guiGraphics) {
        if (!shouldRender()) return;

        Minecraft mc = Minecraft.getInstance();
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x = screenWidth / 2 - 91;
        int y = screenHeight - 39;

        float currentHealth = mc.player.getHealth();
        float maxHealth = mc.player.getMaxHealth();
        float percent = Math.min(1.0F, currentHealth / maxHealth);
        int fillWidth = (int) (BAR_WIDTH * percent);

        // 银灰色边框
        guiGraphics.fill(x + BORDER_SIZE, y, x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT, 0xFFC0C0C0);
        guiGraphics.fill(x, y + BORDER_SIZE, x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);

        // 红色血量填充
        if (fillWidth > 0) {
            guiGraphics.fill(x + BORDER_SIZE, y + BORDER_SIZE, x + fillWidth - BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFCC3333);
        }

        // 文字
        String healthText = String.format("%.0f/%.0f", currentHealth, maxHealth);
        int textWidth = mc.font.width(healthText);
        int textX = x + (BAR_WIDTH - textWidth) / 2;
        int textY = y + (BAR_HEIGHT - mc.font.lineHeight) / 2 + 1;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(textX, textY, 0);
        guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0f);
        guiGraphics.drawString(mc.font, healthText, 0, 0, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
    }
}