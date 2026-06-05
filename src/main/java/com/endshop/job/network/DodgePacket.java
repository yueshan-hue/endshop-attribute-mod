package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.DodgeHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 闪避数据包（客户端 -> 服务端）
 * 使用DodgeHandler处理闪避逻辑
 */
public class DodgePacket implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<DodgePacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "dodge"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, DodgePacket> CODEC = 
        StreamCodec.composite(
            new StreamCodec<RegistryFriendlyByteBuf, Boolean>() {
                @Override
                public Boolean decode(RegistryFriendlyByteBuf buf) {
                    return buf.readBoolean();
                }
                @Override
                public void encode(RegistryFriendlyByteBuf buf, Boolean isPerfect) {
                    buf.writeBoolean(isPerfect);
                }
            },
            DodgePacket::isPerfectDodge,
            DodgePacket::new
        );
    
    private final boolean isPerfectDodge;
    
    public DodgePacket(boolean isPerfectDodge) {
        this.isPerfectDodge = isPerfectDodge;
    }
    
    public boolean isPerfectDodge() {
        return isPerfectDodge;
    }
    
    /**
     * 处理客户端闪避请求
     */
    public static final IPayloadHandler<DodgePacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }
            
            // 检查是否正在攻击，如果是且可取消，则取消攻击
            com.endshop.job.data.CombatDataAttachment combatData = 
                com.endshop.job.data.CombatDataAttachment.get(player);
            if (combatData != null && combatData.isAttacking()) {
                if (combatData.canCancelAttack()) {
                    EndshopJob.LOGGER.debug("[攻击取消] 闪避取消了攻击");
                    combatData.cancelAttack();
                    // 取消攻击后继续闪避
                } else {
                    // 攻击已进入不可取消阶段，不允许闪避
                    EndshopJob.LOGGER.debug("[攻击取消] 攻击不可取消，闪避失败");
                    return;
                }
            }
            
            // 使用DodgeHandler处理闪避
            boolean success = DodgeHandler.performDodge(player, packet.isPerfectDodge());
            
            if (success && packet.isPerfectDodge()) {
                DodgeHandler.onPerfectDodge(player);
            }
        });
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
