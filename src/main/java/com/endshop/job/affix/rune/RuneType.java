package com.endshop.job.affix.rune;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public enum RuneType {
    // 基础符文
    EL("el", "艾尔", ChatFormatting.WHITE, 0.5),
    TIR("tir", "提尔", ChatFormatting.WHITE, 0.5),
    SOL("sol", "索尔", ChatFormatting.YELLOW, 1.0),
    NEO("neo", "尼欧", ChatFormatting.AQUA, 1.5),
    
    // 高级符文
    ETH("eth", "埃斯", ChatFormatting.DARK_GREEN, 2.0),
    KAL("kal", "卡尔", ChatFormatting.DARK_AQUA, 2.0),
    RAL("ral", "拉尔", ChatFormatting.DARK_RED, 2.5),
    LUM("lum", "卢姆", ChatFormatting.GOLD, 2.5),
    
    // 传说符文
    PUL("pul", "普尔", ChatFormatting.DARK_PURPLE, 3.5),
    IST("ist", "伊斯特", ChatFormatting.LIGHT_PURPLE, 4.0),
    GUL("gul", "古尔", ChatFormatting.RED, 4.5),
    VEX("vex", "维克", ChatFormatting.DARK_BLUE, 5.0),
    
    // 混沌符文
    CHAO("chao", "混沌", ChatFormatting.DARK_GRAY, 6.0),
    VOID("void", "虚空", ChatFormatting.BLACK, 8.0);
    
    private final String code;
    private final String displayName;
    private final ChatFormatting color;
    private final double power;
    
    RuneType(String code, String displayName, ChatFormatting color, double power) {
        this.code = code;
        this.displayName = displayName;
        this.color = color;
        this.power = power;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public double getPower() {
        return power;
    }
    
    public Component getStyledName() {
        return Component.literal("[" + code.toUpperCase() + "]")
                .withStyle(Style.EMPTY.withColor(color).withBold(true));
    }
    
    public static RuneType fromCode(String code) {
        for (RuneType rune : values()) {
            if (rune.code.equalsIgnoreCase(code)) {
                return rune;
            }
        }
        return null;
    }
}
