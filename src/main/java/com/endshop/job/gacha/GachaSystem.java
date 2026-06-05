package com.endshop.job.gacha;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.GachaConfig;
import com.endshop.job.data.OperatorDataAttachment;
import net.minecraft.world.entity.player.Player;

import java.util.*;

/**
 * 抽卡系统（寻访系统）
 *
 * 权重配置（标准卡池）：
 *   6星：1.2%（基础），第51抽起每抽提升2%，第89抽100%保底
 *   5星：8%
 *   4星：48.8%
 *   3星：42%
 *
 * 保底机制：
 *   - 10连必出一个4星或以上
 *   - 50抽软保底（提升6星概率）
 *   - 89抽硬保底（必出6星）
 */
public class GachaSystem {

    /** 6星基础概率（1.2%）*/
    private static final double BASE_RATE_6 = 0.012;
    /** 5星概率 */
    private static final double RATE_5 = 0.08;
    /** 4星概率（含以上保底后的剩余概率段）*/
    private static final double RATE_4 = 0.488;
    /** 软保底起始抽数 */
    private static final int SOFT_PITY_START = 50;
    /** 硬保底抽数 */
    private static final int HARD_PITY = 89;
    /** 10连保底（必出4星）*/
    private static final int TEN_PULL_PITY = 10;

    /**
     * 执行单次寻访
     *
     * @param player   玩家
     * @param poolId   卡池ID
     * @param pityData 当前保底数据
     * @return 抽到的结果（operator:ID:稀有度:状态 或 item:注册名:稀有度:数量）
     */
    public static String performSinglePull(Player player, String poolId, PityData pityData) {
        GachaPool pool = GachaPoolRegistry.getPool(poolId);
        if (pool == null) {
            EndshopJob.LOGGER.warn("[抽卡] 未找到卡池: {}", poolId);
            return null;
        }

        pityData.totalPulls++;
        pityData.pullsSinceLast6++;
        pityData.pullsSinceLast4++;

        int rarity = determineRarity(pityData);

        // 判断卡池类型：武器池只出物品，干员池只出干员
        boolean isWeaponPool = poolId.startsWith("weapon_");
        
        if (isWeaponPool) {
            // 武器池：只抽取物品（武器）
            return performItemPull(player, poolId, pool, rarity);
        } else {
            // 干员池：只抽取干员
            return performOperatorPull(player, poolId, pool, rarity, pityData);
        }
    }
    
    /**
     * 抽取干员
     */
    private static String performOperatorPull(Player player, String poolId, GachaPool pool, int rarity, PityData pityData) {
        // 从卡池中随机选取对应稀有度的干员
        List<String> candidates = pool.getOperatorsByRarity(rarity);
        if (candidates.isEmpty()) {
            // 降级到下一稀有度
            rarity = Math.max(3, rarity - 1);
            candidates = pool.getOperatorsByRarity(rarity);
        }
        if (candidates.isEmpty()) {
            EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 中没有 {}星干员", poolId, rarity);
            return null;
        }

        String operatorId = candidates.get(new Random().nextInt(candidates.size()));

        // 重置保底计数
        if (rarity == 6) pityData.pullsSinceLast6 = 0;
        if (rarity >= 4) pityData.pullsSinceLast4 = 0;

        // 检查是否重复获得干员
        boolean isNew = !OperatorDataAttachment.hasOperator(player, operatorId);
        
        // 给玩家添加干员
        OperatorDataAttachment.addOperator(player, operatorId);
        
        // 保存稀有度信息以便返回
        OperatorDataAttachment.getOperatorData(player).getOperator(operatorId).rarity = rarity;

        EndshopJob.LOGGER.info("[抽卡] 玩家 {} 从卡池 {} 抽到 {}星干员 {} {}",
                player.getName().getString(), poolId, rarity, operatorId, isNew ? "(新)" : "(重复)");
        
        // 返回带有稀有度信息的字符串，标记为干员
        return "operator:" + operatorId + ":" + rarity + ":" + (isNew ? "new" : "duplicate");
    }
    
    /**
     * 抽取物品
     */
    private static String performItemPull(Player player, String poolId, GachaPool pool, int rarity) {
        List<String> items = pool.getItemsByRarity(rarity);
        if (items.isEmpty()) {
            // 尝试降级
            rarity = Math.max(3, rarity - 1);
            items = pool.getItemsByRarity(rarity);
        }
        if (items.isEmpty()) {
            EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 中没有 {}星物品", poolId, rarity);
            return null;
        }
        
        String itemRegistryName = items.get(new Random().nextInt(items.size()));
        
        // 从卡池配置获取物品数量
        int itemCount = pool.getItemCount(itemRegistryName);
        
        // 给玩家添加物品
        try {
            net.minecraft.resources.ResourceLocation itemLocation = 
                    net.minecraft.resources.ResourceLocation.parse(itemRegistryName);
            net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(itemLocation);
            
            if (item != net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("air"))) {
                net.minecraft.world.item.ItemStack itemStack = new net.minecraft.world.item.ItemStack(item, itemCount);
                if (!player.getInventory().add(itemStack)) {
                    player.drop(itemStack, false);
                }
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[抽卡] 添加物品失败: {}", itemRegistryName, e);
            return null;
        }
        
        EndshopJob.LOGGER.info("[抽卡] 玩家 {} 从卡池 {} 抽到 {}星物品 {} ×{}",
                player.getName().getString(), poolId, rarity, itemRegistryName, itemCount);
        
        return "item:" + itemRegistryName + ":" + rarity + ":" + itemCount;
    }

    /**
     * 10连寻访
     */
    public static List<String> performTenPull(Player player, String poolId, PityData pityData) {
        List<String> results = new ArrayList<>();
        boolean has4Plus = false;
        
        for (int i = 0; i < 10; i++) {
            String result = performSinglePull(player, poolId, pityData);
            if (result != null) {
                results.add(result);
                // 检查是否为4星及以上
                String[] parts = result.split(":");
                if (parts.length >= 3) {
                    int rarity = Integer.parseInt(parts[2]);
                    if (rarity >= 4) has4Plus = true;
                }
            }
        }
        
        // 10连保底：确保至少1个4星
        if (!has4Plus && !results.isEmpty()) {
            GachaPool pool = GachaPoolRegistry.getPool(poolId);
            if (pool != null) {
                boolean isWeaponPool = poolId.startsWith("weapon_");
                
                if (isWeaponPool) {
                    // 武器池保底：抽取4星物品
                    List<String> fours = pool.getItemsByRarity(4);
                    if (!fours.isEmpty()) {
                        String newResult = performItemPullForRarity(player, poolId, pool, 4);
                        if (newResult != null) {
                            results.set(results.size() - 1, newResult);
                        }
                    }
                } else {
                    // 干员池保底：抽取4星干员
                    List<String> fours = pool.getOperatorsByRarity(4);
                    if (!fours.isEmpty()) {
                        String newResult = performSinglePullForRarity(player, poolId, pityData, 4);
                        if (newResult != null) {
                            results.set(results.size() - 1, newResult);
                        }
                    }
                }
            }
        }
        return results;
    }
    
    /**
     * 指定稀有度的单次抽卡（用于保底）
     */
    private static String performSinglePullForRarity(Player player, String poolId, PityData pityData, int targetRarity) {
        GachaPool pool = GachaPoolRegistry.getPool(poolId);
        if (pool == null) return null;
        
        List<String> candidates = pool.getOperatorsByRarity(targetRarity);
        if (candidates.isEmpty()) return null;
        
        String operatorId = candidates.get(new Random().nextInt(candidates.size()));
        
        // 更新保底计数
        pityData.pullsSinceLast4 = 0;
        if (targetRarity == 6) pityData.pullsSinceLast6 = 0;
        
        // 检查是否重复
        boolean isNew = !OperatorDataAttachment.hasOperator(player, operatorId);
        OperatorDataAttachment.addOperator(player, operatorId);
        OperatorDataAttachment.getOperatorData(player).getOperator(operatorId).rarity = targetRarity;
        
        EndshopJob.LOGGER.info("[抽卡] 玩家 {} 从卡池 {} 保底获得 {}星干员 {} {}",
                player.getName().getString(), poolId, targetRarity, operatorId, isNew ? "(新)" : "(重复)");
        
        return "operator:" + operatorId + ":" + targetRarity + ":" + (isNew ? "new" : "duplicate");
    }
    
    /**
     * 指定稀有度的物品抽取（用于武器池保底）
     */
    private static String performItemPullForRarity(Player player, String poolId, GachaPool pool, int targetRarity) {
        List<String> items = pool.getItemsByRarity(targetRarity);
        if (items.isEmpty()) return null;
        
        String itemRegistryName = items.get(new Random().nextInt(items.size()));
        int itemCount = pool.getItemCount(itemRegistryName);
        
        // 给玩家添加物品
        try {
            net.minecraft.resources.ResourceLocation itemLocation = 
                    net.minecraft.resources.ResourceLocation.parse(itemRegistryName);
            net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(itemLocation);
            
            if (item != net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("air"))) {
                net.minecraft.world.item.ItemStack itemStack = new net.minecraft.world.item.ItemStack(item, itemCount);
                if (!player.getInventory().add(itemStack)) {
                    player.drop(itemStack, false);
                }
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[抽卡] 保底添加物品失败: {}", itemRegistryName, e);
            return null;
        }
        
        EndshopJob.LOGGER.info("[抽卡] 玩家 {} 从卡池 {} 保底获得 {}星物品 {} ×{}",
                player.getName().getString(), poolId, targetRarity, itemRegistryName, itemCount);
        
        return "item:" + itemRegistryName + ":" + targetRarity + ":" + itemCount;
    }

    /**
     * 根据保底状态决定本次稀有度
     */
    private static int determineRarity(PityData pityData) {
        // 硬保底
        if (pityData.pullsSinceLast6 >= HARD_PITY) {
            return 6;
        }
        // 软保底计算6星概率
        double rate6 = BASE_RATE_6;
        if (pityData.pullsSinceLast6 >= SOFT_PITY_START) {
            int extraPulls = pityData.pullsSinceLast6 - SOFT_PITY_START;
            rate6 = BASE_RATE_6 + extraPulls * 0.02;
        }
        rate6 = Math.min(rate6, 1.0);

        double rand = Math.random();
        if (rand < rate6) return 6;
        if (rand < rate6 + RATE_5) return 5;
        if (rand < rate6 + RATE_5 + RATE_4) return 4;
        return 3;
    }

    /**
     * 保底数据（每个玩家、每个卡池独立维护）
     */
    public static class PityData {
        public int totalPulls = 0;
        /** 距上次抽到6星的抽数 */
        public int pullsSinceLast6 = 0;
        /** 距上次抽到4星+的抽数 */
        public int pullsSinceLast4 = 0;
    }
}
