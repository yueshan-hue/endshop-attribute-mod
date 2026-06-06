package com.endshop.job.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(Dist.CLIENT)
public class ArmorHUD {

    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 6;
    private static final int BORDER_SIZE = 1;
    private static final float TEXT_SCALE = 0.7f;

    @SubscribeEvent
    public static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
        String name = event.getName().toString();
        if (name.contains("armor")) {
            renderCustomArmorBar(event.getGuiGraphics());
        }
    }

    private static boolean shouldRender() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return false;

        GameType gameMode = mc.gameMode.getPlayerMode();
        // 只在生存/冒险模式且穿戴盔甲时显示
        return (gameMode == GameType.SURVIVAL || gameMode == GameType.ADVENTURE) && mc.player.getArmorValue() > 0;
    }

    private static void renderCustomArmorBar(GuiGraphics guiGraphics) {
        if (!shouldRender()) return;

        Minecraft mc = Minecraft.getInstance();
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x = screenWidth / 2 - 91;
        int y = screenHeight - 49;

        int currentArmor = mc.player.getArmorValue();
        int maxArmor = 20;
        float percent = Math.min(1.0F, (float) currentArmor / maxArmor);
        int fillWidth = (int) (BAR_WIDTH * percent);

        // 边框
        guiGraphics.fill(x + BORDER_SIZE, y, x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, x + BAR_WIDTH - BORDER_SIZE, y + BAR_HEIGHT, 0xFFC0C0C0);
        guiGraphics.fill(x, y + BORDER_SIZE, x + BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);
        guiGraphics.fill(x + BAR_WIDTH - BORDER_SIZE, y + BORDER_SIZE, x + BAR_WIDTH, y + BAR_HEIGHT - BORDER_SIZE, 0xFFC0C0C0);

        // 盔甲值填充（蓝色）
        if (fillWidth > 0) {
            guiGraphics.fill(x + BORDER_SIZE, y + BORDER_SIZE, x + fillWidth - BORDER_SIZE, y + BAR_HEIGHT - BORDER_SIZE, 0xFF3399CC);
        }

        // 文字
        String armorText = String.format("%d/%d", currentArmor, maxArmor);
        int textWidth = mc.font.width(armorText);
        int textX = x + (BAR_WIDTH - textWidth) / 2;
        int textY = y + (BAR_HEIGHT - mc.font.lineHeight) / 2 + 1;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(textX, textY, 0);
        guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0f);
        guiGraphics.drawString(mc.font, armorText, 0, 0, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
    }
}