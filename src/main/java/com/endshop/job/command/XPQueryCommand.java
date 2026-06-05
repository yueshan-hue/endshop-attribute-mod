package com.endshop.job.command;

import com.endshop.job.data.ExperienceDataAttachment;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * 经验值查询指令 - /xp query [玩家]
 */
public class XPQueryCommand {
    
    public static void register(CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("xp")
                .then(Commands.literal("query")
                        .executes(context -> {
                            // 查询自己的经验值
                            Player player = context.getSource().getPlayerOrException();
                            return queryXP(context.getSource(), player);
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    // 查询指定玩家的经验值
                                    Player target = EntityArgument.getPlayer(context, "player");
                                    return queryXP(context.getSource(), target);
                                })
                        )
                )
                .then(Commands.literal("add")
                        .requires(source -> source.hasPermission(2)) // 需要OP权限
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            Player target = EntityArgument.getPlayer(context, "player");
                                            int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "amount");
                                            return addXP(context.getSource(), target, amount);
                                        })
                                )
                        )
                )
        );
    }
    
    private static int queryXP(net.minecraft.commands.CommandSourceStack source, Player player) {
        int level = ExperienceDataAttachment.getLevel(player);
        int currentXP = ExperienceDataAttachment.getCurrentXP(player);
        int requiredXP = ExperienceDataAttachment.getRequiredXP(player);
        float progress = ExperienceDataAttachment.getProgress(player);
        
        String playerName = player.getName().getString();
        source.sendSuccess(() -> Component.literal(
                "§6========== §e" + playerName + " §6==========\n" +
                "§f等级: §a" + level + "\n" +
                "§f经验值: §b" + currentXP + " §f/ §b" + requiredXP + "\n" +
                "§f进度: §e" + String.format("%.1f", progress * 100) + "%"
        ), false);
        
        return 1;
    }
    
    private static int addXP(net.minecraft.commands.CommandSourceStack source, Player player, int amount) {
        boolean leveledUp = ExperienceDataAttachment.addExperience(player, amount);
        
        String playerName = player.getName().getString();
        source.sendSuccess(() -> Component.literal(
                "§a已为 " + playerName + " 添加 §e" + amount + " §a经验值" +
                (leveledUp ? " §6§l[升级!]" : "")
        ), true);
        
        return 1;
    }
}
