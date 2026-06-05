package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.OperatorControlClientState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 干员接管状态同步（服务端 -> 客户端）
 */
public record OperatorControlSyncPacket(
    boolean controlling,
    int controlledEntityId,
    String operatorId,
    String delegatedTask,
    BlockPos workAnchor
) implements CustomPacketPayload {

    public static final Type<OperatorControlSyncPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "operator_control_sync"));

    public static OperatorControlSyncPacket create(
        boolean controlling,
        int controlledEntityId,
        String operatorId,
        String delegatedTask,
        long workAnchorLong
    ) {
        return new OperatorControlSyncPacket(
            controlling, controlledEntityId, operatorId, delegatedTask, BlockPos.of(workAnchorLong)
        );
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, OperatorControlSyncPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            OperatorControlSyncPacket::controlling,
            net.minecraft.network.codec.ByteBufCodecs.INT,
            OperatorControlSyncPacket::controlledEntityId,
            net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8,
            OperatorControlSyncPacket::operatorId,
            net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8,
            OperatorControlSyncPacket::delegatedTask,
            net.minecraft.network.codec.ByteBufCodecs.VAR_LONG,
            packet -> packet.workAnchor().asLong(),
            OperatorControlSyncPacket::create
        );

    public static final IPayloadHandler<OperatorControlSyncPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> OperatorControlClientState.update(
            packet.controlling(), packet.controlledEntityId(), packet.operatorId(),
            packet.delegatedTask(), packet.workAnchor()));
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
