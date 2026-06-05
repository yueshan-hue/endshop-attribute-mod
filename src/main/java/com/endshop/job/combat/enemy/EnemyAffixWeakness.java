package com.endshop.job.combat.enemy;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.damagesource.DamageSource;

/**
 * 敌人词缀弱点系统
 * 某些词缀会被特定的攻击方式或物品克制
 */
public class EnemyAffixWeakness {
    
    /**
     * 检查攻击是否克制敌人的词缀
     * @return 伤害倍率（>1.0表示克制，<1.0表示抵抗）
     */
    public static float getWeaknessMultiplier(LivingEntity target, DamageSource source) {
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(target);
        
        if (enemyData.getRarity() == 0) {
            return 1.0f; // 普通敌人没有弱点
        }
        
        float multiplier = 1.0f;
        
        // 检查每个词缀的弱点
        for (String affix : enemyData.getAffixList()) {
            float affixMultiplier = checkAffixWeakness(target, affix, source);
            multiplier *= affixMultiplier;
        }
        
        return multiplier;
    }
    
    /**
     * 检查单个词缀的弱点
     */
    private static float checkAffixWeakness(LivingEntity target, String affixName, DamageSource source) {
        return switch (affixName.toUpperCase()) {
            case "INFERNO" -> checkInfernoWeakness(source);      // 地狱火弱点：水/冰
            case "STORM" -> checkStormWeakness(source);          // 风暴弱点：橡胶/绝缘
            case "FREEZING" -> checkFreezingWeakness(source);    // 冰冻弱点：火焰
            case "POISONOUS" -> checkPoisonousWeakness(source);  // 剧毒弱点：解毒剂
            case "VOID" -> checkVoidWeakness(source);            // 虚空弱点：光
            case "UNDEAD" -> checkUndeadWeakness(source);        // 不死弱点：神圣
            case "ARMORED" -> checkArmoredWeakness(source);      // 重甲弱点：穿透
            default -> 1.0f;
        };
    }
    
    /**
     * 地狱火弱点：水和冰系攻击造成2倍伤害
     */
    private static float checkInfernoWeakness(DamageSource source) {
        // 检查是否是 drowning（溺水）或 freeze（冻结）伤害
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING) ||
            source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)) {
            return 2.0f;
        }
        
        // 检查攻击者是否持有水瓶或冰系物品
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            if (mainHand.is(Items.WATER_BUCKET) ||
                mainHand.is(Items.SNOWBALL) ||
                mainHand.is(Items.POTION)) {
                
                var potionContents = mainHand.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                if (potionContents != null) {
                    var potion = potionContents.potion();
                    if (potion.isPresent()) {
                        // 检查是否是水瓶
                        String potionId = potion.get().unwrapKey()
                            .map(key -> key.location().toString())
                            .orElse("");
                        
                        if (potionId.contains("water")) {
                            return 1.5f;
                        }
                    }
                }
                
                return 1.3f; // 手持相关物品也有加成
            }
        }
        
        return 1.0f;
    }
    
    /**
     * 风暴弱点：无法被闪电伤害
     */
    private static float checkStormWeakness(DamageSource source) {
        // 闪电伤害免疫
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) {
            return 0.0f; // 完全免疫
        }
        
        return 1.0f;
    }
    
    /**
     * 冰冻弱点：火焰攻击造成2倍伤害
     */
    private static float checkFreezingWeakness(DamageSource source) {
        // 火焰伤害加倍
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            return 2.0f;
        }
        
        // 检查攻击者是否持有火焰物品
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            if (mainHand.is(Items.FLINT_AND_STEEL) ||
                mainHand.is(Items.FIRE_CHARGE) ||
                mainHand.is(Items.BLAZE_ROD)) {
                return 1.5f;
            }
        }
        
        return 1.0f;
    }
    
    /**
     * 剧毒弱点：牛奶和解毒剂有效
     */
    private static float checkPoisonousWeakness(DamageSource source) {
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            // 牛奶桶造成额外伤害
            if (mainHand.is(Items.MILK_BUCKET)) {
                return 1.8f;
            }
            
            // 解毒药水
            var potionContents = mainHand.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            if (potionContents != null) {
                var potion = potionContents.potion();
                if (potion.isPresent()) {
                    // 检查是否是治疗药水
                    String potionId = potion.get().unwrapKey()
                        .map(key -> key.location().toString())
                        .orElse("");
                    
                    if (potionId.contains("healing") || potionId.contains("strong_healing")) {
                        return 1.5f;
                    }
                }
            }
        }
        
        return 1.0f;
    }
    
    /**
     * 虚空弱点：光照伤害
     */
    private static float checkVoidWeakness(DamageSource source) {
        // 坠落伤害正常
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
            return 1.0f;
        }
        
        // 检查是否在阳光下（简化处理）
        if (source.getEntity() == null) {
            // 假设是环境伤害
            return 1.5f;
        }
        
        return 1.0f;
    }
    
    /**
     * 不死弱点：神圣伤害
     */
    private static float checkUndeadWeakness(DamageSource source) {
        // 检查是否是来自药水的伤害
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            var potionContents = mainHand.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            if (potionContents != null) {
                var potion = potionContents.potion();
                if (potion.isPresent()) {
                    String potionId = potion.get().unwrapKey()
                        .map(key -> key.location().toString())
                        .orElse("");
                    
                    // 伤害药水对不死生物造成2倍伤害
                    if (potionId.contains("harming") || potionId.contains("strong_harming")) {
                        return 2.0f;
                    }
                }
            }
        }
        
        return 1.0f;
    }
    
    /**
     * 重甲弱点：穿透攻击
     */
    private static float checkArmoredWeakness(DamageSource source) {
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            // 三叉戟、矛类武器有穿透效果
            if (mainHand.is(Items.TRIDENT)) {
                return 1.4f;
            }
            
            // 弩箭（特别是穿透附魔）
            if (mainHand.is(Items.CROSSBOW)) {
                return 1.3f;
            }
        }
        
        return 1.0f;
    }
    
    /**
     * 获取弱点提示文本
     */
    public static String getWeaknessHint(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "INFERNO" -> "§9弱点：水/冰系攻击";
            case "STORM" -> "§7免疫：闪电伤害";
            case "FREEZING" -> "§c弱点：火焰攻击";
            case "POISONOUS" -> "§f弱点：牛奶/解毒剂";
            case "VOID" -> "§e弱点：光照";
            case "UNDEAD" -> "§6弱点：神圣伤害";
            case "ARMORED" -> "§b弱点：穿透武器";
            default -> "";
        };
    }
}
