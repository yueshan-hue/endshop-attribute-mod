package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.skill.SkillDataAttachment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * 客户端→服务端：装备技能请求
 */
public record EquipSkillPacket(int slot, String skillId) implements CustomPacketPayload {
    
    public static final Type<EquipSkillPacket> TYPE = 
            new Type<>(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "equip_skill"));
    
    public static final StreamCodec<FriendlyByteBuf, EquipSkillPacket> CODEC = 
            StreamCodec.of(
                EquipSkillPacket::encode,
                EquipSkillPacket::decode
            );
    
    private static EquipSkillPacket decode(FriendlyByteBuf buf) {
        int slot = buf.readInt();
        String skillId = buf.readUtf();
        return new EquipSkillPacket(slot, skillId);
    }
    
    private static void encode(FriendlyByteBuf buf, EquipSkillPacket packet) {
        buf.writeInt(packet.slot);
        // 处理 null 值，写入空字符串表示卸下技能
        buf.writeUtf(packet.skillId != null ? packet.skillId : "");
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    public static void handle(EquipSkillPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(serverPlayer);
                
                // 空字符串表示卸下技能
                boolean isUnequip = (packet.skillId == null || packet.skillId.isEmpty());
                
                if (isUnequip) {
                    // 卸下技能
                    skillData.unequipSkill(packet.slot);
                    EndshopJob.LOGGER.info("[服务端] 玩家 {} 卸下槽位 {} 的技能", 
                        serverPlayer.getName().getString(), packet.slot);
                } else {
                    // 装备技能
                    boolean success = skillData.equipSkill(packet.skillId, packet.slot);
                    
                    if (success) {
                        EndshopJob.LOGGER.info("[服务端] 玩家 {} 将技能 {} 装备到槽位 {}", 
                            serverPlayer.getName().getString(), packet.skillId, packet.slot);
                    } else {
                        EndshopJob.LOGGER.warn("[服务端] 玩家 {} 装备技能 {} 到槽位 {} 失败", 
                            serverPlayer.getName().getString(), packet.skillId, packet.slot);
                    }
                }
                
                // 同步技能数据到客户端
                syncSkillDataToClient(serverPlayer, skillData);
            }
        });
    }
    
    /**
     * 同步技能数据到客户端
     */
    private static void syncSkillDataToClient(ServerPlayer player, SkillDataAttachment.SkillData skillData) {
        SyncSkillDataPacket syncPacket = new SyncSkillDataPacket(
            new ArrayList<>(skillData.getUnlockedSkillsSet()),
            skillData.getSkillLevelsMap(),
            skillData.getEquippedSkillsMap(),
            new HashMap<>()  // 空的冷却时间映射
        );
        PacketDistributor.sendToPlayer(player, syncPacket);
        EndshopJob.LOGGER.debug("[服务端] 已发送技能同步包到客户端");
    }
}
