package com.endshop.job.network;

import com.endshop.job.client.OperatorControlClientEvents;
import com.endshop.job.client.OperatorControlClientState;
import com.endshop.job.EndshopJob;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 视角切换：接管后镜头绑定干员实体，WASD 仍由本地玩家采集。
 */
public class CameraSwitchPacket implements CustomPacketPayload {

    public static final ResourceLocation CAMERA_SWITCH_PACKET_ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "camera_switch_packet");

    public static final Type<CameraSwitchPacket> TYPE = new Type<>(CAMERA_SWITCH_PACKET_ID);

    private final boolean switchToOperator;
    private final int operatorEntityId;
    private final boolean attachCamera;

    public CameraSwitchPacket(boolean switchToOperator, int operatorEntityId) {
        this(switchToOperator, operatorEntityId, true);
    }

    public CameraSwitchPacket(boolean switchToOperator, int operatorEntityId, boolean attachCamera) {
        this.switchToOperator = switchToOperator;
        this.operatorEntityId = operatorEntityId;
        this.attachCamera = attachCamera;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, CameraSwitchPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            CameraSwitchPacket::isSwitchToOperator,
            net.minecraft.network.codec.ByteBufCodecs.INT,
            CameraSwitchPacket::getOperatorEntityId,
            net.minecraft.network.codec.ByteBufCodecs.BOOL,
            CameraSwitchPacket::isAttachCamera,
            CameraSwitchPacket::new
        );

    public boolean isSwitchToOperator() {
        return switchToOperator;
    }

    public int getOperatorEntityId() {
        return operatorEntityId;
    }

    public boolean isAttachCamera() {
        return attachCamera;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static final IPayloadHandler<CameraSwitchPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            var minecraft = net.minecraft.client.Minecraft.getInstance();
            var player = minecraft.player;

            if (player == null) {
                EndshopJob.LOGGER.warn("[CameraSwitchPacket] 玩家为空");
                return;
            }

            if (packet.isSwitchToOperator()) {
                int entityId = packet.getOperatorEntityId();
                var entity = player.level().getEntity(entityId);

                if (entity != null) {
                    OperatorControlClientEvents.syncOperatorToPlayer(player, entity);
                    if (packet.isAttachCamera()) {
                        minecraft.setCameraEntity(entity);
                    } else {
                        minecraft.setCameraEntity(player);
                    }
                } else {
                    EndshopJob.LOGGER.warn("[视角切换] 找不到干员实体，ID: {}", entityId);
                }
            } else {
                OperatorControlClientState.onExitViewPacket(minecraft);
            }
        });
    };
}
