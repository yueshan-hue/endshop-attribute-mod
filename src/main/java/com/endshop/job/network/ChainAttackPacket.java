package com.endshop.job.network;

import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 连携攻击数据包（客户端 -> 服务端）
 */
public class ChainAttackPacket implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<ChainAttackPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "chain_attack"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, ChainAttackPacket> CODEC = 
        StreamCodec.of(
            (buf, packet) -> {},
            buf -> new ChainAttackPacket()
        );
    
    public ChainAttackPacket() {}
    
    /**
     * 处理连携攻击请求
     */
    public static final IPayloadHandler<ChainAttackPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }
            
            // 检查是否可以释放连携攻击
            // TODO: 实现连携攻击触发条件检测
            
            // 释放连携攻击
            // TODO: 实现连携攻击逻辑（多个队员同时攻击）
            
        });
        
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
