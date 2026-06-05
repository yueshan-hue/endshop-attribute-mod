package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 敌人蓄力事件处理器
 * 检测敌人蓄力状态，允许技能伤害打断
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemyChargeEventHandler {
    
    /**
     * 监听伤害事件，尝试打断敌人蓄力
     */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        
        // 只处理怪物实体
        if (!(target instanceof Mob)) {
            return;
        }
        
        // 获取实体的蓄力系统（假设存储在自定义数据中）
        EnemyChargeSystem chargeSystem = getChargeSystem(target);
        if (chargeSystem == null || !chargeSystem.isCharging()) {
            return;
        }
        
        // 尝试打断蓄力
        float damage = event.getNewDamage();
        var source = event.getSource();
        LivingEntity attacker = null;
        
        if (source != null && source.getEntity() instanceof LivingEntity) {
            attacker = (LivingEntity) source.getEntity();
        }
        
        if (chargeSystem.tryInterrupt(damage, attacker)) {
            EndshopJob.LOGGER.debug("[蓄力打断] 敌人 {} 的蓄力被 {} 打断了", 
                    target.getName().getString(), 
                    attacker != null ? attacker.getName().getString() : "未知");
        }
    }
    
    /**
     * 监听实体tick事件，更新蓄力状态
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(net.neoforged.neoforge.event.tick.EntityTickEvent event) {
    //     if (event.getEntity().level().isClientSide()) {
    //         return;
    //     }
    //     
    //     if (!(event.getEntity() instanceof Mob mob)) {
    //         return;
    //     }
    //     
    //     EnemyChargeSystem chargeSystem = getChargeSystem(mob);
    //     
    //     if (chargeSystem != null && chargeSystem.isCharging()) {
    //         chargeSystem.tick(mob);
    //     }
    // }
    
    /**
     * 获取实体的蓄力系统
     * 实际项目中应该从实体的自定义数据或Attachment中获取
     */
    private static EnemyChargeSystem getChargeSystem(LivingEntity entity) {
        // 简化实现：从实体的NBT或Attachment中获取
        // 实际项目中应该使用NeoForge的Attachment系统
        return null; // 暂时返回null，需要实际实现数据存储
    }
    
    /**
     * 为实体设置蓄力系统
     * 实际项目中应该使用Attachment系统
     */
    public static void setChargeSystem(LivingEntity entity, EnemyChargeSystem chargeSystem) {
        // 简化实现：将数据存储到实体的NBT或Attachment中
        // 实际项目中应该使用NeoForge的Attachment系统
    }
}
