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
 * 客户端请求打开当前接管干员的背包
 */
public record OpenOperatorInventoryPacket() implements CustomPacketPayload {

    public static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "open_operator_inventory");

    public static final Type<OpenOperatorInventoryPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenOperatorInventoryPacket> CODEC =
        StreamCodec.unit(new OpenOperatorInventoryPacket());

    public static final IPayloadHandler<OpenOperatorInventoryPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                OperatorControlHandler.openOperatorInventory(player);
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
