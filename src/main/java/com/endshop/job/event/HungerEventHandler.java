package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.ai.goal.HungerPredationGoal;
import com.endshop.job.data.HungerDataAttachment;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 饥饿系统事件处理器 - 为僵尸、骷髅、猪灵添加饥饿机制
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class HungerEventHandler {
    
    /**
     * 实体加入世界事件 - 为特定生物添加饥饿AI
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            String entityId = mob.getType().getDescriptionId();
            
            // 只为僵尸、骷髅、僵尸猪灵添加饥饿系统
            if (!isHungerMob(entityId)) {
                return;
            }
            
            // 检查是否已经添加过此目标
            boolean hasHungerGoal = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof HungerPredationGoal);
            
            if (!hasHungerGoal) {
                // 添加饥饿捕食目标(优先级设为2,高于普通攻击)
                mob.goalSelector.addGoal(2, new HungerPredationGoal(
                    mob,
                    20.0,   // 搜索半径：20格
                    1.0     // 移动速度：100%(饥饿时更疯狂)
                ));
                
                EndshopJob.LOGGER.debug("[饥饿系统] 为 {} 添加了饥饿AI", entityId);
            }
        }
    }
    
    /**
     * 实体Tick事件 - 更新饱食度
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (event.getEntity() instanceof Mob mob) {
    //         String entityId = mob.getType().getDescriptionId();
    //         
    //         // 只处理有饥饿系统的生物
    //         if (!isHungerMob(entityId)) {
    //             return;
    //         }
    //         
    //         // 只在服务端更新
    //         if (!mob.level().isClientSide) {
    //             HungerDataAttachment hungerData = HungerDataAttachment.get(mob);
    //             hungerData.tick();
    //             
    //             // 调试日志：每20秒输出一次饱食度
    //             if (mob.tickCount % 400 == 0) {
    //                 EndshopJob.LOGGER.debug("[饥饿系统] {} 当前饱食度: {}/{}", 
    //                     mob.getName().getString(),
    //                     hungerData.getSaturation(),
    //                     hungerData.getMaxSaturation());
    //             }
    //         }
    //     }
    // }
    
    /**
     * 判断是否为需要饥饿系统的生物
     */
    private static boolean isHungerMob(String entityId) {
        return entityId.equals("entity.minecraft.zombie") ||
               entityId.equals("entity.minecraft.skeleton") ||
               entityId.equals("entity.minecraft.zombified_piglin");
    }
}
