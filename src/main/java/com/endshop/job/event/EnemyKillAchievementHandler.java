package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.achievement.EnemyKillAchievement;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 敌人击杀成就事件处理器
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemyKillAchievementHandler {
    
    /**
     * 实体死亡事件
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof LivingEntity enemy)) {
            return;
        }
        
        // 获取攻击者（玩家）
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        
        // 获取敌人数据
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(enemy);
        
        // 只处理有数据的敌人
        if (enemyData.getLevel() <= 1 && enemyData.getRarity() == 0) {
            return;
        }
        
        int level = enemyData.getLevel();
        int rarity = enemyData.getRarity();
        
        // 记录击杀成就
        EnemyKillAchievement achievement = EnemyKillAchievement.get(player);
        achievement.recordKill(level, rarity);
        
        // 发送成就通知
        sendAchievementNotification(player, level, rarity);
    }
    
    /**
     * 发送成就通知
     */
    private static void sendAchievementNotification(Player player, int level, int rarity) {
        String rarityName = switch (rarity) {
            case 0 -> "普通";
            case 1 -> "精英";
            case 2 -> "首领";
            default -> "未知";
        };
        
        String color = switch (rarity) {
            case 0 -> "§7";
            case 1 -> "§a";
            case 2 -> "§c";
            default -> "§7";
        };
        
        // 只在击杀高等级或高稀有度敌人时显示通知
        if (level >= 20 || rarity >= 1) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                String.format("§6[成就] §f击杀了 %s%s Lv.%d §f敌人！", 
                    color, rarityName, level)
            ));
        }
    }
}
