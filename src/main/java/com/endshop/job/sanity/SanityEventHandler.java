package com.endshop.job.sanity;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 理智值事件处理器
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class SanityEventHandler {
    
    /**
     * 玩家tick事件 - 更新理智值恢复
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) {
            return;
        }
        
        // 获取理智值系统并更新
        SanitySystem sanity = SanityDataAttachment.get(player);
        sanity.tick();
    }
}
