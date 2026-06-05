package com.endshop.job.command;

import com.endshop.job.combat.enemy.EnemyAffixDescription;
import com.endshop.job.combat.enemy.EnemyAffixSystem;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 词缀图鉴命令
 * /affixinfo [词缀名称] - 查看词缀详细信息
 */
public class AffixInfoCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("affixinfo")
            .executes(AffixInfoCommand::showAllAffixes)
            .then(Commands.argument("affix", StringArgumentType.string())
            .executes(AffixInfoCommand::showAffixDetail))
        );
    }
    
    /**
     * 显示所有词缀列表
     */
    private static int showAllAffixes(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        source.sendSuccess(() -> Component.literal("§6§l=== 敌人词缀图鉴 ==="), false);
        source.sendSuccess(() -> Component.literal("§7使用 /affixinfo <词缀名> 查看详情"), false);
        source.sendSuccess(() -> Component.literal(""), false);
        
        // 按分类显示词缀
        source.sendSuccess(() -> Component.literal("§c§l【攻击类】"), false);
        showAffixesByCategory(source, EnemyAffixSystem.AffixCategory.ATTACK);
        
        source.sendSuccess(() -> Component.literal("§b§l【防御类】"), false);
        showAffixesByCategory(source, EnemyAffixSystem.AffixCategory.DEFENSE);
        
        source.sendSuccess(() -> Component.literal("§e§l【速度类】"), false);
        showAffixesByCategory(source, EnemyAffixSystem.AffixCategory.SPEED);
        
        source.sendSuccess(() -> Component.literal("§d§l【元素类】"), false);
        showAffixesByCategory(source, EnemyAffixSystem.AffixCategory.ELEMENTAL);
        
        source.sendSuccess(() -> Component.literal("§f§l【特殊类】"), false);
        showAffixesByCategory(source, EnemyAffixSystem.AffixCategory.SPECIAL);
        
        return 1;
    }
    
    /**
     * 显示指定分类的词缀
     */
    private static void showAffixesByCategory(CommandSourceStack source, EnemyAffixSystem.AffixCategory category) {
        StringBuilder sb = new StringBuilder();
        
        for (EnemyAffixSystem.AffixType affix : EnemyAffixSystem.AffixType.values()) {
            if (affix.getCategory() == category) {
                sb.append(affix.getColor()).append(affix.getName()).append(" §7| ");
            }
        }
        
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 3); // 移除最后的 " | "
            source.sendSuccess(() -> Component.literal(sb.toString()), false);
        }
    }
    
    /**
     * 显示词缀详细信息
     */
    private static int showAffixDetail(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        // 获取词缀名称参数（简化处理）
        String affixName = context.getArgument("affix", String.class);
        
        // 查找匹配的词缀
        EnemyAffixSystem.AffixType matchedAffix = null;
        for (EnemyAffixSystem.AffixType affix : EnemyAffixSystem.AffixType.values()) {
            if (affix.name().equalsIgnoreCase(affixName) || 
                affix.getName().equals(affixName)) {
                matchedAffix = affix;
                break;
            }
        }
        
        if (matchedAffix == null) {
            source.sendFailure(Component.literal("§c未找到词缀: " + affixName));
            return 0;
        }
        
        // 显示词缀详细信息
        final EnemyAffixSystem.AffixType finalAffix = matchedAffix;
        source.sendSuccess(() -> Component.literal(""), false);
        source.sendSuccess(() -> Component.literal("§6§l=== " + finalAffix.getName() + " ==="), false);
        
        // 获取详细描述
        var descriptions = EnemyAffixDescription.getAffixDescription(finalAffix.name());
        for (var desc : descriptions) {
            source.sendSuccess(() -> desc, false);
        }
        
        // 显示危险等级
        int dangerLevel = EnemyAffixDescription.getDangerLevel(finalAffix.name());
        String dangerText = EnemyAffixDescription.getDangerLevelText(dangerLevel);
        source.sendSuccess(() -> Component.literal("§7危险等级: " + dangerText), false);
        
        source.sendSuccess(() -> Component.literal(""), false);
        
        return 1;
    }
}
