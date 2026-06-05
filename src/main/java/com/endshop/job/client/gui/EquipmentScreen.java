package com.endshop.job.client.gui;

import com.endshop.job.client.gui.scifi.SciFiButton;
import com.endshop.job.client.gui.scifi.SciFiUIStyle;
import com.endshop.job.data.EquipmentDataAttachment;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;

/**
 * 装备界面 - 管理护甲、护手和配件槽位
 * 使用科技感SciFi风格UI
 */
public class EquipmentScreen extends Screen {
    
    private final EquipmentDataAttachment.EquipmentData equipmentData;
    private final Player player;
    
    // 界面尺寸
    private static final int PANEL_WIDTH = 160;
    private static final int PANEL_HEIGHT = 180;
    private int leftPos;
    private int topPos;
    
    // 装备槽位按钮
    private EquipmentSlotWidget[] slotWidgets;
    
    private ItemStack carriedItemStack = ItemStack.EMPTY;
    
    public EquipmentScreen() {
        super(Component.translatable("gui.endshopattribute.equipment.title"));
        this.player = Minecraft.getInstance().player;
        this.equipmentData = EquipmentDataAttachment.getEquipmentData(player);
    }
    
    @Override
    protected void init() {
        super.init();
        
        // 计算居中位置
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;
        
        // 初始化槽位控件数组
        this.slotWidgets = new EquipmentSlotWidget[4];
        
        // 2x2网格布局参数
        int slotSize = 32;  // 减小以匹配装备贴图大小
        int slotGap = 12;
        int rowStartY = topPos + 45;
        int colStartX = leftPos + (PANEL_WIDTH - (slotSize * 2 + slotGap)) / 2;
        
        EquipmentDataAttachment.EquipmentSlot[] slots = {
            EquipmentDataAttachment.EquipmentSlot.ARMOR,
            EquipmentDataAttachment.EquipmentSlot.GAUNTLET,
            EquipmentDataAttachment.EquipmentSlot.ACCESSORY_1,
            EquipmentDataAttachment.EquipmentSlot.ACCESSORY_2
        };
        
        // 创建2x2网格的槽位控件
        for (int i = 0; i < 4; i++) {
            int row = i / 2;
            int col = i % 2;
            int slotX = colStartX + col * (slotSize + slotGap);
            int slotY = rowStartY + row * (slotSize + slotGap);
            
            final int slotIndex = i;
            final EquipmentDataAttachment.EquipmentSlot slot = slots[i];
            
            slotWidgets[i] = new EquipmentSlotWidget(
                slotX, slotY, slotSize, slot, this, slotIndex
            );
            addRenderableWidget(slotWidgets[i]);
        }
        
        // 关闭按钮 - 科技感按钮
        int buttonX = leftPos + (PANEL_WIDTH - 80) / 2;
        int buttonY = topPos + PANEL_HEIGHT - 35;
        
        addRenderableWidget(SciFiButton.create(buttonX, buttonY, 80, 20, 
                Component.translatable("gui.endshopattribute.equipment.close").getString(),
                btn -> onClose()));
    }
    
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // 渲染背景模糊
        this.renderBackground(g, mouseX, mouseY, partialTick);
        
        // ═══════════════════════════════════════════════════════════
        // 先渲染主面板背景
        // ═══════════════════════════════════════════════════════════
        SciFiUIStyle.renderDarkPanel(g, leftPos, topPos, PANEL_WIDTH, PANEL_HEIGHT);
        SciFiUIStyle.renderDecoBorder(g, leftPos, topPos, PANEL_WIDTH, PANEL_HEIGHT, SciFiUIStyle.C_BORDER_CYAN);
        
        // ═══════════════════════════════════════════════════════════
        // 渲染按钮和槽位
        // ═══════════════════════════════════════════════════════════
        for (EquipmentSlotWidget widget : slotWidgets) {
            widget.render(g, mouseX, mouseY, partialTick);
        }
        
        // 调用父类的渲染（按钮层）
        super.render(g, mouseX, mouseY, partialTick);
        
        // ═══════════════════════════════════════════════════════════
        // 最后渲染文字（确保在最上层，不被按钮覆盖）
        // ═══════════════════════════════════════════════════════════
        
        // 渲染标题 - 只渲染一次
        String titleStr = this.title.getString();
        SciFiUIStyle.renderCenteredGlowText(g, titleStr,
                leftPos + PANEL_WIDTH / 2, topPos + 15,
                SciFiUIStyle.C_TEXT_TITLE, SciFiUIStyle.C_BORDER_CYAN);
        
        // 渲染槽位标签 - 只渲染一次
        int slotSize = 32;
        int slotGap = 12;
        int rowStartY = topPos + 45;
        int colStartX = leftPos + (PANEL_WIDTH - (slotSize * 2 + slotGap)) / 2;
        
        EquipmentDataAttachment.EquipmentSlot[] slots = {
            EquipmentDataAttachment.EquipmentSlot.ARMOR,
            EquipmentDataAttachment.EquipmentSlot.GAUNTLET,
            EquipmentDataAttachment.EquipmentSlot.ACCESSORY_1,
            EquipmentDataAttachment.EquipmentSlot.ACCESSORY_2
        };
        
        for (int i = 0; i < 4; i++) {
            int row = i / 2;
            int col = i % 2;
            int slotX = colStartX + col * (slotSize + slotGap);
            int slotY = rowStartY + row * (slotSize + slotGap);
            
            String label = EquipmentEquipHelper.getSlotLabel(slots[i]);
            int labelColor = switch (i) {
                case 0 -> 0xFFFF6666;  // 护甲-红色
                case 1 -> 0xFF6666FF;  // 护手-蓝色
                default -> 0xFF66FF66; // 配件-绿色
            };
            // 只渲染一次，避免重影
            g.drawCenteredString(this.font, label, slotX + slotSize / 2, slotY - 8, labelColor);
        }
        
        // ═══════════════════════════════════════════════════════════
        // 渲染Tooltip
        // ═══════════════════════════════════════════════════════════
        for (EquipmentSlotWidget widget : slotWidgets) {
            widget.renderTooltip(g, mouseX, mouseY);
        }
    }
    
    void updateSlotDisplay(EquipmentDataAttachment.EquipmentSlot slot) {
        int index = slot.getIndex();
        if (index >= 0 && index < slotWidgets.length) {
            slotWidgets[index].updateDisplay();
        }
    }
    
    void toggleEquip(EquipmentDataAttachment.EquipmentSlot slot, ItemStack carriedItem) {
        String currentItemId = equipmentData.getEquippedItem(slot);
        
        if (!carriedItem.isEmpty()) {
            String itemId = BuiltInRegistries.ITEM.getKey(carriedItem.getItem()).toString();
            if (isValidForSlot(slot, carriedItem)) {
                equipmentData.setEquippedItem(slot, itemId);
                removeItemFromPlayer(carriedItem);
            }
        } else if (currentItemId != null && !currentItemId.isEmpty()) {
            try {
                ResourceLocation location = ResourceLocation.parse(currentItemId);
                var itemOpt = BuiltInRegistries.ITEM.getOptional(location);
                if (itemOpt.isPresent()) {
                    ItemStack itemStack = new ItemStack(itemOpt.get());
                    addItemToPlayer(itemStack);
                    equipmentData.unequipItem(slot);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        updateSlotDisplay(slot);
    }
    
    private boolean isValidForSlot(EquipmentDataAttachment.EquipmentSlot slot, ItemStack item) {
        String itemId = BuiltInRegistries.ITEM.getKey(item.getItem()).toString();
        return switch (slot) {
            case ARMOR -> itemId.contains("armor");
            case GAUNTLET -> itemId.contains("gauntlet") || itemId.contains("gloves");
            case ACCESSORY_1, ACCESSORY_2 -> 
                itemId.contains("accessory") || itemId.contains("beacon") || 
                itemId.contains("filter") || itemId.contains("stone") || itemId.contains("blade");
        };
    }
    
    private void removeItemFromPlayer(ItemStack itemToRemove) {
        if (player == null) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (ItemStack.isSameItemSameComponents(stack, itemToRemove)) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
                player.getInventory().setChanged();
                return;
            }
        }
    }
    
    private void addItemToPlayer(ItemStack itemToAdd) {
        if (player == null) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (ItemStack.isSameItemSameComponents(stack, itemToAdd) && stack.getCount() < stack.getMaxStackSize()) {
                stack.grow(1);
                player.getInventory().setChanged();
                return;
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).isEmpty()) {
                player.getInventory().setItem(i, itemToAdd.copy());
                player.getInventory().setChanged();
                return;
            }
        }
        player.drop(itemToAdd, false);
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
    
    /**
     * 装备槽位控件 - 科技感风格
     */
    private static class EquipmentSlotWidget extends net.minecraft.client.gui.components.Button {
        private final EquipmentDataAttachment.EquipmentSlot slot;
        private final EquipmentScreen screen;
        private final int index;
        private final int size;
        
        public EquipmentSlotWidget(int x, int y, int size, EquipmentDataAttachment.EquipmentSlot slot, 
                                   EquipmentScreen screen, int index) {
            super(x, y, size, size, Component.empty(), btn -> {}, DEFAULT_NARRATION);
            this.size = size;
            this.slot = slot;
            this.screen = screen;
            this.index = index;
        }
        
        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            boolean hovered = isHoveredOrFocused();
            
            // 槽位背景
            int bgColor = hovered ? 0xAA152035 : 0x880A1018;
            g.fill(getX(), getY(), getX() + size, getY() + size, bgColor);
            
            // 科技感边框
            int borderColor = hovered ? SciFiUIStyle.C_BORDER_GOLD : SciFiUIStyle.C_BORDER_CYAN;
            SciFiUIStyle.renderTechBorder(g, getX(), getY(), size, size, borderColor);
            
            // 获取当前装备的物品
            String itemId = screen.equipmentData.getEquippedItem(slot);
            ItemStack itemStack = ItemStack.EMPTY;
            
            if (itemId != null && !itemId.isEmpty()) {
                try {
                    ResourceLocation location = ResourceLocation.parse(itemId);
                    var itemOpt = BuiltInRegistries.ITEM.getOptional(location);
                    if (itemOpt.isPresent()) {
                        itemStack = new ItemStack(itemOpt.get());
                    }
                } catch (Exception e) {
                    // 忽略
                }
            }
            
            if (!itemStack.isEmpty()) {
                // 渲染物品图标 - 居中显示
                g.renderItem(itemStack, getX() + 8, getY() + 8);
                
                // 悬停高亮
                if (hovered) {
                    g.fill(getX() + 2, getY() + 2, getX() + size - 2, getY() + size - 2, 0x30FFD700);
                }
            } else {
                // 未装备时显示+号
                int plusColor = hovered ? SciFiUIStyle.C_BORDER_GOLD : 0xFF555555;
                g.drawCenteredString(screen.font, "+", getX() + size / 2, getY() + size / 2 - 4, plusColor);
                
                if (hovered) {
                    g.fill(getX() + 2, getY() + 2, getX() + size - 2, getY() + size - 2, 0x2000FF88);
                }
            }
        }
        
        @Override
        public void onClick(double mouseX, double mouseY) {
            ItemStack foundItem = findSuitableItemInInventory(slot);
            
            if (!foundItem.isEmpty()) {
                screen.toggleEquip(slot, foundItem);
            } else {
                screen.toggleEquip(slot, ItemStack.EMPTY);
            }
        }
        
        private ItemStack findSuitableItemInInventory(EquipmentDataAttachment.EquipmentSlot slot) {
            if (screen.player == null) return ItemStack.EMPTY;
            for (int i = 0; i < screen.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = screen.player.getInventory().getItem(i);
                if (!stack.isEmpty() && screen.isValidForSlot(slot, stack)) {
                    return stack;
                }
            }
            return ItemStack.EMPTY;
        }
        
        public void updateDisplay() {
            // 触发重绘
        }
        
        public void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
            if (isHovered()) {
                String itemId = screen.equipmentData.getEquippedItem(slot);
                if (itemId != null && !itemId.isEmpty()) {
                    try {
                        ResourceLocation location = ResourceLocation.parse(itemId);
                        var itemOpt = BuiltInRegistries.ITEM.getOptional(location);
                        if (itemOpt.isPresent()) {
                            ItemStack itemStack = new ItemStack(itemOpt.get());
                            g.renderTooltip(screen.font, itemStack, mouseX, mouseY);
                        }
                    } catch (Exception e) {
                        // 忽略
                    }
                }
            }
        }
    }
}
