package com.endshop.job.client.gui;

import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.network.DismissOperatorPacket;
import com.endshop.job.network.OperatorControlPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 干员控制菜单界面
 */
public class OperatorControlMenuScreen extends Screen {
    
    private static final int MENU_WIDTH = 120;
    private static final int MENU_HEIGHT = 175;  // 保持固定高度
    private static final int BUTTON_HEIGHT = 28;
    private static final int BUTTON_GAP = 4;
    
    private final String operatorId;
    private final String operatorName;
    private int menuX, menuY;
    
    // 滚动相关
    private int scrollOffset = 0;  // 滚动偏移量
    private static final int VISIBLE_OPTIONS = 5;  // 可见选项数量
    
    // 控制选项
    private final String[] options = {
        "切换视角",
        "退出视角",
        "传送到身边",
        "跟随模式",
        "待机模式",
        "干员退场"
    };
    
    private final String[] optionIcons = {
        "",
        "",
        "",
        "",
        "",
        ""
    };

    public OperatorControlMenuScreen(String operatorId, String operatorName, int screenX, int screenY) {
        super(Component.literal("干员控制"));
        this.operatorId = operatorId;
        this.operatorName = operatorName;
        // 菜单位置在点击位置的右侧
        this.menuX = screenX + 20;
        this.menuY = screenY - 10;
    }

    @Override
    protected void init() {
        super.init();
        // 确保菜单不超出屏幕
        if (menuX + MENU_WIDTH > this.width) {
            menuX = this.width - MENU_WIDTH - 10;
        }
        if (menuY + MENU_HEIGHT > this.height) {
            menuY = this.height - MENU_HEIGHT - 10;
        }
        if (menuY < 10) {
            menuY = 10;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // 渲染半透明背景（点击菜单外区域关闭）
        g.fill(0, 0, this.width, this.height, 0x40000000);
        
        // 渲染菜单面板
        SciFiUIStyle.renderDarkPanel(g, menuX, menuY, MENU_WIDTH, MENU_HEIGHT);
        SciFiUIStyle.renderTechBorder(g, menuX, menuY, MENU_WIDTH, MENU_HEIGHT, SciFiUIStyle.C_BORDER_GOLD);
        
        // 标题
        String title = operatorName + " - 控制";
        SciFiUIStyle.renderCenteredGlowText(g, title, menuX + MENU_WIDTH / 2, menuY + 10, 
                SciFiUIStyle.C_TEXT_HIGHLIGHT, 0x60808000);
        
        // 分隔线
        SciFiUIStyle.renderDivider(g, menuX + 8, menuY + 22, MENU_WIDTH - 16, SciFiUIStyle.C_BORDER_GOLD);
        
        // 渲染选项按钮
        int startY = menuY + 30;
        int endIndex = Math.min(scrollOffset + VISIBLE_OPTIONS, options.length);
        
        for (int i = scrollOffset; i < endIndex; i++) {
            int displayIndex = i - scrollOffset;
            int buttonY = startY + displayIndex * (BUTTON_HEIGHT + BUTTON_GAP);
            boolean hovered = mouseX >= menuX + 8 && mouseX < menuX + MENU_WIDTH - 8
                           && mouseY >= buttonY && mouseY < buttonY + BUTTON_HEIGHT;
            
            // 按钮背景
            int bgColor = hovered ? 0xAA1A2A3A : 0x880A1525;
            g.fill(menuX + 8, buttonY, menuX + MENU_WIDTH - 8, buttonY + BUTTON_HEIGHT, bgColor);
            
            // 按钮边框
            int borderColor = hovered ? SciFiUIStyle.C_BORDER_GOLD : 0x4000D4FF;
            g.fill(menuX + 8, buttonY, menuX + MENU_WIDTH - 8, buttonY + 1, borderColor);
            g.fill(menuX + 8, buttonY + BUTTON_HEIGHT - 1, menuX + MENU_WIDTH - 8, buttonY + BUTTON_HEIGHT, 0x30000000);
            
            // 选项文字
            String option = options[i];
            int textWidth = this.font.width(option);
            int textX = menuX + MENU_WIDTH / 2 - textWidth / 2;
            int textY = buttonY + BUTTON_HEIGHT / 2 - 4;
            g.drawString(this.font, option, textX, textY, 
                    hovered ? 0xFFFFD700 : 0xFFCCCCCC, false);
            
            // 悬停高亮
            if (hovered) {
                g.fill(menuX + 9, buttonY + 1, menuX + MENU_WIDTH - 9, buttonY + BUTTON_HEIGHT - 1, 0x20FFD700);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 检查是否点击了选项
        int startY = menuY + 30;
        int endIndex = Math.min(scrollOffset + VISIBLE_OPTIONS, options.length);
        
        for (int i = scrollOffset; i < endIndex; i++) {
            int displayIndex = i - scrollOffset;
            int buttonY = startY + displayIndex * (BUTTON_HEIGHT + BUTTON_GAP);
            if (mouseX >= menuX + 8 && mouseX < menuX + MENU_WIDTH - 8
                && mouseY >= buttonY && mouseY < buttonY + BUTTON_HEIGHT) {
                
                // 执行对应的控制命令
                executeControl(i);
                this.onClose();
                return true;
            }
        }
        
        // 点击菜单外区域关闭
        this.onClose();
        return true;
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        // 鼠标滚轮滚动 - 支持垂直滚动
        if (options.length > VISIBLE_OPTIONS) {
            // deltaY > 0 表示向上滚动（滚轮向前）
            // deltaY < 0 表示向下滚动（滚轮向后）
            if (deltaY > 0 && scrollOffset > 0) {
                // 向上滚动
                scrollOffset--;
            } else if (deltaY < 0 && scrollOffset < options.length - VISIBLE_OPTIONS) {
                // 向下滚动
                scrollOffset++;
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    private void executeControl(int optionIndex) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        
        switch (optionIndex) {
            case 0 -> {
                // 切换视角
                OperatorControlPayload.send(operatorId, "switch_view");
                mc.player.displayClientMessage(Component.literal("§a已切换到 " + operatorName + " 的视角"), false);
            }
            case 1 -> {
                // 退出视角
                OperatorControlPayload.send(operatorId, "exit_view");
                mc.player.displayClientMessage(Component.literal("§a已退出干员视角"), false);
            }
            case 2 -> {
                // 传送到身边
                OperatorControlPayload.send(operatorId, "teleport_to_player");
                mc.player.displayClientMessage(Component.literal("§a已将 " + operatorName + " 传送到身边"), false);
            }
            case 3 -> {
                // 跟随模式
                OperatorControlPayload.send(operatorId, "follow");
                mc.player.displayClientMessage(Component.literal("§a" + operatorName + " 现在开始跟随你"), false);
            }
            case 4 -> {
                // 待机模式
                OperatorControlPayload.send(operatorId, "standby");
                mc.player.displayClientMessage(Component.literal("§a" + operatorName + " 进入待机状态"), false);
            }
            case 5 -> {
                // 干员退场 - 使用专用的退场包
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new DismissOperatorPacket(operatorId));
                mc.player.displayClientMessage(Component.literal("§a" + operatorName + " 正在退场..."), false);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
