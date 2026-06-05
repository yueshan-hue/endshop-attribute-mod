package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.CombatDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 战斗系统 Tick：驱动攻击状态/远程冷却递减。
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public final class CombatTickEventHandler {

    private CombatTickEventHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }
        CombatDataAttachment.get(livingEntity).tick(livingEntity);
    }
}
