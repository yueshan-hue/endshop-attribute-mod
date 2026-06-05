package com.endshop.job.network;

import com.endshop.job.combat.ComboSystem;
import com.endshop.job.data.CombatDataAttachment;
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
 * 连击攻击数据包（客户端 -> 服务端）
 */
public record ComboAttackPacket(float yRot, float xRot) implements CustomPacketPayload {

    public static final Type<ComboAttackPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "combo_attack"));

    public ComboAttackPacket() {
        this(0f, 0f);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ComboAttackPacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            ComboAttackPacket::yRot,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            ComboAttackPacket::xRot,
            ComboAttackPacket::new
        );

    public static final IPayloadHandler<ComboAttackPacket> HANDLE = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }

            player.setYRot(packet.yRot());
            player.setXRot(packet.xRot());
            player.setYHeadRot(packet.yRot());
            player.yBodyRot = packet.yRot();
            com.endshop.job.operator.OperatorCombatAiming.syncOperatorAimFromPlayer(
                player, OperatorControlHandler.getControlledOperator(player));

            CombatDataAttachment combatData = CombatDataAttachment.get(player);
            if (combatData == null) {
                return;
            }

            combatData.startAttack(10);

            ComboSystem comboSystem = combatData.getComboSystem();
            if (comboSystem == null) {
                return;
            }

            int currentTick = (int) player.level().getGameTime();
            boolean isHeavyAttack = comboSystem.performAttack(player, currentTick);

            boolean zhuangCombat = ZhuangFangyiHelper.isControllingOperator(player)
                || ZhuangFangyiHelper.isInTianliHezhen(player);
            if (zhuangCombat) {
                ZhuangFangyiCombatHandler.onNormalAttack(player, combatData);
                player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            } else if (OperatorControlHandler.isControllingOperator(player)) {
                com.endshop.job.operator.OperatorControlledCombat.performNormalAttack(player, isHeavyAttack);
                player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            } else {
                ZhuangFangyiCombatHandler.onNormalAttack(player, combatData);
            }

            if (!zhuangCombat && isHeavyAttack) {
                com.endshop.job.combat.energy.SkillEnergyDataAttachment energyData =
                    com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(player);
                if (energyData != null) {
                    energyData.onHeavyAttackHit();
                    TacticalEnergySyncPacket.syncToPlayer(player);
                }
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
