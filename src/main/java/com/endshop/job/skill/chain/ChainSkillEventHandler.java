package com.endshop.job.skill.chain;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 连携技事件处理器 - 检测连携技触发条件并执行
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ChainSkillEventHandler {
    
    /**
     * 监听伤害事件，尝试触发连携技
     */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        var source = event.getSource();
        if (source == null) return;
        
        var entityAttacker = source.getEntity();
        if (!(entityAttacker instanceof Player player)) return;
        
        // 尝试触发所有可用的连携技
        int triggeredCount = ChainSkillRegistry.getInstance().tryTriggerChainSkills(player, target);
        
        if (triggeredCount > 0) {
            EndshopJob.LOGGER.debug("[连携技] 玩家 {} 触发了 {} 个连携技", 
                    player.getName().getString(), triggeredCount);
        }
    }
    
    /**
     * 监听玩家tick事件，更新连携技冷却
     */
    @SubscribeEvent
    public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) return;
        
        // 更新所有连携技的冷却
        ChainSkillRegistry.getInstance().tickAll();
    }
}
