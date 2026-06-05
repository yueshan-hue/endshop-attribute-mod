package com.endshop.job.item;

import com.endshop.job.EndshopJob;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 抽卡券物品 - 用于在抽卡系统中进行抽取
 */
public class GachaTicketItem extends Item {

    /** 抽卡券类型：standard(标准) / special(特殊/限定) */
    private final String ticketType;

    public GachaTicketItem(Properties properties, String ticketType) {
        super(properties);
        this.ticketType = ticketType;
    }

    public String getTicketType() {
        return ticketType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if ("standard".equals(ticketType)) {
            tooltipComponents.add(Component.literal("§7用于标准寻访卡池的凭证"));
        } else if ("special".equals(ticketType)) {
            tooltipComponents.add(Component.literal("§d用于限定/特殊寻访卡池的凭证"));
        }
        tooltipComponents.add(Component.literal("§8右键使用打开寻访界面"));
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        if (level.isClientSide()) {
            // 客户端打开抽卡界面 - 使用DistExecutor确保只在客户端执行
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.screen == null) {
                // 延迟一帧打开，避免冲突
                mc.execute(() -> {
                    try {
                        Class<?> screenClass = Class.forName("com.endshop.job.client.gui.GachaScreen");
                        java.lang.reflect.Constructor<?> constructor = screenClass.getConstructor(String.class);
                        Object screen = constructor.newInstance(ticketType);
                        mc.setScreen((net.minecraft.client.gui.screens.Screen) screen);
                    } catch (Exception e) {
                        EndshopJob.LOGGER.warn("[抽卡] 打开抽卡界面失败: {}", e.getMessage());
                    }
                });
            }
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
