package com.endshop.job.client.gui;

import com.endshop.job.data.EquipmentDataAttachment;
import net.minecraft.network.chat.Component;

/**
 * 装备界面辅助类
 */
public class EquipmentEquipHelper {
    
    /**
     * 获取槽位的中文名称
     */
    public static Component getSlotName(EquipmentDataAttachment.EquipmentSlot slot) {
        return switch (slot) {
            case ARMOR -> Component.translatable("gui.endshopattribute.equipment.armor");
            case GAUNTLET -> Component.translatable("gui.endshopattribute.equipment.gauntlet");
            case ACCESSORY_1 -> Component.translatable("gui.endshopattribute.equipment.accessory_1");
            case ACCESSORY_2 -> Component.translatable("gui.endshopattribute.equipment.accessory_2");
        };
    }
    
    /**
     * 获取槽位的显示标签
     */
    public static String getSlotLabel(EquipmentDataAttachment.EquipmentSlot slot) {
        return switch (slot) {
            case ARMOR -> "护甲";
            case GAUNTLET -> "护手";
            case ACCESSORY_1 -> "配件1";
            case ACCESSORY_2 -> "配件2";
        };
    }
}
