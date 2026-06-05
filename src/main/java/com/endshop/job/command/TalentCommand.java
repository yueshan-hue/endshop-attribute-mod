package com.endshop.job.command;

import com.endshop.job.client.gui.talent.TalentTreeMenu;
import com.endshop.job.talent.extended.PlayerTalentData;
import com.endshop.job.talent.extended.TalentAttachments;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

/**
 * 天赋树命令 - /talent 打开天赋树界面
 */
public class TalentCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("talent")
            .requires(source -> source.isPlayer())
            .executes(context -> openTalentTree(context.getSource()))
            
            // /talent add <玩家> <数量>
            .then(Commands.literal("add")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                    .then(Commands.argument("points", IntegerArgumentType.integer(1))
                        .executes(context -> addTalentPoints(
                            context.getSource(),
                            EntityArgument.getPlayer(context, "player"),
                            IntegerArgumentType.getInteger(context, "points")
                        ))
                    )
                )
            )
            
            // /talent reset <玩家>
            .then(Commands.literal("reset")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                    .executes(context -> resetTalents(
                        context.getSource(),
                        EntityArgument.getPlayer(context, "player")
                    ))
                )
            )
        );
    }
    
    private static int openTalentTree(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        
        // 打开天赋树菜单
        player.openMenu(new SimpleMenuProvider(
            (containerId, inventory, p) -> new TalentTreeMenu(containerId, inventory),
            Component.translatable("gui.endshopattribute.talent.title")
        ));
        
        source.sendSuccess(() -> Component.literal("§a已打开天赋树界面"), false);
        return 1;
    }
    
    private static int addTalentPoints(CommandSourceStack source, ServerPlayer target, int points) {
        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(target);
        talentData.addPoints(points);
        
        source.sendSuccess(() -> Component.literal(
            String.format("§a给玩家 %s 添加了 %d 个天赋点", target.getName().getString(), points)
        ), true);
        
        target.sendSystemMessage(Component.literal(
            String.format("§a你获得了 %d 个天赋点！", points)
        ));
        
        return 1;
    }
    
    private static int resetTalents(CommandSourceStack source, ServerPlayer target) {
        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(target);
        talentData.resetAllTalents();
        
        source.sendSuccess(() -> Component.literal(
            String.format("§a已重置玩家 %s 的所有天赋", target.getName().getString())
        ), true);
        
        target.sendSystemMessage(Component.literal("§a你的所有天赋已被重置"));
        
        return 1;
    }
}
