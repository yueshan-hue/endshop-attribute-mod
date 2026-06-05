package com.endshop.job.achievement;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 敌人击杀成就系统 - 追踪玩家击杀的敌人类型和数量
 */
public class EnemyKillAchievement implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<EnemyKillAchievement>> ACHIEVEMENT_DATA = 
        ATTACHMENT_TYPES.register("enemy_kill_achievement", () -> 
            AttachmentType.serializable(() -> new EnemyKillAchievement())
                .build()
        );
    
    // 成就记录：key=成就ID, value=进度
    private Map<String, Integer> achievements = new HashMap<>();
    
    // 已完成的成就
    private Map<String, Boolean> completedAchievements = new HashMap<>();
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取玩家的成就数据
     */
    public static EnemyKillAchievement get(Player player) {
        return player.getData(ACHIEVEMENT_DATA.get());
    }
    
    public EnemyKillAchievement() {
        initializeAchievements();
    }
    
    /**
     * 初始化成就列表
     */
    private void initializeAchievements() {
        // 等级相关成就
        achievements.put("kill_level_10", 0);   // 击杀10级敌人
        achievements.put("kill_level_20", 0);   // 击杀20级敌人
        achievements.put("kill_level_30", 0);   // 击杀30级敌人
        achievements.put("kill_level_50", 0);   // 击杀50级敌人
        
        // 稀有度相关成就
        achievements.put("kill_elite_10", 0);   // 击杀10个精英
        achievements.put("kill_elite_50", 0);   // 击杀50个精英
        achievements.put("kill_boss_5", 0);     // 击杀5个首领
        achievements.put("kill_boss_20", 0);    // 击杀20个首领
        
        // 特殊成就
        achievements.put("kill_high_level_boss", 0);  // 击杀40级以上首领
    }
    
    /**
     * 记录击杀
     */
    public void recordKill(int enemyLevel, int enemyRarity) {
        boolean updated = false;
        
        // 等级成就
        if (enemyLevel >= 10 && incrementAchievement("kill_level_10")) updated = true;
        if (enemyLevel >= 20 && incrementAchievement("kill_level_20")) updated = true;
        if (enemyLevel >= 30 && incrementAchievement("kill_level_30")) updated = true;
        if (enemyLevel >= 50 && incrementAchievement("kill_level_50")) updated = true;
        
        // 稀有度成就
        if (enemyRarity >= 1) {
            if (incrementAchievement("kill_elite_10")) updated = true;
            if (incrementAchievement("kill_elite_50")) updated = true;
        }
        
        if (enemyRarity >= 2) {
            if (incrementAchievement("kill_boss_5")) updated = true;
            if (incrementAchievement("kill_boss_20")) updated = true;
            
            if (enemyLevel >= 40 && incrementAchievement("kill_high_level_boss")) updated = true;
        }
        
        // 如果更新了成就，可以触发通知
        if (updated) {
            checkAndNotifyCompleted();
        }
    }
    
    /**
     * 增加成就进度
     */
    private boolean incrementAchievement(String achievementId) {
        if (completedAchievements.getOrDefault(achievementId, false)) {
            return false; // 已完成，不再增加
        }
        
        int current = achievements.getOrDefault(achievementId, 0);
        achievements.put(achievementId, current + 1);
        
        // 检查是否完成
        int required = getRequiredCount(achievementId);
        if (current + 1 >= required) {
            completedAchievements.put(achievementId, true);
            return true;
        }
        
        return false;
    }
    
    /**
     * 获取成就所需数量
     */
    private int getRequiredCount(String achievementId) {
        return switch (achievementId) {
            case "kill_level_10" -> 1;
            case "kill_level_20" -> 1;
            case "kill_level_30" -> 1;
            case "kill_level_50" -> 1;
            case "kill_elite_10" -> 10;
            case "kill_elite_50" -> 50;
            case "kill_boss_5" -> 5;
            case "kill_boss_20" -> 20;
            case "kill_high_level_boss" -> 1;
            default -> 1;
        };
    }
    
    /**
     * 检查并通知已完成的成就
     */
    private void checkAndNotifyCompleted() {
        // 这里可以发送聊天消息或显示HUD通知
        for (Map.Entry<String, Boolean> entry : completedAchievements.entrySet()) {
            if (entry.getValue()) {
                String achievementName = getAchievementName(entry.getKey());
                EndshopJob.LOGGER.info("[成就解锁] {}", achievementName);
            }
        }
    }
    
    /**
     * 获取成就名称
     */
    private String getAchievementName(String achievementId) {
        return switch (achievementId) {
            case "kill_level_10" -> "初战告捷 - 击杀10级敌人";
            case "kill_level_20" -> "实力提升 - 击杀20级敌人";
            case "kill_level_30" -> "强者之路 - 击杀30级敌人";
            case "kill_level_50" -> "巅峰挑战 - 击杀50级敌人";
            case "kill_elite_10" -> "精英猎手 - 击杀10个精英敌人";
            case "kill_elite_50" -> "精英终结者 - 击杀50个精英敌人";
            case "kill_boss_5" -> "首领杀手 - 击杀5个首领";
            case "kill_boss_20" -> "首领征服者 - 击杀20个首领";
            case "kill_high_level_boss" -> "传奇之战 - 击杀40级以上首领";
            default -> "未知成就";
        };
    }
    
    /**
     * 获取成就进度文本
     */
    public String getAchievementProgress(String achievementId) {
        int current = achievements.getOrDefault(achievementId, 0);
        int required = getRequiredCount(achievementId);
        boolean completed = completedAchievements.getOrDefault(achievementId, false);
        
        if (completed) {
            return "§a✓ 已完成";
        } else {
            return String.format("§e%d/%d", current, required);
        }
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        
        CompoundTag achievementsTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : achievements.entrySet()) {
            achievementsTag.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("achievements", achievementsTag);
        
        CompoundTag completedTag = new CompoundTag();
        for (Map.Entry<String, Boolean> entry : completedAchievements.entrySet()) {
            completedTag.putBoolean(entry.getKey(), entry.getValue());
        }
        tag.put("completed", completedTag);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("achievements")) {
            CompoundTag achievementsTag = tag.getCompound("achievements");
            for (String key : achievementsTag.getAllKeys()) {
                achievements.put(key, achievementsTag.getInt(key));
            }
        }
        
        if (tag.contains("completed")) {
            CompoundTag completedTag = tag.getCompound("completed");
            for (String key : completedTag.getAllKeys()) {
                completedAchievements.put(key, completedTag.getBoolean(key));
            }
        }
    }
}
