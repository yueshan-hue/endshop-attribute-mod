package com.endshop.job.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(Dist.CLIENT)
public class AirHUD {

    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 6;
    private static final int BORDER_SIZE = 1;
    private static final float TEXT_SCALE = 0.7f;

    @SubscribeEvent
    public static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
        String name = event.getName().toString();
        if (name.contains("air")) {
            renderCustomAirBar(event.getGuiGraphics());
        }
    }

    private static boolean shouldRender() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return false;

        GameType gameMode = mc.gameMode.getPlayerMode();
        boolean inWater = mc.player.isEyeInFluid(FluidTags.WATER);
        return (gameMode == GameType.SURVIVAL || gameMode == GameType.ADVENTURE) && inWater;
    }

    private static void renderCustomAirBar(GuiGraphics guiGraphics) {
        if (!shouldRender()) return;

        Minecraft mc = Minecraft.getInstance();
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x = screenWidth / 2 + 11;
        int y = screenHeight - 49;

        int currentAir = mc.player.getAirSupply();
        int maxAir = mc.player.getMaxAirSupply();
        float percent = Math.min(1.0F, (float) currentAir / maxAir);
        int fillWidth = (int) (BAR_WIDTH * percent);

        // 边框（银灰色）
        guiGraphics.fill(x + BORDER_SIZE, y, x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT, 0xFFC0C0C0);
        guiGraphics.fill(x, y + BORDER_SIZE, x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);

        // 氧气值填充（蓝色，从右向左）
        if (fillWidth > 0) {
            int fillStartX = x + BAR_WIDTH - fillWidth;
            guiGraphics.fill(fillStartX + BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFF3399FF);
        }

        // 文字
        String airText = String.format("%d/%d", currentAir, maxAir);
        int textWidth = mc.font.width(airText);
        int textX = x + (BAR_WIDTH - textWidth) / 2;
        int textY = y + (BAR_HEIGHT - mc.font.lineHeight) / 2 + 1;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(textX, textY, 0);
        guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0f);
        guiGraphics.drawString(mc.font, airText, 0, 0, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
    }
}