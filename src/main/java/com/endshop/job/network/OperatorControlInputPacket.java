package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.operator.OperatorControlHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 干员操控移动输入（客户端 → 服务端）
 */
public record OperatorControlInputPacket(
    float forward,
    float strafe,
    boolean jump,
    float yRot,
    float xRot
) implements CustomPacketPayload {

    public static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "operator_control_input");

    public static final Type<OperatorControlInputPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, OperatorControlInputPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            OperatorControlInputPacket::forward,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            OperatorControlInputPacket::strafe,
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            OperatorControlInputPacket::jump,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            OperatorControlInputPacket::yRot,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            OperatorControlInputPacket::xRot,
            OperatorControlInputPacket::new
        );

    public static final IPayloadHandler<OperatorControlInputPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                OperatorControlHandler.applyClientInput(
                    serverPlayer,
                    packet.forward(),
                    packet.strafe(),
                    packet.jump(),
                    packet.yRot(),
                    packet.xRot()
                );
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
