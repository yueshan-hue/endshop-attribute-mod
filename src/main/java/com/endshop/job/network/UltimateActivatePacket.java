package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.Skill;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import com.endshop.job.skill.SkillType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * 终结技激活数据包 - 同步客户端终结技释放到服务器
 */
public class UltimateActivatePacket implements CustomPacketPayload {

    public static final ResourceLocation ULTIMATE_PACKET_ID =
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "ultimate_activate_packet");

    public static final Type<UltimateActivatePacket> TYPE = new Type<>(ULTIMATE_PACKET_ID);

    private final int ultimateType;

    public UltimateActivatePacket(int ultimateType) {
        this.ultimateType = ultimateType;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, UltimateActivatePacket> CODEC =
        StreamCodec.composite(
            net.minecraft.network.codec.ByteBufCodecs.INT,
            UltimateActivatePacket::getUltimateType,
            UltimateActivatePacket::new
        );

    public int getUltimateType() {
        return ultimateType;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static final IPayloadHandler<UltimateActivatePacket> handle = (packet, context) -> {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
            if (!energyData.isUltimateReady()) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "§e终结能量不足！当前 §c" + (int) energyData.getUltimateEnergy() + "§e/100"));
                return;
            }

            SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
            String ultimateSkillId = skillData.getEquippedSkill(3);
            if (ultimateSkillId == null) {
                ultimateSkillId = "zhuang_fangyi_ultimate";
            }

            Skill skill = SkillRegistry.getSkill(ultimateSkillId);
            if (skill instanceof ActiveSkill activeSkill
                && activeSkill.getSkillType() == SkillType.ULTIMATE) {

                int cooldown = skillData.getSkillCooldown(ultimateSkillId);
                if (cooldown > 0) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§e终结技冷却中：§c" + cooldown + "§e 秒"));
                    return;
                }

                if (!energyData.consumeUltimateEnergy()) {
                    return;
                }

                activeSkill.execute(player);
                skillData.setSkillCooldown(ultimateSkillId, activeSkill.getCooldown());
                TacticalEnergySyncPacket.syncToPlayer(player);
            } else {
                if (!energyData.consumeUltimateEnergy()) {
                    return;
                }
                float damage = (float) player.getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 3.0f;
                for (var entity : player.level().getEntitiesOfClass(
                    net.minecraft.world.entity.LivingEntity.class,
                    player.getBoundingBox().inflate(10.0)
                )) {
                    if (entity != player && !entity.isAlliedTo(player)) {
                        entity.hurt(player.damageSources().playerAttack(player), damage);
                    }
                }
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6已释放通用终结技"));
                TacticalEnergySyncPacket.syncToPlayer(player);
            }

            com.endshop.job.combat.event.CombatEventSystem.getInstance().triggerEvent(
                com.endshop.job.combat.event.CombatEventType.ULTIMATE_ACTIVATED,
                player,
                null
            );
        });
    };
}
