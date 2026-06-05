package com.endshop.job.client.gui;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.scifi.SciFiButton;
import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.data.AttributeDataAttachment;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.profession.Profession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 属性查看界面 - 显示智识、力量、敏捷、意志
 * 使用科技感SciFi风格UI
 */
public class AttributeScreen extends Screen {

    // 布局常量
    private static final int PANEL_WIDTH = 210;
    private static final int PANEL_HEIGHT = 230;
    private static final int SECTION_GAP = 8;
    
    private int panelX, panelY;

    public AttributeScreen() {
        super(Component.translatable("gui." + EndshopJob.MODID + ".attributes.title"));
    }

    @Override
    protected void init() {
        super.init();

        panelX = (this.width - PANEL_WIDTH) / 2;
        panelY = (this.height - PANEL_HEIGHT) / 2;

        // 关闭按钮 - 科技感按钮
        int closeX = panelX + (PANEL_WIDTH - 70) / 2;
        int closeY = panelY + PANEL_HEIGHT - 24;
        this.addRenderableWidget(SciFiButton.create(closeX, closeY, 70, 16, 
                Component.translatable("gui." + EndshopJob.MODID + ".attributes.close").getString(),
                b -> this.onClose()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // 渲染背景模糊
        this.renderBackground(g, mouseX, mouseY, delta);
        
        var player = Minecraft.getInstance().player;

        // ═══════════════════════════════════════════════════════════
        // 第一步：渲染主面板背景
        // ═══════════════════════════════════════════════════════════
        SciFiUIStyle.renderDarkPanel(g, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT);
        SciFiUIStyle.renderDecoBorder(g, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, SciFiUIStyle.C_BORDER_CYAN);
        
        // ═══════════════════════════════════════════════════════════
        // 第二步：渲染按钮（确保按钮在背景上层）
        // ═══════════════════════════════════════════════════════════
        super.render(g, mouseX, mouseY, delta);
        
        // ═══════════════════════════════════════════════════════════
        // 第三步：最后渲染所有文字（确保在最上层，不被按钮覆盖）
        // ═══════════════════════════════════════════════════════════
        
        // 渲染标题区域
        int titleY = panelY + 12;
        
        // 标题发光效果
        String titleText = this.title.getString();
        SciFiUIStyle.renderCenteredGlowText(g, titleText, 
                panelX + PANEL_WIDTH / 2, titleY, 
                SciFiUIStyle.C_TEXT_TITLE, 0x8000A0B0);
        
        // 分隔线
        SciFiUIStyle.renderDivider(g, panelX + 15, titleY + 15, PANEL_WIDTH - 30, SciFiUIStyle.C_BORDER_CYAN);
        
        // 渲染职业和等级信息
        int infoY = titleY + 25;
        
        if (player != null) {
            Profession job = JobDataAttachment.getJob(player);
            int xpLevel = com.endshop.job.data.ExperienceDataAttachment.getLevel(player);
            int currentXP = com.endshop.job.data.ExperienceDataAttachment.getCurrentXP(player);
            int requiredXP = com.endshop.job.data.ExperienceDataAttachment.getRequiredXP(player);
            float xpProgress = (float) currentXP / requiredXP * 100;
            
            // 职业标签
            String jobText = "职业: " + job.getDisplayName();
            g.drawCenteredString(this.font, jobText, 
                    panelX + PANEL_WIDTH / 2, infoY, 
                    SciFiUIStyle.getProfessionColor(job.name()));
            
            // 等级
            int levelY = infoY + 14;
            String levelText = "Lv." + xpLevel;
            g.drawCenteredString(this.font, levelText, 
                    panelX + PANEL_WIDTH / 2, levelY, 
                    SciFiUIStyle.C_TEXT_HIGHLIGHT);
            
            // 经验条
            int expBarY = levelY + 12;
            int barWidth = PANEL_WIDTH - 50;
            int barX = panelX + 25;
            SciFiUIStyle.renderGlowBar(g, barX, expBarY, barWidth, 6, xpProgress, SciFiUIStyle.C_BAR_EXP);
            
            // 经验值文字
            String xpText = currentXP + " / " + requiredXP;
            g.drawCenteredString(this.font, xpText, 
                    panelX + PANEL_WIDTH / 2, expBarY + 8, 
                    SciFiUIStyle.C_TEXT_GRAY);
        }
        
        // 渲染属性区域
        int attrStartY = infoY + 38;
        int attrHeight = 28;
        
        var attrs = AttributeDataAttachment.getAttributes(Minecraft.getInstance().player);
        
        // 智识
        renderAttributeCard(g, "智识", attrs.wisdom(), 100, 
                panelX + 15, attrStartY, PANEL_WIDTH - 70, attrHeight, 
                SciFiUIStyle.C_ATTR_WISDOM);
        
        // 力量
        renderAttributeCard(g, "力量", attrs.strength(), 100, 
                panelX + 15, attrStartY + attrHeight + SECTION_GAP, PANEL_WIDTH - 70, attrHeight, 
                SciFiUIStyle.C_ATTR_STRENGTH);
        
        // 敏捷
        renderAttributeCard(g, "敏捷", attrs.agility(), 100, 
                panelX + 15, attrStartY + (attrHeight + SECTION_GAP) * 2, PANEL_WIDTH - 70, attrHeight, 
                SciFiUIStyle.C_ATTR_AGILITY);
        
        // 意志
        renderAttributeCard(g, "意志", attrs.willpower(), 100, 
                panelX + 15, attrStartY + (attrHeight + SECTION_GAP) * 3, PANEL_WIDTH - 70, attrHeight, 
                SciFiUIStyle.C_ATTR_WILL);
        
        // 渲染总属性
        int totalY = attrStartY + (attrHeight + SECTION_GAP) * 4 - 2;
        SciFiUIStyle.renderDottedDivider(g, panelX + 15, totalY, PANEL_WIDTH - 70, SciFiUIStyle.C_BORDER_CYAN);
        
        String totalText = "总属性: " + attrs.getTotal();
        g.drawCenteredString(this.font, totalText, 
                panelX + PANEL_WIDTH / 2, totalY + 8, 
                SciFiUIStyle.C_TEXT_HIGHLIGHT);
    }
    
    /**
     * 渲染属性卡片
     */
    private void renderAttributeCard(GuiGraphics g, String name, int value, int max, 
                                    int x, int y, int w, int h, int color) {
        // 卡片背景
        g.fill(x, y, x + w, y + h, 0x800A1525);
        
        // 左侧颜色条
        g.fill(x, y, x + 3, y + h, color);
        
        // 属性名称
        g.drawString(this.font, name, x + 12, y + 8, SciFiUIStyle.C_TEXT_NORMAL);
        
        // 属性数值（右侧）
        String valueText = String.valueOf(value);
        int valueWidth = this.font.width(valueText);
        g.drawString(this.font, valueText, x + w - valueWidth - 10, y + 8, color);
        
        // 进度条
        float pct = (float) value / max * 100;
        SciFiUIStyle.renderGlowBar(g, x + 10, y + h - 8, w - 20, 4, pct, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
