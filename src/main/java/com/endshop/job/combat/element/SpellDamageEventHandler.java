package com.endshop.job.combat.element;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 法术伤害事件监听器
 * 每tick更新法术伤害暂存管理器
 * 
 * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，此类暂时禁用
 */
// @EventBusSubscriber(modid = EndshopJob.MODID)
public class SpellDamageEventHandler {
    
    /**
     * 实体tick事件，处理待处理的法术伤害
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (event.getEntity() instanceof LivingEntity livingEntity) {
    //         // 更新法术伤害暂存管理器
    //         SpellDamageManager.getInstance().tick(livingEntity);
    //         
    //         // 更新元素反应附着状态
    //         ElementReactionRegistry.getInstance().tick(livingEntity);
    //     }
    // }
}
