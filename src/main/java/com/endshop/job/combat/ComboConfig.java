package com.endshop.job.combat;

import com.endshop.job.item.weapon.WeaponType;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 连击系统配置 - 支持按武器类型配置连击段数和各段参数
 */
public class ComboConfig {
    
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    
    // 通用设置
    public static ModConfigSpec.IntValue DEFAULT_MAX_COMBO;
    public static ModConfigSpec.IntValue COMBO_TIMEOUT;
    public static ModConfigSpec.DoubleValue HEAVY_ATTACK_STAGGER_AMOUNT;
    public static ModConfigSpec.DoubleValue HEAVY_ATTACK_ENERGY_RESTORE;
    
    // 按武器类型配置连击段数
    public static ModConfigSpec.IntValue SWORD_COMBO;          // 单手剑
    public static ModConfigSpec.IntValue GREAT_SWORD_COMBO;    // 双手剑
    public static ModConfigSpec.IntValue PISTOL_COMBO;         // 手铳
    public static ModConfigSpec.IntValue CASTING_UNIT_COMBO;   // 施术单元
    public static ModConfigSpec.IntValue SPEAR_COMBO;          // 长柄武器
    public static ModConfigSpec.IntValue PICKAXE_COMBO;        // 镐
    public static ModConfigSpec.IntValue AXE_COMBO;            // 斧
    public static ModConfigSpec.IntValue SHOVEL_COMBO;         // 锹
    public static ModConfigSpec.IntValue HOE_COMBO;            // 锄

    // 按武器类型配置攻击间隔（tick，每段之间的最小间隔）
    public static ModConfigSpec.IntValue SWORD_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue GREAT_SWORD_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue PISTOL_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue CASTING_UNIT_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue SPEAR_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue PICKAXE_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue AXE_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue SHOVEL_ATTACK_INTERVAL;
    public static ModConfigSpec.IntValue HOE_ATTACK_INTERVAL;

    // 重击击退力度
    public static ModConfigSpec.DoubleValue HEAVY_ATTACK_KNOCKBACK;
    
    public static final ModConfigSpec SPEC;
    
    static {
        BUILDER.comment("连击系统配置").push("combo");
        
        // 通用设置
        DEFAULT_MAX_COMBO = BUILDER.comment("默认最大连击段数（可被武器类型覆盖）")
                .defineInRange("defaultMaxCombo", 3, 2, 10);
        
        COMBO_TIMEOUT = BUILDER.comment("连击超时时间（tick，默认60=3秒）")
                .defineInRange("comboTimeout", 60, 20, 200);
        
        HEAVY_ATTACK_STAGGER_AMOUNT = BUILDER.comment("重击叠加失衡值")
                .defineInRange("heavyAttackStagger", 25.0, 0.0, 100.0);
        
        HEAVY_ATTACK_ENERGY_RESTORE = BUILDER.comment("重击恢复战术能量（格）")
                .defineInRange("heavyAttackEnergyRestore", 1.0, 0.0, 3.0);

        HEAVY_ATTACK_KNOCKBACK = BUILDER.comment("重击击退力度")
                .defineInRange("heavyAttackKnockback", 1.0, 0.0, 5.0);
        
        // 按武器类型配置连击段数
        BUILDER.comment("按武器类型配置连击段数").push("weapon_combo");
        
        SWORD_COMBO = BUILDER.comment("单手剑连击段数")
                .defineInRange("sword", 3, 2, 10);
        
        GREAT_SWORD_COMBO = BUILDER.comment("双手剑连击段数")
                .defineInRange("greatSword", 4, 2, 10);
        
        PISTOL_COMBO = BUILDER.comment("手铳连击段数")
                .defineInRange("pistol", 2, 2, 10);
        
        CASTING_UNIT_COMBO = BUILDER.comment("施术单元连击段数")
                .defineInRange("castingUnit", 3, 2, 10);
        
        SPEAR_COMBO = BUILDER.comment("长柄武器连击段数")
                .defineInRange("spear", 3, 2, 10);

        PICKAXE_COMBO = BUILDER.comment("镐连击段数")
                .defineInRange("pickaxe", 2, 2, 10);

        AXE_COMBO = BUILDER.comment("斧连击段数")
                .defineInRange("axe", 3, 2, 10);

        SHOVEL_COMBO = BUILDER.comment("锹连击段数")
                .defineInRange("shovel", 2, 2, 10);

        HOE_COMBO = BUILDER.comment("锄连击段数")
                .defineInRange("hoe", 2, 2, 10);
        
        BUILDER.pop(); // 结束 weapon_combo

        // 按武器类型配置攻击间隔
        BUILDER.comment("按武器类型配置攻击间隔（tick）").push("attack_interval");

        SWORD_ATTACK_INTERVAL = BUILDER.comment("单手剑攻击间隔")
                .defineInRange("sword", 10, 5, 30);
        GREAT_SWORD_ATTACK_INTERVAL = BUILDER.comment("双手剑攻击间隔")
                .defineInRange("greatSword", 15, 5, 40);
        PISTOL_ATTACK_INTERVAL = BUILDER.comment("手铳攻击间隔")
                .defineInRange("pistol", 8, 5, 30);
        CASTING_UNIT_ATTACK_INTERVAL = BUILDER.comment("施术单元攻击间隔")
                .defineInRange("castingUnit", 12, 5, 30);
        SPEAR_ATTACK_INTERVAL = BUILDER.comment("长柄武器攻击间隔")
                .defineInRange("spear", 12, 5, 30);
        PICKAXE_ATTACK_INTERVAL = BUILDER.comment("镐攻击间隔")
                .defineInRange("pickaxe", 14, 5, 30);
        AXE_ATTACK_INTERVAL = BUILDER.comment("斧攻击间隔")
                .defineInRange("axe", 12, 5, 30);
        SHOVEL_ATTACK_INTERVAL = BUILDER.comment("锹攻击间隔")
                .defineInRange("shovel", 10, 5, 30);
        HOE_ATTACK_INTERVAL = BUILDER.comment("锄攻击间隔")
                .defineInRange("hoe", 10, 5, 30);

        BUILDER.pop(); // 结束 attack_interval
        
        BUILDER.pop(); // 结束 combo
        
        SPEC = BUILDER.build();
    }
    
    /**
     * 获取指定武器类型的最大连击段数
     */
    public static int getMaxComboForWeapon(WeaponType weaponType) {
        // 如果配置未加载，返回默认值
        if (DEFAULT_MAX_COMBO == null || !isConfigLoaded()) {
            return 3; // 默认值
        }
        
        if (weaponType == null) {
            return DEFAULT_MAX_COMBO.get();
        }
        
        try {
            return switch (weaponType) {
                case SINGLE_SWORD -> SWORD_COMBO.get();
                case TWO_HANDED_SWORD -> GREAT_SWORD_COMBO.get();
                case PISTOL -> PISTOL_COMBO.get();
                case CASTING_UNIT -> CASTING_UNIT_COMBO.get();
                case POLEARM -> SPEAR_COMBO.get();
                case PICKAXE -> PICKAXE_COMBO.get();
                case AXE -> AXE_COMBO.get();
                case SHOVEL -> SHOVEL_COMBO.get();
                case HOE -> HOE_COMBO.get();
                default -> DEFAULT_MAX_COMBO.get();
            };
        } catch (IllegalStateException e) {
            // 配置未加载时返回默认值
            return 3;
        }
    }

    /**
     * 获取指定武器类型的攻击间隔（tick）
     */
    public static int getAttackIntervalForWeapon(WeaponType weaponType) {
        // 如果配置未加载，返回默认值
        if (!isConfigLoaded()) {
            return 10; // 默认值
        }
        
        if (weaponType == null) return 10;
        
        try {
            return switch (weaponType) {
                case SINGLE_SWORD -> SWORD_ATTACK_INTERVAL.get();
                case TWO_HANDED_SWORD -> GREAT_SWORD_ATTACK_INTERVAL.get();
                case PISTOL -> PISTOL_ATTACK_INTERVAL.get();
                case CASTING_UNIT -> CASTING_UNIT_ATTACK_INTERVAL.get();
                case POLEARM -> SPEAR_ATTACK_INTERVAL.get();
                case PICKAXE -> PICKAXE_ATTACK_INTERVAL.get();
                case AXE -> AXE_ATTACK_INTERVAL.get();
                case SHOVEL -> SHOVEL_ATTACK_INTERVAL.get();
                case HOE -> HOE_ATTACK_INTERVAL.get();
                default -> 10;
            };
        } catch (IllegalStateException e) {
            // 配置未加载时返回默认值
            return 10;
        }
    }
    
    /**
     * 检查配置是否已加载
     */
    private static boolean isConfigLoaded() {
        try {
            // 尝试访问一个配置值来检查是否已加载
            if (DEFAULT_MAX_COMBO != null) {
                DEFAULT_MAX_COMBO.get();
                return true;
            }
            return false;
        } catch (IllegalStateException e) {
            return false;
        }
    }
    
    /**
     * 获取指定连击段数的伤害倍率
     * @param comboCount 当前连击数（从1开始）
     * @param maxCombo 最大连击段数
     * @return 伤害倍率
     */
    public static float getDamageMultiplier(int comboCount, int maxCombo) {
        // 每段连击伤害递增
        float baseMultiplier = 0.8f;
        float increment = (1.5f - baseMultiplier) / Math.max(1, maxCombo - 1);
        return baseMultiplier + (increment * (comboCount - 1));
    }
}
