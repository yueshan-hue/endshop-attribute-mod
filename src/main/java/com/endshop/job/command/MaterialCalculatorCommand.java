package com.endshop.job.command;

import com.endshop.job.EndshopJob;
import com.endshop.job.calculator.MaterialCalculator;
import com.endshop.job.calculator.MaterialCalculator.MaterialRequirement;
import com.endshop.job.calculator.MaterialCalculator.OperatorConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * 干员养成素材计算器命令
 */
public class MaterialCalculatorCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("material")
            .then(Commands.literal("calc")
                .then(Commands.argument("operatorId", StringArgumentType.string())
                    .then(Commands.argument("currentLevel", IntegerArgumentType.integer(1, 80))
                        .then(Commands.argument("targetLevel", IntegerArgumentType.integer(1, 80))
                            .executes(MaterialCalculatorCommand::executeCalc)
                        )
                    )
                )
            )
            .then(Commands.literal("batch")
                .executes(MaterialCalculatorCommand::executeBatchCalc)
            )
        );
    }
    
    /**
     * 计算单个干员素材需求
     */
    private static int executeCalc(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        String operatorId = StringArgumentType.getString(context, "operatorId");
        int currentLevel = IntegerArgumentType.getInteger(context, "currentLevel");
        int targetLevel = IntegerArgumentType.getInteger(context, "targetLevel");
        
        // 创建配置
        OperatorConfig config = new OperatorConfig(operatorId);
        config.currentLevel = currentLevel;
        config.targetLevel = targetLevel;
        
        // 计算素材
        List<MaterialRequirement> requirements = MaterialCalculator.calculateMaterials(config);
        
        // 显示结果
        player.sendSystemMessage(Component.literal("§a§l===== 干员养成素材计算 ====="));
        player.sendSystemMessage(Component.literal("§7干员: §e" + operatorId));
        player.sendSystemMessage(Component.literal("§7等级: §e" + currentLevel + " → " + targetLevel));
        player.sendSystemMessage(Component.literal("§a§l----- 所需素材 -----"));
        
        if (requirements.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c无需额外素材!"));
        } else {
            // 按分类显示
            String lastCategory = "";
            for (MaterialRequirement req : requirements) {
                if (!req.category.equals(lastCategory)) {
                    player.sendSystemMessage(Component.literal("§6[" + getCategoryName(req.category) + "]"));
                    lastCategory = req.category;
                }
                player.sendSystemMessage(Component.literal("§f  " + req.materialName + " §ex" + req.quantity));
            }
        }
        
        player.sendSystemMessage(Component.literal("§a§l=============================="));
        
        EndshopJob.LOGGER.info("[素材计算] 玩家 {} 计算了干员 {} 从 {} 到 {} 的素材需求", 
            player.getName().getString(), operatorId, currentLevel, targetLevel);
        
        return 1;
    }
    
    /**
     * 批量计算示例
     */
    private static int executeBatchCalc(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        
        if (player == null) {
            source.sendFailure(Component.literal("只有玩家才能执行此命令!"));
            return 0;
        }
        
        // 示例:计算多个干员
        List<OperatorConfig> configs = new ArrayList<>();
        
        OperatorConfig config1 = new OperatorConfig("ardelia");
        config1.currentLevel = 1;
        config1.targetLevel = 80;
        config1.targetElite = 3;
        configs.add(config1);
        
        OperatorConfig config2 = new OperatorConfig("seraph");
        config2.currentLevel = 30;
        config2.targetLevel = 60;
        config2.targetElite = 2;
        configs.add(config2);
        
        // 计算总需求
        List<MaterialRequirement> totalRequirements = MaterialCalculator.calculateBatchMaterials(configs);
        
        // 显示结果
        player.sendSystemMessage(Component.literal("§a§l===== 批量素材计算 ====="));
        player.sendSystemMessage(Component.literal("§7干员数量: §e" + configs.size()));
        player.sendSystemMessage(Component.literal("§a§l----- 总需求 -----"));
        
        for (MaterialRequirement req : totalRequirements) {
            player.sendSystemMessage(Component.literal("§f  " + req.materialName + " §ex" + req.quantity));
        }
        
        player.sendSystemMessage(Component.literal("§a§l=========================="));
        
        return 1;
    }
    
    /**
     * 获取分类名称
     */
    private static String getCategoryName(String category) {
        return switch (category) {
            case "exp_book" -> "经验书";
            case "elite_material" -> "精英化材料";
            case "skill_material" -> "技能材料";
            case "weapon_material" -> "武器材料";
            default -> category;
        };
    }
}
