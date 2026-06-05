package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.EnemyLevelConfig;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.Random;

/**
 * 敌人生成事件处理器 - 为生成的敌人赋予等级和属性
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemySpawnEventHandler {
    
    private static final Random RANDOM = new Random();
    
    // 可添加属性的生物类别（扩展为所有生物）
    private static final MobCategory[] ALL_CATEGORIES = {
        MobCategory.MONSTER,      // 怪物（僵尸、骷髅等）
        MobCategory.CREATURE,     // 动物（牛、羊、猪等）
        MobCategory.AMBIENT,      // 环境生物（蝙蝠等）
        MobCategory.WATER_CREATURE, // 水生生物（鱼等）
        MobCategory.UNDERGROUND_WATER_CREATURE, // 地下水生生物
        MobCategory.WATER_AMBIENT   // 水环境生物
    };
    
    /**
     * 实体加入世界事件
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity livingEntity) {
            // 排除玩家、boss等特殊实体
            if (!shouldApplyLevel(livingEntity)) {
                return;
            }
            
            // 检查是否为召唤物（召唤物不应该被赋予词缀）
            if (isSummonedEntity(livingEntity)) {
                return;
            }
            
            // 获取敌人数据附件
            EnemyDataAttachment enemyData = EnemyDataAttachment.get(livingEntity);
            
            // 如果已经初始化过，直接返回（防止重复随机化）
            // 通过检查等级是否大于1来判断（新生成的怪物默认等级为1）
            if (enemyData.getLevel() > 1) {
                EndshopJob.LOGGER.debug("[生物等级] {} 已存在数据，跳过处理", livingEntity.getType().getDescriptionId());
                return; // 已经初始化过
            }
            
            // 获取生物类型ID
            String entityTypeId = livingEntity.getType().getDescriptionId().replace("entity.minecraft.", "");
            
            // 尝试从配置文件加载
            EnemyLevelConfig config = EnemyLevelConfig.getInstance();
            int level;
            int rarity;
            
            if (config.isLoaded()) {
                EnemyLevelConfig.EntityTypeConfig typeConfig = config.getEntityTypeConfig(entityTypeId);
                
                if (typeConfig != null && typeConfig.enableLevelSystem) {
                    // 使用配置文件中的设置
                    level = generateLevelFromConfig(typeConfig);
                    rarity = generateRarityFromConfig(level, typeConfig);
                    
                    EndshopJob.LOGGER.debug("[生物等级] {} 使用配置文件: 等级={}, 稀有度={}", 
                        entityTypeId, level, rarity);
                } else {
                    // 使用默认配置
                    level = generateLevel();
                    rarity = generateRarity(level);
                    
                    EndshopJob.LOGGER.debug("[生物等级] {} 使用默认配置", entityTypeId);
                }
            } else {
                // 配置未加载，使用默认配置
                level = generateLevel();
                rarity = generateRarity(level);
            }
            
            // 初始化敌人数据（内部会设置 initialized 标记）
            enemyData.initialize(level, rarity);
            
            // 应用属性到实体
            enemyData.applyToEntity(livingEntity);
            
            // 分配特殊能力（精英和首领，仅敌对生物）
            if (rarity >= 1 && isHostileMob(livingEntity)) {
                com.endshop.job.combat.enemy.EnemySpecialAbility.assignAbilities(livingEntity, rarity);
            }
            
            // 分配词缀（精英和首领，所有生物都分配词缀）
            if (rarity >= 1) {
                var affixes = com.endshop.job.combat.enemy.EnemyAffixSystem.assignAffixes(livingEntity, rarity);
                
                // 将词缀保存到敌人数据附件中
                for (var affix : affixes) {
                    enemyData.addAffix(affix.name());
                }
                
                // 检查词缀组合效果
                com.endshop.job.combat.enemy.EnemyAffixCombo.checkAndApplyCombos(
                    livingEntity, enemyData.getAffixList()
                );
                
                // 如果是首领，强化词缀效果
                if (rarity == 2) {
                    com.endshop.job.combat.enemy.EnemyAffixUpgrade.upgradeAffixes(
                        livingEntity, 1, 2
                    );
                }
            }
            
            EndshopJob.LOGGER.debug("[生物等级] {} 生成为 {}级 {} 品质", 
                livingEntity.getType().getDescriptionId(),
                level,
                enemyData.getRarityName());
        }
    }
    
    /**
     * 检查实体是否为召唤物（通过NBT标记判断）
     */
    private static boolean isSummonedEntity(LivingEntity entity) {
        var compoundTag = entity.saveWithoutId(new CompoundTag());
        return compoundTag.getBoolean("endshopattribute:is_summoned");
    }
    
    /**
     * 判断是否应该应用等级系统
     */
    private static boolean shouldApplyLevel(LivingEntity entity) {
        // 排除玩家
        if (entity instanceof net.minecraft.world.entity.player.Player) {
            return false;
        }
        
        // 排除末影龙、凋灵等Boss（它们有自己的特殊机制）
        String entityId = entity.getType().getDescriptionId();
        if (entityId.equals("entity.minecraft.ender_dragon") ||
            entityId.equals("entity.minecraft.wither")) {
            return false;
        }
        
        // 检查实体类别，处理所有主要生物类别
        MobCategory category = entity.getType().getCategory();
        return category == MobCategory.MONSTER ||
               category == MobCategory.CREATURE ||
               category == MobCategory.AMBIENT ||
               category == MobCategory.WATER_CREATURE ||
               category == MobCategory.UNDERGROUND_WATER_CREATURE ||
               category == MobCategory.WATER_AMBIENT;
    }
    
    /**
     * 判断是否为敌对生物（用于特殊能力和战斗逻辑）
     */
    private static boolean isHostileMob(LivingEntity entity) {
        // 只处理怪物类别
        return entity.getType().getCategory() == MobCategory.MONSTER;
    }
    
    /**
     * 判断是否为原版生物（不显示词缀）
     */
    private static boolean isVanillaMob(LivingEntity entity) {
        String entityId = entity.getType().getDescriptionId();
        
        // 原版生物列表（不分配词缀）
        return entityId.equals("entity.minecraft.zombie") ||
               entityId.equals("entity.minecraft.skeleton") ||
               entityId.equals("entity.minecraft.creeper") ||
               entityId.equals("entity.minecraft.spider") ||
               entityId.equals("entity.minecraft.enderman") ||
               entityId.equals("entity.minecraft.witch") ||
               entityId.equals("entity.minecraft.zombie_villager") ||
               entityId.equals("entity.minecraft.husk") ||
               entityId.equals("entity.minecraft.stray") ||
               entityId.equals("entity.minecraft.cave_spider") ||
               entityId.equals("entity.minecraft.drowned") ||
               entityId.equals("entity.minecraft.pillager") ||
               entityId.equals("entity.minecraft.vindicator") ||
               entityId.equals("entity.minecraft.evoker") ||
               entityId.equals("entity.minecraft.ravager") ||
               entityId.equals("entity.minecraft.guardian") ||
               entityId.equals("entity.minecraft.elder_guardian") ||
               entityId.equals("entity.minecraft.wither_skeleton") ||
               entityId.equals("entity.minecraft.blaze") ||
               entityId.equals("entity.minecraft.ghast") ||
               entityId.equals("entity.minecraft.magma_cube") ||
               entityId.equals("entity.minecraft.shulker") ||
               entityId.equals("entity.minecraft.silverfish") ||
               entityId.equals("entity.minecraft.phantom") ||
               entityId.equals("entity.minecraft.wither");
    }
    
    /**
     * 生成随机等级（1-50级）
     * 等级分布：大部分为低级，少量高级
     */
    private static int generateLevel() {
        double roll = RANDOM.nextDouble();
        
        if (roll < 0.40) {
            // 40% 几率：1-5级
            return 1 + RANDOM.nextInt(5);
        } else if (roll < 0.70) {
            // 30% 几率：6-15级
            return 6 + RANDOM.nextInt(10);
        } else if (roll < 0.90) {
            // 20% 几率：16-30级
            return 16 + RANDOM.nextInt(15);
        } else if (roll < 0.98) {
            // 8% 几率：31-45级
            return 31 + RANDOM.nextInt(15);
        } else {
            // 2% 几率：46-50级
            return 46 + RANDOM.nextInt(5);
        }
    }
    
    /**
     * 根据配置生成随机等级
     */
    private static int generateLevelFromConfig(EnemyLevelConfig.EntityTypeConfig config) {
        // 在配置的范围内随机生成等级
        return config.minLevel + RANDOM.nextInt(config.maxLevel - config.minLevel + 1);
    }
    
    /**
     * 根据配置生成稀有度
     */
    private static int generateRarityFromConfig(int level, EnemyLevelConfig.EntityTypeConfig config) {
        double roll = RANDOM.nextDouble();
        
        // 使用配置的概率
        float commonChance = config.commonChance;
        float eliteChance = config.eliteChance;
        float bossChance = config.bossChance;
        
        if (roll < bossChance) {
            return 2; // 首领
        } else if (roll < bossChance + eliteChance) {
            return 1; // 精英
        } else {
            return 0; // 普通
        }
    }
    
    /**
     * 根据等级生成稀有度
     * 高等级更容易出现高稀有度
     */
    private static int generateRarity(int level) {
        double roll = RANDOM.nextDouble();
        
        // 基础概率
        double commonChance = 0.70;   // 普通 70%
        double eliteChance = 0.25;    // 精英 25%
        double bossChance = 0.05;     // 首领 5%
        
        // 等级越高，高稀有度概率越大
        if (level >= 30) {
            commonChance = 0.50;
            eliteChance = 0.35;
            bossChance = 0.15;
        } else if (level >= 20) {
            commonChance = 0.60;
            eliteChance = 0.30;
            bossChance = 0.10;
        }
        
        if (roll < bossChance) {
            return 2; // 首领
        } else if (roll < bossChance + eliteChance) {
            return 1; // 精英
        } else {
            return 0; // 普通
        }
    }
}
