package com.endshop.job.item.weapon;

/**
 * 武器类型枚举
 */
public enum WeaponType {
    // 单手剑
    SINGLE_SWORD("单手剑", "single_sword"),
    
    // 双手剑
    TWO_HANDED_SWORD("双手剑", "two_handed_sword"),
    
    // 手铳（手枪）
    PISTOL("手铳", "pistol"),
    
    // 施术单元（法杖）
    CASTING_UNIT("施术单元", "casting_unit"),
    
    // 长柄武器
    POLEARM("长柄武器", "polearm"),

    // 可合成工具类
    PICKAXE("镐", "pickaxe"),
    AXE("斧", "axe"),
    SHOVEL("锹", "shovel"),
    HOE("锄", "hoe");
    
    private final String name;
    private final String id;
    
    WeaponType(String name, String id) {
        this.name = name;
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getId() {
        return id;
    }
    
    public String getTranslationKey() {
        return "weapon_type.endshopattribute." + id;
    }
}
