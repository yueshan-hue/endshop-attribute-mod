package com.endshop.job.network;

import com.endshop.job.combat.execution.ExecutionEventHandler;
import com.endshop.job.data.CombatDataAttachment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 终结技请求数据包（客户端 -> 服务端）
 * 客户端请求对目标执行终结技
 */
public class ExecutionPacket implements CustomPacketPayload {

    public static final ResourceLocation TYPE_ID = ResourceLocation.fromNamespaceAndPath("endshopattribute", "execution");

    public static final CustomPacketPayload.Type<ExecutionPacket> TYPE =
        new CustomPacketPayload.Type<>(TYPE_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ExecutionPacket> CODEC =
        StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.targetId);
            },
            (buf) -> new ExecutionPacket(buf.readInt())
        );

    private final int targetId;

    public ExecutionPacket(int targetId) {
        this.targetId = targetId;
    }

    public int getTargetId() {
        return targetId;
    }

    /**
     * 处理客户端终结技请求
     */
    public static final IPayloadHandler<ExecutionPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }

            // 获取战斗数据
            CombatDataAttachment combatData = CombatDataAttachment.get(player);
            if (combatData == null) {
                return;
            }

            // 检查终结技条件并执行
            ExecutionEventHandler.tryExecute(player, packet.getTargetId(), combatData);
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
