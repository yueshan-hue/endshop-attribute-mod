package com.endshop.job.client.gui.battlepass;

import com.endshop.job.EndshopJob;
import com.endshop.job.battlepass.BattlePassData;
import com.endshop.job.battlepass.BattlePassManager;
import com.endshop.job.battlepass.BattlePassReward;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.UUID;

/**
 * 通行证主界面 - 终末地风格设计
 * 设计特点：
 * - 深色科技风格背景
 * - 四个角奖励格子（左上、右上、左下、右下）
 * - 中央角色剪影区域
 * - 底部经验进度条
 * - 金色边框强调
 */
public class BattlePassMainScreen extends Screen {
    
    // 窗口尺寸
    private static final int WINDOW_WIDTH = 280;
    private static final int WINDOW_HEIGHT = 200;
    
    // 纹理路径
    private static final ResourceLocation BACKGROUND_TEXTURE = 
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/gui/battlepass/background.png");
    
    // 颜色定义 - 终末地科技风格
    private static final int COLOR_BORDER_GOLD = 0xFFD4AF37;
    private static final int COLOR_BORDER_DARK = 0xFF8B6914;
    private static final int COLOR_BG_DARK = 0xFF1A1A1A;
    private static final int COLOR_BG_PANEL = 0xFF252525;
    private static final int COLOR_TEXT_WHITE = 0xFFFFFFFF;
    private static final int COLOR_TEXT_GOLD = 0xFFFFD700;
    private static final int COLOR_TEXT_GRAY = 0xFFCCCCCC;  // 更亮的灰色，提高对比度
    private static final int COLOR_TEXT_BRIGHT = 0xFFE0E0E0; // 明亮文字颜色
    private static final int COLOR_PROGRESS_BG = 0xFF333333;
    private static final int COLOR_PROGRESS_FILL = 0xFFD4AF37;
    private static final int COLOR_SLOT_HOVER = 0x40FFD700;
    
    private final UUID playerId;
    private BattlePassData passData;
    
    // 奖励格子状态
    private final int[][] slotPositions = new int[4][2];
    private int hoveredSlot = -1;
    
    public BattlePassMainScreen() {
        super(Component.translatable("gui.endshopattribute.battlepass.title"));
        this.playerId = Minecraft.getInstance().player.getUUID();
        this.passData = BattlePassManager.getOrCreatePlayerData(playerId);
    }
    
    @Override
    protected void init() {
        super.init();
        calculateSlotPositions();
    }
    
    /**
     * 计算四个奖励格子的位置
     */
    private void calculateSlotPositions() {
        int windowX = (this.width - WINDOW_WIDTH) / 2;
        int windowY = (this.height - WINDOW_HEIGHT) / 2;
        int padding = 16;
        
        // 左上
        slotPositions[0][0] = windowX + padding;
        slotPositions[0][1] = windowY + padding;
        // 右上
        slotPositions[1][0] = windowX + WINDOW_WIDTH - padding - 32;
        slotPositions[1][1] = windowY + padding;
        // 左下
        slotPositions[2][0] = windowX + padding;
        slotPositions[2][1] = windowY + WINDOW_HEIGHT - padding - 32 - 24;
        // 右下
        slotPositions[3][0] = windowX + WINDOW_WIDTH - padding - 32;
        slotPositions[3][1] = windowY + WINDOW_HEIGHT - padding - 32 - 24;
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 更新数据
        this.passData = BattlePassManager.getOrCreatePlayerData(playerId);
        
        // ═══════════════════════════════════════════════════════════
        // 设置正确的渲染状态
        // ═══════════════════════════════════════════════════════════
        RenderSystem.disableDepthTest();           // 禁用深度测试
        RenderSystem.enableBlend();                // 启用混合
        RenderSystem.blendFuncSeparate(
            com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
            com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE,
            com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO
        );                                         // 设置正确的混合函数
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);  // 重置着色器颜色
        
        // 计算窗口居中位置 - 使用整数坐标确保清晰
        int windowX = (this.width - WINDOW_WIDTH) / 2;
        int windowY = (this.height - WINDOW_HEIGHT) / 2;
        
        // ═══════════════════════════════════════════════════════════
        // 渲染顺序：从底层到顶层（修复边框覆盖文字问题）
        // ═══════════════════════════════════════════════════════════
        
        // 1. 主窗口背景（完整，包含边框区域）
        renderWindowBackground(guiGraphics, windowX, windowY);
        
        // 2. 主窗口边框（在背景之上，内容之下）
        renderWindowBorder(guiGraphics, windowX, windowY);
        
        // 3. 内部内容（在边框之上，不会被边框覆盖）
        // 渲染标题
        renderTitle(guiGraphics, windowX, windowY);
        
        // 渲染中央角色区域
        renderCharacterArea(guiGraphics, windowX, windowY);
        
        // 渲染四个奖励格子
        renderRewardSlots(guiGraphics, mouseX, mouseY, windowX, windowY);
        
        // 渲染底部信息栏
        renderBottomInfo(guiGraphics, windowX, windowY);
        
        // 4. 悬停提示（在最顶层）
        renderTooltip(guiGraphics, mouseX, mouseY);
        
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    
    /**
     * 渲染背景遮罩
     */
    private void renderBackgroundOverlay(GuiGraphics guiGraphics) {
        guiGraphics.fill(0, 0, this.width, this.height, 0xE0000000);
    }
    
    /**
     * 渲染主窗口背景（包含边框区域）
     */
    private void renderWindowBackground(GuiGraphics guiGraphics, int x, int y) {
        // 主背景（包含边框区域）
        guiGraphics.fill(x, y, x + WINDOW_WIDTH, y + WINDOW_HEIGHT, COLOR_BG_DARK);
    }
    
    /**
     * 渲染主窗口边框（使用边框线条，不会覆盖内容）
     */
    private void renderWindowBorder(GuiGraphics guiGraphics, int x, int y) {
        // 外边框（暗色，在最外层，1像素）
        guiGraphics.fill(x - 1, y - 1, x + WINDOW_WIDTH + 1, y, COLOR_BORDER_DARK);
        guiGraphics.fill(x - 1, y + WINDOW_HEIGHT, x + WINDOW_WIDTH + 1, y + WINDOW_HEIGHT + 1, COLOR_BORDER_DARK);
        guiGraphics.fill(x - 1, y - 1, x, y + WINDOW_HEIGHT + 1, COLOR_BORDER_DARK);
        guiGraphics.fill(x + WINDOW_WIDTH, y - 1, x + WINDOW_WIDTH + 1, y + WINDOW_HEIGHT + 1, COLOR_BORDER_DARK);
        
        // 内边框（金色，在窗口边缘，2像素）
        guiGraphics.fill(x, y, x + WINDOW_WIDTH, y + 2, COLOR_BORDER_GOLD);
        guiGraphics.fill(x, y + WINDOW_HEIGHT - 2, x + WINDOW_WIDTH, y + WINDOW_HEIGHT, COLOR_BORDER_GOLD);
        guiGraphics.fill(x, y, x + 2, y + WINDOW_HEIGHT, COLOR_BORDER_GOLD);
        guiGraphics.fill(x + WINDOW_WIDTH - 2, y, x + WINDOW_WIDTH, y + WINDOW_HEIGHT, COLOR_BORDER_GOLD);
    }
    
    /**
     * 渲染标题
     */
    private void renderTitle(GuiGraphics guiGraphics, int windowX, int windowY) {
        String title = "通行证";
        int titleX = windowX + WINDOW_WIDTH / 2 - this.font.width(title) / 2;
        int titleY = windowY + 6;
        guiGraphics.drawString(this.font, title, titleX, titleY, COLOR_TEXT_GOLD, false);
    }
    
    /**
     * 渲染中央角色区域
     */
    private void renderCharacterArea(GuiGraphics guiGraphics, int windowX, int windowY) {
        int centerX = windowX + WINDOW_WIDTH / 2;
        int centerY = windowY + WINDOW_HEIGHT / 2 - 10;
        int width = 60;
        int height = 80;
        int x = centerX - width / 2;
        int y = centerY - height / 2;
        
        // 角色背景框
        guiGraphics.fill(x, y, x + width, y + height, COLOR_BG_PANEL);
        
        // 角色框边框
        guiGraphics.fill(x, y, x + width, y + 1, COLOR_BORDER_DARK);
        guiGraphics.fill(x, y + height - 1, x + width, y + height, COLOR_BORDER_DARK);
        guiGraphics.fill(x, y, x + 1, y + height, COLOR_BORDER_DARK);
        guiGraphics.fill(x + width - 1, y, x + width, y + height, COLOR_BORDER_DARK);
        
        // 绘制角色剪影（简化的像素风格人形）
        renderCharacterSilhouette(guiGraphics, x, y, width, height);
        
        // 当前等级显示
        String levelText = "Lv." + passData.getLevel();
        int levelX = centerX - this.font.width(levelText) / 2;
        int levelY = y + height + 4;
        guiGraphics.drawString(this.font, levelText, levelX, levelY, COLOR_TEXT_GOLD, false);
    }
    
    /**
     * 绘制角色剪影
     */
    private void renderCharacterSilhouette(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        int silhouetteColor = 0xFF333333;
        int outlineColor = COLOR_BORDER_GOLD;
        
        // 头部
        guiGraphics.fill(centerX - 8, centerY - 30, centerX + 8, centerY - 14, silhouetteColor);
        guiGraphics.fill(centerX - 9, centerY - 29, centerX - 8, centerY - 15, outlineColor);
        guiGraphics.fill(centerX + 8, centerY - 29, centerX + 9, centerY - 15, outlineColor);
        guiGraphics.fill(centerX - 8, centerY - 31, centerX + 8, centerY - 30, outlineColor);
        guiGraphics.fill(centerX - 8, centerY - 14, centerX + 8, centerY - 13, outlineColor);
        
        // 身体
        guiGraphics.fill(centerX - 12, centerY - 12, centerX + 12, centerY + 16, silhouetteColor);
        guiGraphics.fill(centerX - 13, centerY - 11, centerX - 12, centerY + 15, outlineColor);
        guiGraphics.fill(centerX + 12, centerY - 11, centerX + 13, centerY + 15, outlineColor);
        
        // 左臂
        guiGraphics.fill(centerX - 20, centerY - 8, centerX - 12, centerY + 8, silhouetteColor);
        // 右臂
        guiGraphics.fill(centerX + 12, centerY - 8, centerX + 20, centerY + 8, silhouetteColor);
        
        // 左腿
        guiGraphics.fill(centerX - 8, centerY + 16, centerX - 2, centerY + 34, silhouetteColor);
        // 右腿
        guiGraphics.fill(centerX + 2, centerY + 16, centerX + 8, centerY + 34, silhouetteColor);
    }
    
    /**
     * 渲染四个奖励格子
     */
    private void renderRewardSlots(GuiGraphics guiGraphics, int mouseX, int mouseY, int windowX, int windowY) {
        List<BattlePassReward> rewards = passData.getCurrentRewards();
        int padding = 16;
        
        // 定义四个奖励格子的位置（使用简单整数坐标）
        int[][] slotPositions = {
            {windowX + padding, windowY + padding},                                      // 左上
            {windowX + WINDOW_WIDTH - padding - 32, windowY + padding},                  // 右上
            {windowX + padding, windowY + WINDOW_HEIGHT - padding - 32 - 24},            // 左下
            {windowX + WINDOW_WIDTH - padding - 32, windowY + WINDOW_HEIGHT - padding - 32 - 24}  // 右下
        };
        
        for (int i = 0; i < 4; i++) {
            int x = slotPositions[i][0];
            int y = slotPositions[i][1];
            int size = 32;
            
            // 检查悬停
            boolean isHovered = mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
            if (isHovered) {
                hoveredSlot = i;
            }
            
            // 格子背景
            int bgColor = isHovered ? COLOR_SLOT_HOVER : COLOR_BG_PANEL;
            guiGraphics.fill(x, y, x + size, y + size, bgColor);
            
            // 格子边框
            int borderColor = isHovered ? COLOR_BORDER_GOLD : COLOR_BORDER_DARK;
            guiGraphics.fill(x, y, x + size, y + 1, borderColor);
            guiGraphics.fill(x, y + size - 1, x + size, y + size, borderColor);
            guiGraphics.fill(x, y, x + 1, y + size, borderColor);
            guiGraphics.fill(x + size - 1, y, x + size, y + size, borderColor);
            
            // 渲染奖励图标
            if (i < rewards.size()) {
                BattlePassReward reward = rewards.get(i);
                renderRewardIcon(guiGraphics, x, y, size, i, reward);
            } else {
                renderLockedSlot(guiGraphics, x, y, size);
            }
        }
        
        if (!isMouseOverAnySlot(mouseX, mouseY, slotPositions)) {
            hoveredSlot = -1;
        }
    }
    
    /**
     * 渲染奖励图标
     */
    private void renderRewardIcon(GuiGraphics guiGraphics, int x, int y, int size, int index, BattlePassReward reward) {
        int centerX = x + size / 2;
        int centerY = y + size / 2;
        
        // 根据奖励类型渲染不同图标
        switch (index % 4) {
            case 0: // 建筑/基地图标
                renderBuildingIcon(guiGraphics, centerX, centerY);
                break;
            case 1: // 资源/材料图标
                renderResourceIcon(guiGraphics, centerX, centerY);
                break;
            case 2: // 装备/武器图标
                renderEquipmentIcon(guiGraphics, centerX, centerY);
                break;
            case 3: // 特殊/货币图标
                renderCurrencyIcon(guiGraphics, centerX, centerY);
                break;
        }
    }
    
    /**
     * 建筑图标
     */
    private void renderBuildingIcon(GuiGraphics guiGraphics, int cx, int cy) {
        int color = COLOR_BORDER_GOLD;
        // 简化的城堡/建筑形状
        guiGraphics.fill(cx - 6, cy - 6, cx + 6, cy + 6, 0xFF444444);
        guiGraphics.fill(cx - 6, cy - 6, cx + 6, cy - 4, color);
        guiGraphics.fill(cx - 6, cy - 6, cx - 4, cy + 6, color);
        guiGraphics.fill(cx + 4, cy - 6, cx + 6, cy + 6, color);
        guiGraphics.fill(cx - 6, cy + 4, cx + 6, cy + 6, color);
        // 门
        guiGraphics.fill(cx - 2, cy + 2, cx + 2, cy + 6, 0xFF222222);
    }
    
    /**
     * 资源图标
     */
    private void renderResourceIcon(GuiGraphics guiGraphics, int cx, int cy) {
        int color = 0xFF4CAF50;
        // 宝石/晶体形状
        guiGraphics.fill(cx - 4, cy - 6, cx + 4, cy + 6, 0xFF2E7D32);
        guiGraphics.fill(cx - 2, cy - 4, cx + 2, cy + 4, color);
        guiGraphics.fill(cx, cy - 6, cx + 1, cy - 4, 0xFF81C784);
    }
    
    /**
     * 装备图标
     */
    private void renderEquipmentIcon(GuiGraphics guiGraphics, int cx, int cy) {
        int color = 0xFF2196F3;
        // 剑形状
        guiGraphics.fill(cx - 1, cy - 6, cx + 1, cy + 4, color);
        guiGraphics.fill(cx - 4, cy + 2, cx + 4, cy + 4, 0xFF1565C0);
        guiGraphics.fill(cx - 1, cy + 4, cx + 1, cy + 6, 0xFF0D47A1);
    }
    
    /**
     * 货币图标
     */
    private void renderCurrencyIcon(GuiGraphics guiGraphics, int cx, int cy) {
        int color = COLOR_BORDER_GOLD;
        // 金币形状
        guiGraphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFB8860B);
        guiGraphics.fill(cx - 3, cy - 3, cx + 3, cy + 3, color);
        guiGraphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFE082);
    }
    
    /**
     * 渲染锁定格子
     */
    private void renderLockedSlot(GuiGraphics guiGraphics, int x, int y, int size) {
        int cx = x + size / 2;
        int cy = y + size / 2;
        // 锁图标
        guiGraphics.fill(cx - 4, cy - 2, cx + 4, cy + 6, 0xFF555555);
        guiGraphics.fill(cx - 3, cy - 6, cx + 3, cy - 2, 0xFF555555);
        guiGraphics.fill(cx - 1, cy + 1, cx + 1, cy + 4, 0xFF333333);
    }
    
    /**
     * 渲染底部信息栏
     */
    private void renderBottomInfo(GuiGraphics guiGraphics, int windowX, int windowY) {
        int barY = windowY + WINDOW_HEIGHT - 36;
        int barX = windowX + 16;
        int barWidth = WINDOW_WIDTH - 32;
        int barHeight = 16;
        
        // 经验进度条背景
        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, COLOR_PROGRESS_BG);
        
        // 经验进度条填充
        float progress = passData.getLevelProgress();
        int fillWidth = (int) (barWidth * progress);
        guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, COLOR_PROGRESS_FILL);
        
        // 进度条边框
        guiGraphics.fill(barX, barY, barX + barWidth, barY + 1, COLOR_BORDER_DARK);
        guiGraphics.fill(barX, barY + barHeight - 1, barX + barWidth, barY + barHeight, COLOR_BORDER_DARK);
        guiGraphics.fill(barX, barY, barX + 1, barY + barHeight, COLOR_BORDER_DARK);
        guiGraphics.fill(barX + barWidth - 1, barY, barX + barWidth, barY + barHeight, COLOR_BORDER_DARK);
        
        // 经验数值
        String expText = passData.getCurrentExp() + " / " + passData.getRequiredExp();
        int textX = barX + barWidth / 2 - this.font.width(expText) / 2;
        int textY = barY + 4;
        guiGraphics.drawString(this.font, expText, textX, textY, COLOR_TEXT_WHITE, false);
        
        // 提示文字
        String hint = "点击奖励领取 | 点击外部关闭";
        int hintX = windowX + WINDOW_WIDTH / 2 - this.font.width(hint) / 2;
        int hintY = windowY + WINDOW_HEIGHT - 16;
        guiGraphics.drawString(this.font, hint, hintX, hintY, COLOR_TEXT_BRIGHT, false);
    }
    
    /**
     * 渲染悬停提示
     */
    private void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot >= 0) {
            List<BattlePassReward> rewards = passData.getCurrentRewards();
            if (hoveredSlot < rewards.size()) {
                BattlePassReward reward = rewards.get(hoveredSlot);
                Component tooltip = Component.literal(reward.getName())
                        .append("\n")
                        .append(Component.literal(reward.getDescription()).withStyle(net.minecraft.ChatFormatting.GRAY));
                guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
            }
        }
    }
    
    /**
     * 检查鼠标是否在任意格子上
     */
    private boolean isMouseOverAnySlot(int mouseX, int mouseY, int[][] slotPositions) {
        for (int i = 0; i < slotPositions.length; i++) {
            int x = slotPositions[i][0];
            int y = slotPositions[i][1];
            if (mouseX >= x && mouseX < x + 32 && mouseY >= y && mouseY < y + 32) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 使用简单整数坐标
        int windowX = (this.width - WINDOW_WIDTH) / 2;
        int windowY = (this.height - WINDOW_HEIGHT) / 2;
        
        // 点击窗口外关闭
        if (mouseX < windowX || mouseX > windowX + WINDOW_WIDTH ||
            mouseY < windowY || mouseY > windowY + WINDOW_HEIGHT) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        
        // 检查是否点击了奖励格子
        int padding = 16;
        int[][] slotPositions = {
            {windowX + padding, windowY + padding},                                      // 左上
            {windowX + WINDOW_WIDTH - padding - 32, windowY + padding},                  // 右上
            {windowX + padding, windowY + WINDOW_HEIGHT - padding - 32 - 24},            // 左下
            {windowX + WINDOW_WIDTH - padding - 32, windowY + WINDOW_HEIGHT - padding - 32 - 24}  // 右下
        };
        
        for (int i = 0; i < 4; i++) {
            int x = slotPositions[i][0];
            int y = slotPositions[i][1];
            if (mouseX >= x && mouseX < x + 32 && mouseY >= y && mouseY < y + 32) {
                onSlotClicked(i);
                return true;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    /**
     * 格子点击处理
     */
    private void onSlotClicked(int slotIndex) {
        List<BattlePassReward> rewards = passData.getCurrentRewards();
        if (slotIndex < rewards.size()) {
            BattlePassReward reward = rewards.get(slotIndex);
            if (!reward.isClaimed()) {
                // 发送领取奖励请求到服务端
                // TODO: 实现奖励领取逻辑
                Minecraft.getInstance().player.sendSystemMessage(
                    Component.literal("领取奖励: " + reward.getName())
                );
            }
        }
    }
    
    /**
     * 打开通行证界面
     */
    public static void open() {
        Minecraft.getInstance().setScreen(new BattlePassMainScreen());
    }
}