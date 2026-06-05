package com.endshop.job.item.gem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 宝石物品类
 * 每个 GemItem 绑定一种 GemType，Tooltip 显示词条与数值范围。
 */
public class GemItem extends Item {

    private final GemType gemType;

    public GemItem(Properties properties, GemType gemType) {
        super(properties.stacksTo(64));
        this.gemType = gemType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            List<Component> tooltipComponents, TooltipFlag flag) {
        // 稀有度标签
        tooltipComponents.add(gemType.getStyledName());

        // 词条说明（以最大值示例）
        String line = gemType.buildTooltipLine(gemType.getMaxValue());
        tooltipComponents.add(Component.literal(line));

        // 用途提示
        tooltipComponents.add(Component.translatable("item.endshopattribute.gem.socket_hint").withStyle(s -> s.withColor(0xAAAAAA)));
    }

    public GemType getGemType() {
        return gemType;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
