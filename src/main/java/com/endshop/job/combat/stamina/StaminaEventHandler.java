package com.endshop.job.combat.stamina;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.dodge.PerfectDodgeDetector;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 体力与能量恢复事件处理器
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class StaminaEventHandler {
    
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        // 更新体力恢复
        StaminaDataAttachment staminaData = StaminaDataAttachment.get(player);
        if (staminaData != null) {
            staminaData.tick();
        }
        
        // 更新技能能量恢复
        com.endshop.job.combat.energy.SkillEnergyDataAttachment energyData = 
            com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(player);
        if (energyData != null) {
            energyData.tick();
        }
        
        // 更新极限闪避检测器
        int currentTick = (int) player.level().getGameTime();
        PerfectDodgeDetector.getInstance().tick(currentTick);
    }
}
