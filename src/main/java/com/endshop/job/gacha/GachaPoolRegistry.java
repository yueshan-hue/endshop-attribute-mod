package com.endshop.job.gacha;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.GachaConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * 卡池注册表 - 管理所有可用的寻访卡池
 */
public class GachaPoolRegistry {

    private static final Map<String, GachaPool> POOLS = new HashMap<>();

    /**
     * 注册卡池（public以便自定义卡池管理器调用）
     */
    public static void register(GachaPool pool) {
        POOLS.put(pool.getPoolId(), pool);
        EndshopJob.LOGGER.info("[抽卡] 注册卡池: {} ({})", pool.getPoolId(), pool.getPoolName());
    }

    public static GachaPool getPool(String poolId) {
        return POOLS.get(poolId);
    }

    public static boolean hasPool(String poolId) {
        return POOLS.containsKey(poolId);
    }

    public static Map<String, GachaPool> getAllPools() {
        return java.util.Collections.unmodifiableMap(POOLS);
    }

    /**
     * 初始化内置卡池（与干员JSON数据对齐）
     */
    public static void init() {
        // 标准寻访卡池
        GachaPool standard = new GachaPool("standard", "标准寻访");
        // 从配置文件读取是否允许物品
        standard.setAllowItems(GachaConfig.isPoolAllowItems("standard"));
        
        // 6星干员
        standard.addOperator("chen_qianyu", 6);
        standard.addOperator("etra", 6);
        // 5星干员
        standard.addOperator("yvon", 5);
        standard.addOperator("gerpeita", 5);
        standard.addOperator("tangtang", 5);
        standard.addOperator("zhuang_fangyi", 5);
        standard.addOperator("bieli", 5);
        standard.addOperator("perlica", 5);
        // 4星干员
        standard.addOperator("rosie", 4);
        standard.addOperator("sehy", 4);
        standard.addOperator("fluorite", 4);
        standard.addOperator("yingshi", 4);
        standard.addOperator("junwei", 4);
        standard.addOperator("levante", 4);
        // 3星干员
        standard.addOperator("etera", 3);
        standard.addOperator("aidera", 3);
        
        // 从配置文件加载物品列表
        loadItemsFromConfig(standard, "standard");
        
        register(standard);

        // 特殊寻访卡池（限定）
        GachaPool special = new GachaPool("special", "限定寻访");
        // 从配置文件读取是否允许物品
        special.setAllowItems(GachaConfig.isPoolAllowItems("special"));
        
        // 6星干员
        special.addOperator("admin_a", 6);
        // 5星干员
        special.addOperator("admin_b", 5);
        special.addOperator("chen_qianyu", 5);
        special.addOperator("yvon", 5);
        // 4星干员
        special.addOperator("rosie", 4);
        special.addOperator("sehy", 4);
        special.addOperator("fluorite", 4);
        // 3星干员
        special.addOperator("etera", 3);
        
        // 从配置文件加载物品列表
        loadItemsFromConfig(special, "special");
        
        register(special);

        // 标准武器池
        GachaPool weaponStandard = new GachaPool("weapon_standard", "标准武器寻访");
        weaponStandard.setAllowItems(true); // 武器池只出物品（武器）
        
        // 6星武器
        weaponStandard.addItem("minecraft:netherite_sword", 6, 1);
        weaponStandard.addItem("minecraft:netherite_axe", 6, 1);
        
        // 5星武器
        weaponStandard.addItem("minecraft:diamond_sword", 5, 1);
        weaponStandard.addItem("minecraft:diamond_axe", 5, 1);
        weaponStandard.addItem("minecraft:bow", 5, 1);
        
        // 4星武器
        weaponStandard.addItem("minecraft:iron_sword", 4, 1);
        weaponStandard.addItem("minecraft:iron_axe", 4, 1);
        weaponStandard.addItem("minecraft:crossbow", 4, 1);
        
        // 3星武器
        weaponStandard.addItem("minecraft:stone_sword", 3, 1);
        weaponStandard.addItem("minecraft:stone_axe", 3, 1);
        
        register(weaponStandard);

        // 限定武器池
        GachaPool weaponSpecial = new GachaPool("weapon_special", "限定武器寻访");
        weaponSpecial.setAllowItems(true); // 武器池只出物品（武器）
        
        // 6星限定武器
        weaponSpecial.addItem("minecraft:netherite_sword", 6, 1);
        weaponSpecial.addItem("minecraft:trident", 6, 1);
        
        // 5星武器
        weaponSpecial.addItem("minecraft:diamond_sword", 5, 1);
        weaponSpecial.addItem("minecraft:diamond_axe", 5, 1);
        weaponSpecial.addItem("minecraft:bow", 5, 1);
        weaponSpecial.addItem("minecraft:crossbow", 5, 1);
        
        // 4星武器
        weaponSpecial.addItem("minecraft:iron_sword", 4, 1);
        weaponSpecial.addItem("minecraft:golden_sword", 4, 1);
        
        // 3星武器
        weaponSpecial.addItem("minecraft:stone_sword", 3, 1);
        weaponSpecial.addItem("minecraft:wooden_sword", 3, 1);
        
        register(weaponSpecial);

        EndshopJob.LOGGER.info("[抽卡] 共初始化 {} 个卡池（{}干员池 + {}武器池）", 
                POOLS.size(), 2, 2);
    }
    
    /**
     * 将所有自定义干员注册到指定卡池
     */
    public static void registerCustomOperatorsToPool(String poolId) {
        GachaPool pool = getPool(poolId);
        if (pool == null) {
            EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 不存在，无法注册自定义干员", poolId);
            return;
        }
        
        var customOperators = com.endshop.job.gacha.CustomOperatorManager.getAllCustomOperators();
        for (var entry : customOperators.entrySet()) {
            String operatorId = entry.getKey();
            var info = entry.getValue();
            
            // 将自定义干员添加到卡池
            pool.addOperator(operatorId, info.rarity);
            
            // 设置自定义贴图
            try {
                net.minecraft.resources.ResourceLocation texture = 
                        net.minecraft.resources.ResourceLocation.parse(info.texturePath);
                pool.setOperatorTexture(operatorId, info.texturePath);
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[抽卡] 设置干员 {} 的贴图失败: {}", operatorId, info.texturePath);
            }
            
            EndshopJob.LOGGER.info("[抽卡] 已将自定义干员 {} ({}) 注册到卡池 {}", 
                    operatorId, info.operatorName, poolId);
        }
    }
    
    /**
     * 从配置文件加载物品到卡池
     */
    private static void loadItemsFromConfig(GachaPool pool, String poolId) {
        var items = GachaConfig.getPoolItems(poolId);
        if (items.isEmpty()) {
            EndshopJob.LOGGER.info("[抽卡] 卡池 {} 未配置物品奖励表", poolId);
            return;
        }
        
        int loadedCount = 0;
        for (String itemConfig : items) {
            try {
                String[] parts = GachaConfig.parseItemConfig(itemConfig);
                if (parts != null && parts.length == 3) {
                    String itemId = parts[0];
                    int rarity = Integer.parseInt(parts[1]);
                    int count = Integer.parseInt(parts[2]);
                    
                    if (rarity >= 3 && rarity <= 6 && count > 0) {
                        pool.addItem(itemId, rarity, count);
                        loadedCount++;
                        EndshopJob.LOGGER.debug("[抽卡] 卡池 {} 添加物品: {} ({}星, ×{})", poolId, itemId, rarity, count);
                    } else {
                        EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 物品配置无效: {} (稀有度或数量超出范围)", poolId, itemConfig);
                    }
                } else {
                    EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 物品配置格式错误: {}", poolId, itemConfig);
                }
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[抽卡] 卡池 {} 加载物品失败: {}", poolId, itemConfig, e);
            }
        }
        
        EndshopJob.LOGGER.info("[抽卡] 卡池 {} 从配置文件加载了 {} 个物品", poolId, loadedCount);
    }
}
