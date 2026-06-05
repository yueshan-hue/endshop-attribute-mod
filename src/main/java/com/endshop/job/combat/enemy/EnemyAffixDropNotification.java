package com.endshop.job.combat.enemy;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * 敌人词缀掉落提示系统
 * 在聊天栏显示详细的掉落信息和词缀统计
 */
public class EnemyAffixDropNotification {
    
    /**
     * 发送掉落通知给玩家
     */
    public static void sendDropNotification(Player player, LivingEntity entity, List<String> affixList) {
        if (player == null || entity.level().isClientSide) {
            return;
        }
        
        var enemyData = com.endshop.job.data.EnemyDataAttachment.get(entity);
        int rarity = enemyData.getRarity();
        int level = enemyData.getLevel();
        
        // 只有精英和首领才发送通知
        if (rarity < 1) {
            return;
        }
        
        // 构建通知消息
        Component header = createHeader(entity, rarity, level);
        player.sendSystemMessage(header);
        
        // 显示词缀列表
        if (!affixList.isEmpty()) {
            Component affixes = createAffixList(affixList);
            player.sendSystemMessage(affixes);
        }
        
        // 显示组合（如果有）
        List<String> combos = EnemyAffixCombo.getActiveCombos(entity);
        if (!combos.isEmpty()) {
            Component comboText = createComboList(combos);
            player.sendSystemMessage(comboText);
        }
        
        // 显示难度评估
        String difficulty = EnemyAffixDifficulty.getAdjustedDangerText(entity, player);
        player.sendSystemMessage(Component.literal("§7难度评估: " + difficulty));
        
        // 分隔线
        player.sendSystemMessage(Component.literal("§8━━━━━━━━━━━━━━━━━━━━"));
    }
    
    /**
     * 创建头部信息
     */
    private static Component createHeader(LivingEntity entity, int rarity, int level) {
        String rarityColor = switch (rarity) {
            case 0 -> "§f";
            case 1 -> "§6";
            case 2 -> "§c§l";
            default -> "§f";
        };
        
        String rarityName = switch (rarity) {
            case 0 -> "普通";
            case 1 -> "精英";
            case 2 -> "首领";
            default -> "未知";
        };
        
        String entityName = entity.getName().getString();
        
        return Component.literal("§6§l✦ 击败了 §r" + rarityColor + "[" + rarityName + " Lv." + level + "] " + entityName);
    }
    
    /**
     * 创建词缀列表
     */
    private static Component createAffixList(List<String> affixList) {
        StringBuilder sb = new StringBuilder();
        sb.append("§7词缀: ");
        
        for (int i = 0; i < affixList.size(); i++) {
            String affixName = affixList.get(i);
            
            // 获取词缀颜色
            String color = getAffixColor(affixName);
            
            // 获取翻译后的名称
            String translationKey = "enemy.affix." + affixName.toLowerCase();
            String translatedName = net.minecraft.network.chat.Component.translatable(translationKey).getString();
            
            sb.append(color).append(translatedName);
            
            if (i < affixList.size() - 1) {
                sb.append(" §7| ");
            }
        }
        
        return Component.literal(sb.toString());
    }
    
    /**
     * 创建组合列表
     */
    private static Component createComboList(List<String> combos) {
        StringBuilder sb = new StringBuilder();
        sb.append("§6§l组合: ");
        
        for (int i = 0; i < combos.size(); i++) {
            sb.append(combos.get(i));
            
            if (i < combos.size() - 1) {
                sb.append(" §7+ ");
            }
        }
        
        return Component.literal(sb.toString());
    }
    
    /**
     * 获取词缀颜色
     */
    private static String getAffixColor(String affixName) {
        return switch (affixName.toUpperCase()) {
            // 攻击类
            case "BERSERKER", "DEVASTATOR" -> "§c";
            case "PRECISION", "ASSASSIN" -> "§8§l";
            case "VAMPIRE" -> "§4";
            
            // 防御类
            case "TANK", "ARMORED" -> "§6";
            case "REGENERATION" -> "§2";
            case "PHANTOM" -> "§d";
            case "UNDEAD" -> "§5§l";
            
            // 速度类
            case "SWIFT" -> "§b";
            case "AGILE" -> "§e";
            case "TELEPORTER" -> "§d§l";
            
            // 元素类
            case "INFERNO" -> "§6§l";
            case "STORM" -> "§b§l";
            case "VOID" -> "§5§l";
            case "CURSED" -> "§4§l";
            
            // 特殊类
            case "EXPLOSIVE" -> "§6";
            case "POISONOUS" -> "§5";
            case "FREEZING" -> "§9";
            case "SUMMONER" -> "§e§l";
            case "REFLECTOR" -> "§f§l";
            case "TIMEWARP" -> "§d§l";
            
            default -> "§f";
        };
    }
    
    /**
     * 发送成就解锁通知
     */
    public static void sendAchievementUnlock(Player player, String achievementTitle, String description, String rewardText) {
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l╔══════════════════════════╗"));
        player.sendSystemMessage(Component.literal("§6§l   🏆 成就解锁: §r" + achievementTitle));
        player.sendSystemMessage(Component.literal("§7   " + description));
        player.sendSystemMessage(Component.literal("§a   奖励: " + rewardText));
        player.sendSystemMessage(Component.literal("§6§l╚══════════════════════════╝"));
        player.sendSystemMessage(Component.literal(""));
    }
}
