package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.ai.goal.ArrogantNeutralMobGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 中立生物高傲行为事件处理器 - 为高等级中立生物添加攻击低等级玩家的AI
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class NeutralMobArroganceHandler {
    
    /**
     * 实体加入世界事件 - 为高等级中立生物添加高傲AI
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            // 只处理CREATURE类别的生物(牛、羊、猪等中立生物)
            if (mob.getType().getCategory() != MobCategory.CREATURE) {
                return;
            }
            
            // 检查是否已经添加过此目标
            boolean hasArrogantGoal = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof ArrogantNeutralMobGoal);
            
            if (!hasArrogantGoal) {
                // 获取生物等级
                var enemyData = com.endshop.job.data.EnemyDataAttachment.get(mob);
                int mobLevel = enemyData.getLevel();
                
                // 只有等级>=10的中立生物才会有高傲行为
                if (mobLevel >= 10) {
                    // 等级差阈值: 生物等级越高,越容易攻击低等级玩家
                    // 例如: 20级生物会攻击等级差>=5的玩家
                    int levelThreshold = Math.max(3, mobLevel / 4);
                    
                    // 添加高傲中立生物目标
                    // 优先级设为2,高于普通逃跑行为
                    mob.goalSelector.addGoal(2, new ArrogantNeutralMobGoal(
                        mob,
                        16.0,           // 搜索半径：16格
                        levelThreshold  // 等级差阈值
                    ));
                    
                    EndshopJob.LOGGER.debug("[高傲中立] {} (等级 {}) 获得了高傲行为,等级差阈值: {}", 
                        mob.getName().getString(),
                        mobLevel,
                        levelThreshold);
                }
            }
        }
    }
}
