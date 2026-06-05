package com.endshop.job.network;

import com.endshop.job.data.OperatorDataAttachment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 切换队员数据包（客户端 -> 服务端）
 */
public class SwitchMemberPacket implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<SwitchMemberPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "switch_member"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, SwitchMemberPacket> CODEC = 
        StreamCodec.composite(
            new StreamCodec<RegistryFriendlyByteBuf, Integer>() {
                @Override
                public Integer decode(RegistryFriendlyByteBuf buf) {
                    return buf.readInt();
                }
                @Override
                public void encode(RegistryFriendlyByteBuf buf, Integer memberIndex) {
                    buf.writeInt(memberIndex);
                }
            },
            SwitchMemberPacket::getMemberIndex,
            SwitchMemberPacket::new
        );
    
    private final int memberIndex;  // 0-3
    
    public SwitchMemberPacket(int memberIndex) {
        this.memberIndex = memberIndex;
    }
    
    public int getMemberIndex() {
        return memberIndex;
    }
    
    /**
     * 处理切换队员请求
     */
    public static final IPayloadHandler<SwitchMemberPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }
            
            // 获取小队数据
            var teamData = OperatorDataAttachment.getOperatorData(player);
            if (teamData == null) {
                return;
            }
            
            // 切换主控队员
            // TODO: 实现实际的小队控制切换逻辑
            // 1. 取消当前主控实体的玩家控制
            // 2. 设置新队员为可控制
            // 3. 原主控实体切换为AI跟随模式
            
        });
        
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
