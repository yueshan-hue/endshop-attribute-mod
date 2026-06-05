package com.endshop.job.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 词缀精华物品
 * 玩家可以装备这些词缀来获得类似敌人的能力
 */
public class AffixEssenceItem extends Item {
    
    private final String affixName;
    private final AffixTier tier;
    
    public AffixEssenceItem(Properties properties, String affixName, AffixTier tier) {
        super(properties);
        this.affixName = affixName;
        this.tier = tier;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 显示词缀名称
        String translationKey = "enemy.affix." + affixName.toLowerCase();
        String translatedName = Component.translatable(translationKey).getString();
        
        tooltip.add(Component.literal("§6§l词缀精华: " + translatedName));
        tooltip.add(Component.literal(""));
        
        // 显示等级
        String tierText = switch (tier) {
            case COMMON -> "§f普通";
            case UNCOMMON -> "§a优秀";
            case RARE -> "§b稀有";
            case EPIC -> "§d史诗";
            case LEGENDARY -> "§6传说";
        };
        tooltip.add(Component.literal("§7等级: " + tierText));
        tooltip.add(Component.literal(""));
        
        // 显示效果描述
        tooltip.add(Component.literal("§7效果:"));
        addEffectDescription(tooltip);
        
        tooltip.add(Component.literal(""));
        tooltip.add(Component.literal("§e右键点击空气以装备"));
        tooltip.add(Component.literal("§7装备后获得该词缀的能力"));
        tooltip.add(Component.literal(""));
        tooltip.add(Component.literal("§eShift+右键点击以卸下"));
    }
    
    /**
     * 添加效果描述
     */
    private void addEffectDescription(List<Component> tooltip) {
        switch (affixName.toUpperCase()) {
            case "BERSERKER" -> {
                tooltip.add(Component.literal("  §c+30% 攻击力"));
                tooltip.add(Component.literal("  §7适合近战职业"));
            }
            case "SWIFT" -> {
                tooltip.add(Component.literal("  §b+35% 移动速度"));
                tooltip.add(Component.literal("  §7适合探索和逃跑"));
            }
            case "TANK" -> {
                tooltip.add(Component.literal("  §8+40% 最大生命值"));
                tooltip.add(Component.literal("  §7提高生存能力"));
            }
            case "PRECISION" -> {
                tooltip.add(Component.literal("  §a+20% 攻击速度"));
                tooltip.add(Component.literal("  §7提升输出频率"));
            }
            case "VAMPIRE" -> {
                tooltip.add(Component.literal("  §4+15% 吸血效果"));
                tooltip.add(Component.literal("  §7攻击时恢复生命"));
            }
            case "DEVASTATOR" -> {
                tooltip.add(Component.literal("  §c§l+50% 攻击力，-20% 攻速"));
                tooltip.add(Component.literal("  §7高爆发，低频率"));
            }
            case "REGENERATION" -> {
                tooltip.add(Component.literal("  §2每2秒恢复生命"));
                tooltip.add(Component.literal("  §7持续战斗中很有用"));
            }
            case "PHANTOM" -> {
                tooltip.add(Component.literal("  §d+30% 闪避率"));
                tooltip.add(Component.literal("  §7有概率躲避攻击"));
            }
            case "UNDEAD" -> {
                tooltip.add(Component.literal("  §5§l+50% 最大生命值"));
                tooltip.add(Component.literal("  §7死亡时可能复活"));
            }
            case "AGILE" -> {
                tooltip.add(Component.literal("  §e+20% 移动速度"));
                tooltip.add(Component.literal("  §7灵活机动"));
            }
            case "INFERNO" -> {
                tooltip.add(Component.literal("  §6§l攻击附带火焰伤害"));
                tooltip.add(Component.literal("  §7敌人会着火"));
            }
            case "STORM" -> {
                tooltip.add(Component.literal("  §9§l攻击附带闪电链"));
                tooltip.add(Component.literal("  §7连锁伤害"));
            }
            case "VOID" -> {
                tooltip.add(Component.literal("  §5§l攻击无视护甲"));
                tooltip.add(Component.literal("  §7穿透防御"));
            }
            case "CURSED" -> {
                tooltip.add(Component.literal("  §4§l降低周围敌人属性"));
                tooltip.add(Component.literal("  §7诅咒光环"));
            }
            default -> {
                tooltip.add(Component.literal("  §7特殊能力"));
                tooltip.add(Component.literal("  §7查看图鉴了解详细信息"));
            }
        }
    }
    
    public String getAffixName() {
        return affixName;
    }
    
    public AffixTier getTier() {
        return tier;
    }
    
    /**
     * 词缀等级枚举
     */
    public enum AffixTier {
        COMMON("普通", 1),
        UNCOMMON("优秀", 2),
        RARE("稀有", 3),
        EPIC("史诗", 4),
        LEGENDARY("传说", 5);
        
        private final String name;
        private final int level;
        
        AffixTier(String name, int level) {
            this.name = name;
            this.level = level;
        }
        
        public String getName() {
            return name;
        }
        
        public int getLevel() {
            return level;
        }
    }
}
