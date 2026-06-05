package com.endshop.job.item.gem;

/**
 * 宝石稀有度
 */
public enum GemRarity {
    COMMON("普通", "§7"),
    UNCOMMON("不凡", "§a"),
    RARE("稀有", "§9"),
    LEGENDARY("传说", "§6");

    private final String displayName;
    private final String colorCode;

    GemRarity(String displayName, String colorCode) {
        this.displayName = displayName;
        this.colorCode = colorCode;
    }

    public String getDisplayName() { return colorCode + displayName; }
    public String getColorCode() { return colorCode; }

    /** 每个稀有度允许的最大宝石槽数（在装备上的限制） */
    public int getMaxSocketBonus() {
        return switch (this) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 2;
            case LEGENDARY -> 3;
        };
    }
}
