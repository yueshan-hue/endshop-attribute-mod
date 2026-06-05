package com.endshop.job.command;

import com.endshop.job.debug.UltimateTestHelper;
import com.endshop.job.debug.UltimateTestHelper.CheckResult;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * 大招（终结技）测试命令。
 *
 * <p>用法示例：
 * <ul>
 *   <li>{@code /testultimate status} — 查看当前状态</li>
 *   <li>{@code /testultimate setup} — 解锁并装备庄方宜大招、补满能量</li>
 *   <li>{@code /testultimate skill} — 释放大招（技能 execute 路径，会生成干员实体）</li>
 *   <li>{@code /testultimate useskill} — 模拟 UseSkillPacket（含技力消耗）</li>
 *   <li>{@code /testultimate packet 1} — 模拟 UltimateActivatePacket 庄方宜分支</li>
 *   <li>{@code /testultimate packet 0} — 模拟通用终结技按键（type=0）</li>
 *   <li>{@code /testultimate autotest} — 自动跑一轮完整检测</li>
 *   <li>{@code /testultimate stop} — 强制结束大招</li>
 *   <li>{@code /testultimate conduction 5} — 设置导电资源</li>
 * </ul>
 */
public final class UltimateTestCommand {

    private UltimateTestCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("testultimate")
                .requires(source -> source.hasPermission(2))
                .executes(UltimateTestCommand::showHelp)
                .then(Commands.literal("help").executes(UltimateTestCommand::showHelp))
                .then(Commands.literal("status").executes(ctx -> runPlayer(ctx, UltimateTestHelper::printStatus)))
                .then(Commands.literal("setup").executes(ctx -> runPlayer(ctx, UltimateTestHelper::preparePlayer)))
                .then(Commands.literal("skill").executes(ctx -> runChecks(ctx, UltimateTestHelper::activateViaSkill)))
                .then(Commands.literal("useskill").executes(ctx -> runChecks(ctx, UltimateTestHelper::activateViaUseSkillPacket)))
                .then(Commands.literal("autotest").executes(ctx -> runChecks(ctx, UltimateTestHelper::runFullSelfTest)))
                .then(Commands.literal("stop").executes(ctx -> runPlayer(ctx, UltimateTestHelper::stopUltimate)))
                .then(Commands.literal("conduction")
                    .then(Commands.argument("amount", IntegerArgumentType.integer(0, 10))
                        .executes(ctx -> {
                            ServerPlayer player = requirePlayer(ctx);
                            if (player == null) {
                                return 0;
                            }
                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                            UltimateTestHelper.setConduction(player, amount);
                            return 1;
                        })))
                .then(Commands.literal("packet")
                    .then(Commands.literal("zhuang")
                        .executes(ctx -> runChecks(ctx, p -> UltimateTestHelper.activateViaPacket(p, 1)))
                        .then(Commands.literal("1")
                            .executes(ctx -> runChecks(ctx, p -> UltimateTestHelper.activateViaPacket(p, 1)))))
                    .then(Commands.literal("generic")
                        .executes(ctx -> runChecks(ctx, p -> UltimateTestHelper.activateViaPacket(p, 0)))
                        .then(Commands.literal("0")
                            .executes(ctx -> runChecks(ctx, p -> UltimateTestHelper.activateViaPacket(p, 0))))))
        );
    }

    private static int showHelp(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(
            "§6/testultimate\n"
                + "§estatus §7状态 §e| §esetup §7准备 §e| §eskill §7释放(完整) §e| §euseskill §7模拟按键槽\n"
                + "§epacket zhuang §7| §epacket generic §7| §eautotest §7自动检测\n"
                + "§estop §7结束 §e| §econduction <0-10> §7导电\n"
                + "§7游戏内终结技键发送 UltimateActivatePacket(0)，与小键盘大招槽(3)是两条不同路径。"
        ), false);
        return 1;
    }

    @FunctionalInterface
    private interface PlayerAction {
        void run(ServerPlayer player);
    }

    @FunctionalInterface
    private interface PlayerCheckAction {
        List<CheckResult> run(ServerPlayer player);
    }

    private static int runPlayer(CommandContext<CommandSourceStack> ctx, PlayerAction action) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        action.run(player);
        return 1;
    }

    private static int runChecks(CommandContext<CommandSourceStack> ctx, PlayerCheckAction action) {
        ServerPlayer player = requirePlayer(ctx);
        if (player == null) {
            return 0;
        }
        player.sendSystemMessage(Component.literal("§6[大招测试] 开始…"));
        UltimateTestHelper.printResults(player, action.run(player));
        return 1;
    }

    private static ServerPlayer requirePlayer(CommandContext<CommandSourceStack> ctx) {
        if (ctx.getSource().getEntity() instanceof ServerPlayer serverPlayer) {
            return serverPlayer;
        }
        ctx.getSource().sendFailure(Component.literal("§c需要以玩家身份执行该命令"));
        return null;
    }
}
