package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.elite.EliteManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * 精英化请求包 - 客户端 → 服务端
 */
public record EliteOperatorPayload(String operatorId) implements CustomPacketPayload {

    public static final Type<EliteOperatorPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "elite_operator"));

    public static final StreamCodec<FriendlyByteBuf, EliteOperatorPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeUtf(payload.operatorId, 64),
                    buf -> new EliteOperatorPayload(buf.readUtf(64))
            );

    public static void handle(EliteOperatorPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player) {
                EliteManager.EliteResult result = EliteManager.tryElite(player, payload.operatorId);
                if (!result.success) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "§c[精英化失败] " + result.message));
                }
            }
        });
    }

    /** 从客户端发送精英化请求 */
    public static void send(String operatorId) {
        PacketDistributor.sendToServer(new EliteOperatorPayload(operatorId));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
