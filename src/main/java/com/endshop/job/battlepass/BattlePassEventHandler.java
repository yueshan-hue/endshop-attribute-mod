package com.endshop.job.battlepass;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 通行证事件处理器
 * 自动跟踪玩家行为并更新通行证任务进度
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class BattlePassEventHandler {
    
    private static final int DAILY_MISSION_CHECK_INTERVAL = 12000; // 10分钟检查一次
    
    /**
     * 玩家Tick事件 - 定期检查并生成每日任务
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        if (player.level().isClientSide) {
            return; // 只在服务端处理
        }
        
        // 每10分钟检查并生成每日任务
        if (player.tickCount % DAILY_MISSION_CHECK_INTERVAL == 0) {
            BattlePassManager.generateDailyMissions(player.getUUID());
        }
    }
    
    /**
     * 实体死亡事件 - 跟踪击杀任务
     */
    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event) {
        Entity source = event.getSource().getEntity();
        
        if (!(source instanceof Player player)) {
            return;
        }
        
        if (player.level().isClientSide) {
            return;
        }
        
        LivingEntity target = event.getEntity();
        
        // 更新击杀任务进度
        BattlePassManager.updateMissionProgress(player.getUUID(), "kill", 1);
        
        // 根据敌人类型给予额外经验
        int xpReward = calculateKillXP(target);
        if (xpReward > 0) {
            int levelGain = BattlePassManager.addPlayerXP(player.getUUID(), xpReward);
            
            if (levelGain > 0) {
                player.sendSystemMessage(
                    Component.literal("§a§l🎉 通行证等级提升! 当前等级: " + 
                        BattlePassAttachment.get(player).getCurrentLevel())
                );
            }
        }
    }
    
    /**
     * 物品拾取事件 - 跟踪收集任务
     */
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        Player player = event.getPlayer();
        
        if (player.level().isClientSide) {
            return;
        }
        
        // 更新收集任务进度
        BattlePassManager.updateMissionProgress(player.getUUID(), "collect", 1);
    }
    
    /**
     * 计算击杀获得的通行证经验
     */
    private static int calculateKillXP(LivingEntity target) {
        // 基础经验: 10 XP
        int baseXP = 10;
        
        // 根据敌人等级调整
        var enemyData = EnemyDataAttachment.get(target);
        int enemyLevel = enemyData.getLevel();
        
        if (enemyLevel > 0) {
            // 高等级敌人给予更多经验
            baseXP += enemyLevel * 2;
        }
        
        // Boss级别敌人额外奖励
        if (target.getMaxHealth() > 100) {
            baseXP *= 3;
        }
        
        return baseXP;
    }
}
