package com.endshop.job.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 村民交易配置 - 允许自定义村民交易使用的货币
 */
public class VillagerTradeConfig {
    
    public static final VillagerTradeConfig INSTANCE;
    public static final ModConfigSpec SPEC;
    
    // 货币配置
    public final ModConfigSpec.ConfigValue<String> currencyItemId;
    public final ModConfigSpec.ConfigValue<Integer> currencyDefaultPrice;
    public final ModConfigSpec.BooleanValue enableCustomCurrency;
    
    // 价格调整配置
    public final ModConfigSpec.DoubleValue priceMultiplier;
    public final ModConfigSpec.BooleanValue enableDynamicPricing;
    
    // 交易刷新配置
    public final ModConfigSpec.IntValue tradeRefreshInterval;
    public final ModConfigSpec.BooleanValue enableTradeRefresh;
    
    // 等级系统配置
    public final ModConfigSpec.BooleanValue enableVillagerLevelSystem;
    
    static {
        Pair<VillagerTradeConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder()
            .configure(VillagerTradeConfig::new);
        SPEC = specPair.getRight();
        INSTANCE = specPair.getLeft();
    }
    
    private VillagerTradeConfig(ModConfigSpec.Builder builder) {
        builder.push("currency");
        
        currencyItemId = builder
            .comment("村民交易使用的货币物品ID",
                    "格式: 命名空间:物品ID",
                    "示例: minecraft:emerald (绿宝石)",
                    "      minecraft:diamond (钻石)",
                    "      endshopattribute:gacha_ticket_standard (抽卡券)")
            .translation("config.endshopattribute.villager_currency_item")
            .define("currency_item_id", "minecraft:emerald");
        
        currencyDefaultPrice = builder
            .comment("货币的默认基础价格",
                    "用于计算交易价格的基准值",
                    "建议范围: 1-10")
            .translation("config.endshopattribute.villager_currency_default_price")
            .defineInRange("currency_default_price", 1, 1, 100);
        
        enableCustomCurrency = builder
            .comment("是否启用自定义货币",
                    "设为false则使用原版绿宝石")
            .translation("config.endshopattribute.enable_custom_villager_currency")
            .define("enable_custom_currency", true);
        
        builder.pop();
        
        builder.push("pricing");
        
        priceMultiplier = builder
            .comment("全局价格倍率",
                    "所有交易价格都会乘以这个系数",
                    "1.0 = 正常价格",
                    "0.5 = 半价",
                    "2.0 = 双倍价格")
            .translation("config.endshopattribute.villager_price_multiplier")
            .defineInRange("price_multiplier", 1.0, 0.1, 10.0);
        
        enableDynamicPricing = builder
            .comment("是否启用动态定价",
                    "根据村民等级自动调整价格",
                    "等级越高,价格越优惠")
            .translation("config.endshopattribute.enable_dynamic_villager_pricing")
            .define("enable_dynamic_pricing", true);
        
        builder.pop();
        
        builder.push("refresh");
        
        tradeRefreshInterval = builder
            .comment("交易刷新间隔(分钟)",
                    "0 = 不自动刷新",
                    "建议: 60-1440 (1小时到1天)")
            .translation("config.endshopattribute.villager_trade_refresh_interval")
            .defineInRange("trade_refresh_interval", 0, 0, 10080);
        
        enableTradeRefresh = builder
            .comment("是否启用交易自动刷新",
                    "定期重置村民的交易列表")
            .translation("config.endshopattribute.enable_villager_trade_refresh")
            .define("enable_trade_refresh", false);
        
        builder.pop();
        
        builder.push("level_system");
        
        enableVillagerLevelSystem = builder
            .comment("是否启用村民等级系统",
                    "设为false则所有村民都使用基础交易表",
                    "设为true则村民会根据等级解锁不同交易",
                    "建议: 开启以获得更丰富的游戏体验")
            .translation("config.endshopattribute.enable_villager_level_system")
            .define("enable_villager_level_system", true);
        
        builder.pop();
    }
    
    /**
     * 获取货币物品ID
     */
    public String getCurrencyItemId() {
        return currencyItemId.get();
    }
    
    /**
     * 获取默认价格
     */
    public int getDefaultPrice() {
        return currencyDefaultPrice.get();
    }
    
    /**
     * 是否启用自定义货币
     */
    public boolean isCustomCurrencyEnabled() {
        return enableCustomCurrency.get();
    }
    
    /**
     * 获取价格倍率
     */
    public double getPriceMultiplier() {
        return priceMultiplier.get();
    }
    
    /**
     * 是否启用动态定价
     */
    public boolean isDynamicPricingEnabled() {
        return enableDynamicPricing.get();
    }
    
    /**
     * 获取交易刷新间隔(分钟)
     */
    public int getTradeRefreshInterval() {
        return tradeRefreshInterval.get();
    }
    
    /**
     * 是否启用交易刷新
     */
    public boolean isTradeRefreshEnabled() {
        return enableTradeRefresh.get();
    }
    
    /**
     * 是否启用村民等级系统
     */
    public boolean isVillagerLevelSystemEnabled() {
        return enableVillagerLevelSystem.get();
    }
}
