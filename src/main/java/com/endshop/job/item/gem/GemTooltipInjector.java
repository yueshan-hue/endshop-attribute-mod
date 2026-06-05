package com.endshop.job.item.gem;

import com.endshop.job.EndshopJob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 全局宝石槽 Tooltip 注入器
 *
 * <p>对所有持有宝石槽数据的物品（武器/装备/饰品等），
 * 在 Tooltip 末尾自动追加宝石槽内容列表。
 *
 * <p>此注入器保证即使第三方物品也能在镶嵌后显示宝石信息，
 * 而不需要每种 Item 子类单独覆写 appendHoverText。
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class GemTooltipInjector {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        if (!GemSocketSystem.hasAnySocket(stack)) return;

        // 追加宝石槽 Tooltip（GemSocketSystem 已生成带颜色的 Component 列表）
        event.getToolTip().addAll(GemSocketSystem.buildSocketTooltip(stack));
    }
}
