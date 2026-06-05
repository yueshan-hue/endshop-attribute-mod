package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 弹反数据包 - 同步客户端弹反事件到服务器
 */
public class ParryPacket implements CustomPacketPayload {
    
    public static final ResourceLocation PARRY_PACKET_ID = 
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "parry_packet");
    
    public static final Type<ParryPacket> TYPE = new Type<>(PARRY_PACKET_ID);
    
    // 弹反结果
    private final ParryResult result;
    
    public ParryPacket(ParryResult result) {
        this.result = result;
    }
    
    /**
     * 弹反结果枚举
     */
    public enum ParryResult {
        NORMAL_BLOCK,      // 普通格挡
        PERFECT_PARRY,     // 完美弹反
        FAILED             // 失败
    }
    
    // ParryResult的StreamCodec
    public static final StreamCodec<RegistryFriendlyByteBuf, ParryResult> PARRY_RESULT_CODEC = 
        new StreamCodec<>() {
            @Override
            public ParryResult decode(RegistryFriendlyByteBuf buf) {
                return ParryResult.values()[buf.readInt()];
            }
            
            @Override
            public void encode(RegistryFriendlyByteBuf buf, ParryResult value) {
                buf.writeInt(value.ordinal());
            }
        };
    
    // StreamCodec for network serialization
    public static final StreamCodec<RegistryFriendlyByteBuf, ParryPacket> CODEC = 
        StreamCodec.composite(
            PARRY_RESULT_CODEC,
            ParryPacket::getResult,
            ParryPacket::new
        );
    
    public ParryResult getResult() {
        return result;
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    /**
     * 服务器端处理逻辑
     */
    public static final IPayloadHandler<ParryPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            var player = context.player();
            if (player == null) {
                EndshopJob.LOGGER.warn("[ParryPacket] 玩家为空");
                return;
            }
            
            var result = packet.getResult();
            
            EndshopJob.LOGGER.debug("[ParryPacket] 收到弹反结果: {}", result);
            
            // 根据弹反结果处理
            switch (result) {
                case PERFECT_PARRY:
                    onPerfectParryServer(player);
                    break;
                case NORMAL_BLOCK:
                    onNormalBlockServer(player);
                    break;
                case FAILED:
                    // 弹反失败，不处理
                    break;
            }
        });
    };
    
    /**
     * 服务器端处理完美弹反
     */
    private static void onPerfectParryServer(net.minecraft.world.entity.player.Player player) {
        EndshopJob.LOGGER.debug("[完美弹反-服务器] 玩家 {} 完美弹反成功", 
            player.getName().getString());
        
        // 1. 恢复战术能量
        com.endshop.job.combat.energy.SkillEnergyDataAttachment energyData = 
            com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(
                player instanceof net.minecraft.server.level.ServerPlayer ? 
                (net.minecraft.server.level.ServerPlayer) player : null
            );
        if (energyData != null) {
            energyData.onPerfectDodge(); // 弹反也恢复能量
        }
        
        // TODO: 触发战斗事件（待任务43实现CombatEventSystem后启用）
        // CombatEventSystem.getInstance().triggerEvent(
        //     CombatEventType.PERFECT_PARRY,
        //     player,
        //     null
        // );
    }
    
    /**
     * 服务器端处理普通格挡
     */
    private static void onNormalBlockServer(net.minecraft.world.entity.player.Player player) {
        EndshopJob.LOGGER.debug("[普通格挡-服务器] 玩家 {} 格挡成功", 
            player.getName().getString());
        
        // 普通格挡只减少伤害，不触发特殊效果
        // 伤害减免在伤害计算时处理
    }
}
