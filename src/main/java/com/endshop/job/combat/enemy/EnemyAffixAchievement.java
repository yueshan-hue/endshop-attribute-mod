package com.endshop.job.combat.enemy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 敌人词缀成就系统
 * 玩家完成特定词缀相关的挑战可获得成就和奖励
 */
public class EnemyAffixAchievement {
    
    private static final String ACHIEVEMENT_KEY = "EnemyAffixAchievements";
    
    // 已完成的成就列表
    private Map<String, Boolean> completedAchievements = new HashMap<>();
    
    /**
     * 从玩家数据加载成就
     */
    public static EnemyAffixAchievement get(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        
        if (!persistentData.contains(ACHIEVEMENT_KEY)) {
            return new EnemyAffixAchievement();
        }
        
        CompoundTag achievementTag = persistentData.getCompound(ACHIEVEMENT_KEY);
        EnemyAffixAchievement achievement = new EnemyAffixAchievement();
        
        // 加载已完成的成就
        for (String key : achievementTag.getAllKeys()) {
            achievement.completedAchievements.put(key, achievementTag.getBoolean(key));
        }
        
        return achievement;
    }
    
    /**
     * 保存成就到玩家数据
     */
    public void save(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag achievementTag = new CompoundTag();
        
        for (Map.Entry<String, Boolean> entry : completedAchievements.entrySet()) {
            achievementTag.putBoolean(entry.getKey(), entry.getValue());
        }
        
        persistentData.put(ACHIEVEMENT_KEY, achievementTag);
    }
    
    /**
     * 检查并解锁成就
     */
    public boolean checkAndUnlock(Player player, String affixName, int killCount) {
        boolean unlocked = false;
        
        // 检查各种成就条件
        if (killCount >= 10 && !isCompleted("FIRST_BLOOD_" + affixName)) {
            unlockAchievement(player, "FIRST_BLOOD_" + affixName, 
                "初出茅庐", "击杀10个带有" + translateAffix(affixName) + "词缀的敌人");
            unlocked = true;
        }
        
        if (killCount >= 50 && !isCompleted("HUNTER_" + affixName)) {
            unlockAchievement(player, "HUNTER_" + affixName, 
                "猎杀者", "击杀50个带有" + translateAffix(affixName) + "词缀的敌人");
            unlocked = true;
        }
        
        if (killCount >= 100 && !isCompleted("MASTER_" + affixName)) {
            unlockAchievement(player, "MASTER_" + affixName, 
                "大师", "击杀100个带有" + translateAffix(affixName) + "词缀的敌人");
            unlocked = true;
        }
        
        return unlocked;
    }
    
    /**
     * 解锁成就并给予奖励
     */
    private void unlockAchievement(Player player, String achievementId, String title, String description) {
        completedAchievements.put(achievementId, true);
        
        // 发送成就通知
        player.sendSystemMessage(Component.literal("§6§l[成就解锁] §r" + title));
        player.sendSystemMessage(Component.literal("§7" + description));
        
        // 给予奖励
        giveAchievementReward(player, achievementId);
        
        // 保存成就
        save(player);
    }
    
    /**
     * 给予成就奖励
     */
    private void giveAchievementReward(Player player, String achievementId) {
        // 根据成就类型给予不同奖励
        if (achievementId.startsWith("FIRST_BLOOD_")) {
            // 初出茅庐：经验瓶 x5
            var expBottles = new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.EXPERIENCE_BOTTLE, 5
            );
            player.getInventory().add(expBottles);
            player.sendSystemMessage(Component.literal("§a奖励：经验瓶 x5"));
            
        } else if (achievementId.startsWith("HUNTER_")) {
            // 猎杀者：钻石 x3
            var diamonds = new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.DIAMOND, 3
            );
            player.getInventory().add(diamonds);
            player.sendSystemMessage(Component.literal("§a奖励：钻石 x3"));
            
        } else if (achievementId.startsWith("MASTER_")) {
            // 大师：附魔金苹果 x1
            var goldenApple = new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE, 1
            );
            player.getInventory().add(goldenApple);
            player.sendSystemMessage(Component.literal("§a奖励：附魔金苹果 x1"));
        }
    }
    
    /**
     * 检查成就是否已完成
     */
    public boolean isCompleted(String achievementId) {
        return completedAchievements.getOrDefault(achievementId, false);
    }
    
    /**
     * 获取成就进度文本
     */
    public String getProgressText(String affixName, int currentKills) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("§6=== ").append(translateAffix(affixName)).append(" 成就进度 ===\n");
        
        // 初出茅庐
        boolean firstBlood = isCompleted("FIRST_BLOOD_" + affixName);
        sb.append(firstBlood ? "§a✓" : "§7○").append(" 初出茅庐: ")
          .append(Math.min(currentKills, 10)).append("/10\n");
        
        // 猎杀者
        boolean hunter = isCompleted("HUNTER_" + affixName);
        sb.append(hunter ? "§a✓" : "§7○").append(" 猎杀者: ")
          .append(Math.min(currentKills, 50)).append("/50\n");
        
        // 大师
        boolean master = isCompleted("MASTER_" + affixName);
        sb.append(master ? "§a✓" : "§7○").append(" 大师: ")
          .append(Math.min(currentKills, 100)).append("/100\n");
        
        return sb.toString();
    }
    
    /**
     * 翻译词缀名称
     */
    private String translateAffix(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "BERSERKER" -> "狂战士";
            case "DEVASTATOR" -> "毁灭者";
            case "PRECISION" -> "精准";
            case "ASSASSIN" -> "刺客";
            case "VAMPIRE" -> "吸血";
            case "TANK" -> "坦克";
            case "ARMORED" -> "重甲";
            case "REGENERATION" -> "再生";
            case "PHANTOM" -> "幻影";
            case "UNDEAD" -> "不死";
            case "SWIFT" -> "迅捷";
            case "AGILE" -> "敏捷";
            case "TELEPORTER" -> "瞬移者";
            case "INFERNO" -> "地狱火";
            case "STORM" -> "风暴";
            case "VOID" -> "虚空";
            case "CURSED" -> "诅咒";
            case "EXPLOSIVE" -> "爆炸";
            case "POISONOUS" -> "剧毒";
            case "FREEZING" -> "冰冻";
            case "SUMMONER" -> "召唤师";
            case "REFLECTOR" -> "反射";
            case "TIMEWARP" -> "时空扭曲";
            default -> affixName;
        };
    }
}
