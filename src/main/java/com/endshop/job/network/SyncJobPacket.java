package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.profession.Profession;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 同步职业数据到客户端
 */
public record SyncJobPacket(String professionName, int jobLevel) implements CustomPacketPayload {
    
    public static final Type<SyncJobPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "sync_job")
    );
    
    public static final StreamCodec<FriendlyByteBuf, SyncJobPacket> CODEC = new StreamCodec<FriendlyByteBuf, SyncJobPacket>() {
        @Override
        public SyncJobPacket decode(FriendlyByteBuf buf) {
            return SyncJobPacket.decode(buf);
        }

        @Override
        public void encode(FriendlyByteBuf buf, SyncJobPacket packet) {
            SyncJobPacket.encode(packet, buf);
        }
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    public static void encode(SyncJobPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.professionName);
        buf.writeInt(packet.jobLevel);
    }
    
    public static SyncJobPacket decode(FriendlyByteBuf buf) {
        String professionName = buf.readUtf();
        int jobLevel = buf.readInt();
        return new SyncJobPacket(professionName, jobLevel);
    }
    
    public static void handle(SyncJobPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.level().isClientSide) {
                try {
                    // 更新客户端的职业数据
                    Profession profession = Profession.valueOf(packet.professionName);
                    JobDataAttachment.setJob(player, profession);
                    JobDataAttachment.setJobLevel(player, packet.jobLevel);
                    
                    EndshopJob.LOGGER.debug("[客户端] 同步职业数据: {}, 等级: {}", 
                        profession.getDisplayName(), packet.jobLevel);
                } catch (Exception e) {
                    EndshopJob.LOGGER.warn("[客户端] 同步职业数据失败: {}", e.getMessage());
                }
            }
        });
    }
}
