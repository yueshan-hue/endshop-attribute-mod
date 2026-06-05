package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.ZhuangFangyiUltimateClientState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 天理合真状态同步（服务端 → 客户端）
 */
public record TianliHezhenSyncPacket(
    boolean active,
    int operatorEntityId,
    int visualEntityId,
    boolean transforming
) implements CustomPacketPayload {

    public static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "tianli_hezhen_sync");

    public static final Type<TianliHezhenSyncPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, TianliHezhenSyncPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            TianliHezhenSyncPacket::active,
            net.minecraft.network.codec.ByteBufCodecs.INT,
            TianliHezhenSyncPacket::operatorEntityId,
            net.minecraft.network.codec.ByteBufCodecs.INT,
            TianliHezhenSyncPacket::visualEntityId,
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            TianliHezhenSyncPacket::transforming,
            TianliHezhenSyncPacket::new
        );

    public static final IPayloadHandler<TianliHezhenSyncPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            if (packet.active()) {
                ZhuangFangyiUltimateClientState.update(
                    true, packet.operatorEntityId(), packet.visualEntityId(), packet.transforming());
            } else {
                ZhuangFangyiUltimateClientState.clear();
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
