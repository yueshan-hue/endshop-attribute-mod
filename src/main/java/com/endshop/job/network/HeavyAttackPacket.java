package com.endshop.job.network;

import com.endshop.job.combat.ComboSystem;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.data.CombatDataAttachment;
import com.endshop.job.operator.OperatorControlHandler;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiCombatHandler;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 重击数据包（客户端 -> 服务端）
 */
public class HeavyAttackPacket implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<HeavyAttackPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "heavy_attack"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, HeavyAttackPacket> CODEC = 
        StreamCodec.of(
            (buf, packet) -> {},
            buf -> new HeavyAttackPacket()
        );
    
    public HeavyAttackPacket() {}
    
    /**
     * 处理重击请求
     */
    public static final IPayloadHandler<HeavyAttackPacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.level().isClientSide()) {
                return;
            }
            
            // 获取战斗数据
            CombatDataAttachment combatData = CombatDataAttachment.get(player);
            if (combatData == null) {
                return;
            }
            
            // 设置攻击状态（重击持续20tick）
            combatData.startAttack(20);
            
            ComboSystem comboSystem = combatData.getComboSystem();
            if (comboSystem == null) {
                return;
            }

            int currentTick = (int) player.level().getGameTime();
            boolean comboFinisher = comboSystem.performAttack(player, currentTick);

            // 接管干员时重击由普攻连段末段触发，右键改为远程攻击
            if (OperatorControlHandler.isControllingOperator(player)) {
                return;
            }

            if (ZhuangFangyiHelper.isInTianliHezhen(player)) {
                ZhuangFangyiCombatHandler.onNormalAttack(player, combatData);
                return;
            }

            if (comboFinisher) {
                restoreTacticalEnergy(player);
            }
        });
        
    };
    
    private static void restoreTacticalEnergy(ServerPlayer player) {
        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
        if (energyData == null) {
            return;
        }
        energyData.onHeavyAttackHit();
        TacticalEnergySyncPacket.syncToPlayer(player);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
