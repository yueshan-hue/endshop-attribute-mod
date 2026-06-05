package com.endshop.job.client.gui.equipment;

import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EquipmentRefineScreen extends AbstractContainerScreen<EquipmentRefineMenu> {

    public EquipmentRefineScreen(EquipmentRefineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        SciFiUIStyle.renderPanel(graphics, x, y, imageWidth, imageHeight);
        SciFiUIStyle.renderNeonBorder(graphics, x + 4, y + 4, imageWidth - 8, imageHeight - 8, SciFiUIStyle.C_BORDER_GOLD);

        int progress = menu.getProgress();
        int max = Math.max(1, menu.getMaxProgress());
        int barWidth = (int) (74F * progress / max);
        graphics.fill(x + 52, y + 48, x + 52 + 74, y + 56, SciFiUIStyle.C_BAR_EMPTY);
        graphics.fill(x + 52, y + 48, x + 52 + barWidth, y + 56, SciFiUIStyle.C_BORDER_GOLD);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, SciFiUIStyle.C_TEXT_HIGHLIGHT, false);
        graphics.drawString(font, playerInventoryTitle, 8, 72, SciFiUIStyle.C_TEXT_NORMAL, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_refine.target"), 44, 14, SciFiUIStyle.C_TEXT_INFO, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_refine.sacrifice"), 80, 14, SciFiUIStyle.C_TEXT_INFO, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_refine.reagent"), 116, 14, SciFiUIStyle.C_TEXT_INFO, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
