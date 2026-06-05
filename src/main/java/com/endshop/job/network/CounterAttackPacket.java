package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 反击数据包 - 同步客户端反击事件到服务器
 */
public class CounterAttackPacket implements CustomPacketPayload {
    
    public static final ResourceLocation COUNTER_ATTACK_PACKET_ID = 
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "counter_attack_packet");
    
    public static final Type<CounterAttackPacket> TYPE = new Type<>(COUNTER_ATTACK_PACKET_ID);
    
    // 目标实体ID
    private final int targetId;
    // 反击伤害倍率
    private final float damageMultiplier;
    
    public CounterAttackPacket(int targetId, float damageMultiplier) {
        this.targetId = targetId;
        this.damageMultiplier = damageMultiplier;
    }
    
    // StreamCodec for network serialization
    public static final StreamCodec<RegistryFriendlyByteBuf, CounterAttackPacket> CODEC = 
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.INT,
            CounterAttackPacket::getTargetId,
            net.minecraft.network.codec.ByteBufCodecs.FLOAT,
            CounterAttackPacket::getDamageMultiplier,
            CounterAttackPacket::new
        );
    
    public int getTargetId() {
        return targetId;
    }
    
    public float getDamageMultiplier() {
        return damageMultiplier;
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    /**
     * 服务器端处理逻辑
     */
    public static final IPayloadHandler<CounterAttackPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            var player = context.player();
            if (player == null || player.level() == null) {
                EndshopJob.LOGGER.warn("[CounterAttackPacket] 玩家或世界为空");
                return;
            }
            
            var target = player.level().getEntity(packet.getTargetId());
            if (!(target instanceof net.minecraft.world.entity.LivingEntity livingTarget)) {
                EndshopJob.LOGGER.warn("[CounterAttackPacket] 目标实体无效: {}", packet.getTargetId());
                return;
            }
            
            EndshopJob.LOGGER.debug("[CounterAttackPacket] 玩家 {} 对 {} 执行反击，伤害倍率: {}", 
                player.getName().getString(), 
                livingTarget.getName().getString(),
                packet.getDamageMultiplier());
            
            // 执行反击伤害
            float baseDamage = (float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            float counterDamage = baseDamage * packet.getDamageMultiplier();
            
            // 对目标造成伤害
            livingTarget.hurt(
                player.damageSources().playerAttack(player),
                counterDamage
            );
            
            // TODO: 触发战斗事件（待任务43实现CombatEventSystem后启用）
            // CombatEventSystem.getInstance().triggerEvent(
            //     CombatEventType.COUNTER_ATTACK,
            //     player,
            //     livingTarget
            // );
            
            // 播放反击特效（粒子、音效等）
            // 可以在这里添加
        });
    };
}
