package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.talent.extended.PlayerTalentData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

/**
 * 天赋数据同步包 - 服务器→客户端
 */
public record TalentSyncPayload(
    int availablePoints,
    Map<ResourceLocation, Integer> unlockedTalents
) implements CustomPacketPayload {
    
    public static final Type<TalentSyncPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "talent_sync")
    );
    
    public static final StreamCodec<FriendlyByteBuf, TalentSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public void encode(FriendlyByteBuf buf, TalentSyncPayload payload) {
            buf.writeInt(payload.availablePoints);
            buf.writeVarInt(payload.unlockedTalents.size());
            for (Map.Entry<ResourceLocation, Integer> entry : payload.unlockedTalents.entrySet()) {
                buf.writeResourceLocation(entry.getKey());
                buf.writeVarInt(entry.getValue());
            }
        }
        
        @Override
        public TalentSyncPayload decode(FriendlyByteBuf buf) {
            int points = buf.readInt();
            int size = buf.readVarInt();
            Map<ResourceLocation, Integer> map = new HashMap<>();
            for (int i = 0; i < size; i++) {
                ResourceLocation key = buf.readResourceLocation();
                int value = buf.readVarInt();
                map.put(key, value);
            }
            return new TalentSyncPayload(points, map);
        }
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    /**
     * 发送天赋数据到指定玩家
     */
    public static void sendToPlayer(ServerPlayer player, PlayerTalentData talentData) {
        TalentSyncPayload payload = new TalentSyncPayload(
            talentData.getAvailablePoints(),
            talentData.getUnlockedTalents()
        );
        
        PacketDistributor.sendToPlayer(player, payload);
    }
    
    /**
     * 处理接收到的同步包（客户端）
     */
    public static void handle(TalentSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level().isClientSide) {
                // 更新客户端天赋树界面
                updateClientTalentUI(payload);
            }
        });
    }
    
    private static void updateClientTalentUI(TalentSyncPayload payload) {
        // 首先更新本地玩家的天赋数据附件（无论界面是否打开）
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) {
            var talentData = com.endshop.job.talent.extended.TalentAttachments.getPlayerTalentData(player);
            talentData.setAvailablePoints(payload.availablePoints);
            talentData.setUnlockedTalents(payload.unlockedTalents);
            
            EndshopJob.LOGGER.info("[网络] 已更新客户端天赋数据附件: {} 个天赋点, {} 个已解锁天赋",
                payload.availablePoints, payload.unlockedTalents.size());
        }
        
        // 然后更新天赋树界面（如果已打开）
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof 
            com.endshop.job.client.gui.talent.TalentTreeScreen talentScreen) {
            // 如果天赋树界面已经打开，立即同步并刷新UI
            talentScreen.syncTalentDataFromServer(payload.availablePoints, payload.unlockedTalents);
            
            EndshopJob.LOGGER.info("[网络] 天赋树界面已打开，已同步UI数据");
        }
    }
}
