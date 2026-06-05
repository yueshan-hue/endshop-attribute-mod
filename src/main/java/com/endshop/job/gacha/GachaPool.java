package com.endshop.job.gacha;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

/**
 * 抽卡卡池数据类
 */
public class GachaPool {

    private final String poolId;
    private final String poolName;
    /** 稀有度 -> 干员ID列表 */
    private final Map<Integer, List<String>> operatorsByRarity = new HashMap<>();
    /** 干员ID -> 稀有度（快速查询用）*/
    private final Map<String, Integer> operatorRarityMap = new HashMap<>();
    /** 是否允许抽取物品 */
    private boolean allowItems = false;
    /** 物品列表 - Map<物品注册名, 稀有度> */
    private final Map<String, Integer> itemsMap = new HashMap<>();
    /** 物品数量 - Map<物品注册名, 数量> */
    private final Map<String, Integer> itemCountMap = new HashMap<>();
    /** 稀有度 -> 物品列表 */
    private final Map<Integer, List<String>> itemsByRarity = new HashMap<>();
    /** 干员自定义贴图 - Map<干员ID, 贴图路径> */
    private final Map<String, ResourceLocation> operatorTextures = new HashMap<>();
    /** 物品自定义贴图 - Map<物品ID, 贴图路径> */
    private final Map<String, ResourceLocation> itemTextures = new HashMap<>();

    public GachaPool(String poolId, String poolName) {
        this.poolId = poolId;
        this.poolName = poolName;
    }

    public String getPoolId() { return poolId; }
    public String getPoolName() { return poolName; }
    
    /** 设置是否允许抽取物品 */
    public void setAllowItems(boolean allow) {
        this.allowItems = allow;
    }
    
    /** 是否允许抽取物品 */
    public boolean isAllowItems() {
        return allowItems;
    }

    public void addOperator(String operatorId, int rarity) {
        operatorsByRarity.computeIfAbsent(rarity, k -> new ArrayList<>()).add(operatorId);
        operatorRarityMap.put(operatorId, rarity);
    }
    
    /**
     * 添加物品到卡池
     * @param itemRegistryName 物品注册名（如 "minecraft:diamond"）
     * @param rarity 稀有度 3-6
     * @param count 数量（默认1）
     */
    public void addItem(String itemRegistryName, int rarity) {
        addItem(itemRegistryName, rarity, 1);
    }
    
    /**
     * 添加物品到卡池（指定数量）
     * @param itemRegistryName 物品注册名
     * @param rarity 稀有度 3-6
     * @param count 数量
     */
    public void addItem(String itemRegistryName, int rarity, int count) {
        if (rarity < 3 || rarity > 6) {
            throw new IllegalArgumentException("物品稀有度必须在3-6之间");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("物品数量必须大于0");
        }
        itemsMap.put(itemRegistryName, rarity);
        itemCountMap.put(itemRegistryName, count);
        itemsByRarity.computeIfAbsent(rarity, k -> new ArrayList<>()).add(itemRegistryName);
    }

    public List<String> getOperatorsByRarity(int rarity) {
        return operatorsByRarity.getOrDefault(rarity, Collections.emptyList());
    }
    
    /** 获取指定稀有度的物品列表 */
    public List<String> getItemsByRarity(int rarity) {
        return itemsByRarity.getOrDefault(rarity, Collections.emptyList());
    }
    
    /** 获取物品数量 */
    public int getItemCount(String itemRegistryName) {
        return itemCountMap.getOrDefault(itemRegistryName, 1);
    }

    public int getRarity(String operatorId) {
        return operatorRarityMap.getOrDefault(operatorId, 3);
    }

    public Set<Integer> getAvailableRarities() {
        return operatorsByRarity.keySet();
    }
    
    /** 获取卡池中所有物品 */
    public Map<String, Integer> getAllItems() {
        return Collections.unmodifiableMap(itemsMap);
    }
    
    /**
     * 设置干员自定义贴图
     * @param operatorId 干员ID
     * @param texturePath 贴图路径（如 "mymod:textures/gui/operators/custom_operator.png"）
     */
    public void setOperatorTexture(String operatorId, String texturePath) {
        try {
            ResourceLocation texture = ResourceLocation.parse(texturePath);
            operatorTextures.put(operatorId, texture);
        } catch (Exception e) {
            com.endshop.job.EndshopJob.LOGGER.error("[抽卡] 卡池 {} 设置干员 {} 贴图失败: {}", poolId, operatorId, texturePath);
        }
    }
    
    /**
     * 设置物品自定义贴图
     * @param itemId 物品ID
     * @param texturePath 贴图路径
     */
    public void setItemTexture(String itemId, String texturePath) {
        try {
            ResourceLocation texture = ResourceLocation.parse(texturePath);
            itemTextures.put(itemId, texture);
        } catch (Exception e) {
            com.endshop.job.EndshopJob.LOGGER.error("[抽卡] 卡池 {} 设置物品 {} 贴图失败: {}", poolId, itemId, texturePath);
        }
    }
    
    /** 获取干员贴图 */
    public ResourceLocation getOperatorTexture(String operatorId) {
        return operatorTextures.get(operatorId);
    }
    
    /** 获取物品贴图 */
    public ResourceLocation getItemTexture(String itemId) {
        return itemTextures.get(itemId);
    }
    
    /** 获取所有自定义贴图 */
    public Map<String, ResourceLocation> getAllOperatorTextures() {
        return Collections.unmodifiableMap(operatorTextures);
    }
    
    public Map<String, ResourceLocation> getAllItemTextures() {
        return Collections.unmodifiableMap(itemTextures);
    }
}
