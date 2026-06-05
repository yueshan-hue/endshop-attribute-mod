package com.endshop.job.network;

import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 战术能量同步数据包（服务端 -> 客户端）：技力 + 终结能量
 */
public class TacticalEnergySyncPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TacticalEnergySyncPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "tactical_energy_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TacticalEnergySyncPacket> CODEC =
        StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            TacticalEnergySyncPacket::getCurrentEnergy,
            ByteBufCodecs.FLOAT,
            TacticalEnergySyncPacket::getUltimateEnergy,
            TacticalEnergySyncPacket::new
        );

    private final float currentEnergy;
    private final float ultimateEnergy;

    public TacticalEnergySyncPacket(float currentEnergy, float ultimateEnergy) {
        this.currentEnergy = currentEnergy;
        this.ultimateEnergy = ultimateEnergy;
    }

    /** 仅同步技力时，终结能量由客户端保持或由另一次同步更新 */
    public TacticalEnergySyncPacket(float currentEnergy) {
        this(currentEnergy, Float.NaN);
    }

    public float getCurrentEnergy() {
        return currentEnergy;
    }

    public float getUltimateEnergy() {
        return ultimateEnergy;
    }

    public static void syncToPlayer(ServerPlayer player) {
        SkillEnergyDataAttachment data = SkillEnergyDataAttachment.get(player);
        if (data == null || data.getTacticalEnergySystem() == null) {
            return;
        }
        var system = data.getTacticalEnergySystem();
        PacketDistributor.sendToPlayer(
            player,
            new TacticalEnergySyncPacket(system.getCurrentEnergy(), system.getUltimateEnergy())
        );
    }

    public static final IPayloadHandler<TacticalEnergySyncPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            if (context.player() instanceof LocalPlayer player) {
                SkillEnergyDataAttachment data = SkillEnergyDataAttachment.get(player);
                if (data == null || data.getTacticalEnergySystem() == null) {
                    return;
                }
                var system = data.getTacticalEnergySystem();
                system.setEnergy(packet.getCurrentEnergy());
                if (!Float.isNaN(packet.getUltimateEnergy())) {
                    system.setUltimateEnergy(packet.getUltimateEnergy());
                }
            }
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
