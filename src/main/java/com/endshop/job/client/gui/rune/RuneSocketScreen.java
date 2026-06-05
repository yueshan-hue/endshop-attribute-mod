package com.endshop.job.client.gui.rune;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.rune.RuneType;
import com.endshop.job.affix.rune.RuneWord;
import com.endshop.job.affix.rune.RuneWordRegistry;
import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.item.weapon.WeaponItem;
import com.endshop.job.network.RuneSocketPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 符文镶嵌界面 - 用于镶嵌和提取符文
 */
public class RuneSocketScreen extends AbstractContainerScreen<RuneSocketMenu> {

    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "textures/gui/rune_socket.png");

    private int selectedSlot = -1;

    public RuneSocketScreen(RuneSocketMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 256;
        this.imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    /**
     * 从菜单容器获取当前武器
     */
    private ItemStack getWeaponFromMenu() {
        return this.menu.getSlot(RuneSocketMenu.SLOT_WEAPON).getItem();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int relX = (this.width - this.imageWidth) / 2;
        int relY = (this.height - this.imageHeight) / 2;

        // 绘制科幻风格背景
        SciFiUIStyle.renderPanel(graphics, relX, relY, imageWidth, imageHeight);

        // 绘制标题
        Component titleText = Component.translatable("gui.endshopattribute.rune_socket.title");
        SciFiUIStyle.renderGlowText(graphics, titleText.getString(),
                relX + imageWidth / 2 - font.width(titleText) / 2, relY + 10, SciFiUIStyle.C_TEXT_TITLE, 0xFF004444);

        // 从菜单获取武器数据（会自动同步服务端数据）
        ItemStack weaponStack = getWeaponFromMenu();

        // 如果有选中的武器，显示符文槽信息
        if (!weaponStack.isEmpty() && weaponStack.getItem() instanceof WeaponItem weapon) {
            int socketCount = weapon.getSocketCount();
            List<String> socketedRunes = WeaponItem.getSocketedRunes(weaponStack);

            // 绘制武器信息
            String weaponName = weaponStack.getHoverName().getString();
            graphics.drawString(this.font, weaponName, relX + 20, relY + 35, 0xFFFFFF, false);

            // 绘制符文槽
            int slotStartX = relX + 20;
            int slotStartY = relY + 55;

            for (int i = 0; i < socketCount; i++) {
                boolean hasRune = i < socketedRunes.size() && !socketedRunes.get(i).isEmpty();
                boolean isSelected = i == selectedSlot;

                // 槽位背景
                int slotColor = hasRune ? 0xFF006600 : (isSelected ? 0xFF666600 : 0xFF333333);
                graphics.fill(slotStartX + i * 30, slotStartY,
                        slotStartX + i * 30 + 25, slotStartY + 25, slotColor);

                // 槽位边框
                int borderColor = isSelected ? 0xFFFFAA00 : (hasRune ? 0xFF00FF88 : 0xFF555555);
                graphics.renderOutline(slotStartX + i * 30, slotStartY,
                        25, 25, borderColor);

                if (hasRune) {
                    String runeId = socketedRunes.get(i);
                    RuneType runeType = RuneType.fromCode(runeId);
                    if (runeType != null) {
                        String runeName = runeType.getDisplayName();
                        graphics.drawString(this.font, runeName.substring(0, Math.min(3, runeName.length())),
                                slotStartX + i * 30 + 3, slotStartY + 8, 0xFFFFFF, false);
                    }
                } else {
                    graphics.drawString(this.font, "+", slotStartX + i * 30 + 9, slotStartY + 8, 0x666666, false);
                }
            }

            // 检查符文之语激活状态
            List<RuneType> runes = new ArrayList<>();
            for (String runeId : socketedRunes) {
                RuneType type = RuneType.fromCode(runeId);
                if (type != null) {
                    runes.add(type);
                }
            }

            RuneWord matchedWord = RuneWordRegistry.getInstance().checkRuneWordMatch(runes, weaponStack);
            if (matchedWord != null) {
                String wordText = Component.translatable("rune.endshopattribute.word.matched", matchedWord.getName()).getString();
                graphics.drawString(this.font, "§6★ " + wordText, relX + 20, relY + 90, 0xFFD700, false);
            }

            // 符文之语列表
            int ry = relY + 110;
            graphics.drawString(this.font, "§b可激活符文之语：", relX + 20, ry, 0x88CCFF, false);
            ry += 14;
            var allWords = RuneWordRegistry.getInstance().getAll();
            for (RuneWord word : allWords) {
                if (ry > relY + imageHeight - 30) break;
                boolean matched = word.equals(matchedWord);
                String prefix = matched ? "§6★" : "§7☆";
                graphics.drawString(this.font, prefix + word.getName(), relX + 25, ry, matched ? 0xFFD700 : 0x888888, false);
                ry += 12;
            }
        } else {
            // 没有武器时的提示
            String hint = Component.translatable("gui.endshopattribute.rune_socket.hint").getString();
            graphics.drawString(this.font, hint, relX + 20, relY + 60, 0x888888, false);
        }

        // 操作提示
        graphics.drawString(this.font, "§7[左键] 镶嵌  [右键] 提取  [ESC] 关闭",
                relX + 20, relY + imageHeight - 20, 0x888888, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int relX = (int) mouseX - (this.width - this.imageWidth) / 2;
        int relY = (int) mouseY - (this.height - this.imageHeight) / 2;

        // 从菜单获取武器数据
        ItemStack weaponStack = getWeaponFromMenu();

        // 检查是否点击了符文槽
        if (!weaponStack.isEmpty()) {
            int slotStartX = 20;
            int slotStartY = 55;

            if (relY >= slotStartY && relY < slotStartY + 25) {
                for (int i = 0; i < 4; i++) {
                    if (relX >= slotStartX + i * 30 && relX < slotStartX + i * 30 + 25) {
                        selectedSlot = i;
                        handleSlotClick(i, button);
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void handleSlotClick(int slot, int button) {
        if (button == 0) {
            // 左键：镶嵌
            RuneSocketPayload.sendSocket(slot);
        } else if (button == 1) {
            // 右键：提取
            RuneSocketPayload.sendExtract(slot);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // 滚动切换选中槽位
        if (verticalAmount > 0) {
            selectedSlot = Math.max(0, selectedSlot - 1);
        } else if (verticalAmount < 0) {
            selectedSlot = Math.min(3, selectedSlot + 1);
        }
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        // 每次 tick 都检查是否需要刷新（服务端数据会同步到这里）
    }

    /**
     * 从服务端同步数据（由 RuneSocketSyncPayload 调用）
     */
    public void syncFromServer(int socketCount, List<String> socketedRunes) {
        this.selectedSlot = -1;
    }
}
