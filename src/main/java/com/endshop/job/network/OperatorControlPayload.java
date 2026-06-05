package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.operator.OperatorControlHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 干员控制命令包 - 客户端 → 服务端
 */
public record OperatorControlPayload(String operatorId, String command) implements CustomPacketPayload {

    public static final Type<OperatorControlPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "operator_control")
    );

    public static final StreamCodec<FriendlyByteBuf, OperatorControlPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.operatorId(), 64);
                buf.writeUtf(payload.command(), 32);
            },
            buf -> new OperatorControlPayload(buf.readUtf(64), buf.readUtf(32))
    );

    /**
     * 发送控制命令到服务端
     */
    public static void send(String operatorId, String command) {
        PacketDistributor.sendToServer(new OperatorControlPayload(operatorId, command));
    }

    /**
     * 服务端处理逻辑
     */
    public static void handle(OperatorControlPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;

            try {
                // 查找干员实体
                EndshopEntity operatorEntity = findOperatorEntity(player, payload.operatorId());
                if (operatorEntity == null) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "§c未找到干员实体：" + payload.operatorId()));
                    return;
                }

                // 执行控制命令
                switch (payload.command()) {
                    case "switch_view" -> OperatorControlHandler.enterControl(player, operatorEntity);
                    case "exit_view" -> OperatorControlHandler.exitControl(player);
                    case "teleport_to_player" -> {
                        // 传送到玩家身边
                        Vec3 playerPos = player.position();
                        Vec3 targetPos = playerPos.add(player.getLookAngle().scale(2));
                        operatorEntity.teleportTo(targetPos.x, targetPos.y, targetPos.z);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§a已将干员传送到身边"));
                    }
                    case "follow" -> {
                        // 设置跟随模式
                        operatorEntity.setFollowTarget(player);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§a干员现在开始跟随你"));
                    }
                    case "standby" -> {
                        // 设置待机模式
                        operatorEntity.clearFollowTarget();
                        operatorEntity.getNavigation().stop();
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§a干员进入待机状态"));
                    }
                    case "dismiss" -> {
                        // 干员退场 - 移除实体
                        operatorEntity.discard();
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§a干员已退场"));
                    }
                    default -> {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "§c未知的控制命令：" + payload.command()));
                    }
                }

            } catch (Exception e) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§c控制干员失败：" + e.getMessage()));
                EndshopJob.LOGGER.error("控制干员失败", e);
            }
        });
    }

    /**
     * 查找指定干员ID的实体
     */
    private static EndshopEntity findOperatorEntity(ServerPlayer player, String operatorId) {
        // 在玩家周围的实体中查找
        var level = player.level();
        var nearbyEntities = level.getEntitiesOfClass(EndshopEntity.class, 
                player.getBoundingBox().inflate(100));
        
        for (Entity entity : nearbyEntities) {
            if (entity instanceof EndshopEntity endshopEntity) {
                String entityTypeId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getKey(entity.getType()).getPath();
                if (entityTypeId.equals(operatorId)) {
                    return endshopEntity;
                }
            }
        }
        
        return null;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
