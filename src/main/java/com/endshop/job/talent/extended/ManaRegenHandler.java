package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 魔力恢复事件处理器
 * 每tick自动恢复魔力
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ManaRegenHandler {
    
    /**
     * 玩家tick事件 - 恢复魔力
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        // 获取魔力数据并恢复
        ManaDataAttachment manaData = ManaDataAttachment.get(player);
        manaData.tickRegen();
    }
}
