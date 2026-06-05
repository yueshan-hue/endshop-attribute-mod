package com.endshop.job.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 弱点暴露数据包（服务端 -> 客户端）
 * 用于通知客户端敌人弱点暴露状态
 */
public class WeakPointExposePacket implements CustomPacketPayload {

    public static final ResourceLocation TYPE_ID = ResourceLocation.fromNamespaceAndPath("endshopattribute", "weak_point_expose");

    public static final CustomPacketPayload.Type<WeakPointExposePacket> TYPE =
        new CustomPacketPayload.Type<>(TYPE_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, WeakPointExposePacket> CODEC =
        StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.entityId);
                buf.writeBoolean(packet.exposed);
                buf.writeInt(packet.duration);
            },
            (buf) -> new WeakPointExposePacket(
                buf.readInt(),
                buf.readBoolean(),
                buf.readInt()
            )
        );

    private final int entityId;
    private final boolean exposed;
    private final int duration;

    public WeakPointExposePacket(int entityId, boolean exposed, int duration) {
        this.entityId = entityId;
        this.exposed = exposed;
        this.duration = duration;
    }

    public int getEntityId() {
        return entityId;
    }

    public boolean isExposed() {
        return exposed;
    }

    public int getDuration() {
        return duration;
    }

    /**
     * 处理客户端收到弱点暴露包
     */
    public static final IPayloadHandler<WeakPointExposePacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player != null && !player.level().isClientSide()) {
                // 服务端收到（不应该发生，这是服务端->客户端的包）
                return;
            }
            // 客户端处理弱点暴露效果（视觉特效显示等）
            // 可以在此触发粒子效果或UI显示
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
