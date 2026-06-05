package com.endshop.job.villager;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.*;

/**
 * 村民交易配置管理器
 * 集中管理所有职业的交易配置，便于维护和扩展
 */
public class VillagerTradeConfigManager {
    
    /**
     * 交易配置数据结构
     */
    public static class TradeConfig {
        public String levelRange;      // 等级范围，如 "1", "2-3", "4+"
        public String levelName;       // 等级名称，如 "新手", "学徒", "老手", "专家", "大师"
        public Item buyItem;           // 购买的物品
        public int buyCount;           // 购买数量
        public float priceMultiplier;  // 价格乘数
        public Item sellItem;          // 出售的物品
        public int sellCount;          // 出售数量
        public int maxTrades;          // 最大交易次数
        public int expReward;          // 经验奖励
        
        public TradeConfig(String levelRange, String levelName, Item buyItem, int buyCount,
                          float priceMultiplier, Item sellItem, int sellCount,
                          int maxTrades, int expReward) {
            this.levelRange = levelRange;
            this.levelName = levelName;
            this.buyItem = buyItem;
            this.buyCount = buyCount;
            this.priceMultiplier = priceMultiplier;
            this.sellItem = sellItem;
            this.sellCount = sellCount;
            this.maxTrades = maxTrades;
            this.expReward = expReward;
        }
    }
    
    /**
     * 获取盔甲匠的交易配置
     */
    public static List<TradeConfig> getArmorerTrades() {
        List<TradeConfig> trades = new ArrayList<>();
        Item emerald = Items.EMERALD;
        
        // 等级1（新手）
        trades.add(new TradeConfig("1", "新手", Items.COAL, 15, 0.05f, emerald, 1, 16, 2));
        trades.add(new TradeConfig("1", "新手", emerald, 5, 0.2f, Items.IRON_HELMET, 1, 12, 1));
        trades.add(new TradeConfig("1", "新手", emerald, 9, 0.2f, Items.IRON_CHESTPLATE, 1, 12, 1));
        trades.add(new TradeConfig("1", "新手", emerald, 7, 0.2f, Items.IRON_LEGGINGS, 1, 12, 1));
        trades.add(new TradeConfig("1", "新手", emerald, 4, 0.2f, Items.IRON_BOOTS, 1, 12, 1));
        
        // 等级2
        trades.add(new TradeConfig("2", "新手", emerald, 7, 0.2f, Items.IRON_CHESTPLATE, 1, 12, 1));
        trades.add(new TradeConfig("2", "新手", emerald, 4, 0.2f, Items.IRON_BOOTS, 1, 12, 1));
        
        // 等级3（学徒）
        trades.add(new TradeConfig("3", "学徒", Items.IRON_INGOT, 4, 0.05f, emerald, 1, 12, 10));
        
        // 等级4
        trades.add(new TradeConfig("4", "学徒", emerald, 36, 0.2f, Items.BELL, 1, 12, 5));
        trades.add(new TradeConfig("4", "学徒", emerald, 3, 0.2f, Items.IRON_LEGGINGS, 1, 12, 5));
        
        // 等级5（老手）
        trades.add(new TradeConfig("5", "老手", emerald, 1, 0.2f, Items.CHAINMAIL_LEGGINGS, 1, 12, 5));
        trades.add(new TradeConfig("5", "老手", Items.LAVA_BUCKET, 1, 0.05f, emerald, 1, 12, 20));
        
        // 等级6（专家）
        trades.add(new TradeConfig("6", "专家", emerald, 1, 0.2f, Items.CHAINMAIL_HELMET, 1, 12, 10));
        trades.add(new TradeConfig("6", "专家", emerald, 4, 0.2f, Items.CHAINMAIL_CHESTPLATE, 1, 12, 10));
        trades.add(new TradeConfig("6", "专家", emerald, 5, 0.2f, Items.SHIELD, 1, 12, 10));
        
        // 等级7（大师）
        trades.add(new TradeConfig("7", "大师", Items.DIAMOND, 1, 0.05f, emerald, 1, 12, 20));
        trades.add(new TradeConfig("7", "大师", emerald, 14, 0.2f, Items.DIAMOND_LEGGINGS, 1, 3, 15));
        trades.add(new TradeConfig("7", "大师", emerald, 13, 0.2f, Items.DIAMOND_BOOTS, 1, 3, 15));
        
        // 等级8
        trades.add(new TradeConfig("8", "大师", emerald, 18, 0.2f, Items.DIAMOND_HELMET, 1, 3, 15));
        trades.add(new TradeConfig("8", "大师", emerald, 21, 0.2f, Items.DIAMOND_CHESTPLATE, 1, 3, 30));
        
        // 等级9+
        trades.add(new TradeConfig("9+", "大师", emerald, 33, 0.2f, Items.DIAMOND_LEGGINGS, 1, 3, 30));
        trades.add(new TradeConfig("9+", "大师", emerald, 35, 0.2f, Items.DIAMOND_CHESTPLATE, 1, 3, 30));
        
        return trades;
    }
    
    /**
     * 获取屠夫的交易配置
     */
    public static List<TradeConfig> getButcherTrades() {
        List<TradeConfig> trades = new ArrayList<>();
        Item emerald = Items.EMERALD;
        
        // 等级1（新手）
        trades.add(new TradeConfig("1", "新手", Items.CHICKEN, 14, 0.05f, emerald, 1, 16, 2));
        trades.add(new TradeConfig("1", "新手", Items.RABBIT, 4, 0.05f, emerald, 1, 16, 2));
        trades.add(new TradeConfig("1", "新手", Items.PORKCHOP, 7, 0.05f, emerald, 1, 16, 2));
        
        // 等级2
        trades.add(new TradeConfig("2", "新手", emerald, 1, 0.2f, Items.RABBIT_STEW, 1, 12, 1));
        
        // 等级3（学徒）
        trades.add(new TradeConfig("3", "学徒", Items.COAL, 15, 0.05f, emerald, 1, 16, 10));
        
        // 等级4
        trades.add(new TradeConfig("4", "学徒", emerald, 1, 0.2f, Items.COOKED_CHICKEN, 8, 16, 5));
        trades.add(new TradeConfig("4", "学徒", emerald, 1, 0.2f, Items.COOKED_PORKCHOP, 5, 16, 5));
        
        // 等级5（老手）
        trades.add(new TradeConfig("5", "老手", Items.PORKCHOP, 10, 0.05f, emerald, 1, 16, 20));
        trades.add(new TradeConfig("5", "老手", Items.MUTTON, 7, 0.05f, emerald, 1, 16, 20));
        trades.add(new TradeConfig("5", "老手", Items.DRIED_KELP, 1, 0.05f, emerald, 1, 12, 10));
        
        // 等级6（专家）
        trades.add(new TradeConfig("6", "专家", emerald, 1, 0.2f, Items.COOKED_BEEF, 6, 12, 10));
        trades.add(new TradeConfig("6", "专家", emerald, 1, 0.2f, Items.COOKED_MUTTON, 6, 12, 10));
        
        // 等级7（大师）
        trades.add(new TradeConfig("7", "大师", emerald, 8, 0.2f, Items.GOLDEN_CARROT, 4, 12, 15));
        trades.add(new TradeConfig("7", "大师", emerald, 30, 0.2f, Items.ENCHANTED_GOLDEN_APPLE, 1, 3, 30));
        
        return trades;
    }
    
    /**
     * 检查村民等级是否在配置范围内
     */
    public static boolean isLevelInRange(int villagerLevel, String levelRange) {
        if (levelRange.contains("+")) {
            // 例如 "9+" 表示 9级及以上
            int minLevel = Integer.parseInt(levelRange.replace("+", ""));
            return villagerLevel >= minLevel;
        } else if (levelRange.contains("-")) {
            // 例如 "3-4" 表示 3到4级
            String[] parts = levelRange.split("-");
            int minLevel = Integer.parseInt(parts[0]);
            int maxLevel = Integer.parseInt(parts[1]);
            return villagerLevel >= minLevel && villagerLevel <= maxLevel;
        } else {
            // 例如 "1" 表示仅1级
            int exactLevel = Integer.parseInt(levelRange);
            return villagerLevel == exactLevel;
        }
    }
    
    /**
     * 打印交易配置（用于调试）
     */
    public static void printTradeConfig(String profession, List<TradeConfig> trades) {
        EndshopJob.LOGGER.info("=== {} 交易配置 ===", profession);
        for (TradeConfig trade : trades) {
            EndshopJob.LOGGER.info("[{}] {} | {} x{} -> {} x{} (乘数: {}, 次数: {}, 经验: {})",
                trade.levelRange,
                trade.levelName,
                trade.buyItem.getDescriptionId(),
                trade.buyCount,
                trade.sellItem.getDescriptionId(),
                trade.sellCount,
                trade.priceMultiplier,
                trade.maxTrades,
                trade.expReward);
        }
    }
}
