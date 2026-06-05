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
 * G 键干员视角切换（客户端 → 服务端）
 */
public record OperatorViewTogglePacket() implements CustomPacketPayload {

    public static final Type<OperatorViewTogglePacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "operator_view_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OperatorViewTogglePacket> CODEC =
        StreamCodec.unit(new OperatorViewTogglePacket());

    public static final IPayloadHandler<OperatorViewTogglePacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                OperatorControlHandler.toggleControl(player);
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
