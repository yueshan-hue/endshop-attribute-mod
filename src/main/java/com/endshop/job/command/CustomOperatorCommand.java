package com.endshop.job.command;

import com.endshop.job.EndshopJob;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 自定义干员管理命令
 */
public class CustomOperatorCommand {
    
    private static final String CUSTOM_OPERATORS_DIR = "config/endshopattribute/custom_operators";
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("customoperator")
                .requires(source -> source.hasPermission(2)) // 需要管理员权限
                .then(Commands.literal("create")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .suggests((context, builder) -> {
                                            // 提示用户输入中文名
                                            builder.suggest("输入干员的中文名称");
                                            return builder.buildFuture();
                                        })
                                        .executes(CustomOperatorCommand::createCustomOperator)
                                )
                        )
                )
                .then(Commands.literal("list")
                        .executes(CustomOperatorCommand::listCustomOperators)
                )
        );
    }
    
    /**
     * 创建自定义干员配置文件
     */
    private static int createCustomOperator(CommandContext<CommandSourceStack> context) {
        String operatorId = StringArgumentType.getString(context, "id");
        String operatorName = StringArgumentType.getString(context, "name");
        
        CommandSourceStack source = context.getSource();
        
        // 验证ID格式
        if (!operatorId.matches("[a-z0-9_]+")) {
            source.sendSystemMessage(Component.literal("§c错误: 干员ID只能包含小写字母、数字和下划线"));
            return 0;
        }
        
        // 创建目录
        Path operatorsDir = Path.of(CUSTOM_OPERATORS_DIR);
        try {
            Files.createDirectories(operatorsDir);
        } catch (IOException e) {
            source.sendSystemMessage(Component.literal("§c错误: 无法创建目录 - " + e.getMessage()));
            EndshopJob.LOGGER.error("[自定义干员] 创建目录失败", e);
            return 0;
        }
        
        // 检查是否已存在
        Path configFile = operatorsDir.resolve(operatorId + ".txt");
        if (Files.exists(configFile)) {
            source.sendSystemMessage(Component.literal("§c错误: 干员 " + operatorId + " 已存在"));
            return 0;
        }
        
        // 生成配置文件内容
        String configContent = """
                # 自定义干员配置
                operator_id=%s
                operator_name=%s
                rarity=5
                texture_path=./config/endshopattribute/custom_operators/textures/%s.png
                description=自定义干员
                """.formatted(operatorId, operatorName, operatorId);
        
        try {
            Files.writeString(configFile, configContent);
            
            // 创建贴图目录
            Path texturesDir = operatorsDir.resolve("textures");
            Files.createDirectories(texturesDir);
            
            source.sendSystemMessage(Component.literal("§a成功创建自定义干员配置: " + operatorName + " (" + operatorId + ")"));
            source.sendSystemMessage(Component.literal("§e请将贴图文件放在: " + texturesDir.resolve(operatorId + ".png")));
            source.sendSystemMessage(Component.literal("§e建议贴图尺寸: 128x128 或 256x256 PNG格式"));
            source.sendSystemMessage(Component.literal("§e重启游戏后生效"));
            
            EndshopJob.LOGGER.info("[自定义干员] 玩家 {} 创建了自定义干员: {} ({})", 
                    source.getPlayer().getName().getString(), operatorId, operatorName);
            
            return 1;
        } catch (IOException e) {
            source.sendSystemMessage(Component.literal("§c错误: 创建配置文件失败 - " + e.getMessage()));
            EndshopJob.LOGGER.error("[自定义干员] 创建配置文件失败", e);
            return 0;
        }
    }
    
    /**
     * 列出所有自定义干员
     */
    private static int listCustomOperators(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        var customOperators = com.endshop.job.gacha.CustomOperatorManager.getAllCustomOperators();
        
        if (customOperators.isEmpty()) {
            source.sendSystemMessage(Component.literal("§e当前没有自定义干员"));
            return 0;
        }
        
        source.sendSystemMessage(Component.literal("§6=== 自定义干员列表 ==="));
        for (var entry : customOperators.entrySet()) {
            var info = entry.getValue();
            String stars = "★".repeat(info.rarity);
            source.sendSystemMessage(Component.literal(
                    "§f" + info.operatorId + " §7- §e" + info.operatorName + " §6" + stars
            ));
        }
        
        source.sendSystemMessage(Component.literal("§e共 " + customOperators.size() + " 个自定义干员"));
        
        return 1;
    }
}
