package com.endshop.job.battlepass;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 通行证数据模型
 * 存储玩家通行证进度、等级、奖励等信息
 */
public class BattlePassData implements INBTSerializable<CompoundTag> {
    
    private UUID playerId;
    private String seasonId;           // 赛季ID (如 "season_1_awakening")
    private int currentLevel;          // 当前通行证等级 (1-60)
    private int totalXP;               // 累计经验值
    private int seasonXP;              // 本赛季经验值
    private boolean premiumUnlocked;   // 是否解锁高级通行证
    private List<Integer> claimedRewards;  // 已领取的奖励等级列表
    
    // 任务系统
    private Map<String, MissionData> activeMissions;  // 活跃任务
    private List<String> completedMissions;           // 已完成任务
    
    // 统计数据
    private Map<String, Integer> statistics;          // 通行证统计数据
    
    /**
     * 任务数据
     */
    public static class MissionData {
        public String missionId;
        public String missionType;     // kill, collect, craft, explore等
        public int targetAmount;       // 目标数量
        public int currentAmount;      // 当前进度
        public int rewardXP;           // 奖励经验
        public boolean completed;
        public long startTime;         // 开始时间
        public long endTime;           // 结束时间(0表示不限制)
        
        public MissionData(String missionId, String missionType, int targetAmount, int rewardXP) {
            this.missionId = missionId;
            this.missionType = missionType;
            this.targetAmount = targetAmount;
            this.rewardXP = rewardXP;
            this.currentAmount = 0;
            this.completed = false;
            this.startTime = System.currentTimeMillis();
            this.endTime = 0;
        }
    }
    
    /**
     * 奖励数据
     */
    public static class RewardData {
        public int level;              // 奖励等级
        public ItemStack rewardItem;   // 奖励物品
        public int quantity;           // 数量
        public boolean isPremium;      // 是否高级通行证专属
        public String description;     // 描述
        
        public RewardData(int level, ItemStack rewardItem, int quantity, boolean isPremium) {
            this.level = level;
            this.rewardItem = rewardItem;
            this.quantity = quantity;
            this.isPremium = isPremium;
            this.description = "";
        }
    }
    
    public BattlePassData(UUID playerId, String seasonId) {
        this.playerId = playerId;
        this.seasonId = seasonId;
        this.currentLevel = 1;
        this.totalXP = 0;
        this.seasonXP = 0;
        this.premiumUnlocked = false;
        this.claimedRewards = new ArrayList<>();
        this.activeMissions = new HashMap<>();
        this.completedMissions = new ArrayList<>();
        this.statistics = new HashMap<>();
    }
    
    /**
     * 添加经验值
     */
    public int addXP(int xp) {
        this.totalXP += xp;
        this.seasonXP += xp;
        
        int levelGain = 0;
        int xpForNextLevel = getXpForNextLevel();
        
        // 检查是否可以升级
        while (this.seasonXP >= xpForNextLevel && this.currentLevel < 60) {
            this.seasonXP -= xpForNextLevel;
            this.currentLevel++;
            levelGain++;
            xpForNextLevel = getXpForNextLevel();
        }
        
        return levelGain;
    }
    
    /**
     * 获取下一等级所需经验
     */
    private int getXpForNextLevel() {
        // 经验需求曲线: 随等级递增
        // 1-10级: 100 XP
        // 11-20级: 150 XP
        // 21-30级: 200 XP
        // 31-40级: 250 XP
        // 41-50级: 300 XP
        // 51-60级: 350 XP
        if (currentLevel <= 10) return 100;
        if (currentLevel <= 20) return 150;
        if (currentLevel <= 30) return 200;
        if (currentLevel <= 40) return 250;
        if (currentLevel <= 50) return 300;
        return 350;
    }
    
    /**
     * 领取奖励
     */
    public boolean claimReward(int level) {
        if (level > currentLevel) {
            return false; // 等级不够
        }
        
        if (claimedRewards.contains(level)) {
            return false; // 已领取
        }
        
        claimedRewards.add(level);
        return true;
    }
    
    /**
     * 检查是否可以领取奖励
     */
    public boolean canClaimReward(int level, boolean isPremium) {
        if (level > currentLevel) {
            return false;
        }
        
        if (claimedRewards.contains(level)) {
            return false;
        }
        
        if (isPremium && !premiumUnlocked) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 更新任务进度
     */
    public void updateMissionProgress(String missionId, int amount) {
        MissionData mission = activeMissions.get(missionId);
        if (mission != null && !mission.completed) {
            mission.currentAmount += amount;
            
            if (mission.currentAmount >= mission.targetAmount) {
                mission.completed = true;
                completedMissions.add(missionId);
                
                // 给予经验奖励
                addXP(mission.rewardXP);
            }
        }
    }
    
    /**
     * 检查并刷新任务
     */
    public void checkAndRefreshMissions() {
        long currentTime = System.currentTimeMillis();
        
        // 移除过期任务
        activeMissions.entrySet().removeIf(entry -> {
            MissionData mission = entry.getValue();
            return mission.endTime > 0 && currentTime > mission.endTime;
        });
    }
    
    /**
     * 序列化到NBT(实现INBTSerializable接口)
     */
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return saveToNBT();
    }
    
    /**
     * 从NBT反序列化(实现INBTSerializable接口)
     */
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.currentLevel = tag.getInt("currentLevel");
        this.totalXP = tag.getInt("totalXP");
        this.seasonXP = tag.getInt("seasonXP");
        this.premiumUnlocked = tag.getBoolean("premiumUnlocked");
        
        // 加载已领取奖励
        ListTag claimedList = tag.getList("claimedRewards", Tag.TAG_INT);
        this.claimedRewards.clear();
        for (int i = 0; i < claimedList.size(); i++) {
            this.claimedRewards.add(claimedList.getInt(i));
        }
        
        // 加载活跃任务
        this.activeMissions.clear();
        CompoundTag missionsTag = tag.getCompound("activeMissions");
        for (String key : missionsTag.getAllKeys()) {
            CompoundTag missionTag = missionsTag.getCompound(key);
            MissionData mission = new MissionData(
                key,
                missionTag.getString("missionType"),
                missionTag.getInt("targetAmount"),
                missionTag.getInt("rewardXP")
            );
            mission.currentAmount = missionTag.getInt("currentAmount");
            mission.completed = missionTag.getBoolean("completed");
            mission.startTime = missionTag.getLong("startTime");
            mission.endTime = missionTag.getLong("endTime");
            this.activeMissions.put(key, mission);
        }
        
        // 加载已完成任务
        this.completedMissions.clear();
        ListTag completedList = tag.getList("completedMissions", Tag.TAG_STRING);
        for (int i = 0; i < completedList.size(); i++) {
            this.completedMissions.add(completedList.getString(i));
        }
    }
    
    /**
     * 保存到NBT(公共方法)
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        
        tag.putString("playerId", playerId.toString());
        tag.putString("seasonId", seasonId);
        tag.putInt("currentLevel", currentLevel);
        tag.putInt("totalXP", totalXP);
        tag.putInt("seasonXP", seasonXP);
        tag.putBoolean("premiumUnlocked", premiumUnlocked);
        
        // 保存已领取奖励
        ListTag claimedList = new ListTag();
        for (int level : claimedRewards) {
            claimedList.add(net.minecraft.nbt.IntTag.valueOf(level));
        }
        tag.put("claimedRewards", claimedList);
        
        // 保存活跃任务
        CompoundTag missionsTag = new CompoundTag();
        for (Map.Entry<String, MissionData> entry : activeMissions.entrySet()) {
            CompoundTag missionTag = new CompoundTag();
            MissionData mission = entry.getValue();
            missionTag.putString("missionType", mission.missionType);
            missionTag.putInt("targetAmount", mission.targetAmount);
            missionTag.putInt("currentAmount", mission.currentAmount);
            missionTag.putInt("rewardXP", mission.rewardXP);
            missionTag.putBoolean("completed", mission.completed);
            missionTag.putLong("startTime", mission.startTime);
            missionTag.putLong("endTime", mission.endTime);
            missionsTag.put(entry.getKey(), missionTag);
        }
        tag.put("activeMissions", missionsTag);
        
        // 保存已完成任务
        ListTag completedList = new ListTag();
        for (String missionId : completedMissions) {
            completedList.add(net.minecraft.nbt.StringTag.valueOf(missionId));
        }
        tag.put("completedMissions", completedList);
        
        return tag;
    }
    
    /**
     * 从NBT加载(静态工厂方法,用于初始化)
     */
    public static BattlePassData loadFromNBT(CompoundTag tag, UUID playerId, String seasonId) {
        BattlePassData data = new BattlePassData(playerId, seasonId);
        data.deserializeNBT(null, tag);
        return data;
    }
    
    // Getters and Setters
    public UUID getPlayerId() { return playerId; }
    public String getSeasonId() { return seasonId; }
    public int getCurrentLevel() { return currentLevel; }
    public int getTotalXP() { return totalXP; }
    public int getSeasonXP() { return seasonXP; }
    public int getRequiredXpForNextLevel() { return getXpForNextLevel(); }
    public boolean isPremiumUnlocked() { return premiumUnlocked; }
    public List<Integer> getClaimedRewards() { return claimedRewards; }
    public Map<String, MissionData> getActiveMissions() { return activeMissions; }
    public List<String> getCompletedMissions() { return completedMissions; }
    
    public void setPremiumUnlocked(boolean premiumUnlocked) { 
        this.premiumUnlocked = premiumUnlocked; 
    }
    
    public void setSeasonId(String seasonId) { 
        this.seasonId = seasonId; 
    }
    
    // ==================== 界面需要的方法 ====================
    
    /**
     * 获取当前等级（简化方法）
     */
    public int getLevel() {
        return currentLevel;
    }
    
    /**
     * 获取当前经验值
     */
    public int getCurrentExp() {
        return seasonXP;
    }
    
    /**
     * 获取升级所需经验值
     */
    public int getRequiredExp() {
        return getXpForNextLevel();
    }
    
    /**
     * 获取等级进度（0.0 - 1.0）
     */
    public float getLevelProgress() {
        int required = getXpForNextLevel();
        if (required == 0) return 1.0f;
        return (float) seasonXP / required;
    }
    
    /**
     * 获取当前等级的奖励列表（用于界面显示）
     */
    public java.util.List<BattlePassReward> getCurrentRewards() {
        java.util.List<BattlePassReward> rewards = new ArrayList<>();
        
        // 根据当前等级生成4个奖励
        // 奖励1: 基础资源
        rewards.add(new BattlePassReward(
            "building_reward",
            "建筑许可",
            "解锁新的建筑蓝图",
            claimedRewards.contains(currentLevel)
        ));
        
        // 奖励2: 材料
        rewards.add(new BattlePassReward(
            "material_reward",
            "稀有材料包",
            "包含各种稀有材料",
            claimedRewards.contains(currentLevel * 10 + 1)
        ));
        
        // 奖励3: 装备
        rewards.add(new BattlePassReward(
            "equipment_reward",
            "装备强化石",
            "用于强化装备",
            claimedRewards.contains(currentLevel * 10 + 2)
        ));
        
        // 奖励4: 货币
        rewards.add(new BattlePassReward(
            "currency_reward",
            "龙门币",
            "游戏内货币",
            claimedRewards.contains(currentLevel * 10 + 3)
        ));
        
        return rewards;
    }
}
