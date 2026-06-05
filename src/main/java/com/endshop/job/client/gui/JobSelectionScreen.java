package com.endshop.job.client.gui;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.OperatorListCache;
import com.endshop.job.client.gui.scifi.SciFiButton;
import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.data.ExperienceDataAttachment;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.network.SetJobPacket;
import com.endshop.job.network.SummonOperatorPacket;
import com.endshop.job.operators.OperatorProfileManager;
import com.endshop.job.profession.Profession;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 职业选择界面 - 使用PNG职业图标作为可点击按钮
 */
public class JobSelectionScreen extends Screen {

    // ── 布局常量 ──────────────────────────────────────────
    private static final int ICON_SIZE = 40;
    private static final int COLS    = 4;
    private static final int GAP     = 12;
    private static final int TITLE_H = 40;    // 增加标题区域高度
    private static final int FOOTER_H = 36;   // 增加底部区域高度,容纳按钮背景
    
    // 干员列表区域 - 紧凑布局
    private static final int OPERATOR_LIST_WIDTH = 56;  // 干员列表宽度（增加以容纳指挥按钮）
    private static final int OPERATOR_SLOT_SIZE = 32;   // 干员槽位大小（减小以适配面板高度）
    private static final int OPERATOR_GAP = 6;          // 干员槽位间距（减小）
    
    // 右侧属性面板
    private static final int INFO_PANEL_WIDTH = 90;     // 右侧属性面板宽度
    private static final int INFO_PANEL_GAP = 8;        // 与主面板的间距

    // 面板参数
    private int panelW, panelH, panelX, panelY;
    private final List<ProfessionCard> cards = new ArrayList<>();
    
    // 当前选中的干员（用于右侧面板展示）
    private String selectedOperatorId = null;

    public JobSelectionScreen() {
        super(Component.translatable("gui." + EndshopJob.MODID + ".job_selection.title"));
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();

        Profession[] profs = Profession.selectableValues();
        EndshopJob.LOGGER.info("[职业选择界面] 可选择的职业数量: {}", profs.length);
        
        int rows = (int) Math.ceil((double) profs.length / COLS);
        EndshopJob.LOGGER.info("[职业选择界面] 计算行数: {}", rows);

        // 计算面板位置（考虑左侧干员列表 + 右侧信息面板）
        panelW = COLS * ICON_SIZE + (COLS + 1) * GAP;
        panelH = TITLE_H + rows * (ICON_SIZE + GAP) + GAP + FOOTER_H;
        EndshopJob.LOGGER.info("[职业选择界面] 面板尺寸: width={}, height={}", panelW, panelH);
        
        // 面板居中（左: OPERATOR_LIST_WIDTH + GAP, 右: INFO_PANEL_GAP + INFO_PANEL_WIDTH）
        int totalWidth = OPERATOR_LIST_WIDTH + GAP + panelW + INFO_PANEL_GAP + INFO_PANEL_WIDTH;
        panelX = (this.width - totalWidth) / 2 + OPERATOR_LIST_WIDTH + GAP;
        panelY = (this.height - panelH) / 2;
        EndshopJob.LOGGER.info("[职业选择界面] 面板位置: x={}, y={}, 窗口尺寸: width={}, height={}", 
                panelX, panelY, this.width, this.height);

        for (int i = 0; i < profs.length; i++) {
            final Profession prof = profs[i];
            int col = i % COLS;
            int row = i / COLS;
            int cx  = panelX + GAP + col * (ICON_SIZE + GAP);
            int cy  = panelY + TITLE_H + row * (ICON_SIZE + GAP);

            cards.add(new ProfessionCard(prof, cx, cy));
        }

        // 清除职业按钮 - 右下
        int clearX = panelX + panelW - 70;
        int clearY = panelY + panelH - FOOTER_H + 8;
        this.addRenderableWidget(SciFiButton.create(clearX, clearY, 65, 20, 
                Component.translatable("gui." + EndshopJob.MODID + ".job_selection.clear").getString(),
                btn -> selectJob(Profession.NONE)));

        // 属性按钮 - 左下
        int attrX = panelX + 8;
        int attrY = panelY + panelH - FOOTER_H + 8;
        this.addRenderableWidget(SciFiButton.create(attrX, attrY, 60, 20, 
                Component.translatable("gui." + EndshopJob.MODID + ".attributes.button").getString(),
                btn -> {
                    this.onClose();
                    Minecraft.getInstance().setScreen(new AttributeScreen());
                }));

        // 干员概览按钮 - 中下
        int overviewX = panelX + (panelW - 70) / 2;
        int overviewY = panelY + panelH - FOOTER_H + 8;
        this.addRenderableWidget(SciFiButton.create(overviewX, overviewY, 70, 20, 
                Component.translatable("gui." + EndshopJob.MODID + ".operator_overview.button").getString(),
                btn -> {
                    this.onClose();
                    Minecraft.getInstance().setScreen(new OperatorOverviewScreen());
                }));
    }

    private void selectJob(Profession profession) {
        // 先更新客户端数据（立即显示）
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) {
            JobDataAttachment.setJob(player, profession);
        }
        
        // 再发送到服务端（同步到服务器）
        PacketDistributor.sendToServer(new SetJobPacket(profession.name()));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        // 调试日志：确认render方法被调用
        EndshopJob.LOGGER.debug("[职业选择界面] render方法被调用, panelX={}, panelY={}, panelW={}, panelH={}", 
                panelX, panelY, panelW, panelH);
        
        // 先渲染Minecraft背景（模糊效果）
        this.renderBackground(g, mx, my, pt);

        // ═══════════════════════════════════════════════════════════════
        // 渲染主面板 - 科技感风格
        // ═══════════════════════════════════════════════════════════════
        SciFiUIStyle.renderDarkPanel(g, panelX, panelY, panelW, panelH);
        SciFiUIStyle.renderDecoBorder(g, panelX, panelY, panelW, panelH, SciFiUIStyle.C_BORDER_CYAN);
        
        // 绘制内容区与按钮区的分隔线
        int lineY = panelY + panelH - FOOTER_H;
        SciFiUIStyle.renderDivider(g, panelX + 10, lineY, panelW - 20, SciFiUIStyle.C_BORDER_CYAN);
        
        // 渲染按钮层
        super.render(g, mx, my, pt);

        // 渲染职业卡片（贴图作为按钮）
        for (ProfessionCard card : cards) {
            renderJobCard(g, card, mx, my);
        }

        // 渲染干员列表
        renderOperatorList(g, mx, my);
        
        // 渲染右侧属性信息面板
        renderInfoPanel(g, mx, my);
        
        // 渲染标题 - 带发光效果
        String titleStr = this.title.getString();
        SciFiUIStyle.renderCenteredGlowText(g, titleStr,
                this.width / 2, panelY + 14, 
                SciFiUIStyle.C_TEXT_TITLE, 0x8000A0B0);
    }

    /** 渲染单个职业卡片 - 科技感风格 */
    private void renderJobCard(GuiGraphics g, ProfessionCard card, int mx, int my) {
        boolean hovered = mx >= card.x && mx < card.x + ICON_SIZE
                       && my >= card.y && my < card.y + ICON_SIZE;

        // 绘制职业图标背景
        int bgColor = hovered ? 0xAA1A2A3A : 0x88152028;
        g.fill(card.x, card.y, card.x + ICON_SIZE, card.y + ICON_SIZE, bgColor);
        
        // 绘制职业图标（PNG）
        ResourceLocation iconLocation = getJobIconLocation(card.profession);
        renderIcon(g, iconLocation, card.x + 2, card.y + 2, ICON_SIZE - 4, ICON_SIZE - 4);
        
        // 科技感边框
        int borderColor = hovered ? SciFiUIStyle.C_BORDER_GOLD : SciFiUIStyle.C_BORDER_CYAN;
        SciFiUIStyle.renderTechBorder(g, card.x, card.y, ICON_SIZE, ICON_SIZE, borderColor);

        // 悬停效果：发光背景
        if (hovered) {
            // 半透明发光层
            g.fill(card.x + 2, card.y + 2, card.x + ICON_SIZE - 2, card.y + ICON_SIZE - 2, 0x30FFFFFF);
        }

        // 职业中文名（彩色）- 使用drawString避免阴影模糊
        String profName = card.profession.getDisplayName();
        int profWidth = this.font.width(profName);
        g.drawString(this.font, profName,
                card.x + ICON_SIZE / 2 - profWidth / 2, card.y + ICON_SIZE + 6, getTextColor(card.profession), false);
    }

    /** 渲染图标 - 使用GuiGraphics内置方法 */
    private void renderIcon(GuiGraphics g, ResourceLocation texture, int x, int y, int width, int height) {
        g.blit(texture, x, y, 0, 0, width, height, width, height);
    }

    /** 获取职业图标的ResourceLocation */
    private ResourceLocation getJobIconLocation(Profession profession) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/gui/jobs/" + profession.name().toLowerCase() + ".png");
    }

    /** 根据职业返回文本颜色（明日方舟八大职业） */
    private int getTextColor(Profession p) {
        return switch (p) {
            case VANGUARD   -> 0xFF55FF55;  // 先锋 - 绿色
            case GUARD      -> 0xFFFF5555;  // 近卫 - 红色
            case DEFENDER   -> 0xFFFFFF55;  // 重装 - 黄色
            case SNIPER     -> 0xFF55FFFF;  // 狙击 - 青色
            case SPECIALIST -> 0xFFAA55FF;  // 特种 - 紫色
            case MEDIC      -> 0xFFFFFFFF;  // 医疗 - 白色
            case CASTER     -> 0xFF5555FF;  // 术师 - 蓝色
            case SUPPORTER  -> 0xFFAAAAAA;  // 辅助 - 灰色
            default         -> 0xFFFFFFFF;  // 默认白色
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 检查是否点击了职业图标
        for (ProfessionCard card : cards) {
            if (mouseX >= card.x && mouseX < card.x + ICON_SIZE
                && mouseY >= card.y && mouseY < card.y + ICON_SIZE) {
                selectJob(card.profession);
                return true;
            }
        }
        
        // 检查是否点击了干员列表的槽位（包括+号和已召唤干员）
        if (handleOperatorListClick(mouseX, mouseY)) {
            return true;
        }
        
        // 检查是否点击了右侧信息面板（点击面板打开详情）
        if (selectedOperatorId != null) {
            int infoX = panelX + panelW + INFO_PANEL_GAP;
            int infoY = panelY;
            if (mouseX >= infoX && mouseX < infoX + INFO_PANEL_WIDTH
                && mouseY >= infoY && mouseY < infoY + panelH) {
                // 打开干员详情页
                this.minecraft.setScreen(new OperatorDetailScreen(selectedOperatorId));
                return true;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    /**
     * 渲染干员列表（左侧）
     */
    private void renderOperatorList(GuiGraphics g, int mx, int my) {
        int listX = 40;
        int listY = panelY;
        int listH = panelH;
        
        // 绘制背景 - 科技感深色
        SciFiUIStyle.renderDarkPanel(g, listX, listY, OPERATOR_LIST_WIDTH, listH);
        SciFiUIStyle.renderTechBorder(g, listX, listY, OPERATOR_LIST_WIDTH, listH, SciFiUIStyle.C_BORDER_CYAN);
        
        // 标题 - 发光效果
        SciFiUIStyle.renderCenteredGlowText(g, "干员", listX + OPERATOR_LIST_WIDTH / 2, listY + 10, 
                SciFiUIStyle.C_TEXT_TITLE, 0x6000A0B0);
        
        // 分隔线
        SciFiUIStyle.renderDivider(g, listX + 6, listY + 22, OPERATOR_LIST_WIDTH - 12, SciFiUIStyle.C_BORDER_CYAN);
        
        // 渲染干员槽位
        List<String> operatorIds = OperatorListCache.getOperatorIds();
        int slotStartY = listY + 28;  // 减小起始位置，更紧凑
        
        for (int i = 0; i < OperatorListCache.getMaxOperators(); i++) {
            int slotY = slotStartY + i * (OPERATOR_SLOT_SIZE + OPERATOR_GAP);
            
            if (i < operatorIds.size()) {
                String operatorId = operatorIds.get(i);
                renderOperatorSlot(g, operatorId, listX, slotY, mx, my, false);
            } else {
                renderOperatorSlot(g, null, listX, slotY, mx, my, true);
            }
        }
        
        // 底部显示数量
        String countText = operatorIds.size() + "/" + OperatorListCache.getMaxOperators();
        int countWidth = this.font.width(countText);
        g.drawString(this.font, countText, listX + OPERATOR_LIST_WIDTH / 2 - countWidth / 2, 
                listY + listH - 16, SciFiUIStyle.C_TEXT_GRAY, false);
    }
    
    /**
     * 渲染单个干员槽位 - 科技感风格
     */
    private void renderOperatorSlot(GuiGraphics g, String operatorId, int listX, int slotY, 
                                     int mx, int my, boolean isEmpty) {
        int slotX = listX + 8;
        int slotSize = OPERATOR_SLOT_SIZE - 16;
        
        boolean slotHovered = mx >= slotX && mx < slotX + slotSize
                       && my >= slotY && my < slotY + slotSize;
        
        // 背景
        int bgColor = slotHovered ? 0xAA152035 : 0x880A1018;
        g.fill(slotX, slotY, slotX + slotSize, slotY + slotSize, bgColor);
        
        // 边框
        int borderColor = slotHovered ? SciFiUIStyle.C_BORDER_GOLD : SciFiUIStyle.C_BORDER_CYAN;
        SciFiUIStyle.renderTechBorder(g, slotX, slotY, slotSize, slotSize, borderColor);
        
        if (isEmpty) {
            int plusColor = OperatorListCache.isFull() ? 0xFF555555 : SciFiUIStyle.C_BORDER_CYAN;
            g.drawString(this.font, "+", slotX + slotSize / 2 - 1, slotY + slotSize / 2 - 4, plusColor, false);
            
            if (slotHovered && !OperatorListCache.isFull()) {
                g.fill(slotX + 2, slotY + 2, slotX + slotSize - 2, slotY + slotSize - 2, 0x2000FF88);
            }
        } else {
            ResourceLocation avatarLocation = getOperatorAvatarLocation(operatorId);
            renderOperatorAvatar(g, avatarLocation, slotX, slotY, slotSize);
            
            if (slotHovered) {
                g.fill(slotX + 2, slotY + 2, slotX + slotSize - 2, slotY + slotSize - 2, 0x30FFD700);
            }
            
            // 渲染指挥按钮（右侧红框位置）
            renderCommandButton(g, operatorId, listX, slotY, slotSize, mx, my);
        }
    }
    
    /**
     * 渲染指挥按钮
     */
    private void renderCommandButton(GuiGraphics g, String operatorId, int listX, int slotY, 
                                      int slotSize, int mx, int my) {
        int buttonX = listX + slotSize + 6;  // 头像右侧留6像素间距，向右移动4像素
        int buttonY = slotY + 2;
        int buttonSize = slotSize - 4;
            
        boolean hovered = mx >= buttonX && mx < buttonX + buttonSize
                       && my >= buttonY && my < buttonY + buttonSize;
            
        // 按钮背景
        int bgColor = hovered ? 0xCC331122 : 0x88220011;
        g.fill(buttonX, buttonY, buttonX + buttonSize, buttonY + buttonSize, bgColor);
            
        // 按钮边框
        int borderColor = hovered ? SciFiUIStyle.C_BORDER_GOLD : 0xFF884444;
        SciFiUIStyle.renderTechBorder(g, buttonX, buttonY, buttonSize, buttonSize, borderColor);
            
        // 绘制指挥图标（小旗帜）- 居中
        String icon = "";
        int iconWidth = this.font.width(icon);
        g.drawString(this.font, icon, 
                    buttonX + buttonSize / 2 - iconWidth / 2, 
                    buttonY + buttonSize / 2 - 4, 
                    hovered ? 0xFFFFAA44 : 0xFFAA8866, false);
            
        // 悬浮提示
        if (hovered) {
            g.fill(buttonX + 1, buttonY + 1, buttonX + buttonSize - 1, buttonY + buttonSize - 1, 0x30FF6644);
        }
    }
    
    /**
     * 获取干员名称缩写（保留备用）
     */
    private String getOperatorShortName(String operatorId) {
        return switch (operatorId) {
            case "yvon" -> "冯";
            case "perica" -> "佩";
            case "surtr" -> "史";
            case "gerpeita" -> "洁";
            case "rosie" -> "茜";
            case "admin_b" -> "B";
            case "chen_qianyu" -> "千";
            case "bieli" -> "礼";
            case "etera" -> "埃";
            case "zhuang_fangyi" -> "庄";
            case "tangtang" -> "汤";
            case "qiuli" -> "栗";
            case "admin_a" -> "A";
            case "yingshi" -> "萤";
            case "saixi" -> "希";
            case "junwei" -> "卫";
            case "aidera" -> "黛";
            default -> "?";
        };
    }
    
    /**
     * 获取干员头像的ResourceLocation
     */
    private ResourceLocation getOperatorAvatarLocation(String operatorId) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
                "textures/gui/operators/" + operatorId + ".png");
    }
    
    /**
     * 渲染干员头像
     */
    private void renderOperatorAvatar(GuiGraphics g, ResourceLocation texture, int x, int y, int size) {
        try {
            // 使用blit渲染头像图片
            g.blit(texture, x, y, 0, 0, size, size, size, size);
        } catch (Exception e) {
            // 如果头像加载失败，显示名称缩写作为后备
            String shortName = getOperatorShortName(texture.getPath().split("/")[2].replace(".png", ""));
            g.drawString(this.font, shortName, x + size / 2 - 4, y + size / 2 - 4, 0xFFFFCC44, false);
        }
    }
    
    /**
     * 处理干员列表点击
     */
    private boolean handleOperatorListClick(double mouseX, double mouseY) {
        // 与renderOperatorList保持一致
        int listX = 40;
        int slotStartY = panelY + 28;  // 与渲染位置保持一致
        
        List<String> operatorIds = OperatorListCache.getOperatorIds();
        
        for (int i = 0; i < OperatorListCache.getMaxOperators(); i++) {
            int slotY = slotStartY + i * (OPERATOR_SLOT_SIZE + OPERATOR_GAP);
            int slotX = listX + 8;
            int slotSize = OPERATOR_SLOT_SIZE - 16;
            
            // 检查是否点击了干员头像
            if (mouseX >= slotX && mouseX < slotX + slotSize
                && mouseY >= slotY && mouseY < slotY + slotSize) {
                
                if (i < operatorIds.size()) {
                    // 点击已召唤干员：切换选中，在右侧显示属性
                    String opId = operatorIds.get(i);
                    selectedOperatorId = opId.equals(selectedOperatorId) ? null : opId;
                    return true;
                } else if (!OperatorListCache.isFull()) {
                    // 点击空槽位：弹出干员选择界面
                    showOperatorSelectionDialog();
                    return true;
                }
            }
            
            // 检查是否点击了指挥按钮
            if (i < operatorIds.size()) {
                int buttonX = listX + slotSize + 6;  // 与renderCommandButton保持一致，向右移动4像素
                int buttonY = slotY + 2;
                int buttonSize = slotSize - 4;
                
                if (mouseX >= buttonX && mouseX < buttonX + buttonSize
                    && mouseY >= buttonY && mouseY < buttonY + buttonSize) {
                    
                    // 点击指挥按钮：打开指挥菜单
                    String opId = operatorIds.get(i);
                    showOperatorCommandMenu(opId);
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * 渲染右侧属性信息面板 - 科技感风格
     */
    private void renderInfoPanel(GuiGraphics g, int mx, int my) {
        int infoX = panelX + panelW + INFO_PANEL_GAP;
        int infoY = panelY;
        int infoH = panelH;
        int infoW = INFO_PANEL_WIDTH;
        
        // 面板背景
        SciFiUIStyle.renderDarkPanel(g, infoX, infoY, infoW, infoH);
        SciFiUIStyle.renderTechBorder(g, infoX, infoY, infoW, infoH, SciFiUIStyle.C_BORDER_PURPLE);
        
        // 标题
        SciFiUIStyle.renderCenteredGlowText(g, "信息", infoX + infoW / 2, infoY + 10, 
                SciFiUIStyle.C_TEXT_HIGHLIGHT, 0x60808000);
        SciFiUIStyle.renderDivider(g, infoX + 6, infoY + 22, infoW - 12, SciFiUIStyle.C_BORDER_PURPLE);
        
        int cy = infoY + 30;
        
        if (selectedOperatorId != null) {
            // ── 显示选中干员的档案信息 ──
            int avatarSize = infoW - 16;
            int avatarX = infoX + 8;
            renderOperatorAvatar(g, getOperatorAvatarLocation(selectedOperatorId), avatarX, cy, avatarSize);
            cy += avatarSize + 6;
            
            // 角色名
            String name = OperatorProfileManager.getOperatorName(selectedOperatorId);
            SciFiUIStyle.renderCenteredGlowText(g, name, infoX + infoW / 2, cy, 
                    SciFiUIStyle.C_TEXT_HIGHLIGHT, 0x60808000);
            cy += 14;
            
            // 分隔线
            SciFiUIStyle.renderDottedDivider(g, infoX + 6, cy, infoW - 12, SciFiUIStyle.C_BORDER_PURPLE);
            cy += 8;
            
            // 从档案读取 stats
            JsonObject profile = OperatorProfileManager.getProfile(selectedOperatorId);
            if (profile != null && profile.has("stats")) {
                JsonObject stats = profile.getAsJsonObject("stats");
                int hp  = stats.has("base_health")  ? stats.get("base_health").getAsInt()  : 0;
                int atk = stats.has("base_attack")  ? stats.get("base_attack").getAsInt()  : 0;
                int def = stats.has("base_defense") ? stats.get("base_defense").getAsInt() : 0;
                
                cy = renderInfoRow(g, infoX, cy, infoW, "❤", String.valueOf(hp),  SciFiUIStyle.C_BAR_HP);
                cy = renderInfoRow(g, infoX, cy, infoW, "⚔", String.valueOf(atk), SciFiUIStyle.C_BAR_EXP);
                cy = renderInfoRow(g, infoX, cy, infoW, "🛡", String.valueOf(def), SciFiUIStyle.C_BORDER_CYAN);
            }
            
            // 职业
            cy += 6;
            String prof = OperatorProfileManager.getOperatorProfession(selectedOperatorId);
            if (!"UNKNOWN".equals(prof)) {
                g.drawCenteredString(this.font, "[" + prof + "]", infoX + infoW / 2, cy, SciFiUIStyle.getProfessionColor(prof));
                cy += 12;
            }
            
            // 提示
            cy += 6;
            renderSmallText(g, infoX, cy, infoW, "点击查看", SciFiUIStyle.C_TEXT_GRAY);
            
        } else {
            // ── 显示玩家自身信息 ──
            var player = Minecraft.getInstance().player;
            if (player != null) {
                String playerName = player.getName().getString();
                if (this.font.width(playerName) > infoW - 10) {
                    playerName = this.font.plainSubstrByWidth(playerName, infoW - 10) + "..";
                }
                SciFiUIStyle.renderCenteredGlowText(g, playerName, infoX + infoW / 2, cy, 
                        SciFiUIStyle.C_TEXT_HIGHLIGHT, 0x60808000);
                cy += 16;
                
                // 分隔线
                SciFiUIStyle.renderDottedDivider(g, infoX + 6, cy, infoW - 12, SciFiUIStyle.C_BORDER_PURPLE);
                cy += 8;
                
                // 等级
                int level = ExperienceDataAttachment.getLevel(player);
                int currentXP = ExperienceDataAttachment.getCurrentXP(player);
                int requiredXP = ExperienceDataAttachment.getRequiredXP(player);
                float progress = ExperienceDataAttachment.getProgress(player);
                
                String levelText = "Lv." + level;
                g.drawCenteredString(this.font, levelText, infoX + infoW / 2, cy, SciFiUIStyle.C_TEXT_HIGHLIGHT);
                cy += 12;
                
                // 经验值
                String xpText = currentXP + " / " + requiredXP;
                g.drawCenteredString(this.font, xpText, infoX + infoW / 2, cy, SciFiUIStyle.C_TEXT_GRAY);
                cy += 8;
                
                // 经验条
                int barW = infoW - 16;
                int barX = infoX + 8;
                SciFiUIStyle.renderGlowBar(g, barX, cy, barW, 5, progress * 100, SciFiUIStyle.C_BAR_EXP);
                cy += 10;
                
                // 分隔线
                SciFiUIStyle.renderDottedDivider(g, infoX + 6, cy, infoW - 12, SciFiUIStyle.C_BORDER_PURPLE);
                cy += 8;
                
                // 生命值
                float hp = player.getHealth();
                float maxHp = player.getMaxHealth();
                cy = renderInfoRow(g, infoX, cy, infoW, "❤", String.format("%.0f/%.0f", hp, maxHp), SciFiUIStyle.C_BAR_HP);
                
                // 血条
                int hpBarW = infoW - 16;
                int hpBarX = infoX + 8;
                SciFiUIStyle.renderGlowBar(g, hpBarX, cy, hpBarW, 5, (hp / maxHp) * 100, 0xFFFF4444);
                cy += 10;
                
                // 攻击力
                double atk = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                cy = renderInfoRow(g, infoX, cy, infoW, "⚔", String.format("%.1f", atk), SciFiUIStyle.C_BAR_EXP);
                
                // 职业
                cy += 4;
                com.endshop.job.profession.Profession job = JobDataAttachment.getJob(player);
                if (job != com.endshop.job.profession.Profession.NONE) {
                    String jobText = "[" + job.getDisplayName() + "]";
                    int jobWidth = this.font.width(jobText);
                    g.drawString(this.font, jobText,
                            infoX + infoW / 2 - jobWidth / 2, cy, SciFiUIStyle.getProfessionColor(job.name()), false);
                }
            }
        }
    }
    
    /**
     * 渲染一行信息：图标 + 数值，返回下一行的 Y
     */
    private int renderInfoRow(GuiGraphics g, int panelX, int y, int panelW, String icon, String value, int valueColor) {
        int cx = panelX + 8;
        g.drawString(this.font, icon, cx, y, 0xFFFFFFFF);
        // 数值右对齐
        int vw = this.font.width(value);
        g.drawString(this.font, value, panelX + panelW - 8 - vw, y, valueColor);
        return y + 12;
    }
    
    /**
     * 居中绘制小号提示文字
     */
    private void renderSmallText(GuiGraphics g, int panelX, int y, int panelW, String text, int color) {
        g.drawCenteredString(this.font, text, panelX + panelW / 2, y, color);
    }
    
    /**
     * 显示干员选择对话框
     */
    private void showOperatorSelectionDialog() {
        // 打开干员选择界面
        this.minecraft.setScreen(new OperatorSelectionScreen(this));
    }
    
    /**
     * 显示干员指挥菜单
     */
    private void showOperatorCommandMenu(String operatorId) {
        // 获取干员中文名
        String operatorName = OperatorProfileManager.getOperatorName(operatorId);
        if (operatorName == null || operatorName.isEmpty()) {
            operatorName = operatorId;
        }
        
        // 打开控制菜单界面
        this.minecraft.setScreen(new OperatorControlMenuScreen(operatorId, operatorName, 
                this.width / 2, this.height / 2));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private record ProfessionCard(Profession profession, int x, int y) {}
}
