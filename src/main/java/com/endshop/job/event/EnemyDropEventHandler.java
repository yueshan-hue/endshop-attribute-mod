package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.Random;

/**
 * 敌人掉落增强事件处理器 - 根据等级和稀有度提升掉落物质量
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemyDropEventHandler {
    
    private static final Random RANDOM = new Random();
    
    /**
     * 实体掉落事件
     */
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }
        
        // 获取敌人数据
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(livingEntity);
        
        // 只处理有数据的敌人
        if (enemyData.getLevel() <= 1 && enemyData.getRarity() == 0) {
            return;
        }
        
        int level = enemyData.getLevel();
        int rarity = enemyData.getRarity();
        
        // 添加额外掉落
        addBonusDrops(event, livingEntity, level, rarity);
    }
    
    /**
     * 添加额外掉落物
     */
    private static void addBonusDrops(LivingDropsEvent event, LivingEntity entity, int level, int rarity) {
        // 基础掉落倍率
        double dropMultiplier = calculateDropMultiplier(level, rarity);
        
        // 计算额外掉落次数（等级越高，掉落次数越多）
        int extraDropCount = calculateExtraDropCount(level, rarity);
        
        EndshopJob.LOGGER.info("[掉落增强] 等级:{} 稀有度:{} 倍率:{} 额外掉落次数:{}", 
            level, rarity, String.format("%.2f", dropMultiplier), extraDropCount);
        
        // 根据等级和稀有度，掉落多组额外物品
        for (int i = 0; i < extraDropCount; i++) {
            // 每次掉落都有概率
            if (RANDOM.nextDouble() < dropMultiplier * 0.4) {
                ItemStack bonusItem = generateBonusItem(level, rarity);
                if (!bonusItem.isEmpty()) {
                    // 根据等级增加物品数量
                    int itemCount = calculateItemCount(level, rarity, bonusItem);
                    bonusItem.setCount(itemCount);
                    
                    net.minecraft.world.entity.item.ItemEntity itemEntity = 
                        new net.minecraft.world.entity.item.ItemEntity(
                            entity.level(),
                            entity.getX() + (RANDOM.nextDouble() - 0.5) * 0.5,
                            entity.getY() + 0.5,
                            entity.getZ() + (RANDOM.nextDouble() - 0.5) * 0.5,
                            bonusItem
                        );
                    event.getDrops().add(itemEntity);
                }
            }
        }
        
        // 增加经验掉落
        int bonusExp = calculateBonusExp(level, rarity);
        if (bonusExp > 0) {
            // Minecraft的经验球通过设置经验值实现
            // 这里可以通过修改实体的经验值来实现
        }
    }
    
    /**
     * 计算掉落倍率
     */
    private static double calculateDropMultiplier(int level, int rarity) {
        double baseMultiplier = 1.0;
        
        // 等级加成：每1级增加0.2%掉落率（0.002）
        baseMultiplier += level * 0.002;
        
        // 稀有度加成
        switch (rarity) {
            case 0 -> {} // 普通无加成
            case 1 -> baseMultiplier *= 1.8;  // 精英 +80%
            case 2 -> baseMultiplier *= 3.0;  // 首领 +200%
        }
        
        return Math.min(baseMultiplier, 8.0); // 最高8倍
    }
    
    /**
     * 计算额外掉落次数（等级越高，次数越多）
     */
    private static int calculateExtraDropCount(int level, int rarity) {
        int baseCount = 1;
        
        // 等级加成：每10级增加1次额外掉落
        baseCount += level / 10;
        
        // 稀有度加成
        switch (rarity) {
            case 1 -> baseCount += 2;  // 精英额外2次
            case 2 -> baseCount += 5;  // 首领额外5次
        }
        
        // 限制最大掉落次数
        return Math.min(baseCount, 15);
    }
    
    /**
     * 计算物品数量（等级越高，数量越多）
     */
    private static int calculateItemCount(int level, int rarity, ItemStack item) {
        int baseCount = item.getCount();
        
        // 等级加成：每10级增加50%数量
        double levelBonus = 1.0 + (level / 10.0) * 0.5;
        
        // 稀有度加成
        double rarityBonus = switch (rarity) {
            case 0 -> 1.0;
            case 1 -> 1.5;
            case 2 -> 2.5;
            default -> 1.0;
        };
        
        int finalCount = (int)(baseCount * levelBonus * rarityBonus);
        
        // 限制最大堆叠数量（不超过64）
        return Math.min(finalCount, item.getMaxStackSize());
    }
    
    /**
     * 生成额外掉落物品
     */
    private static ItemStack generateBonusItem(int level, int rarity) {
        double roll = RANDOM.nextDouble();
        
        // 根据稀有度和等级决定掉落什么
        if (rarity >= 2 && roll < 0.1) {
            // 10% 几率掉落稀有物品（首领）
            return createRareItem(level);
        } else if (rarity >= 1 && roll < 0.3) {
            // 30% 几率掉落中级物品（精英）
            return createUncommonItem(level);
        } else if (roll < 0.6) {
            // 60% 几率掉落普通物品
            return createCommonItem(level);
        }
        
        return ItemStack.EMPTY;
    }
    
    /**
     * 创建普通掉落物
     */
    private static ItemStack createCommonItem(int level) {
        int count = 1 + RANDOM.nextInt(2 + level / 5);
        
        // 随机选择一种基础材料
        return switch (RANDOM.nextInt(5)) {
            case 0 -> new ItemStack(Items.IRON_INGOT, count);
            case 1 -> new ItemStack(Items.GOLD_INGOT, count);
            case 2 -> new ItemStack(Items.COAL, count * 2);
            case 3 -> new ItemStack(Items.REDSTONE, count * 2);
            default -> new ItemStack(Items.LAPIS_LAZULI, count);
        };
    }
    
    /**
     * 创建中级掉落物
     */
    private static ItemStack createUncommonItem(int level) {
        int count = 1 + RANDOM.nextInt(1 + level / 10);
        
        return switch (RANDOM.nextInt(4)) {
            case 0 -> new ItemStack(Items.DIAMOND, count);
            case 1 -> new ItemStack(Items.EMERALD, count);
            case 2 -> new ItemStack(Items.EXPERIENCE_BOTTLE, count * 3);
            default -> new ItemStack(Items.GOLDEN_APPLE, count);
        };
    }
    
    /**
     * 创建稀有掉落物
     */
    private static ItemStack createRareItem(int level) {
        int count = 1 + RANDOM.nextInt(1 + level / 20);
        
        return switch (RANDOM.nextInt(3)) {
            case 0 -> new ItemStack(Items.NETHER_STAR, count);
            case 1 -> new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, count);
            default -> new ItemStack(Items.TOTEM_OF_UNDYING, count);
        };
    }
    
    /**
     * 计算额外经验值
     */
    private static int calculateBonusExp(int level, int rarity) {
        int baseExp = level * 2;
        
        switch (rarity) {
            case 1 -> baseExp *= 2;  // 精英双倍经验
            case 2 -> baseExp *= 4;  // 首领四倍经验
        }
        
        return baseExp;
    }
}
