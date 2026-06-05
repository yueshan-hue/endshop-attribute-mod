package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 天赋Tick事件处理器
 * 处理需要每tick更新的天赋效果（如护盾持续时间）
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class TalentTickEventHandler {
    
    /**
     * 玩家Tick事件 - 更新护盾状态
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;  // 只在服务器端处理
        
        // 更新护盾状态
        CombatTalentHandler.updateShields(player);
        
        // 更新不死重生状态
        ImmortalTalentHandler.updateRebirthState(player);
    }
}
