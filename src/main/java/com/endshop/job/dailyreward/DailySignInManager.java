package com.endshop.job.dailyreward;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.DailySignInConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

/**
 * 每日签到管理器
 * 管理签到奖励配置和玩家签到逻辑
 */
public class DailySignInManager {
    
    // 7天签到奖励配置
    private static final Map<Integer, SignInReward> REWARD_CONFIG = new HashMap<>();
    
    // 连续签到额外奖励
    private static final Map<Integer, SignInReward> STREAK_BONUS_CONFIG = new HashMap<>();
    
    /**
     * 签到奖励数据
     */
    public static class SignInReward {
        public ItemStack item;
        public int quantity;
        public String description;
        public boolean isRare; // 是否稀有奖励
        
        public SignInReward(ItemStack item, int quantity, String description, boolean isRare) {
            this.item = item;
            this.quantity = quantity;
            this.description = description;
            this.isRare = isRare;
        }
    }
    
    /**
     * 初始化奖励配置(从配置文件加载)
     */
    public static void initializeRewards() {
        try {
            if (!DailySignInConfig.INSTANCE.isSignInSystemEnabled()) {
                EndshopJob.LOGGER.info("[每日签到] 签到系统已禁用");
                return;
            }
        } catch (IllegalStateException e) {
            // 配置尚未加载，使用默认值继续
            EndshopJob.LOGGER.warn("[每日签到] 配置尚未加载，使用默认设置");
        }
        
        // 从配置文件加载7天循环奖励
        loadDailyRewards();
        
        // 从配置文件加载连续签到额外奖励
        loadStreakBonuses();
        
        EndshopJob.LOGGER.info("[每日签到] 已从配置文件加载签到奖励");
    }
    
    /**
     * 从配置文件加载每日奖励
     */
    private static void loadDailyRewards() {
        REWARD_CONFIG.clear();
        
        try {
            DailySignInConfig config = DailySignInConfig.INSTANCE;
            
            REWARD_CONFIG.put(1, createReward(config.getDay1Reward(), "第1天奖励"));
            REWARD_CONFIG.put(2, createReward(config.getDay2Reward(), "第2天奖励"));
            REWARD_CONFIG.put(3, createReward(config.getDay3Reward(), "第3天奖励"));
            REWARD_CONFIG.put(4, createReward(config.getDay4Reward(), "第4天奖励"));
            REWARD_CONFIG.put(5, createReward(config.getDay5Reward(), "第5天奖励"));
            REWARD_CONFIG.put(6, createReward(config.getDay6Reward(), "第6天奖励"));
            REWARD_CONFIG.put(7, createReward(config.getDay7Reward(), "第7天奖励", true));
        } catch (IllegalStateException e) {
            // 配置尚未加载，使用默认奖励
            EndshopJob.LOGGER.warn("[每日签到] 配置尚未加载，使用默认每日奖励");
            useDefaultDailyRewards();
        }
    }
    
    /**
     * 使用默认每日奖励
     */
    private static void useDefaultDailyRewards() {
        REWARD_CONFIG.clear();
        REWARD_CONFIG.put(1, createReward(new DailySignInConfig.RewardItem("minecraft:iron_ingot", 10), "第1天奖励"));
        REWARD_CONFIG.put(2, createReward(new DailySignInConfig.RewardItem("minecraft:gold_ingot", 5), "第2天奖励"));
        REWARD_CONFIG.put(3, createReward(new DailySignInConfig.RewardItem("minecraft:diamond", 2), "第3天奖励"));
        REWARD_CONFIG.put(4, createReward(new DailySignInConfig.RewardItem("minecraft:experience_bottle", 5), "第4天奖励"));
        REWARD_CONFIG.put(5, createReward(new DailySignInConfig.RewardItem("minecraft:golden_apple", 1), "第5天奖励"));
        REWARD_CONFIG.put(6, createReward(new DailySignInConfig.RewardItem("minecraft:netherite_scrap", 1), "第6天奖励"));
        REWARD_CONFIG.put(7, createReward(new DailySignInConfig.RewardItem("minecraft:enchanted_golden_apple", 1), "第7天奖励", true));
    }
    
    /**
     * 从配置文件加载连续签到额外奖励
     */
    private static void loadStreakBonuses() {
        STREAK_BONUS_CONFIG.clear();
        
        try {
            DailySignInConfig config = DailySignInConfig.INSTANCE;
            
            STREAK_BONUS_CONFIG.put(1, createReward(config.getStreak7Reward(), "连续7天奖励"));
            STREAK_BONUS_CONFIG.put(2, createReward(config.getStreak14Reward(), "连续14天奖励"));
            STREAK_BONUS_CONFIG.put(3, createReward(config.getStreak21Reward(), "连续21天奖励", true));
            STREAK_BONUS_CONFIG.put(4, createReward(config.getStreak28Reward(), "连续28天奖励", true));
        } catch (IllegalStateException e) {
            // 配置尚未加载，使用默认奖励
            EndshopJob.LOGGER.warn("[每日签到] 配置尚未加载，使用默认连续奖励");
            useDefaultStreakBonuses();
        }
    }
    
    /**
     * 使用默认连续签到奖励
     */
    private static void useDefaultStreakBonuses() {
        STREAK_BONUS_CONFIG.clear();
        STREAK_BONUS_CONFIG.put(1, createReward(new DailySignInConfig.RewardItem("minecraft:diamond", 5), "连续7天奖励"));
        STREAK_BONUS_CONFIG.put(2, createReward(new DailySignInConfig.RewardItem("minecraft:netherite_ingot", 1), "连续14天奖励"));
        STREAK_BONUS_CONFIG.put(3, createReward(new DailySignInConfig.RewardItem("minecraft:enchanted_golden_apple", 2), "连续21天奖励", true));
        STREAK_BONUS_CONFIG.put(4, createReward(new DailySignInConfig.RewardItem("minecraft:netherite_ingot", 3), "连续28天奖励", true));
    }
    
    /**
     * 创建签到奖励对象
     */
    private static SignInReward createReward(DailySignInConfig.RewardItem rewardItem, String description) {
        return createReward(rewardItem, description, false);
    }
    
    private static SignInReward createReward(DailySignInConfig.RewardItem rewardItem, String description, boolean isRare) {
        Item item = getItemFromId(rewardItem.itemId);
        return new SignInReward(
            new ItemStack(item),
            rewardItem.quantity,
            description + ": " + getDisplayName(item) + " x" + rewardItem.quantity,
            isRare
        );
    }
    
    /**
     * 根据物品ID获取物品
     */
    private static Item getItemFromId(String itemId) {
        try {
            ResourceLocation location = ResourceLocation.parse(itemId);
            Optional<Item> item = BuiltInRegistries.ITEM.getOptional(location);
            return item.orElse(Items.AIR);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[每日签到] 无效的物品ID: {}", itemId);
            return Items.AIR;
        }
    }
    
    /**
     * 获取物品显示名称
     */
    private static String getDisplayName(Item item) {
        return item.getName(new ItemStack(item)).getString();
    }
    
    /**
     * 获取指定天数的奖励
     */
    public static SignInReward getRewardForDay(int day) {
        // 1-7循环
        int rewardDay = ((day - 1) % 7) + 1;
        return REWARD_CONFIG.get(rewardDay);
    }
    
    /**
     * 获取连续签到额外奖励
     */
    public static SignInReward getStreakBonus(int streakLevel) {
        return STREAK_BONUS_CONFIG.get(streakLevel);
    }
    
    /**
     * 执行玩家签到
     * @return 签到结果信息
     */
    public static SignInResult executeSignIn(DailySignInData data) {
        if (!data.canSignInToday()) {
            return new SignInResult(false, "今天已经签到过了!");
        }
        
        int rewardLevel = data.signIn();
        if (rewardLevel == 0) {
            return new SignInResult(false, "签到失败!");
        }
        
        SignInReward reward = getRewardForDay(rewardLevel);
        List<ItemStack> rewards = new ArrayList<>();
        rewards.add(new ItemStack(reward.item.getItem(), reward.quantity));
        
        StringBuilder message = new StringBuilder();
        message.append("§a§l✨ 签到成功! §r\n");
        message.append("§7连续签到: §e").append(data.getConsecutiveDays()).append(" 天\n");
        message.append("§7累计签到: §e").append(data.getTotalSignInDays()).append(" 天\n\n");
        message.append("§a今日奖励:\n");
        message.append("§f").append(reward.description);
        
        // 检查是否有连续签到额外奖励
        int streakBonus = data.getStreakBonus();
        if (streakBonus > 0) {
            SignInReward bonus = getStreakBonus(streakBonus);
            if (bonus != null) {
                rewards.add(new ItemStack(bonus.item.getItem(), bonus.quantity));
                message.append("\n\n§6§l🎉 连续签到奖励! §r\n");
                message.append("§6").append(bonus.description);
            }
        }
        
        // 显示距离下次连续奖励的天数
        int daysUntilNext = data.getDaysUntilNextStreakReward();
        if (daysUntilNext < 7) {
            message.append("\n\n§7距离下次连续奖励还有: §e").append(daysUntilNext).append(" 天");
        }
        
        return new SignInResult(true, message.toString(), rewards);
    }
    
    /**
     * 签到结果
     */
    public static class SignInResult {
        public boolean success;
        public String message;
        public List<ItemStack> rewards;
        
        public SignInResult(boolean success, String message) {
            this.success = success;
            this.message = message;
            this.rewards = new ArrayList<>();
        }
        
        public SignInResult(boolean success, String message, List<ItemStack> rewards) {
            this.success = success;
            this.message = message;
            this.rewards = rewards;
        }
    }
}
