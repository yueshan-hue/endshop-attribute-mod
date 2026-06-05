package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 天理合真：外观跟随干员；变身阶段结束后同步客户端。
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ZhuangFangyiUltimateEventHandler {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }

        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        if (!data.isUltimateActive()) {
            return;
        }

        EndshopEntity operator = data.getSummonedOperator(player);
        if (operator == null || !operator.isAlive()) {
            data.deactivateUltimate(player);
            return;
        }

        Entity visual = data.getTransformedVisual(player);
        if (visual == null || !visual.isAlive()) {
            data.deactivateUltimate(player);
            return;
        }

        boolean wasTransforming = data.isTransforming();
        syncVisualToOperator(operator, visual);
        data.tick(player);

        if (wasTransforming && !data.isTransforming() && player instanceof ServerPlayer serverPlayer) {
            data.syncToClient(serverPlayer);
            serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§a天理合真就绪 §7| §fWASD§7 移动 §f左键§7 疾电法五段 §7小键盘战技/连携"));
        }
    }

    private static void syncVisualToOperator(EndshopEntity operator, Entity visual) {
        visual.teleportTo(operator.getX(), operator.getY(), operator.getZ());
        visual.setYRot(operator.getYRot());
        visual.setXRot(operator.getXRot());
        if (visual instanceof LivingEntity living) {
            living.setYHeadRot(operator.getYHeadRot());
            living.yBodyRot = operator.yBodyRot;
            living.yBodyRotO = operator.yBodyRotO;
        }
        visual.yRotO = operator.yRotO;
        visual.xRotO = operator.xRotO;
        visual.setDeltaMovement(operator.getDeltaMovement());
        if (visual instanceof ZhuangFangyiTransformedEntity transformed) {
            transformed.setNoAi(true);
        }
    }
}
