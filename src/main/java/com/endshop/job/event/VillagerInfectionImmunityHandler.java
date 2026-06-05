package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.VillagerDataAttachment;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;

/**
 * 村民感染免疫事件处理器 - 高等级村民不会被僵尸感染
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class VillagerInfectionImmunityHandler {
    
    // 免疫感染的最低等级阈值
    private static final int IMMUNITY_LEVEL_THRESHOLD = 20;
    
    /**
     * 实体转换前事件 - 拦截村民到僵尸村民的转换
     */
    @SubscribeEvent
    public static void onLivingConvertPre(LivingConversionEvent.Pre event) {
        // 检查是否是村民转换为僵尸村民
        if (event.getEntity() instanceof Villager villager) {
            // 使用getDescriptionId直接获取结果实体的类型ID
            String entityDescriptionId = event.getOutcome().getDescriptionId();
            
            if (entityDescriptionId.equals("entity.minecraft.zombie_villager")) {
                // 获取村民等级
                var villagerData = VillagerDataAttachment.get(villager);
                int villagerLevel = villagerData.getLevel();
                
                // 如果等级达到免疫阈值,阻止转换
                if (villagerLevel >= IMMUNITY_LEVEL_THRESHOLD) {
                    event.setCanceled(true);
                    
                    EndshopJob.LOGGER.debug("[村民感染免疫] {} (等级 {}) 免疫了僵尸感染!", 
                        villager.getName().getString(),
                        villagerLevel);
                    
                    // 发送提示消息给附近的玩家
                    notifyNearbyPlayers(villager, villagerLevel);
                }
            }
        }
    }
    
    /**
     * 通知附近的玩家
     */
    private static void notifyNearbyPlayers(Villager villager, int level) {
        var level_obj = villager.level();
        
        // 查找周围的玩家
        var nearbyPlayers = level_obj.getEntitiesOfClass(
            net.minecraft.world.entity.player.Player.class,
            villager.getBoundingBox().inflate(32.0)
        );
        
        for (var player : nearbyPlayers) {
            if (!player.isCreative() && !player.isSpectator()) {
                player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                        "§e✨ " + villager.getName().getString() + 
                        " §f(等级 §b" + level + "§f) §e抵抗了僵尸的感染!"
                    )
                );
            }
        }
    }
}
