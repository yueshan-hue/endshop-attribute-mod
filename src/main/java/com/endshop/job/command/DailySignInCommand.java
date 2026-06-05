package com.endshop.job.command;

import com.endshop.job.EndshopJob;
import com.endshop.job.dailyreward.DailySignInAttachment;
import com.endshop.job.dailyreward.DailySignInData;
import com.endshop.job.dailyreward.DailySignInManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 每日签到命令
 */
public class DailySignInCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("signin")
            .then(Commands.literal("today")
                .executes(DailySignInCommand::executeSignIn)
            )
            .then(Commands.literal("status")
                .executes(DailySignInCommand::executeStatus)
            )
            .then(Commands.literal("reset")
                .requires(source -> source.hasPermission(2))
                .executes(DailySignInCommand::executeReset)
            )
        );
    }
    
    /**
     * 执行签到
     */
    private static int executeSignIn(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        DailySignInData data = DailySignInAttachment.get(player);
        DailySignInManager.SignInResult result = DailySignInManager.executeSignIn(data);
        
        if (result.success) {
            // 发放奖励
            for (ItemStack reward : result.rewards) {
                if (!reward.isEmpty()) {
                    player.getInventory().add(reward);
                }
            }
            
            // 显示签到成功消息
            String[] lines = result.message.split("\n");
            for (String line : lines) {
                player.sendSystemMessage(Component.literal(line));
            }
            
            EndshopJob.LOGGER.info("[每日签到] 玩家 {} 成功签到", player.getName().getString());
        } else {
            player.sendSystemMessage(Component.literal("§c" + result.message));
        }
        
        return 1;
    }
    
    /**
     * 查看签到状态
     */
    private static int executeStatus(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        DailySignInData data = DailySignInAttachment.get(player);
        
        player.sendSystemMessage(Component.literal("§a§l===== 每日签到状态 ====="));
        player.sendSystemMessage(Component.literal("§7连续签到: §e" + data.getConsecutiveDays() + " 天"));
        player.sendSystemMessage(Component.literal("§7累计签到: §e" + data.getTotalSignInDays() + " 天"));
        
        if (data.canSignInToday()) {
            int todayReward = data.getTodayRewardLevel();
            DailySignInManager.SignInReward reward = DailySignInManager.getRewardForDay(todayReward);
            player.sendSystemMessage(Component.literal("§a今日可签到! 奖励: §f" + reward.description));
        } else {
            player.sendSystemMessage(Component.literal("§c今天已经签到过了,明天再来吧!"));
        }
        
        int daysUntilNext = data.getDaysUntilNextStreakReward();
        if (data.getStreakBonus() > 0) {
            player.sendSystemMessage(Component.literal("§6连续签到奖励等级: §e" + data.getStreakBonus()));
        }
        player.sendSystemMessage(Component.literal("§7距离下次连续奖励: §e" + daysUntilNext + " 天"));
        player.sendSystemMessage(Component.literal("§a§l========================"));
        
        return 1;
    }
    
    /**
     * 重置签到数据(管理员命令)
     */
    private static int executeReset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        // 创建新的签到数据
        DailySignInData newData = new DailySignInData(player.getUUID());
        player.setData(DailySignInAttachment.DAILY_SIGN_IN_DATA, newData);
        
        player.sendSystemMessage(Component.literal("§a签到数据已重置!"));
        EndshopJob.LOGGER.info("[每日签到] 管理员重置了玩家 {} 的签到数据", player.getName().getString());
        
        return 1;
    }
}
