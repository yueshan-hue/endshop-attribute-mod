package com.endshop.job.config;

import com.endshop.job.EndshopJob;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 模组配置类
 */
public class ModConfig {
    
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    
    // 侵蚀效果开关
    public static final ModConfigSpec.BooleanValue ENABLE_EROSION;
    
    // 侵蚀流体开关
    public static final ModConfigSpec.BooleanValue ENABLE_EROSION_FLUID;
    
    // 侵蚀核心生成开关
    public static final ModConfigSpec.BooleanValue ENABLE_EROSION_CORE_SPAWN;
    
    // 侵蚀核心掉落物开关
    public static final ModConfigSpec.BooleanValue ENABLE_EROSION_CORE_DROP;
    
    // 侵蚀核心主要掉落物（物品ID）
    public static final ModConfigSpec.ConfigValue<String> EROSION_CORE_MAIN_DROP;
    
    // 侵蚀核心主要掉落物数量范围（最小-最大）
    public static final ModConfigSpec.IntValue EROSION_CORE_MAIN_DROP_MIN;
    public static final ModConfigSpec.IntValue EROSION_CORE_MAIN_DROP_MAX;
    
    // 经验值HUD显示开关（默认关闭）
    public static final ModConfigSpec.BooleanValue ENABLE_XP_HUD;
    
    // 体力HUD显示开关（默认开启）
    public static final ModConfigSpec.BooleanValue ENABLE_STAMINA_HUD;
    
    // 技能能量HUD显示开关（默认开启）
    public static final ModConfigSpec.BooleanValue ENABLE_SKILL_ENERGY_HUD;
    
    static {
        BUILDER.comment("终末地职业模组配置").push("general");
        
        BUILDER.comment("是否启用侵蚀效果系统").push("erosion");
        ENABLE_EROSION = BUILDER
                .comment("启用后，侵蚀效果和侵蚀流体会正常工作")
                .translation("config.endshopattribute.enable_erosion")
                .define("enable_erosion", true);
        
        ENABLE_EROSION_FLUID = BUILDER
                .comment("启用后，侵蚀流体会对进入的生物施加侵蚀效果")
                .translation("config.endshopattribute.enable_erosion_fluid")
                .define("enable_erosion_fluid", true);
        
        ENABLE_EROSION_CORE_SPAWN = BUILDER
                .comment("启用后，侵蚀核心会在侵蚀流体中自然生成")
                .translation("config.endshopattribute.enable_erosion_core_spawn")
                .define("enable_erosion_core_spawn", true);
        
        ENABLE_EROSION_CORE_DROP = BUILDER
                .comment("启用后，侵蚀核心死亡时会掉落物品")
                .translation("config.endshopattribute.enable_erosion_core_drop")
                .define("enable_erosion_core_drop", true);
        
        EROSION_CORE_MAIN_DROP = BUILDER
                .comment("侵蚀核心主要掉落物的物品ID（例如：minecraft:diamond, endshopattribute:erosion_core_item）")
                .translation("config.endshopattribute.erosion_core_main_drop")
                .define("erosion_core_main_drop", "endshopattribute:erosion_core_item");
        
        EROSION_CORE_MAIN_DROP_MIN = BUILDER
                .comment("主要掉落物最小数量")
                .translation("config.endshopattribute.erosion_core_main_drop_min")
                .defineInRange("erosion_core_main_drop_min", 0, 0, 64);
        
        EROSION_CORE_MAIN_DROP_MAX = BUILDER
                .comment("主要掉落物最大数量")
                .translation("config.endshopattribute.erosion_core_main_drop_max")
                .defineInRange("erosion_core_main_drop_max", 1, 0, 64);
        
        ENABLE_XP_HUD = BUILDER
                .comment("是否在屏幕左下角显示经验值HUD（默认关闭）")
                .translation("config.endshopattribute.enable_xp_hud")
                .define("enable_xp_hud", false);
        
        ENABLE_STAMINA_HUD = BUILDER
                .comment("是否在屏幕左下角显示体力HUD（默认开启）")
                .translation("config.endshopattribute.enable_stamina_hud")
                .define("enable_stamina_hud", true);
        
        ENABLE_SKILL_ENERGY_HUD = BUILDER
                .comment("是否在屏幕右下角显示技能能量HUD（默认开启）")
                .translation("config.endshopattribute.enable_skill_energy_hud")
                .define("enable_skill_energy_hud", true);
        
        BUILDER.pop();
        BUILDER.pop();
    }
    
    public static final ModConfigSpec SPEC = BUILDER.build();
}
