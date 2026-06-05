package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.EnemyAbilityData;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 敌人能力Tick事件处理器 - 每tick更新敌人的特殊能力
 * 
 * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，此类暂时禁用
 */
// @EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemyAbilityTickHandler {
    
    /**
     * 实体Tick事件
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
    //         return;
    //     }
    //     
    //     // 只在服务端处理
    //     if (livingEntity.level().isClientSide) {
    //         return;
    //     }
    //     
    //     // 获取能力数据
    //     EnemyAbilityData abilityData = EnemyAbilityData.get(livingEntity);
    //     
    //     // 如果有能力，执行tick更新
    //     if (!abilityData.getAbilities().isEmpty()) {
    //         abilityData.tick(livingEntity);
    //     }
    // }
}
