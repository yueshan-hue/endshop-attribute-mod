package com.endshop.job.item;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.JobSelectionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

/**
 * 职业书物品 - 右键打开职业选择界面
 */
public class JobBookItem extends Item {

    public JobBookItem(Properties properties) {
        super(properties);
        EndshopJob.LOGGER.info("[职业书] JobBookItem 实例已创建");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 添加更详细的调试日志
        EndshopJob.LOGGER.info("[职业书] ========== use方法被调用 ==========");
        EndshopJob.LOGGER.info("[职业书] 客户端: {}, 玩家: {}, 手: {}", level.isClientSide(), player.getName().getString(), hand);
        
        // 双端都输出日志,确认方法被调用
        if (!level.isClientSide()) {
            EndshopJob.LOGGER.info("[职业书] 服务端收到使用请求 - 玩家: {}", player.getName().getString());
        } else {
            EndshopJob.LOGGER.info("[职业书] 客户端收到使用请求 - 玩家: {}", player.getName().getString());
        }
        
        if (level.isClientSide()) {
            // 客户端打开职业选择界面
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            EndshopJob.LOGGER.info("[职业书] 当前屏幕状态: {}", mc.screen != null ? "有屏幕打开(" + mc.screen.getClass().getSimpleName() + ")" : "无屏幕");
            
            // 延迟一帧打开，避免冲突
            mc.execute(() -> {
                try {
                    EndshopJob.LOGGER.info("[职业书] 开始创建职业选择界面...");
                    JobSelectionScreen screen = new JobSelectionScreen();
                    EndshopJob.LOGGER.info("[职业书] 界面创建成功,准备显示...");
                    mc.setScreen(screen);
                    EndshopJob.LOGGER.info("[职业书] 界面已设置,当前屏幕: {}", mc.screen != null ? mc.screen.getClass().getSimpleName() : "null");
                } catch (Exception e) {
                    EndshopJob.LOGGER.error("[职业书] 打开职业选择界面失败", e);
                    e.printStackTrace();
                }
            });
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item." + EndshopJob.MODID + ".job_book.tooltip"));
    }
}
