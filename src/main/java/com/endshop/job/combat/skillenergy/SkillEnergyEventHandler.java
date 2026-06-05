package com.endshop.job.combat.skillenergy;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.network.TacticalEnergySyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 技能能量恢复事件处理器
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class SkillEnergyEventHandler {
    
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        // 更新技能能量恢复
        SkillEnergyDataAttachment skillEnergyData = SkillEnergyDataAttachment.get(player);
        if (skillEnergyData != null) {
            skillEnergyData.tick();
            if (player instanceof ServerPlayer serverPlayer && player.tickCount % 10 == 0) {
                TacticalEnergySyncPacket.syncToPlayer(serverPlayer);
            }
        }
    }
}
