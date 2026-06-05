package com.endshop.job.client.gui.equipment;

import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EquipmentForgeScreen extends AbstractContainerScreen<EquipmentForgeMenu> {

    public EquipmentForgeScreen(EquipmentForgeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        SciFiUIStyle.renderPanel(graphics, x, y, imageWidth, imageHeight);
        SciFiUIStyle.renderNeonBorder(graphics, x + 4, y + 4, imageWidth - 8, imageHeight - 8, SciFiUIStyle.C_BORDER_CYAN);

        int progress = menu.getProgress();
        int max = Math.max(1, menu.getMaxProgress());
        int barWidth = (int) (74F * progress / max);
        graphics.fill(x + 52, y + 58, x + 52 + 74, y + 66, SciFiUIStyle.C_BAR_EMPTY);
        graphics.fill(x + 52, y + 58, x + 52 + barWidth, y + 66, SciFiUIStyle.C_BORDER_CYAN);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, SciFiUIStyle.C_TEXT_TITLE, false);
        graphics.drawString(font, playerInventoryTitle, 8, 72, SciFiUIStyle.C_TEXT_NORMAL, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_forge.template"), 26, 10, SciFiUIStyle.C_TEXT_INFO, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_forge.ticket"), 62, 10, SciFiUIStyle.C_TEXT_INFO, false);
        graphics.drawString(font, Component.translatable("gui.endshopattribute.equipment_forge.component"), 98, 10, SciFiUIStyle.C_TEXT_INFO, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
