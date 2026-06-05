package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.OperatorManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 干员死亡事件处理 - 当干员死亡时自动注销
 */
@EventBusSubscriber
public class OperatorDeathHandler {
    
    @SubscribeEvent
    public static void onOperatorDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof EndshopEntity operator) {
            var level = operator.level();
            if (level.isClientSide()) return; // 只在服务端处理
            
            // 获取干员类型
            String operatorId = operator.getType().getDescriptionId().replace("entity.endshopattribute.", "");
            
            // 注销干员（需要ServerLevel）
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                OperatorManager.unregisterOperator(serverLevel, operatorId);
            }
            
            EndshopJob.LOGGER.info("[干员死亡] 干员 {} 已死亡，已注销", operatorId);
        }
    }
}
