package com.endshop.job.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 战斗评分同步数据包（服务端 -> 客户端）
 */
public class CombatScoreSyncPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CombatScoreSyncPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "combat_score_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CombatScoreSyncPacket> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, CombatScoreSyncPacket::score,
        ByteBufCodecs.STRING_UTF8, CombatScoreSyncPacket::rating,
        ByteBufCodecs.VAR_INT, CombatScoreSyncPacket::combo,
        CombatScoreSyncPacket::new
    );

    private int score;
    private String rating;
    private int combo;

    public CombatScoreSyncPacket() {}

    public CombatScoreSyncPacket(int score, String rating, int combo) {
        this.score = score;
        this.rating = rating;
        this.combo = combo;
    }

    public int score() { return score; }
    public String rating() { return rating; }
    public int combo() { return combo; }

    private static CombatScoreSyncPacket lastSync;
    public static CombatScoreSyncPacket getLastSync() { return lastSync; }

    public static final IPayloadHandler<CombatScoreSyncPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            lastSync = packet;
        });
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
