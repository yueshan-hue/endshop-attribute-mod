package com.endshop.job.item.rune;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.rune.RuneType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

/**
 * 符文物品类 - 可镶嵌到武器中
 */
public class RuneItem extends Item {
    
    private final RuneType runeType;
    
    public RuneItem(Properties properties, RuneType runeType) {
        super(properties.stacksTo(1));
        this.runeType = runeType;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(Component.translatable("item.endshopattribute.rune.tooltip.type", runeType.getDisplayName()));
        tooltipComponents.add(Component.translatable("item.endshopattribute.rune.tooltip.power", 
                String.format("%.1f", runeType.getPower())));
        
        // 符文描述
        String desc = getRuneDescription(runeType);
        if (desc != null) {
            tooltipComponents.add(Component.literal("§7" + desc));
        }
    }
    
    private String getRuneDescription(RuneType rune) {
        return switch (rune) {
            case EL -> "基础攻击强化";
            case TIR -> "生命值增强";
            case SOL -> "防御力提升";
            case NEO -> "移动速度提升";
            case ETH -> "护盾生成";
            case KAL -> "技力回复";
            case RAL -> "火焰伤害";
            case LUM -> "生命偷取";
            case PUL -> "暴击伤害";
            case IST -> "经验加成";
            case GUL -> "生命上限";
            case VEX -> "冷却缩减";
            case CHAO -> "全属性提升";
            case VOID -> "虚空之力";
        };
    }
    
    public RuneType getRuneType() {
        return runeType;
    }
    
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    /**
     * 根据符文代码创建符文物品
     */
    public static ItemStack createRuneItem(String runeCode) {
        RuneType type = RuneType.fromCode(runeCode);
        if (type == null) return ItemStack.EMPTY;
        var registry = com.endshop.job.item.rune.RuneRegistry.getInstance();
        var runeItem = registry.getByType(type);
        return runeItem != null ? new ItemStack(runeItem) : ItemStack.EMPTY;
    }
}
