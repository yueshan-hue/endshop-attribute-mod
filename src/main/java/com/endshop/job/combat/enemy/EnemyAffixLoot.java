package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Random;

/**
 * 敌人词缀掉落系统
 * 击杀带有词缀的敌人有概率掉落特殊物品
 */
public class EnemyAffixLoot {
    
    private static final Random RANDOM = new Random();
    
    /**
     * 处理敌人死亡时的词缀掉落
     */
    public static void handleAffixLoot(LivingEntity entity, List<String> affixList) {
        if (affixList.isEmpty()) {
            return;
        }
        
        // 根据稀有度决定掉落概率
        int rarity = getRarityFromAffixCount(affixList.size());
        double dropChance = getDropChance(rarity);
        
        if (RANDOM.nextDouble() < dropChance) {
            // 生成掉落物
            ItemStack loot = generateLoot(entity, affixList, rarity);
            
            if (!loot.isEmpty()) {
                spawnLoot(entity, loot);
                EndshopJob.LOGGER.info("[词缀掉落] {} 掉落了特殊物品！", entity.getName().getString());
            }
        }
    }
    
    /**
     * 根据词缀数量推断稀有度
     */
    private static int getRarityFromAffixCount(int affixCount) {
        if (affixCount >= 3) {
            return 2; // 首领
        } else if (affixCount >= 1) {
            return 1; // 精英
        }
        return 0; // 普通
    }
    
    /**
     * 获取掉落概率
     */
    private static double getDropChance(int rarity) {
        return switch (rarity) {
            case 0 -> 0.0;    // 普通：0%
            case 1 -> 0.15;   // 精英：15%
            case 2 -> 0.40;   // 首领：40%
            default -> 0.0;
        };
    }
    
    /**
     * 生成掉落物品
     */
    private static ItemStack generateLoot(LivingEntity entity, List<String> affixList, int rarity) {
        // 根据稀有度和词缀类型决定掉落
        
        if (rarity == 2) {
            // 首领掉落：更珍贵的物品
            return generateBossLoot(affixList);
        } else {
            // 精英掉落：普通珍贵物品
            return generateEliteLoot(affixList);
        }
    }
    
    /**
     * 生成首领掉落
     */
    private static ItemStack generateBossLoot(List<String> affixList) {
        int roll = RANDOM.nextInt(100);
        
        if (roll < 20) {
            // 20% 概率：下界之星
            return new ItemStack(Items.NETHER_STAR);
        } else if (roll < 40) {
            // 20% 概率：附魔金苹果
            return new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        } else if (roll < 60) {
            // 20% 概率：钻石块
            return new ItemStack(Items.DIAMOND_BLOCK, 1 + RANDOM.nextInt(2));
        } else if (roll < 80) {
            // 20% 概率：经验瓶 x10
            return new ItemStack(Items.EXPERIENCE_BOTTLE, 10);
        } else {
            // 20% 概率：末影珍珠 x5
            return new ItemStack(Items.ENDER_PEARL, 5);
        }
    }
    
    /**
     * 生成精英掉落
     */
    private static ItemStack generateEliteLoot(List<String> affixList) {
        int roll = RANDOM.nextInt(100);
        
        if (roll < 15) {
            // 15% 概率：钻石
            return new ItemStack(Items.DIAMOND, 1 + RANDOM.nextInt(3));
        } else if (roll < 35) {
            // 20% 概率：金锭
            return new ItemStack(Items.GOLD_INGOT, 2 + RANDOM.nextInt(4));
        } else if (roll < 55) {
            // 20% 概率：铁锭
            return new ItemStack(Items.IRON_INGOT, 4 + RANDOM.nextInt(6));
        } else if (roll < 75) {
            // 20% 概率：经验瓶 x5
            return new ItemStack(Items.EXPERIENCE_BOTTLE, 5);
        } else {
            // 25% 概率：绿宝石
            return new ItemStack(Items.EMERALD, 2 + RANDOM.nextInt(3));
        }
    }
    
    /**
     * 生成掉落物实体
     */
    private static void spawnLoot(LivingEntity entity, ItemStack loot) {
        ItemEntity itemEntity = new ItemEntity(
            entity.level(),
            entity.getX(),
            entity.getY() + 0.5,
            entity.getZ(),
            loot
        );
        
        // 设置拾取延迟
        itemEntity.setPickUpDelay(10);
        
        // 添加随机速度
        itemEntity.setDeltaMovement(
            (RANDOM.nextDouble() - 0.5) * 0.3,
            0.2,
            (RANDOM.nextDouble() - 0.5) * 0.3
        );
        
        entity.level().addFreshEntity(itemEntity);
        
        // 生成掉落粒子
        for (int i = 0; i < 10; i++) {
            entity.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                entity.getX() + (RANDOM.nextDouble() - 0.5) * 1.0,
                entity.getY() + 0.5,
                entity.getZ() + (RANDOM.nextDouble() - 0.5) * 1.0,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 根据词缀类型生成特殊掉落（未来扩展）
     */
    public static ItemStack getSpecialLootForAffix(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "INFERNO" -> new ItemStack(Items.BLAZE_ROD, 2);
            case "STORM" -> new ItemStack(Items.PRISMARINE_CRYSTALS, 3);
            case "VOID" -> new ItemStack(Items.ENDER_PEARL, 3);
            case "CURSED" -> new ItemStack(Items.ROTTEN_FLESH, 5);
            case "FREEZING" -> new ItemStack(Items.SNOWBALL, 10);
            case "POISONOUS" -> new ItemStack(Items.SPIDER_EYE, 3);
            default -> ItemStack.EMPTY;
        };
    }
}
