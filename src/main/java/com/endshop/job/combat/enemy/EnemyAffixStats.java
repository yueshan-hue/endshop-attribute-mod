package com.endshop.job.combat.enemy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * 敌人词缀统计数据
 * 记录玩家击杀的带有各种词缀的敌人数量
 */
public class EnemyAffixStats {
    
    private static final String STATS_KEY = "EnemyAffixStats";
    
    // 记录每种词缀的击杀数
    private Map<String, Integer> affixKillCounts = new HashMap<>();
    
    // 总击杀数
    private int totalKills = 0;
    
    // 首领击杀数
    private int bossKills = 0;
    
    /**
     * 从玩家数据加载统计
     */
    public static EnemyAffixStats get(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        
        if (!persistentData.contains(STATS_KEY)) {
            return new EnemyAffixStats();
        }
        
        CompoundTag statsTag = persistentData.getCompound(STATS_KEY);
        EnemyAffixStats stats = new EnemyAffixStats();
        
        stats.totalKills = statsTag.getInt("TotalKills");
        stats.bossKills = statsTag.getInt("BossKills");
        
        // 加载词缀击杀数
        CompoundTag affixCounts = statsTag.getCompound("AffixCounts");
        for (String key : affixCounts.getAllKeys()) {
            stats.affixKillCounts.put(key, affixCounts.getInt(key));
        }
        
        return stats;
    }
    
    /**
     * 保存统计到玩家数据
     */
    public void save(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag statsTag = new CompoundTag();
        
        statsTag.putInt("TotalKills", totalKills);
        statsTag.putInt("BossKills", bossKills);
        
        // 保存词缀击杀数
        CompoundTag affixCounts = new CompoundTag();
        for (Map.Entry<String, Integer> entry : affixKillCounts.entrySet()) {
            affixCounts.putInt(entry.getKey(), entry.getValue());
        }
        statsTag.put("AffixCounts", affixCounts);
        
        persistentData.put(STATS_KEY, statsTag);
    }
    
    /**
     * 记录击杀
     */
    public void recordKill(String affixName, boolean isBoss) {
        totalKills++;
        
        if (isBoss) {
            bossKills++;
        }
        
        if (affixName != null && !affixName.isEmpty()) {
            affixKillCounts.merge(affixName, 1, Integer::sum);
        }
    }
    
    /**
     * 获取某词缀的击杀数
     */
    public int getKillCount(String affixName) {
        return affixKillCounts.getOrDefault(affixName, 0);
    }
    
    /**
     * 获取总击杀数
     */
    public int getTotalKills() {
        return totalKills;
    }
    
    /**
     * 获取首领击杀数
     */
    public int getBossKills() {
        return bossKills;
    }
    
    /**
     * 获取所有词缀击杀统计
     */
    public Map<String, Integer> getAllStats() {
        return new HashMap<>(affixKillCounts);
    }
    
    /**
     * 获取成就文本
     */
    public String getAchievementText() {
        StringBuilder sb = new StringBuilder();
        sb.append("§6=== 词缀猎杀统计 ===\n");
        sb.append("§7总击杀: §f").append(totalKills).append("\n");
        sb.append("§7首领击杀: §f").append(bossKills).append("\n\n");
        
        if (affixKillCounts.isEmpty()) {
            sb.append("§8暂无词缀击杀记录");
        } else {
            sb.append("§6词缀击杀:\n");
            
            // 按击杀数排序
            affixKillCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    String affixName = entry.getKey();
                    int count = entry.getValue();
                    
                    // 获取词缀颜色
                    String color = getAffixColor(affixName);
                    sb.append(color).append("- ").append(translateAffixName(affixName))
                      .append("§7: §f").append(count).append(" 次\n");
                });
        }
        
        return sb.toString();
    }
    
    /**
     * 获取词缀颜色
     */
    private String getAffixColor(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "BERSERKER", "DEVASTATOR" -> "§c";
            case "PRECISION", "ASSASSIN" -> "§8§l";
            case "VAMPIRE" -> "§4";
            case "TANK", "ARMORED" -> "§6";
            case "REGENERATION" -> "§2";
            case "PHANTOM" -> "§d";
            case "UNDEAD" -> "§5§l";
            case "SWIFT" -> "§b";
            case "AGILE" -> "§e";
            case "TELEPORTER" -> "§d§l";
            case "INFERNO" -> "§6§l";
            case "STORM" -> "§b§l";
            case "VOID" -> "§5§l";
            case "CURSED" -> "§4§l";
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
     * 翻译词缀名称
     */
    private String translateAffixName(String affixName) {
        // 这里可以集成翻译系统，暂时返回原名
        return affixName;
    }
}
