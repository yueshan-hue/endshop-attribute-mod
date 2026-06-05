package com.endshop.job.battlepass;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

/**
 * 通行证管理器
 * 管理所有赛季、奖励配置和玩家进度
 */
public class BattlePassManager {
    
    // 所有赛季配置
    private static final Map<String, SeasonConfig> SEASON_CONFIGS = new HashMap<>();
    
    // 玩家通行证数据缓存
    private static final Map<UUID, BattlePassData> playerPassData = new HashMap<>();
    
    // 当前活跃赛季
    private static String currentSeasonId = "season_1_awakening";
    
    /**
     * 赛季配置
     */
    public static class SeasonConfig {
        public String seasonId;
        public String seasonName;         // 赛季名称
        public String seasonSubtitle;     // 副标题
        public int maxLevel;              // 最大等级
        public int totalMissions;         // 总任务数
        public List<BattlePassData.RewardData> freeRewards;    // 免费奖励
        public List<BattlePassData.RewardData> premiumRewards; // 高级奖励
        public boolean isNew;             // 是否为新赛季
        
        public SeasonConfig(String seasonId, String seasonName, String seasonSubtitle, 
                           int maxLevel, int totalMissions, boolean isNew) {
            this.seasonId = seasonId;
            this.seasonName = seasonName;
            this.seasonSubtitle = seasonSubtitle;
            this.maxLevel = maxLevel;
            this.totalMissions = totalMissions;
            this.isNew = isNew;
            this.freeRewards = new ArrayList<>();
            this.premiumRewards = new ArrayList<>();
        }
        
        public void addFreeReward(int level, ItemStack item, int quantity) {
            freeRewards.add(new BattlePassData.RewardData(level, item, quantity, false));
        }
        
        public void addPremiumReward(int level, ItemStack item, int quantity) {
            premiumRewards.add(new BattlePassData.RewardData(level, item, quantity, true));
        }
    }
    
    /**
     * 初始化所有赛季配置
     */
    public static void initializeSeasons() {
        // 赛季1: 唤醒
        SeasonConfig season1 = new SeasonConfig(
            "season_1_awakening",
            "协议通行证·唤醒",
            "觉醒之旅",
            60,  // 最大等级
            91,  // 总任务数
            false // 不是新赛季
        );
        
        // 添加免费奖励示例
        season1.addFreeReward(1, new ItemStack(Items.IRON_INGOT, 10), 10);
        season1.addFreeReward(5, new ItemStack(Items.DIAMOND, 2), 2);
        season1.addFreeReward(10, new ItemStack(Items.EXPERIENCE_BOTTLE, 5), 5);
        season1.addFreeReward(15, new ItemStack(Items.GOLDEN_APPLE, 1), 1);
        season1.addFreeReward(20, new ItemStack(Items.DIAMOND_SWORD, 1), 1);
        season1.addFreeReward(30, new ItemStack(Items.NETHERITE_INGOT, 1), 1);
        season1.addFreeReward(40, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1), 1);
        season1.addFreeReward(50, new ItemStack(Items.DIAMOND, 10), 10);
        season1.addFreeReward(60, new ItemStack(Items.NETHERITE_INGOT, 3), 3);
        
        // 添加高级奖励示例
        season1.addPremiumReward(3, new ItemStack(Items.DIAMOND, 5), 5);
        season1.addPremiumReward(8, new ItemStack(Items.NETHERITE_SCRAP, 2), 2);
        season1.addPremiumReward(12, new ItemStack(Items.EXPERIENCE_BOTTLE, 10), 10);
        season1.addPremiumReward(18, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2), 2);
        season1.addPremiumReward(25, new ItemStack(Items.NETHERITE_INGOT, 2), 2);
        season1.addPremiumReward(35, new ItemStack(Items.DIAMOND, 20), 20);
        season1.addPremiumReward(45, new ItemStack(Items.NETHERITE_INGOT, 5), 5);
        season1.addPremiumReward(55, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3), 3);
        season1.addPremiumReward(60, new ItemStack(Items.NETHERITE_INGOT, 10), 10);
        
        SEASON_CONFIGS.put(season1.seasonId, season1);
        
        // 赛季2: 暗流
        SeasonConfig season2 = new SeasonConfig(
            "season_2_undercurrent",
            "协议通行证·暗流",
            "暗流涌动",
            60,
            91,
            false
        );
        
        // 赛季2奖励配置(类似赛季1,可以不同)
        season2.addFreeReward(1, new ItemStack(Items.IRON_INGOT, 15), 15);
        season2.addFreeReward(10, new ItemStack(Items.DIAMOND, 3), 3);
        season2.addFreeReward(20, new ItemStack(Items.DIAMOND_AXE, 1), 1);
        season2.addFreeReward(30, new ItemStack(Items.NETHERITE_INGOT, 2), 2);
        season2.addFreeReward(40, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2), 2);
        season2.addFreeReward(60, new ItemStack(Items.NETHERITE_INGOT, 5), 5);
        
        season2.addPremiumReward(5, new ItemStack(Items.DIAMOND, 8), 8);
        season2.addPremiumReward(15, new ItemStack(Items.NETHERITE_SCRAP, 3), 3);
        season2.addPremiumReward(25, new ItemStack(Items.NETHERITE_INGOT, 3), 3);
        season2.addPremiumReward(35, new ItemStack(Items.DIAMOND, 25), 25);
        season2.addPremiumReward(50, new ItemStack(Items.NETHERITE_INGOT, 8), 8);
        season2.addPremiumReward(60, new ItemStack(Items.NETHERITE_INGOT, 15), 15);
        
        SEASON_CONFIGS.put(season2.seasonId, season2);
        
        // 赛季3: 怒潮 (NEW)
        SeasonConfig season3 = new SeasonConfig(
            "season_3_raging_tide",
            "协议通行证·怒潮",
            "怒潮来袭",
            60,
            91,
            true // 标记为新赛季
        );
        
        // 赛季3奖励配置
        season3.addFreeReward(1, new ItemStack(Items.IRON_INGOT, 20), 20);
        season3.addFreeReward(10, new ItemStack(Items.DIAMOND, 5), 5);
        season3.addFreeReward(20, new ItemStack(Items.DIAMOND_PICKAXE, 1), 1);
        season3.addFreeReward(30, new ItemStack(Items.NETHERITE_INGOT, 3), 3);
        season3.addFreeReward(40, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3), 3);
        season3.addFreeReward(50, new ItemStack(Items.DIAMOND, 30), 30);
        season3.addFreeReward(60, new ItemStack(Items.NETHERITE_INGOT, 8), 8);
        
        season3.addPremiumReward(5, new ItemStack(Items.DIAMOND, 10), 10);
        season3.addPremiumReward(15, new ItemStack(Items.NETHERITE_SCRAP, 5), 5);
        season3.addPremiumReward(25, new ItemStack(Items.NETHERITE_INGOT, 5), 5);
        season3.addPremiumReward(35, new ItemStack(Items.DIAMOND, 30), 30);
        season3.addPremiumReward(45, new ItemStack(Items.NETHERITE_INGOT, 10), 10);
        season3.addPremiumReward(55, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 5), 5);
        season3.addPremiumReward(60, new ItemStack(Items.NETHERITE_INGOT, 20), 20);
        
        SEASON_CONFIGS.put(season3.seasonId, season3);
        
        EndshopJob.LOGGER.info("[通行证] 已初始化 {} 个赛季配置", SEASON_CONFIGS.size());
    }
    
    /**
     * 获取或创建玩家通行证数据
     */
    public static BattlePassData getOrCreatePlayerData(UUID playerId) {
        if (!playerPassData.containsKey(playerId)) {
            playerPassData.put(playerId, new BattlePassData(playerId, currentSeasonId));
        }
        return playerPassData.get(playerId);
    }
    
    /**
     * 获取玩家通行证数据
     */
    public static BattlePassData getPlayerData(UUID playerId) {
        return playerPassData.get(playerId);
    }
    
    /**
     * 获取当前赛季配置
     */
    public static SeasonConfig getCurrentSeason() {
        return SEASON_CONFIGS.get(currentSeasonId);
    }
    
    /**
     * 获取指定赛季配置
     */
    public static SeasonConfig getSeasonConfig(String seasonId) {
        return SEASON_CONFIGS.get(seasonId);
    }
    
    /**
     * 获取所有赛季配置
     */
    public static Map<String, SeasonConfig> getAllSeasons() {
        return SEASON_CONFIGS;
    }
    
    /**
     * 设置当前赛季
     */
    public static void setCurrentSeason(String seasonId) {
        if (SEASON_CONFIGS.containsKey(seasonId)) {
            currentSeasonId = seasonId;
            EndshopJob.LOGGER.info("[通行证] 当前赛季已切换为: {}", seasonId);
        }
    }
    
    /**
     * 为玩家添加经验值
     */
    public static int addPlayerXP(UUID playerId, int xp) {
        BattlePassData data = getOrCreatePlayerData(playerId);
        
        // 确保玩家在当前赛季
        if (!data.getSeasonId().equals(currentSeasonId)) {
            data.setSeasonId(currentSeasonId);
            data.getClaimedRewards().clear(); // 新赛季清空已领取奖励
        }
        
        int levelGain = data.addXP(xp);
        
        if (levelGain > 0) {
            EndshopJob.LOGGER.debug("[通行证] 玩家 {} 通行证等级提升 {} 级, 当前等级: {}", 
                playerId, levelGain, data.getCurrentLevel());
        }
        
        return levelGain;
    }
    
    /**
     * 领取奖励
     */
    public static ItemStack claimReward(UUID playerId, int level, boolean isPremium) {
        BattlePassData data = getPlayerData(playerId);
        if (data == null) {
            return ItemStack.EMPTY;
        }
        
        if (!data.canClaimReward(level, isPremium)) {
            return ItemStack.EMPTY;
        }
        
        SeasonConfig season = getCurrentSeason();
        List<BattlePassData.RewardData> rewards = isPremium ? season.premiumRewards : season.freeRewards;
        
        for (BattlePassData.RewardData reward : rewards) {
            if (reward.level == level) {
                if (data.claimReward(level)) {
                    EndshopJob.LOGGER.debug("[通行证] 玩家 {} 领取了 {} 通行证等级 {} 的奖励", 
                        playerId, isPremium ? "高级" : "免费", level);
                    return reward.rewardItem.copy();
                }
            }
        }
        
        return ItemStack.EMPTY;
    }
    
    /**
     * 解锁高级通行证
     */
    public static void unlockPremium(UUID playerId) {
        BattlePassData data = getOrCreatePlayerData(playerId);
        data.setPremiumUnlocked(true);
        EndshopJob.LOGGER.info("[通行证] 玩家 {} 解锁了高级通行证", playerId);
    }
    
    /**
     * 更新任务进度
     */
    public static void updateMissionProgress(UUID playerId, String missionType, int amount) {
        BattlePassData data = getPlayerData(playerId);
        if (data == null) {
            return;
        }
        
        // 更新所有匹配类型的任务
        for (BattlePassData.MissionData mission : data.getActiveMissions().values()) {
            if (mission.missionType.equals(missionType) && !mission.completed) {
                data.updateMissionProgress(mission.missionId, amount);
            }
        }
    }
    
    /**
     * 生成每日任务
     */
    public static void generateDailyMissions(UUID playerId) {
        BattlePassData data = getOrCreatePlayerData(playerId);
        data.checkAndRefreshMissions();
        
        // 如果活跃任务少于3个,生成新任务
        if (data.getActiveMissions().size() < 3) {
            String[] missionTypes = {"kill", "collect", "craft", "explore", "mine"};
            Random random = new Random();
            
            for (int i = data.getActiveMissions().size(); i < 3; i++) {
                String type = missionTypes[random.nextInt(missionTypes.length)];
                String missionId = type + "_" + System.currentTimeMillis() + "_" + i;
                int targetAmount = 5 + random.nextInt(15); // 5-19
                int rewardXP = 20 + random.nextInt(30);    // 20-49
                
                BattlePassData.MissionData mission = new BattlePassData.MissionData(
                    missionId, type, targetAmount, rewardXP
                );
                mission.endTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000); // 24小时后过期
                
                data.getActiveMissions().put(missionId, mission);
            }
            
            EndshopJob.LOGGER.debug("[通行证] 为玩家 {} 生成了 {} 个每日任务", 
                playerId, data.getActiveMissions().size());
        }
    }
    
    /**
     * 保存所有玩家数据到NBT
     */
    public static CompoundTag saveAllData() {
        CompoundTag tag = new CompoundTag();
        tag.putString("currentSeason", currentSeasonId);
        
        CompoundTag playersTag = new CompoundTag();
        for (Map.Entry<UUID, BattlePassData> entry : playerPassData.entrySet()) {
            playersTag.put(entry.getKey().toString(), entry.getValue().saveToNBT());
        }
        tag.put("players", playersTag);
        
        return tag;
    }
    
    /**
     * 从NBT加载所有玩家数据
     */
    public static void loadAllData(CompoundTag tag) {
        if (tag == null) {
            return;
        }
        
        currentSeasonId = tag.getString("currentSeason");
        
        CompoundTag playersTag = tag.getCompound("players");
        for (String key : playersTag.getAllKeys()) {
            try {
                UUID playerId = UUID.fromString(key);
                CompoundTag playerTag = playersTag.getCompound(key);
                BattlePassData data = BattlePassData.loadFromNBT(playerTag, playerId, currentSeasonId);
                playerPassData.put(playerId, data);
            } catch (Exception e) {
                EndshopJob.LOGGER.warn("[通行证] 加载玩家数据失败: {}", key);
            }
        }
        
        EndshopJob.LOGGER.info("[通行证] 已加载 {} 个玩家的通行证数据", playerPassData.size());
    }
    
    /**
     * 清除玩家缓存(用于赛季切换或服务器重启)
     */
    public static void clearPlayerCache() {
        playerPassData.clear();
    }
}
