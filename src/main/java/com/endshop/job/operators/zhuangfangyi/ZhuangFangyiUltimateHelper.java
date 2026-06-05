package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.EndshopEntityTypes;
import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import com.endshop.job.network.TianliHezhenSyncPacket;
import com.endshop.job.operator.OperatorControlHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

/**
 * 庄方宜终结技「万钧风雷」：召唤干员原地天理合真变身并进入操控。
 */
public final class ZhuangFangyiUltimateHelper {

    private static final double SEARCH_RADIUS = 64.0;

    private ZhuangFangyiUltimateHelper() {}

    /**
     * @return 是否成功开启天理合真
     */
    public static boolean beginTianliHezhen(ServerPlayer player) {
        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        if (data.isUltimateActive()) {
            EndshopEntity existing = data.getSummonedOperator(player);
            if (existing != null && existing.isAlive()) {
                ensurePlayerControllingSummoned(player, existing);
                data.syncToClient(player);
                return true;
            }
            data.deactivateUltimate(player);
        }

        EndshopEntity operator = findSummonedZhuangFangyi(player);
        if (operator == null) {
            player.sendSystemMessage(Component.literal(
                "§c请先召唤庄方宜（/管理员 召唤 庄方宜），并在附近释放终结技"));
            return false;
        }

        ZhuangFangyiTransformedEntity visual = new ZhuangFangyiTransformedEntity(
            EndshopEntityTypes.ZHUANG_FANGYI_TRANSFORMED.get(),
            player.level()
        );
        visual.setPos(operator.getX(), operator.getY(), operator.getZ());
        visual.setYRot(operator.getYRot());
        visual.setXRot(operator.getXRot());
        visual.setYHeadRot(operator.getYHeadRot());
        visual.beginTransformSequence();
        player.level().addFreshEntity(visual);

        operator.setTianliHezhenForm(true);
        operator.setInvisible(true);
        operator.setNoAi(true);

        data.activateTianliHezhen(operator.getId(), visual.getId());
        ensurePlayerControllingSummoned(player, operator);
        data.syncToClient(player);

        player.sendSystemMessage(Component.literal("§c§l✦ 万钧风雷！§r §7进入天理合真"));
        player.sendSystemMessage(Component.literal(
            "§7变身中… §e约2秒后可操控 §7| 持续 §f25§7 秒 §7| 疾电法五段普攻"));

        return true;
    }

    public static void beginTianliHezhen(Player player) {
        if (player instanceof ServerPlayer serverPlayer && !player.level().isClientSide) {
            beginTianliHezhen(serverPlayer);
        }
    }

    @Nullable
    public static EndshopEntity findSummonedZhuangFangyi(ServerPlayer player) {
        return player.level().getEntitiesOfClass(
                EndshopEntity.class,
                player.getBoundingBox().inflate(SEARCH_RADIUS),
                entity -> isPlayerSummonedZhuangFangyi(player, entity)
            )
            .stream()
            .min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)))
            .orElse(null);
    }

    private static boolean isPlayerSummonedZhuangFangyi(ServerPlayer player, EndshopEntity entity) {
        if (!entity.isAlive()) {
            return false;
        }
        if (entity.getOwner() != player) {
            return false;
        }
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        return ZhuangFangyiHelper.OPERATOR_ID.equals(path);
    }

    private static void ensurePlayerControllingSummoned(ServerPlayer player, EndshopEntity operator) {
        if (OperatorControlHandler.isControllingOperator(player)) {
            if (operator.getId() == OperatorControlHandler.getControlledOperator(player).getId()) {
                return;
            }
            OperatorControlHandler.exitControl(player);
        }
        OperatorControlHandler.enterControl(player, operator, false);
    }
}
