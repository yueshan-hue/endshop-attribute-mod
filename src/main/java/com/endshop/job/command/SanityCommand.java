package com.endshop.job.command;

import com.endshop.job.EndshopJob;
import com.endshop.job.sanity.SanityDataAttachment;
import com.endshop.job.sanity.SanitySystem;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * 理智值命令
 */
public class SanityCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sanity")
            .then(Commands.literal("show")
                .executes(SanityCommand::executeShow)
            )
            .then(Commands.literal("set")
                .then(Commands.argument("value", IntegerArgumentType.integer(0, 240))
                    .executes(SanityCommand::executeSet)
                )
            )
            .then(Commands.literal("add")
                .then(Commands.argument("amount", IntegerArgumentType.integer(-240, 240))
                    .executes(SanityCommand::executeAdd)
                )
            )
            .then(Commands.literal("restore")
                .executes(SanityCommand::executeRestore)
            )
        );
    }
    
    /**
     * 显示理智值状态
     */
    private static int executeShow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        SanitySystem sanity = SanityDataAttachment.get(player);
        
        int current = sanity.getCurrentSanity();
        int max = sanity.getMaxSanity();
        float percentage = sanity.getSanityPercentage() * 100;
        int ticksUntilRegen = sanity.getTicksUntilNextRegen();
        int secondsUntilRegen = ticksUntilRegen / 20;
        
        player.sendSystemMessage(Component.literal("§b§l===== 理智值状态 ====="));
        player.sendSystemMessage(Component.literal("§7当前理智: §b" + current + " / " + max));
        player.sendSystemMessage(Component.literal("§7百分比: §b" + String.format("%.1f", percentage) + "%"));
        
        // 理智状态提示
        if (sanity.isCriticalSanity()) {
            player.sendSystemMessage(Component.literal("§c§l⚠ 极低理智! 需要立即恢复!"));
        } else if (sanity.isLowSanity()) {
            player.sendSystemMessage(Component.literal("§e§l⚠ 低理智状态"));
        } else {
            player.sendSystemMessage(Component.literal("§a✓ 理智正常"));
        }
        
        player.sendSystemMessage(Component.literal("§7距离下次恢复: §e" + secondsUntilRegen + " 秒"));
        player.sendSystemMessage(Component.literal("§7恢复速度: §e每小时40点"));
        player.sendSystemMessage(Component.literal("§b§l========================"));
        
        return 1;
    }
    
    /**
     * 设置理智值
     */
    private static int executeSet(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        int value = IntegerArgumentType.getInteger(context, "value");
        SanitySystem sanity = SanityDataAttachment.get(player);
        
        sanity.setSanity(value);
        
        player.sendSystemMessage(Component.literal("§a理智值已设置为: §b" + value));
        EndshopJob.LOGGER.info("[理智值] 玩家 {} 的理智值被设置为 {}", player.getName().getString(), value);
        
        return 1;
    }
    
    /**
     * 增加/减少理智值
     */
    private static int executeAdd(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        int amount = IntegerArgumentType.getInteger(context, "amount");
        SanitySystem sanity = SanityDataAttachment.get(player);
        
        int newValue = sanity.getCurrentSanity() + amount;
        sanity.setSanity(newValue);
        
        if (amount > 0) {
            player.sendSystemMessage(Component.literal("§a理智值增加了: §b+" + amount));
        } else {
            player.sendSystemMessage(Component.literal("§c理智值减少了: §b" + amount));
        }
        
        EndshopJob.LOGGER.info("[理智值] 玩家 {} 的理智值变化了 {}", player.getName().getString(), amount);
        
        return 1;
    }
    
    /**
     * 完全恢复理智值
     */
    private static int executeRestore(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        SanitySystem sanity = SanityDataAttachment.get(player);
        sanity.restoreSanity(sanity.getMaxSanity());
        
        player.sendSystemMessage(Component.literal("§a§l✨ 理智值已完全恢复!"));
        EndshopJob.LOGGER.info("[理智值] 玩家 {} 的理智值已完全恢复", player.getName().getString());
        
        return 1;
    }
}
