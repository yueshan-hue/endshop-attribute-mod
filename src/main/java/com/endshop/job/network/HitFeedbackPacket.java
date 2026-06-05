package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 命中反馈数据包（服务端 -> 客户端）
 */
public class HitFeedbackPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<HitFeedbackPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "hit_feedback"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HitFeedbackPacket> CODEC = StreamCodec.of(
        (buf, pkt) -> {
            buf.writeVarInt(pkt.entityId);
            buf.writeFloat(pkt.damage);
            buf.writeBoolean(pkt.isCrit);
            buf.writeBoolean(pkt.isBlocked);
            buf.writeBoolean(pkt.isParried);
            buf.writeFloat(pkt.sourceX);
            buf.writeFloat(pkt.sourceY);
            buf.writeFloat(pkt.sourceZ);
        },
        (buf) -> new HitFeedbackPacket(
            buf.readVarInt(),
            buf.readFloat(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat()
        )
    );

    private int entityId;
    private float damage;
    private boolean isCrit;
    private boolean isBlocked;
    private boolean isParried;
    private float sourceX;
    private float sourceY;
    private float sourceZ;

    public HitFeedbackPacket() {}

    public HitFeedbackPacket(int entityId, float damage, boolean isCrit, boolean isBlocked,
                            boolean isParried, float sourceX, float sourceY, float sourceZ) {
        this.entityId = entityId;
        this.damage = damage;
        this.isCrit = isCrit;
        this.isBlocked = isBlocked;
        this.isParried = isParried;
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.sourceZ = sourceZ;
    }

    public int entityId() { return entityId; }
    public float damage() { return damage; }
    public boolean isCrit() { return isCrit; }
    public boolean isBlocked() { return isBlocked; }
    public boolean isParried() { return isParried; }
    public float sourceX() { return sourceX; }
    public float sourceY() { return sourceY; }
    public float sourceZ() { return sourceZ; }

    private static HitFeedbackPacket lastFeedback;

    public static HitFeedbackPacket getLastFeedback() { return lastFeedback; }
    public static void clearFeedback() { lastFeedback = null; }

    public static final IPayloadHandler<HitFeedbackPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            lastFeedback = packet;
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
