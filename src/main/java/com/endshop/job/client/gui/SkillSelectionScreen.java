package com.endshop.job.client.gui;

import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.Skill;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 技能选择界面 - 选择要装备的技能（支持滚动）
 */
public class SkillSelectionScreen extends Screen {

    private final SkillEquipScreen parent;
    private final int targetSlot;
    private final List<String> availableSkills;

    private SkillScrollList scrollList;

    public SkillSelectionScreen(SkillEquipScreen parent, int targetSlot) {
        super(Component.translatable("gui.endshopattribute.skill.selection"));
        this.parent = parent;
        this.targetSlot = targetSlot;

        Minecraft mc = Minecraft.getInstance();
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(mc.player);

        this.availableSkills = new ArrayList<>();
        for (String skillId : skillData.getUnlockedSkills()) {
            Skill skill = SkillRegistry.getSkill(skillId);
            if (skill != null) {
                availableSkills.add(skillId);
            }
        }
    }

    @Override
    protected void init() {
        super.init();

        int listWidth = 260;
        int listHeight = this.height - 90;
        int listX = (this.width - listWidth) / 2;

        scrollList = new SkillScrollList(listX, 45, listWidth, listHeight);
        addRenderableWidget(scrollList);

        Button backButton = Button.builder(
                Component.literal("返回"),
                btn -> onClose()
            )
            .bounds((this.width - 200) / 2, this.height - 40, 200, 20)
            .build();

        addRenderableWidget(backButton);
    }

    private class SkillScrollList extends AbstractWidget {
        private static final int ITEM_HEIGHT = 35;

        private double scrollY;
        private int contentHeight;
        private boolean dragging;
        private double dragStartY;
        private double dragStartScroll;

        public SkillScrollList(int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty());
            contentHeight = Math.max(height, availableSkills.size() * ITEM_HEIGHT);
        }

        private void clampScroll() {
            double max = Math.max(0, contentHeight - height);
            scrollY = Math.max(0, Math.min(max, scrollY));
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            clampScroll();
            guiGraphics.fill(getX(), getY(), getX() + width, getY() + height, 0x90000000);
            guiGraphics.enableScissor(getX(), getY(), getX() + width, getY() + height);

            if (availableSkills.isEmpty()) {
                guiGraphics.drawCenteredString(
                    font,
                    "没有可用技能",
                    getX() + width / 2,
                    getY() + height / 2 - 4,
                    0xFFFF5555
                );
            } else {
                for (int i = 0; i < availableSkills.size(); i++) {
                    String skillId = availableSkills.get(i);
                    Skill skill = SkillRegistry.getSkill(skillId);
                    int rowY = getY() + i * ITEM_HEIGHT - (int) scrollY;

                    if (rowY + ITEM_HEIGHT < getY() || rowY > getY() + height) {
                        continue;
                    }

                    boolean hovered = mouseX >= getX() && mouseX < getX() + width
                        && mouseY >= rowY && mouseY < rowY + ITEM_HEIGHT;
                    int bgColor = hovered ? 0x50A0A0A0 : 0x30000000;
                    guiGraphics.fill(getX(), rowY, getX() + width, rowY + ITEM_HEIGHT, bgColor);

                    if (skill != null) {
                        Component typeTag = skill instanceof ActiveSkill
                            ? Component.translatable("skill.type.active")
                            : Component.translatable("skill.type.passive");
                        Component nameLine = Component.empty().append(typeTag).append(skill.getTranslatedName());
                        guiGraphics.drawString(font, nameLine, getX() + 10, rowY + 8, 0xFFFFFF, false);

                        String description = skill.getTranslatedDescription().getString();
                        if (description.length() > 25) {
                            description = description.substring(0, 25) + "...";
                        }
                        guiGraphics.drawString(
                            font,
                            Component.literal("§7" + description),
                            getX() + 10,
                            rowY + 20,
                            0xAAAAAA,
                            false
                        );
                    }
                }
            }

            guiGraphics.disableScissor();
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!isMouseOver(mouseX, mouseY)) {
                return false;
            }

            if (button == 0) {
                for (int i = 0; i < availableSkills.size(); i++) {
                    int rowY = getY() + i * ITEM_HEIGHT - (int) scrollY;
                    if (mouseY >= rowY && mouseY < rowY + ITEM_HEIGHT
                        && mouseX >= getX() && mouseX < getX() + width) {
                        Skill skill = SkillRegistry.getSkill(availableSkills.get(i));
                        if (skill != null) {
                            onSkillSelected(availableSkills.get(i));
                            return true;
                        }
                    }
                }
            }

            if (button == 0 || button == 2) {
                dragging = true;
                dragStartY = mouseY;
                dragStartScroll = scrollY;
                return true;
            }

            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            dragging = false;
            return super.mouseReleased(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            if (dragging) {
                scrollY = dragStartScroll - (mouseY - dragStartY);
                clampScroll();
                return true;
            }
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollDelta) {
            if (!isMouseOver(mouseX, mouseY)) {
                return false;
            }
            scrollY -= scrollDelta * 16;
            clampScroll();
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private void onSkillSelected(String skillId) {
        com.endshop.job.network.EquipSkillPacket packet =
            new com.endshop.job.network.EquipSkillPacket(targetSlot, skillId);
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(packet);

        parent.updateFromSelection();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        String title = "技能选择 - 槽位 " + (targetSlot + 1);
        guiGraphics.drawCenteredString(
            this.font,
            title,
            this.width / 2,
            20,
            0xFFFF00
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollList != null && scrollList.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
