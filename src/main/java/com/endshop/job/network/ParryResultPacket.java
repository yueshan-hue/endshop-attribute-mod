package com.endshop.job.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 弹反结果数据包（服务端 -> 客户端）
 * 用于通知客户端弹反结果
 */
public class ParryResultPacket implements CustomPacketPayload {

    public static final ResourceLocation TYPE_ID = ResourceLocation.fromNamespaceAndPath("endshopattribute", "parry_result");

    public static final CustomPacketPayload.Type<ParryResultPacket> TYPE =
        new CustomPacketPayload.Type<>(TYPE_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ParryResultPacket> CODEC =
        StreamCodec.of(
            (buf, packet) -> {
                buf.writeBoolean(packet.success);
                buf.writeInt(packet.attackerId);
                buf.writeBoolean(packet.isPerfectParry);
                buf.writeInt(packet.counterWindowTicks);
            },
            (buf) -> new ParryResultPacket(
                buf.readBoolean(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readInt()
            )
        );

    private final boolean success;
    private final int attackerId;
    private final boolean isPerfectParry;
    private final int counterWindowTicks;

    public ParryResultPacket(boolean success, int attackerId, boolean isPerfectParry, int counterWindowTicks) {
        this.success = success;
        this.attackerId = attackerId;
        this.isPerfectParry = isPerfectParry;
        this.counterWindowTicks = counterWindowTicks;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getAttackerId() {
        return attackerId;
    }

    public boolean isPerfectParry() {
        return isPerfectParry;
    }

    public int getCounterWindowTicks() {
        return counterWindowTicks;
    }

    /**
     * 处理客户端收到弹反结果包
     */
    public static final IPayloadHandler<ParryResultPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player != null && !player.level().isClientSide()) {
                // 服务端收到（不应该发生，这是服务端->客户端的包）
                return;
            }
            // 客户端处理弹反结果（显示特效、音效、UI提示等）
            // 如果是完美弹反，可以触发特殊视觉效果
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
