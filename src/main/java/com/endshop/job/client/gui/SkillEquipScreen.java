package com.endshop.job.client.gui;

import com.endshop.job.skill.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceLocation;

/**
 * 技能装备界面 - 管理四个技能槽位
 */
public class SkillEquipScreen extends Screen {
    
    private static final ResourceLocation BACKGROUND_LOCATION = 
            ResourceLocation.fromNamespaceAndPath("endshopattribute", "textures/gui/skill_equipment.png");
    
    private final SkillDataAttachment.SkillData skillData;
    
    // 界面尺寸 - 精致像素风格
    private int imageWidth = 200;
    private int imageHeight = 180;
    private int leftPos;
    private int topPos;
    
    // 技能槽位按钮
    private Button[] slotButtons;
    
    // 确认按钮
    private Button confirmButton;
    
    public SkillEquipScreen() {
        super(Component.translatable("gui.endshopattribute.skill.equipment"));
        this.skillData = SkillDataAttachment.getSkillData(Minecraft.getInstance().player);
    }
    
    @Override
    protected void init() {
        super.init();
        
        // 计算居中位置
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        
        // 初始化槽位按钮数组 - 6格网格（3x2）
        this.slotButtons = new Button[6];
        
        // 创建6个技能槽位（3列 x 2行）
        int slotSize = 40;  // 每个槽位大小
        int slotSpacing = 8;  // 槽位间距
        int gridStartX = this.leftPos + 32;  // 网格起始X
        int gridStartY = this.topPos + 35;   // 网格起始Y
        
        for (int i = 0; i < 6; i++) {
            final int slotIndex = i;
            int col = i % 3;  // 列索引 (0-2)
            int row = i / 3;  // 行索引 (0-1)
            
            int buttonX = gridStartX + col * (slotSize + slotSpacing);
            int buttonY = gridStartY + row * (slotSize + slotSpacing);
            
            // 创建像素风格槽位按钮
            slotButtons[i] = createPixelSlotButton(slotIndex, buttonX, buttonY, slotSize);
            addRenderableWidget(slotButtons[i]);
        }
        
        // 创建确认按钮（像素风格）
        int confirmWidth = 100;
        int confirmHeight = 30;
        int confirmX = this.leftPos + (this.imageWidth - confirmWidth) / 2;
        int confirmY = this.topPos + this.imageHeight - 45;
        
        confirmButton = new Button(
                confirmX, confirmY, confirmWidth, confirmHeight,
                Component.literal("CONFIRM"),
                btn -> onClose(),
                (msg) -> Component.empty()
        ) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                int x = getX();
                int y = getY();
                int w = getWidth();
                int h = getHeight();
                
                // 按钮背景 - 像素灰紫色
                int bgColor = isHoveredOrFocused() ? 0xFF9A8EC6 : 0xFF8B7FB5;
                guiGraphics.fill(x, y, x + w, y + h, bgColor);
                
                // 像素边框 - 深色外框
                guiGraphics.fill(x, y, x + w, y + 2, 0xFF4A3F5C);  // 上边框
                guiGraphics.fill(x, y + h - 2, x + w, y + h, 0xFF4A3F5C);  // 下边框
                guiGraphics.fill(x, y, x + 2, y + h, 0xFF4A3F5C);  // 左边框
                guiGraphics.fill(x + w - 2, y, x + w, y + h, 0xFF4A3F5C);  // 右边框
                
                // 内边框 - 浅色高光
                guiGraphics.fill(x + 2, y + 2, x + w - 2, y + 3, 0xFFB5A8D8);
                guiGraphics.fill(x + 2, y + 2, x + 3, y + h - 2, 0xFFB5A8D8);
                
                // 文字 - 像素风格居中
                String text = getMessage().getString();
                int textWidth = Minecraft.getInstance().font.width(text);
                guiGraphics.drawCenteredString(
                    Minecraft.getInstance().font,
                    text,
                    x + w / 2,
                    y + h / 2 - 4,
                    0xFFFFFFFF
                );
            }
        };
        addRenderableWidget(confirmButton);
    }
    
    /**
     * 创建像素风格的技能槽位按钮
     */
    private Button createPixelSlotButton(int slotIndex, int x, int y, int size) {
        final int slotSize = size;
        
        return new Button(
                x, y, slotSize, slotSize,
                Component.empty(),
                btn -> onSlotClicked(slotIndex),
                (msg) -> Component.empty()
        ) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                int slotX = getX();
                int slotY = getY();
                
                // 槽位背景 - 灰紫色
                int bgColor = isHoveredOrFocused() ? 0xFF7A6FA8 : 0xFF6B6090;
                guiGraphics.fill(slotX, slotY, slotX + slotSize, slotY + slotSize, bgColor);
                
                // 像素边框 - 深色外框
                guiGraphics.fill(slotX, slotY, slotX + slotSize, slotY + 2, 0xFF4A3F5C);
                guiGraphics.fill(slotX, slotY + slotSize - 2, slotX + slotSize, slotY + slotSize, 0xFF4A3F5C);
                guiGraphics.fill(slotX, slotY, slotX + 2, slotY + slotSize, 0xFF4A3F5C);
                guiGraphics.fill(slotX + slotSize - 2, slotY, slotX + slotSize, slotY + slotSize, 0xFF4A3F5C);
                
                // 内边框 - 浅色高光
                guiGraphics.fill(slotX + 2, slotY + 2, slotX + slotSize - 2, slotY + 3, 0xFF9A8EC6);
                guiGraphics.fill(slotX + 2, slotY + 2, slotX + 3, slotY + slotSize - 2, 0xFF9A8EC6);
                
                // 渲染技能图标或占位符
                String skillId = skillData.getEquippedSkill(slotIndex);
                if (skillId != null) {
                    Skill skill = SkillRegistry.getSkill(skillId);
                    if (skill != null && skill.getIconLocation() != null) {
                        // 渲染技能图标
                        guiGraphics.blit(skill.getIconLocation(), 
                            slotX + 4, slotY + 4, 0, 0, 
                            slotSize - 8, slotSize - 8, 
                            slotSize - 8, slotSize - 8);
                    }
                } else {
                    // 空槽位显示加号
                    guiGraphics.drawCenteredString(
                        Minecraft.getInstance().font,
                        "+",
                        slotX + slotSize / 2,
                        slotY + slotSize / 2 - 4,
                        0xFFCCCCCC
                    );
                }
                
                // 槽位编号（右下角）
                String slotNum = String.valueOf(slotIndex + 1);
                guiGraphics.drawString(
                    Minecraft.getInstance().font,
                    slotNum,
                    slotX + slotSize - 10,
                    slotY + slotSize - 10,
                    0xFFD4D4D4,
                    false
                );
            }
        };
    }
    
    /**
     * 槽位被点击时打开技能选择界面
     */
    private void onSlotClicked(int slotIndex) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new SkillSelectionScreen(this, slotIndex));
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 渲染深色背景
        renderDarkBackground(guiGraphics);
        
        // 绘制主面板背景 - 像素灰紫色
        int panelX = this.leftPos;
        int panelY = this.topPos;
        int panelWidth = this.imageWidth;
        int panelHeight = this.imageHeight;
        
        // 主面板背景
        guiGraphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFFC8BFE0);
        
        // 外边框 - 深色
        guiGraphics.fill(panelX, panelY, panelX + panelWidth, panelY + 2, 0xFF4A3F5C);
        guiGraphics.fill(panelX, panelY + panelHeight - 2, panelX + panelWidth, panelY + panelHeight, 0xFF4A3F5C);
        guiGraphics.fill(panelX, panelY, panelX + 2, panelY + panelHeight, 0xFF4A3F5C);
        guiGraphics.fill(panelX + panelWidth - 2, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF4A3F5C);
        
        // 内边框 - 浅色高光
        guiGraphics.fill(panelX + 2, panelY + 2, panelX + panelWidth - 2, panelY + 3, 0xFFE8E0F8);
        guiGraphics.fill(panelX + 2, panelY + 2, panelX + 3, panelY + panelHeight - 2, 0xFFE8E0F8);
        
        // 绘制技能网格区域背景
        int gridX = this.leftPos + 28;
        int gridY = this.topPos + 31;
        int gridWidth = 144;  // 3个槽位 * (40 + 8)
        int gridHeight = 88;  // 2个槽位 * (40 + 8)
        
        // 网格背景
        guiGraphics.fill(gridX, gridY, gridX + gridWidth, gridY + gridHeight, 0xFFB8AED0);
        
        // 网格边框
        guiGraphics.fill(gridX, gridY, gridX + gridWidth, gridY + 2, 0xFF4A3F5C);
        guiGraphics.fill(gridX, gridY + gridHeight - 2, gridX + gridWidth, gridY + gridHeight, 0xFF4A3F5C);
        guiGraphics.fill(gridX, gridY, gridX + 2, gridY + gridHeight, 0xFF4A3F5C);
        guiGraphics.fill(gridX + gridWidth - 2, gridY, gridX + gridWidth, gridY + gridHeight, 0xFF4A3F5C);
        
        // 网格内边框
        guiGraphics.fill(gridX + 2, gridY + 2, gridX + gridWidth - 2, gridY + 3, 0xFFE8E0F8);
        guiGraphics.fill(gridX + 2, gridY + 2, gridX + 3, gridY + gridHeight - 2, 0xFFE8E0F8);
        
        // 调用父类的渲染（渲染按钮等）
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // 最后渲染标题文字，确保在最上层
        String titleText = "SKILL EQUIP";  // 使用英文像素风格标题
        int titleWidth = this.font.width(titleText);
        int titleX = this.leftPos + this.imageWidth / 2 - titleWidth / 2;
        int titleY = this.topPos + 10;
        
        // 标题阴影
        guiGraphics.drawCenteredString(this.font, titleText, titleX + titleWidth / 2 + 1, titleY + 1, 0xFF3A2F4C);
        // 标题文字 - 深色
        guiGraphics.drawCenteredString(this.font, titleText, titleX + titleWidth / 2, titleY, 0xFF2A1F3C);
        
        // 渲染技能名称提示（悬停时）
        for (int i = 0; i < 6; i++) {
            Button btn = slotButtons[i];
            if (btn != null && btn.isHoveredOrFocused()) {
                String skillId = skillData.getEquippedSkill(i);
                if (skillId != null) {
                    Skill skill = SkillRegistry.getSkill(skillId);
                    if (skill != null) {
                        Component skillName = skill.getTranslatedName();
                        int nameWidth = this.font.width(skillName);
                        int tooltipX = btn.getX() + btn.getWidth() / 2 - nameWidth / 2;
                        int tooltipY = btn.getY() - 15;
                        
                        // 背景
                        guiGraphics.fill(tooltipX - 3, tooltipY - 2, tooltipX + nameWidth + 3, tooltipY + 8, 0xCC000000);
                        // 文字
                        guiGraphics.drawString(this.font, skillName, tooltipX, tooltipY, 0xFFFFFFFF, false);
                    }
                }
            }
        }
    }
    
    /**
     * 渲染深色游戏世界背景
     */
    private void renderDarkBackground(GuiGraphics guiGraphics) {
        // 更深的背景色
        guiGraphics.fill(0, 0, this.width, this.height, 0x66000000);
    }
    
    /**
     * 从技能选择界面返回时更新显示
     */
    public void updateFromSelection() {
        // 更新所有槽位按钮的显示
        for (int i = 0; i < 4; i++) {
            String skillId = skillData.getEquippedSkill(i);
            
            if (skillId != null) {
                Skill skill = SkillRegistry.getSkill(skillId);
                slotButtons[i].setMessage(
                    Component.literal(SkillEquipHelper.getSlotKeyBinding(i))
                            .append("\n")
                            .append(skill.getTranslatedName())
                );
            } else {
                slotButtons[i].setMessage(
                    Component.literal(SkillEquipHelper.getSlotKeyBinding(i))
                            .append("\n")
                            .append(Component.translatable("gui.endshopattribute.skill.no_skill"))
                );
            }
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
