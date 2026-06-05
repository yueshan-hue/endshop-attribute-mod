package com.endshop.job.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * 每日签到配置 - 允许自定义签到奖励
 */
@SuppressWarnings("deprecation")
public class DailySignInConfig {
    
    public static final DailySignInConfig INSTANCE;
    public static final ModConfigSpec SPEC;
    
    // 7天签到奖励配置
    public final ModConfigSpec.ConfigValue<List<? extends String>> day1Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day2Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day3Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day4Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day5Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day6Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> day7Reward;
    
    // 连续签到额外奖励配置
    public final ModConfigSpec.ConfigValue<List<? extends String>> streak7Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> streak14Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> streak21Reward;
    public final ModConfigSpec.ConfigValue<List<? extends String>> streak28Reward;
    
    // 是否启用签到系统
    public final ModConfigSpec.BooleanValue enableSignInSystem;
    
    // 是否允许断签后重置连续天数
    public final ModConfigSpec.BooleanValue resetConsecutiveOnMiss;
    
    static {
        Pair<DailySignInConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder()
            .configure(DailySignInConfig::new);
        SPEC = specPair.getRight();
        INSTANCE = specPair.getLeft();
    }
    
    private DailySignInConfig(ModConfigSpec.Builder builder) {
        builder.push("daily_signin");
        
        enableSignInSystem = builder
            .comment("是否启用每日签到系统",
                    "设为false则禁用签到功能")
            .translation("config.endshopattribute.enable_daily_signin")
            .define("enable_signin_system", true);
        
        resetConsecutiveOnMiss = builder
            .comment("是否允许断签后重置连续天数",
                    "true = 断签后连续天数重置为1",
                    "false = 断签不影响连续天数")
            .translation("config.endshopattribute.reset_consecutive_on_miss")
            .define("reset_consecutive_on_miss", true);
        
        builder.push("rewards");
        
        builder.push("daily_rewards");
        builder.comment("每日签到奖励配置",
                "格式: [物品ID, 数量]",
                "示例: [\"minecraft:diamond\", 2] 表示 钻石 x2",
                "支持多个物品: [[\"minecraft:diamond\", 2], [\"minecraft:gold_ingot\", 5]]");
        
        day1Reward = builder
            .comment("第1天奖励")
            .defineList("day_1", 
                List.of("minecraft:iron_ingot", "10"),
                obj -> obj instanceof String);
        
        day2Reward = builder
            .comment("第2天奖励")
            .defineList("day_2", 
                List.of("minecraft:gold_ingot", "5"),
                obj -> obj instanceof String);
        
        day3Reward = builder
            .comment("第3天奖励")
            .defineList("day_3", 
                List.of("minecraft:diamond", "2"),
                obj -> obj instanceof String);
        
        day4Reward = builder
            .comment("第4天奖励")
            .defineList("day_4", 
                List.of("minecraft:experience_bottle", "5"),
                obj -> obj instanceof String);
        
        day5Reward = builder
            .comment("第5天奖励")
            .defineList("day_5", 
                List.of("minecraft:golden_apple", "1"),
                obj -> obj instanceof String);
        
        day6Reward = builder
            .comment("第6天奖励")
            .defineList("day_6", 
                List.of("minecraft:netherite_scrap", "1"),
                obj -> obj instanceof String);
        
        day7Reward = builder
            .comment("第7天奖励 (稀有)")
            .defineList("day_7", 
                List.of("minecraft:enchanted_golden_apple", "1"),
                obj -> obj instanceof String);
        
        builder.pop();
        
        builder.push("streak_bonus");
        builder.comment("连续签到额外奖励配置",
                "每连续签到7天的额外奖励",
                "格式同每日奖励");
        
        streak7Reward = builder
            .comment("连续7天额外奖励")
            .defineList("streak_7_days", 
                List.of("minecraft:diamond", "5"),
                obj -> obj instanceof String);
        
        streak14Reward = builder
            .comment("连续14天额外奖励")
            .defineList("streak_14_days", 
                List.of("minecraft:netherite_ingot", "1"),
                obj -> obj instanceof String);
        
        streak21Reward = builder
            .comment("连续21天额外奖励 (稀有)")
            .defineList("streak_21_days", 
                List.of("minecraft:enchanted_golden_apple", "2"),
                obj -> obj instanceof String);
        
        streak28Reward = builder
            .comment("连续28天额外奖励 (稀有)")
            .defineList("streak_28_days", 
                List.of("minecraft:netherite_ingot", "3"),
                obj -> obj instanceof String);
        
        builder.pop();
        builder.pop();
        builder.pop();
    }
    
    /**
     * 解析奖励配置
     * @param rewardList 配置列表 [物品ID, 数量]
     * @return RewardItem对象
     */
    public static RewardItem parseReward(List<? extends String> rewardList) {
        if (rewardList == null || rewardList.size() < 2) {
            return new RewardItem("minecraft:air", 1);
        }
        
        String itemId = rewardList.get(0);
        int quantity = 1;
        
        try {
            quantity = Integer.parseInt(rewardList.get(1));
        } catch (NumberFormatException e) {
            quantity = 1;
        }
        
        return new RewardItem(itemId, quantity);
    }
    
    /**
     * 奖励物品数据
     */
    public static class RewardItem {
        public final String itemId;
        public final int quantity;
        
        public RewardItem(String itemId, int quantity) {
            this.itemId = itemId;
            this.quantity = Math.max(1, quantity);
        }
    }
    
    // Getters
    public boolean isSignInSystemEnabled() {
        return enableSignInSystem.get();
    }
    
    public boolean shouldResetConsecutiveOnMiss() {
        return resetConsecutiveOnMiss.get();
    }
    
    public RewardItem getDay1Reward() {
        return parseReward(day1Reward.get());
    }
    
    public RewardItem getDay2Reward() {
        return parseReward(day2Reward.get());
    }
    
    public RewardItem getDay3Reward() {
        return parseReward(day3Reward.get());
    }
    
    public RewardItem getDay4Reward() {
        return parseReward(day4Reward.get());
    }
    
    public RewardItem getDay5Reward() {
        return parseReward(day5Reward.get());
    }
    
    public RewardItem getDay6Reward() {
        return parseReward(day6Reward.get());
    }
    
    public RewardItem getDay7Reward() {
        return parseReward(day7Reward.get());
    }
    
    public RewardItem getStreak7Reward() {
        return parseReward(streak7Reward.get());
    }
    
    public RewardItem getStreak14Reward() {
        return parseReward(streak14Reward.get());
    }
    
    public RewardItem getStreak21Reward() {
        return parseReward(streak21Reward.get());
    }
    
    public RewardItem getStreak28Reward() {
        return parseReward(streak28Reward.get());
    }
}
