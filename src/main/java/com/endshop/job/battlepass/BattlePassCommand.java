package com.endshop.job.battlepass;

import com.endshop.job.network.OpenBattlePassScreenPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/**
 * 通行证命令
 */
public class BattlePassCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /battlepass - 查看自己的通行证状态
        dispatcher.register(Commands.literal("battlepass")
            .executes(BattlePassCommand::showStatus)
            
            // /battlepass status [player] - 查看指定玩家的通行证状态
            .then(Commands.literal("status")
                .executes(BattlePassCommand::showStatus)
                .then(Commands.argument("player", EntityArgument.player())
                    .executes(BattlePassCommand::showOtherPlayerStatus)
                )
            )
            
            // /battlepass unlockpremium [player] - 解锁高级通行证(管理员)
            .then(Commands.literal("unlockpremium")
                .requires(source -> source.hasPermission(2))
                .executes(BattlePassCommand::unlockPremiumSelf)
                .then(Commands.argument("player", EntityArgument.player())
                    .executes(BattlePassCommand::unlockPremiumOther)
                )
            )
            
            // /battlepass addxp <amount> - 添加经验值(测试用)
            .then(Commands.literal("addxp")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000))
                    .executes(BattlePassCommand::addXP)
                )
            )
            
            // /battlepass open - 打开通行证界面
            .then(Commands.literal("open")
                .executes(BattlePassCommand::openPassGUI)
            )
        );
    }
    
    /**
     * 显示自己的通行证状态
     */
    private static int showStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player player = context.getSource().getPlayerOrException();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return 0;
        }
        
        UUID playerId = serverPlayer.getUUID();
        BattlePassData data = BattlePassManager.getOrCreatePlayerData(playerId);
        BattlePassManager.SeasonConfig season = BattlePassManager.getCurrentSeason();
        
        // 发送通行证信息
        sendPassInfo(serverPlayer, data, season);
        
        return 1;
    }
    
    /**
     * 显示其他玩家的通行证状态
     */
    private static int showOtherPlayerStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "player");
        UUID playerId = targetPlayer.getUUID();
        BattlePassData data = BattlePassManager.getOrCreatePlayerData(playerId);
        BattlePassManager.SeasonConfig season = BattlePassManager.getCurrentSeason();
        
        // 发送通行证信息给命令执行者
        sendPassInfo(context.getSource().getPlayerOrException(), data, season);
        
        return 1;
    }
    
    /**
     * 解锁自己的高级通行证
     */
    private static int unlockPremiumSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        BattlePassManager.unlockPremium(player.getUUID());
        
        player.sendSystemMessage(Component.literal("§a✓ 已解锁高级通行证!"));
        return 1;
    }
    
    /**
     * 为其他玩家解锁高级通行证
     */
    private static int unlockPremiumOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "player");
        BattlePassManager.unlockPremium(targetPlayer.getUUID());
        
        context.getSource().sendSuccess(() -> 
            Component.literal("§a✓ 已为玩家 " + targetPlayer.getName().getString() + " 解锁高级通行证!"), true);
        
        targetPlayer.sendSystemMessage(Component.literal("§a你的高级通行证已被管理员解锁!"));
        return 1;
    }
    
    /**
     * 添加经验值(测试用)
     */
    private static int addXP(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "amount");
        
        int levelGain = BattlePassManager.addPlayerXP(player.getUUID(), amount);
        
        player.sendSystemMessage(Component.literal("§a✓ 添加了 " + amount + " 点通行证经验值"));
        if (levelGain > 0) {
            player.sendSystemMessage(Component.literal("§6★ 通行证等级提升了 " + levelGain + " 级!"));
        }
        
        // 显示更新后的状态
        BattlePassData data = BattlePassManager.getPlayerData(player.getUUID());
        BattlePassManager.SeasonConfig season = BattlePassManager.getCurrentSeason();
        sendPassInfo(player, data, season);
        
        return 1;
    }
    
    /**
     * 打开通行证界面
     */
    private static int openPassGUI(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        
        // 发送网络包通知客户端打开通行证GUI
        PacketDistributor.sendToPlayer(player, new OpenBattlePassScreenPayload());
        
        return 1;
    }
    
    /**
     * 发送通行证信息到聊天
     */
    private static void sendPassInfo(Player player, BattlePassData data, BattlePassManager.SeasonConfig season) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6═══════════════════════════════════"));
        player.sendSystemMessage(Component.literal("§e§l" + season.seasonName));
        player.sendSystemMessage(Component.literal("§7" + season.seasonSubtitle));
        player.sendSystemMessage(Component.literal("§6═══════════════════════════════════"));
        player.sendSystemMessage(Component.literal(""));
        
        // 等级信息
        player.sendSystemMessage(Component.literal("§f通行证等级: §6" + data.getCurrentLevel() + "§f/§6" + season.maxLevel));
        player.sendSystemMessage(Component.literal("§f经验值: §a" + data.getSeasonXP() + "§f/§a" + data.getRequiredXpForNextLevel()));
        
        // 进度条
        int progressWidth = 20;
        int filledBars = (int) ((float) data.getSeasonXP() / data.getRequiredXpForNextLevel() * progressWidth);
        StringBuilder progressBar = new StringBuilder("§8[");
        for (int i = 0; i < progressWidth; i++) {
            if (i < filledBars) {
                progressBar.append("§a■");
            } else {
                progressBar.append("§7□");
            }
        }
        progressBar.append("§8]");
        player.sendSystemMessage(Component.literal(progressBar.toString()));
        
        player.sendSystemMessage(Component.literal(""));
        
        // 高级通行证状态
        if (data.isPremiumUnlocked()) {
            player.sendSystemMessage(Component.literal("§6★ 高级通行证: §d已解锁"));
        } else {
            player.sendSystemMessage(Component.literal("§7☆ 高级通行证: §8未解锁"));
            player.sendSystemMessage(Component.literal("§7   使用 §e/battlepass unlockpremium§7 解锁"));
        }
        
        player.sendSystemMessage(Component.literal(""));
        
        // 已领取奖励数量
        int claimedCount = data.getClaimedRewards().size();
        player.sendSystemMessage(Component.literal("§f已领取奖励: §a" + claimedCount + "§f/§a" + season.maxLevel * 2));
        
        player.sendSystemMessage(Component.literal(""));
        
        // 活跃任务
        var missions = data.getActiveMissions();
        if (!missions.isEmpty()) {
            player.sendSystemMessage(Component.literal("§b§l当前任务:"));
            for (var mission : missions.values()) {
                String status = mission.completed ? "§a✓" : "§7○";
                String progress = mission.currentAmount + "/" + mission.targetAmount;
                player.sendSystemMessage(Component.literal("  " + status + " §f" + getMissionTypeName(mission.missionType) + ": §e" + progress));
            }
        } else {
            player.sendSystemMessage(Component.literal("§7暂无活跃任务"));
        }
        
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6═══════════════════════════════════"));
    }
    
    /**
     * 获取任务类型名称
     */
    private static String getMissionTypeName(String type) {
        return switch (type) {
            case "kill" -> "击杀怪物";
            case "collect" -> "收集物品";
            case "craft" -> "合成物品";
            case "explore" -> "探索区域";
            case "mine" -> "挖掘方块";
            default -> type;
        };
    }
}
