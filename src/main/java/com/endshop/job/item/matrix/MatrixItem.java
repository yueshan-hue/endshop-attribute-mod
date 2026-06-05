package com.endshop.job.item.matrix;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.*;

/**
 * 基质物品类 - 装备后增强干员属性
 */
public class MatrixItem extends Item {
    
    private final MatrixType matrixType;
    private final int tier;
    private final Map<String, Float> statBonuses;
    
    public MatrixItem(Properties properties, MatrixType matrixType, int tier, Map<String, Float> statBonuses) {
        super(properties.stacksTo(1));
        this.matrixType = matrixType;
        this.tier = tier;
        this.statBonuses = statBonuses != null ? statBonuses : new HashMap<>();
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(Component.translatable("item.endshopattribute.matrix.tooltip.type", matrixType.getName()));
        tooltipComponents.add(Component.translatable("item.endshopattribute.matrix.tooltip.tier", tier));
        
        // 显示属性加成
        for (Map.Entry<String, Float> entry : statBonuses.entrySet()) {
            String statName = getStatDisplayName(entry.getKey());
            float value = entry.getValue();
            if (value > 0) {
                tooltipComponents.add(Component.translatable("item.endshopattribute.matrix.tooltip.bonus", 
                        statName, String.format("+%%.1f", value)));
            }
        }
        
        // 显示套装效果
        if (matrixType.getSetBonus() != null) {
            tooltipComponents.add(Component.translatable("item.endshopattribute.matrix.tooltip.set_bonus", 
                    matrixType.getSetBonus()));
        }
    }
    
    private String getStatDisplayName(String statKey) {
        // 基础属性
        return switch (statKey) {
            // 基础属性
            case "agility" -> "敏捷提升";
            case "primary_ability" -> "主能力提升";
            case "strength" -> "力量提升";
            case "willpower" -> "意志提升";
            case "wisdom" -> "智识提升";
            
            // 附加属性
            case "attack" -> "攻击提升";
            case "crit_rate" -> "暴击率提升";
            case "scorching_damage" -> "灼热伤害提升";
            case "healing_efficiency" -> "治疗效率提升";
            case "health" -> "生命提升";
            case "cold_damage" -> "寒冷伤害提升";
            case "magic_damage" -> "法术伤害提升";
            case "nature_damage" -> "自然伤害提升";
            case "physical_damage" -> "物理伤害提升";
            case "source_stone_art" -> "源石技艺提升";
            case "electromagnetic_damage" -> "电磁伤害提升";
            case "ultimate_efficiency" -> "终结技充能效率提升";
            case "crit_damage" -> "暴击伤害";
            case "attack_speed" -> "攻击速度";
            case "move_speed" -> "移动速度";
            case "skill_damage" -> "技能伤害";
            case "healing" -> "治疗量";
            
            // 技能效果
            case "ruthless" -> "残暴";
            case "breakthrough" -> "进发";
            case "pursuit" -> "追袭";
            case "bone_cutting" -> "切骨";
            case "strong_attack" -> "强攻";
            case "medical" -> "医疗";
            case "benefit" -> "效益";
            case "enchantment" -> "附术";
            case "skill" -> "巧技";
            case "shatter" -> "粉碎";
            case "soaring" -> "昂扬";
            case "flow" -> "流转";
            case "suppress" -> "压制";
            case "nightfall" -> "夜幕";
            
            default -> statKey;
        };
    }
    
    /**
     * 获取基质类型
     */
    public MatrixType getMatrixType() {
        return matrixType;
    }
    
    /**
     * 获取基质等级
     */
    public int getTier() {
        return tier;
    }
    
    /**
     * 获取属性加成
     */
    public Map<String, Float> getStatBonuses() {
        return Collections.unmodifiableMap(statBonuses);
    }
    
    /**
     * 获取基质品质（用于显示颜色）
     */
    public int getQualityTier() {
        if (tier >= 5) return 4; // 橙色
        if (tier >= 3) return 3; // 紫色
        if (tier >= 2) return 2; // 蓝色
        return 1; // 绿色
    }
    
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
    
    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 0;
    }
}
