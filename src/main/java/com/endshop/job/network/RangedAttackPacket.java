package com.endshop.job.network;

import com.endshop.job.data.CombatDataAttachment;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.operator.OperatorCombatAiming;
import com.endshop.job.operator.OperatorControlHandler;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiCombatHandler;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 远程攻击数据包（客户端 -> 服务端）
 */
public record RangedAttackPacket(float yRot, float xRot) implements CustomPacketPayload {

    public static final Type<RangedAttackPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "ranged_attack"));

    public RangedAttackPacket() {
        this(0f, 0f);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, RangedAttackPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            RangedAttackPacket::yRot,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            RangedAttackPacket::xRot,
            RangedAttackPacket::new
        );

    public static final IPayloadHandler<RangedAttackPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }

            if (!ZhuangFangyiHelper.canUseElectricBolt(player)) {
                return;
            }

            player.setYRot(packet.yRot());
            player.setXRot(packet.xRot());
            player.setYHeadRot(packet.yRot());
            player.yBodyRot = packet.yRot();
            EndshopEntity operator = OperatorControlHandler.getControlledOperator(player);
            if (operator == null && ZhuangFangyiHelper.isMainOperator(player)) {
                operator = OperatorControlHandler.findNearestOperator(player);
            }
            OperatorCombatAiming.syncOperatorAimFromPlayer(player, operator);

            CombatDataAttachment combatData = CombatDataAttachment.get(player);
            if (combatData == null || !combatData.tryRangedAttack(6)) {
                return;
            }

            ZhuangFangyiCombatHandler.onRangedAttack(player);
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
