package com.endshop.job.tutorial.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.tutorial.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

/**
 * 教程百科GUI界面
 */
public class EncyclopediaScreen extends Screen {
    
    private static final ResourceLocation BACKGROUND_TEXTURE = 
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/gui/encyclopedia.png");
    
    // 界面尺寸
    private static final int GUI_WIDTH = 400;
    private static final int GUI_HEIGHT = 300;
    
    // 分类标签
    private static final int CATEGORY_TAB_WIDTH = 75;
    private static final int CATEGORY_TAB_HEIGHT = 20;
    private static final int CATEGORY_TAB_Y = 4;
    
    // 左侧教程列表
    private static final int LIST_X = 10;
    private static final int LIST_Y = 32;
    private static final int LIST_WIDTH = 140;
    private static final int LIST_HEIGHT = 240;
    private static final int LIST_ITEM_HEIGHT = 24;
    private static final int VISIBLE_ITEMS = 9;
    
    // 右侧内容区域
    private static final int CONTENT_X = 160;
    private static final int CONTENT_Y = 32;
    private static final int CONTENT_WIDTH = 230;
    private static final int CONTENT_HEIGHT = 240;
    
    // 状态
    private TutorialCategory currentCategory = TutorialCategory.INTERFACE;
    private TutorialEntry selectedEntry = null;
    private List<TutorialEntry> currentEntries = new ArrayList<>();
    private int scrollOffset = 0;
    
    private List<Button> categoryButtons = new ArrayList<>();
    private Button closeButton;
    
    public EncyclopediaScreen() {
        super(Component.translatable("gui." + EndshopJob.MODID + ".encyclopedia.title"));
    }
    
    public EncyclopediaScreen(com.endshop.job.tutorial.EncyclopediaMenu menu, net.minecraft.world.entity.player.Inventory inv, Component title) {
        this();
    }
    
    @Override
    protected void init() {
        super.init();
        
        int guiLeft = (this.width - GUI_WIDTH) / 2;
        int guiTop = (this.height - GUI_HEIGHT) / 2;
        
        // 创建分类标签按钮
        categoryButtons.clear();
        for (TutorialCategory category : TutorialCategory.values()) {
            int index = category.getIndex();
            Button button = Button.builder(
                    Component.translatable("tutorial.category." + category.getId()),
                    btn -> setCategory(category)
                )
                .bounds(guiLeft + 10 + index * (CATEGORY_TAB_WIDTH + 5), guiTop + CATEGORY_TAB_Y,
                    CATEGORY_TAB_WIDTH, CATEGORY_TAB_HEIGHT)
                .build();
            
            categoryButtons.add(button);
            addRenderableWidget(button);
        }
        
        // 关闭按钮
        closeButton = Button.builder(Component.literal("X"), btn -> this.onClose())
            .bounds(guiLeft + GUI_WIDTH - 25, guiTop + 5, 20, 20)
            .build();
        addRenderableWidget(closeButton);
        
        updateTutorialList();
    }
    
    private void setCategory(TutorialCategory category) {
        this.currentCategory = category;
        this.scrollOffset = 0;
        this.selectedEntry = null;
        updateTutorialList();
    }
    
    private void updateTutorialList() {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            currentEntries = TutorialRegistry.getInstance()
                .getUnlockedEntries(currentCategory, player);
        } else {
            currentEntries = TutorialRegistry.getInstance()
                .getByCategory(currentCategory);
        }
    }
    
    @Override
    public void render(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        
        int guiLeft = (this.width - GUI_WIDTH) / 2;
        int guiTop = (this.height - GUI_HEIGHT) / 2;
        
        // 主背景
        graphics.fill(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xFF1a1a2e);
        
        // 边框
        graphics.fill(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + 2, 0xFF3a3a5e);
        graphics.fill(guiLeft, guiTop + GUI_HEIGHT - 2, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xFF3a3a5e);
        graphics.fill(guiLeft, guiTop, guiLeft + 2, guiTop + GUI_HEIGHT, 0xFF3a3a5e);
        graphics.fill(guiLeft + GUI_WIDTH - 2, guiTop, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xFF3a3a5e);
        
        // 标题栏
        graphics.fill(guiLeft + 2, guiTop + 2, guiLeft + GUI_WIDTH - 2, guiTop + 26, 0xFF252540);
        
        // 标题文字
        graphics.drawString(this.font, 
            Component.translatable("gui." + EndshopJob.MODID + ".encyclopedia.title"),
            guiLeft + 10, guiTop + 8, 0xFFFFFF, false);
        
        // 分类标签
        renderCategoryTabs(graphics, guiLeft, guiTop, mouseX, mouseY);
        
        // 分隔线
        graphics.fill(guiLeft + LIST_X + LIST_WIDTH, guiTop + LIST_Y - 2,
            guiLeft + LIST_X + LIST_WIDTH + 2, guiTop + LIST_Y + LIST_HEIGHT, 0xFF3a3a5e);
        
        // 教程列表
        renderTutorialList(graphics, guiLeft, guiTop, mouseX, mouseY);
        
        // 教程内容
        renderTutorialContent(graphics, guiLeft, guiTop, mouseX, mouseY);
        
        // 渲染组件
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    
    private void renderCategoryTabs(GuiGraphics graphics, int guiLeft, int guiTop,
                                    int mouseX, int mouseY) {
        for (int i = 0; i < TutorialCategory.values().length; i++) {
            TutorialCategory category = TutorialCategory.values()[i];
            int x = guiLeft + 10 + i * (CATEGORY_TAB_WIDTH + 5);
            int y = guiTop + CATEGORY_TAB_Y;
            
            if (category == currentCategory) {
                graphics.fill(x - 2, y - 2, x + CATEGORY_TAB_WIDTH + 2, y + CATEGORY_TAB_HEIGHT + 2, 0xFF4a4a7a);
                graphics.fill(x, y, x + CATEGORY_TAB_WIDTH, y + CATEGORY_TAB_HEIGHT, 0xFF3a3a5e);
            } else {
                graphics.fill(x, y, x + CATEGORY_TAB_WIDTH, y + CATEGORY_TAB_HEIGHT, 0xFF2a2a4a);
            }
            
            Component text = Component.translatable("tutorial.category." + category.getId());
            int textWidth = this.font.width(text);
            graphics.drawString(this.font, text, x + (CATEGORY_TAB_WIDTH - textWidth) / 2, y + 5, 0xFFFFFF, false);
        }
    }
    
    private void renderTutorialList(GuiGraphics graphics, int guiLeft, int guiTop,
                                    int mouseX, int mouseY) {
        int startIndex = scrollOffset;
        int endIndex = Math.min(startIndex + VISIBLE_ITEMS, currentEntries.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            TutorialEntry entry = currentEntries.get(i);
            int y = guiTop + LIST_Y + (i - startIndex) * LIST_ITEM_HEIGHT;
            
            boolean isSelected = entry == selectedEntry;
            boolean isHovered = mouseX >= guiLeft + LIST_X && mouseX <= guiLeft + LIST_X + LIST_WIDTH &&
                mouseY >= y && mouseY <= y + LIST_ITEM_HEIGHT - 2;
            
            if (isSelected) {
                graphics.fill(guiLeft + LIST_X, y, guiLeft + LIST_X + LIST_WIDTH, y + LIST_ITEM_HEIGHT - 2, 0xFF4a4a7a);
            } else if (isHovered) {
                graphics.fill(guiLeft + LIST_X, y, guiLeft + LIST_X + LIST_WIDTH, y + LIST_ITEM_HEIGHT - 2, 0xFF3a3a6a);
            }
            
            Component title = Component.translatable(entry.getTitleKey());
            graphics.drawString(this.font, title, guiLeft + LIST_X + 5, y + 6, 0xFFFFFF, false);
        }
        
        // 滚动条
        if (currentEntries.size() > VISIBLE_ITEMS) {
            int scrollBarHeight = LIST_HEIGHT - 10;
            int scrollBarY = guiTop + LIST_Y + 5;
            int thumbHeight = Math.max(20, scrollBarHeight * VISIBLE_ITEMS / currentEntries.size());
            int maxScroll = currentEntries.size() - VISIBLE_ITEMS;
            int thumbY = scrollBarY + (scrollOffset * (scrollBarHeight - thumbHeight) / Math.max(1, maxScroll));
            
            graphics.fill(guiLeft + LIST_X + LIST_WIDTH - 8, scrollBarY, guiLeft + LIST_X + LIST_WIDTH - 4, scrollBarY + scrollBarHeight, 0xFF2a2a4a);
            graphics.fill(guiLeft + LIST_X + LIST_WIDTH - 7, thumbY, guiLeft + LIST_X + LIST_WIDTH - 5, thumbY + thumbHeight, 0xFF6a6a9a);
        }
    }
    
    private void renderTutorialContent(GuiGraphics graphics, int guiLeft, int guiTop,
                                       int mouseX, int mouseY) {
        if (selectedEntry == null) {
            Component hint = Component.translatable("gui." + EndshopJob.MODID + ".encyclopedia.select_hint");
            int textWidth = this.font.width(hint);
            graphics.drawString(this.font, hint, guiLeft + CONTENT_X + (CONTENT_WIDTH - textWidth) / 2,
                guiTop + CONTENT_Y + CONTENT_HEIGHT / 2, 0x808080, false);
            return;
        }
        
        int contentY = guiTop + CONTENT_Y;
        
        // 标题
        Component title = Component.translatable(selectedEntry.getTitleKey());
        graphics.drawString(this.font, title, guiLeft + CONTENT_X + 10, contentY, 0xFFDD44, false);
        contentY += 25;
        
        // 内容
        for (String paragraphKey : selectedEntry.getContentParagraphs()) {
            if (contentY > guiTop + CONTENT_Y + CONTENT_HEIGHT - 30) break;
            
            Component text = Component.translatable(paragraphKey);
            List<FormattedCharSequence> lines = this.font.split(text, CONTENT_WIDTH - 20);
            
            for (FormattedCharSequence line : lines) {
                if (contentY > guiTop + CONTENT_Y + CONTENT_HEIGHT - 30) break;
                graphics.drawString(this.font, line, guiLeft + CONTENT_X + 10, contentY, 0xCCCCCC, false);
                contentY += 12;
            }
            contentY += 5;
        }
        
        // 相关教程
        if (!selectedEntry.getRelatedEntries().isEmpty()) {
            contentY += 10;
            graphics.drawString(this.font, 
                Component.translatable("gui." + EndshopJob.MODID + ".encyclopedia.related"),
                guiLeft + CONTENT_X + 10, contentY, 0xAAAAAA, false);
            contentY += 15;
            
            for (String relatedId : selectedEntry.getRelatedEntries()) {
                if (contentY > guiTop + CONTENT_Y + CONTENT_HEIGHT - 20) break;
                
                int currentY = contentY;
                TutorialRegistry.getInstance().get(relatedId).ifPresent(entry -> {
                    Component relatedText = Component.translatable(entry.getTitleKey());
                    graphics.drawString(this.font, "-> " + relatedText.getString(),
                        guiLeft + CONTENT_X + 15, currentY, 0x88AAFF, false);
                });
                contentY += 14;
            }
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int guiLeft = (this.width - GUI_WIDTH) / 2;
        int guiTop = (this.height - GUI_HEIGHT) / 2;
        
        // 检查教程列表点击
        if (mouseX >= guiLeft + LIST_X && mouseX <= guiLeft + LIST_X + LIST_WIDTH &&
            mouseY >= guiTop + LIST_Y && mouseY <= guiTop + LIST_Y + LIST_HEIGHT) {
            
            int clickedIndex = scrollOffset + (int)((mouseY - guiTop - LIST_Y) / LIST_ITEM_HEIGHT);
            if (clickedIndex >= 0 && clickedIndex < currentEntries.size()) {
                selectedEntry = currentEntries.get(clickedIndex);
                return true;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int guiLeft = (this.width - GUI_WIDTH) / 2;
        int guiTop = (this.height - GUI_HEIGHT) / 2;
        
        if (mouseX >= guiLeft + LIST_X && mouseX <= guiLeft + LIST_X + LIST_WIDTH &&
            mouseY >= guiTop + LIST_Y && mouseY <= guiTop + LIST_Y + LIST_HEIGHT) {
            
            if (verticalAmount > 0) {
                scrollOffset = Math.max(0, scrollOffset - 3);
            } else {
                scrollOffset = Math.min(Math.max(0, currentEntries.size() - VISIBLE_ITEMS), scrollOffset + 3);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
