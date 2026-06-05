package com.endshop.job.equipment;

/**
 * 装备部位（对应终末地护甲/护手/配件/武器）
 */
public enum EquipmentSlotType {
    ARMOR("armor"),
    GAUNTLET("gauntlet"),
    ACCESSORY("accessory"),
    WEAPON("weapon");

    private final String id;

    EquipmentSlotType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public static EquipmentSlotType fromId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (EquipmentSlotType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
    }
}
