package com.endshop.job.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 村民职业交易配置管理器
 * 允许通过JSON文件自定义每个村民职业的交易表
 */
public class VillagerProfessionTradeConfig {
    
    private static final String CONFIG_FILE_NAME = "villager_profession_trades.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    private Map<String, ProfessionTradeData> professionTrades = new HashMap<>();
    private boolean loaded = false;
    
    private static VillagerProfessionTradeConfig instance;
    
    public static VillagerProfessionTradeConfig getInstance() {
        if (instance == null) {
            instance = new VillagerProfessionTradeConfig();
        }
        return instance;
    }
    
    /**
     * 加载配置文件
     */
    public void loadConfig(Path configDir) {
        Path configFile = configDir.resolve(CONFIG_FILE_NAME);
        
        if (!Files.exists(configFile)) {
            // 创建默认配置文件
            createDefaultConfig(configFile);
        }
        
        try {
            String jsonContent = Files.readString(configFile);
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            
            professionTrades.clear();
            
            for (Map.Entry<String, com.google.gson.JsonElement> entry : jsonObject.entrySet()) {
                String professionId = entry.getKey();
                JsonObject professionData = entry.getValue().getAsJsonObject();
                
                ProfessionTradeData tradeData = parseProfessionData(professionData);
                professionTrades.put(professionId, tradeData);
            }
            
            loaded = true;
            System.out.println("[村民交易配置] 成功加载 " + professionTrades.size() + " 个职业的交易配置");
            
        } catch (Exception e) {
            System.err.println("[村民交易配置] 加载配置文件失败: " + e.getMessage());
            e.printStackTrace();
            // 使用默认配置
            useDefaultConfig();
        }
    }
    
    /**
     * 解析职业交易数据
     */
    private ProfessionTradeData parseProfessionData(JsonObject data) {
        ProfessionTradeData tradeData = new ProfessionTradeData();
        
        // 解析等级范围配置
        if (data.has("level_ranges")) {
            JsonObject levelRanges = data.getAsJsonObject("level_ranges");
            for (Map.Entry<String, com.google.gson.JsonElement> entry : levelRanges.entrySet()) {
                String rangeName = entry.getKey();
                JsonObject rangeData = entry.getValue().getAsJsonObject();
                
                LevelRangeConfig rangeConfig = new LevelRangeConfig();
                rangeConfig.minLevel = rangeData.get("min").getAsInt();
                rangeConfig.maxLevel = rangeData.get("max").getAsInt();
                
                // 解析交易列表
                if (rangeData.has("trades")) {
                    for (com.google.gson.JsonElement tradeElement : rangeData.getAsJsonArray("trades")) {
                        JsonObject tradeObj = tradeElement.getAsJsonObject();
                        TradeEntry trade = parseTradeEntry(tradeObj);
                        if (trade != null) {
                            rangeConfig.trades.add(trade);
                        }
                    }
                }
                
                tradeData.levelRanges.put(rangeName, rangeConfig);
            }
        }
        
        return tradeData;
    }
    
    /**
     * 解析单个交易条目
     */
    private TradeEntry parseTradeEntry(JsonObject tradeObj) {
        try {
            TradeEntry trade = new TradeEntry();
            
            // 解析价格物品
            String priceItemId = tradeObj.get("price_item").getAsString();
            trade.priceItem = getItemFromId(priceItemId);
            trade.priceCount = tradeObj.get("price_count").getAsInt();
            
            // 解析结果物品
            String resultItemId = tradeObj.get("result_item").getAsString();
            trade.resultItem = getItemFromId(resultItemId);
            trade.resultCount = tradeObj.has("result_count") ? tradeObj.get("result_count").getAsInt() : 1;
            
            // 可选参数
            trade.maxUses = tradeObj.has("max_uses") ? tradeObj.get("max_uses").getAsInt() : 999999;
            trade.discount = tradeObj.has("discount") ? tradeObj.get("discount").getAsFloat() : 0.05f;
            
            return trade;
            
        } catch (Exception e) {
            System.err.println("[村民交易配置] 解析交易条目失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 从ID获取物品
     */
    private Item getItemFromId(String itemId) {
        try {
            ResourceLocation location = ResourceLocation.parse(itemId);
            Optional<Item> itemOptional = BuiltInRegistries.ITEM.getOptional(location);
            
            if (itemOptional.isPresent()) {
                return itemOptional.get();
            } else {
                System.err.println("[村民交易配置] 找不到物品: " + itemId + "，使用绿宝石代替");
                return Items.EMERALD;
            }
        } catch (Exception e) {
            System.err.println("[村民交易配置] 解析物品ID失败: " + itemId);
            return Items.EMERALD;
        }
    }
    
    /**
     * 创建默认配置文件
     */
    private void createDefaultConfig(Path configFile) {
        try {
            JsonObject defaultConfig = new JsonObject();
            
            // 示例：渔夫职业配置
            JsonObject fishermanData = new JsonObject();
            JsonObject levelRanges = new JsonObject();
            
            // 等级1-2配置
            JsonObject noviceRange = new JsonObject();
            noviceRange.addProperty("min", 1);
            noviceRange.addProperty("max", 2);
            
            com.google.gson.JsonArray trades = new com.google.gson.JsonArray();
            
            JsonObject trade1 = new JsonObject();
            trade1.addProperty("price_item", "minecraft:cod");
            trade1.addProperty("price_count", 6);
            trade1.addProperty("result_item", "minecraft:emerald");
            trade1.addProperty("result_count", 1);
            trades.add(trade1);
            
            JsonObject trade2 = new JsonObject();
            trade2.addProperty("price_item", "minecraft:emerald");
            trade2.addProperty("price_count", 3);
            trade2.addProperty("result_item", "minecraft:fishing_rod");
            trade2.addProperty("result_count", 1);
            trades.add(trade2);
            
            noviceRange.add("trades", trades);
            levelRanges.add("novice", noviceRange);
            
            fishermanData.add("level_ranges", levelRanges);
            defaultConfig.add("fisherman", fishermanData);
            
            // 写入文件
            String jsonContent = GSON.toJson(defaultConfig);
            Files.writeString(configFile, jsonContent);
            
            System.out.println("[村民交易配置] 已创建默认配置文件: " + configFile);
            
        } catch (Exception e) {
            System.err.println("[村民交易配置] 创建默认配置文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 使用默认配置（硬编码）
     */
    private void useDefaultConfig() {
        System.out.println("[村民交易配置] 使用默认硬编码配置");
        loaded = true;
    }
    
    /**
     * 获取职业的交易配置
     */
    public ProfessionTradeData getProfessionTradeData(String professionId) {
        if (!loaded) {
            return null;
        }
        return professionTrades.get(professionId);
    }
    
    /**
     * 检查是否已加载配置
     */
    public boolean isLoaded() {
        return loaded;
    }
    
    /**
     * 重新加载配置
     */
    public void reload(Path configDir) {
        loaded = false;
        loadConfig(configDir);
    }
    
    // ==================== 数据类 ====================
    
    /**
     * 职业交易数据
     */
    public static class ProfessionTradeData {
        public Map<String, LevelRangeConfig> levelRanges = new HashMap<>();
    }
    
    /**
     * 等级范围配置
     */
    public static class LevelRangeConfig {
        public int minLevel;
        public int maxLevel;
        public List<TradeEntry> trades = new ArrayList<>();
    }
    
    /**
     * 交易条目
     */
    public static class TradeEntry {
        public Item priceItem;
        public int priceCount;
        public Item resultItem;
        public int resultCount;
        public int maxUses;
        public float discount;
    }
}
