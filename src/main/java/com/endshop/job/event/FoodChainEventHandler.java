package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.ai.goal.FoodChainPredationGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 食物链系统事件处理器 - 为敌对生物添加捕食AI
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class FoodChainEventHandler {
    
    /**
     * 实体加入世界事件 - 为敌对生物添加捕食目标
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            // 只处理敌对生物（怪物类别）
            if (mob.getType().getCategory() != MobCategory.MONSTER) {
                return;
            }
            
            // 检查是否已经添加过此目标（避免重复添加）
            // 通过检查goalSelector中是否已有FoodChainPredationGoal来判断
            boolean hasFoodChainGoal = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof FoodChainPredationGoal);
            
            if (!hasFoodChainGoal) {
                // 添加食物链捕食目标
                // 优先级设为3，低于攻击玩家的目标，但高于普通巡逻
                mob.goalSelector.addGoal(3, new FoodChainPredationGoal(
                    mob,
                    16.0,   // 搜索半径：16格
                    0.8     // 移动速度：80%
                ));
                
                EndshopJob.LOGGER.debug("[食物链] 为 {} 添加了捕食AI", 
                    mob.getType().getDescriptionId());
            }
        }
    }
}
