package com.endshop.job.combat.foodchain;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 食物链系统 - 管理生物之间的捕食关系和经验值获取
 */
public class FoodChainManager {
    
    // 每个实体的经验值数据（按UUID）
    private static final Map<UUID, EntityExpData> expDataMap = new HashMap<>();
    
    /**
     * 实体经验值数据结构
     */
    public static class EntityExpData {
        public int currentExp;      // 当前经验值
        public int maxExp;          // 升级到下一级所需经验值
        public int level;           // 当前等级
        
        public EntityExpData(int level) {
            this.level = level;
            this.currentExp = 0;
            this.maxExp = calculateMaxExp(level);
        }
        
        /**
         * 计算升级到下一级所需经验值
         * 公式：基础50 + 等级 * 25
         */
        private int calculateMaxExp(int currentLevel) {
            return 50 + currentLevel * 25;
        }
    }
    
    /**
     * 获取或创建实体的经验值数据
     */
    public static EntityExpData getExpData(LivingEntity entity) {
        UUID uuid = entity.getUUID();
        return expDataMap.computeIfAbsent(uuid, k -> {
            EnemyDataAttachment enemyData = EnemyDataAttachment.get(entity);
            return new EntityExpData(enemyData.getLevel());
        });
    }
    
    /**
     * 检查是否应该触发食物链攻击
     * @param predator 捕食者（敌对生物）
     * @param prey 猎物（中立/被动生物）
     * @return 是否应该攻击
     */
    public static boolean shouldAttack(LivingEntity predator, LivingEntity prey) {
        // 只有敌对生物才会主动捕食
        if (predator.getType().getCategory() != MobCategory.MONSTER) {
            return false;
        }
        
        // 猎物必须是中立或被动生物
        MobCategory preyCategory = prey.getType().getCategory();
        if (preyCategory != MobCategory.CREATURE && 
            preyCategory != MobCategory.AMBIENT &&
            preyCategory != MobCategory.WATER_CREATURE) {
            return false;
        }
        
        // 获取双方的等级
        EnemyDataAttachment predatorData = EnemyDataAttachment.get(predator);
        EnemyDataAttachment preyData = EnemyDataAttachment.get(prey);
        
        int predatorLevel = predatorData.getLevel();
        int preyLevel = preyData.getLevel();
        
        // 规则：低等级敌对生物会攻击高等级中立生物
        // 等级差越大，攻击欲望越强
        // 至少要有5级差距才触发
        int levelDiff = preyLevel - predatorLevel;
        
        return levelDiff >= 5;
    }
    
    /**
     * 处理击杀事件，给予经验值
     * @param killer 击杀者
     * @param victim 被击杀者
     */
    public static void onKill(LivingEntity killer, LivingEntity victim) {
        // 只有敌对生物才能获得经验值
        if (killer.getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        
        EnemyDataAttachment killerData = EnemyDataAttachment.get(killer);
        EntityExpData expData = getExpData(killer);
        
        // 计算获得的经验值（基于受害者等级）
        EnemyDataAttachment victimData = EnemyDataAttachment.get(victim);
        int victimLevel = victimData.getLevel();
        
        // 经验值公式：受害者等级 * 10 + 等级差奖励
        int levelDiff = victimLevel - killerData.getLevel();
        int expGain = victimLevel * 10;
        
        // 如果受害者等级更高，给予额外奖励
        if (levelDiff > 0) {
            expGain += levelDiff * 5;
        }
        
        // 增加经验值
        addExp(killer, expGain);
        
        // 如果等级差超过10，触发装备强化
        if (levelDiff > 10) {
            killerData.onKillHighLevelTarget(killer, victimLevel);
        }
        
        EndshopJob.LOGGER.debug("[食物链] {} 击杀了 {}, 获得 {} 点经验值", 
            killer.getName().getString(),
            victim.getName().getString(),
            expGain);
    }
    
    /**
     * 为实体增加经验值
     */
    public static void addExp(LivingEntity entity, int amount) {
        EntityExpData expData = getExpData(entity);
        expData.currentExp += amount;
        
        // 检查是否可以升级
        while (expData.currentExp >= expData.maxExp) {
            levelUp(entity, expData);
        }
    }
    
    /**
     * 实体升级
     */
    private static void levelUp(LivingEntity entity, EntityExpData expData) {
        // 扣除已使用的经验值
        expData.currentExp -= expData.maxExp;
        
        // 提升等级
        expData.level++;
        
        // 更新最大经验值需求
        expData.maxExp = expData.calculateMaxExp(expData.level);
        
        // 更新敌人数据附件的等级
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(entity);
        enemyData.setLevel(expData.level);
        
        // 升级时获得装备和词缀
        enemyData.onLevelUp(entity);
        
        EndshopJob.LOGGER.debug("[食物链升级] {} 升级到 {} 级！", 
            entity.getName().getString(),
            expData.level);
    }
    
    /**
     * 查找附近可捕食的猎物
     * @param predator 捕食者
     * @param searchRadius 搜索半径
     * @return 最近的猎物，如果没有则返回null
     */
    public static LivingEntity findPrey(LivingEntity predator, double searchRadius) {
        var level = predator.level();
        if (level == null) return null;
        
        LivingEntity nearestPrey = null;
        double minDistance = Double.MAX_VALUE;
        
        // 搜索范围内的所有生物
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, 
                predator.getBoundingBox().inflate(searchRadius))) {
            
            if (entity == predator || !entity.isAlive()) {
                continue;
            }
            
            // 检查是否符合捕食条件
            if (shouldAttack(predator, entity)) {
                double distance = predator.distanceToSqr(entity);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearestPrey = entity;
                }
            }
        }
        
        return nearestPrey;
    }
    
    /**
     * 清理已死亡实体的经验值数据
     */
    public static void cleanupDeadEntity(UUID entityUUID) {
        expDataMap.remove(entityUUID);
    }
}
