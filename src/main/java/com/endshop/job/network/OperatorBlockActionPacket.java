package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.operator.OperatorControlHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 干员接管时服务端执行挖/放方块（客户端原版 gameMode 在附身状态下可能失效时的兜底）。
 */
public record OperatorBlockActionPacket(
    byte action,
    BlockPos pos,
    Direction direction
) implements CustomPacketPayload {

    public static final byte START_DESTROY = 0;
    public static final byte ABORT_DESTROY = 1;
    public static final byte STOP_DESTROY = 2;

    public static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "operator_block_action");

    public static final Type<OperatorBlockActionPacket> TYPE = new Type<>(ID);

    public static OperatorBlockActionPacket startDestroy(BlockPos pos, Direction direction) {
        return new OperatorBlockActionPacket(START_DESTROY, pos, direction);
    }

    public static OperatorBlockActionPacket abortDestroy() {
        return new OperatorBlockActionPacket(ABORT_DESTROY, BlockPos.ZERO, Direction.UP);
    }

    public static OperatorBlockActionPacket stopDestroy() {
        return new OperatorBlockActionPacket(STOP_DESTROY, BlockPos.ZERO, Direction.UP);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, OperatorBlockActionPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.BYTE,
            OperatorBlockActionPacket::action,
            BlockPos.STREAM_CODEC,
            OperatorBlockActionPacket::pos,
            Direction.STREAM_CODEC,
            OperatorBlockActionPacket::direction,
            OperatorBlockActionPacket::new
        );

    public static final IPayloadHandler<OperatorBlockActionPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!OperatorControlHandler.isControllingOperator(player)) {
                return;
            }
            ServerboundPlayerActionPacket.Action vanillaAction = switch (packet.action()) {
                case START_DESTROY -> ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK;
                case ABORT_DESTROY -> ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK;
                case STOP_DESTROY -> ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK;
                default -> null;
            };
            if (vanillaAction == null) {
                return;
            }
            player.gameMode.handleBlockBreakAction(
                packet.pos(),
                vanillaAction,
                packet.direction(),
                player.level().getMaxBuildHeight(),
                -1
            );
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
