package com.endshop.job.network;

import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.Skill;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import com.endshop.job.skill.SkillType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;

/**
 * 客户端→服务端：使用技能请求
 */
public record UseSkillPacket(int slot) implements CustomPacketPayload {

    public static final Type<UseSkillPacket> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("endshopattribute", "use_skill"));

    public static final StreamCodec<FriendlyByteBuf, UseSkillPacket> CODEC =
        StreamCodec.of(UseSkillPacket::encode, UseSkillPacket::decode);

    private static UseSkillPacket decode(FriendlyByteBuf buf) {
        return new UseSkillPacket(buf.readInt());
    }

    private static void encode(FriendlyByteBuf buf, UseSkillPacket packet) {
        buf.writeInt(packet.slot);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UseSkillPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
            String skillId = skillData.getEquippedSkill(packet.slot);
            if (skillId == null) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e该槽位未装备技能！"));
                return;
            }

            Skill skill = SkillRegistry.getSkill(skillId);
            if (!(skill instanceof ActiveSkill activeSkill)) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e该技能不是主动技能！"));
                return;
            }

            int cooldown = skillData.getSkillCooldown(skillId);
            if (cooldown > 0) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "§e技能冷却中：§c" + cooldown + "§e 秒"));
                return;
            }

            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);

            if (activeSkill.getSkillType() == SkillType.ULTIMATE) {
                if (!energyData.isUltimateReady()) {
                    float need = 100f;
                    float have = energyData.getUltimateEnergy();
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§e终结能量不足！需要 §c" + (int) need + "§e，当前 §c" + (int) have));
                    return;
                }
                if (!energyData.consumeUltimateEnergy()) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e终结能量不足！"));
                    return;
                }
            } else {
                float skillCost = getSkillEnergyCost(activeSkill);
                if (!energyData.getTacticalEnergySystem().consumeSkillEnergy(skillCost)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§e技力不足！需要 §c" + skillCost + "§e 格技力"));
                    return;
                }
            }

            activeSkill.execute(player);
            int baseCooldown = activeSkill.getCooldown();
            int reducedCooldown = com.endshop.job.talent.extended.SkillTalentHandler.applyCooldownReduction(player, baseCooldown);
            skillData.setSkillCooldown(skillId, reducedCooldown);

            TacticalEnergySyncPacket.syncToPlayer(player);
            PacketDistributor.sendToPlayer(
                player,
                new SyncSkillDataPacket(
                    new java.util.ArrayList<>(skillData.getUnlockedSkillsSet()),
                    skillData.getSkillLevelsMap(),
                    skillData.getEquippedSkillsMap(),
                    Map.of(skillId, activeSkill.getCooldown())
                )
            );
        });
    }

    private static float getSkillEnergyCost(ActiveSkill skill) {
        return switch (skill.getSkillType()) {
            case TACTICAL -> com.endshop.job.combat.energy.TacticalEnergySystem.getSkillCost();
            case CHAIN -> 2.0f;
            case ULTIMATE -> 0.0f;
            default -> com.endshop.job.combat.energy.TacticalEnergySystem.getSkillCost();
        };
    }
}
