package com.endshop.job.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(Dist.CLIENT)
public class HungerHUD {

    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 6;
    private static final int BORDER_SIZE = 1;
    private static final float TEXT_SCALE = 0.7f;

    @SubscribeEvent
    public static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
        String name = event.getName().toString();
        if (name.contains("food")) {
            renderCustomHungerBar(event.getGuiGraphics());
        }
    }

    private static boolean shouldRender() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return false;

        GameType gameMode = mc.gameMode.getPlayerMode();
        return gameMode == GameType.SURVIVAL || gameMode == GameType.ADVENTURE;
    }

    private static void renderCustomHungerBar(GuiGraphics guiGraphics) {
        if (!shouldRender()) return;

        Minecraft mc = Minecraft.getInstance();
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x = screenWidth / 2 + 11;
        int y = screenHeight - 39;

        FoodData foodData = mc.player.getFoodData();
        float currentFood = foodData.getFoodLevel();
        float maxFood = 20.0f;
        float saturation = foodData.getSaturationLevel();
        float maxSaturation = 20.0f;

        float foodPercent = Math.min(1.0F, currentFood / maxFood);
        float saturationPercent = Math.min(1.0F, saturation / maxSaturation);

        int foodFillWidth = (int) (BAR_WIDTH * foodPercent);
        int saturationWidth = (int) (BAR_WIDTH * saturationPercent);

        // 银灰色边框
        guiGraphics.fill(x + BORDER_SIZE, y, x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT, 0xFFC0C0C0);
        guiGraphics.fill(x, y + BORDER_SIZE, x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);

        // 饱和度（深灰色，从右向左）
        if (saturationWidth > 0) {
            int saturationStartX = x + BAR_WIDTH - saturationWidth;
            guiGraphics.fill(saturationStartX + BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFF666666);
        }

        // 饥饿值（金黄色，从右向左）
        if (foodFillWidth > 0) {
            int foodStartX = x + BAR_WIDTH - foodFillWidth;
            guiGraphics.fill(foodStartX + BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFD4AA00);
        }

        // 文字
        String hungerText = String.format("%.0f/%.0f", currentFood, maxFood);
        int textWidth = mc.font.width(hungerText);
        int textX = x + (BAR_WIDTH - textWidth) / 2;
        int textY = y + (BAR_HEIGHT - mc.font.lineHeight) / 2 + 1;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(textX, textY, 0);
        guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0f);
        guiGraphics.drawString(mc.font, hungerText, 0, 0, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
    }
}