package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.AttributeDataAttachment;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.profession.Profession;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户端→服务端：请求设置职业（从GUI选择后发送）
 */
public record SetJobPacket(String jobName) implements CustomPacketPayload {

    public static final Type<SetJobPacket> TYPE = 
            new Type<>(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "set_job"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetJobPacket> CODEC = 
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    SetJobPacket::jobName,
                    SetJobPacket::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** 服务端处理逻辑 */
    public static void handle(SetJobPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer serverPlayer)) return;
            Profession profession = Profession.fromDisplayName(packet.jobName());
            if (profession == null) {
                // 尝试按枚举名解析
                try {
                    profession = Profession.valueOf(packet.jobName());
                } catch (IllegalArgumentException e) {
                    EndshopJob.LOGGER.warn("收到无效职业名：{}", packet.jobName());
                    return;
                }
            }
            JobDataAttachment.setJob(serverPlayer, profession);
            
            // 自动解锁该职业的初始技能
            unlockJobSkills(serverPlayer, profession);
            
            // 根据职业调整属性
            applyJobAttributes(serverPlayer, profession);
            
            // 同步职业数据到客户端
            syncJobToClient(serverPlayer, profession);
            
            // 通知玩家
            if (profession == Profession.NONE) {
                serverPlayer.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal("§7你已清除职业。"));
            } else {
                serverPlayer.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§a你的职业已更改为 " + profession.getColoredPrefix() + profession.getDisplayName() + "§a！"));
            }
        });
    }
    
    /**
     * 自动解锁该职业的初始技能
     */
    private static void unlockJobSkills(ServerPlayer player, Profession profession) {
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
                
        // 获取该职业对应的技能（明日方舟八大职业）
        Map<Profession, List<String>> professionSkills = new HashMap<>();
        professionSkills.put(Profession.MEDIC, List.of("quick_heal"));
        professionSkills.put(Profession.GUARD, List.of("strength_boost", "true_blade", "slash_dash", "cleave_charge", "sequence_shock"));
        professionSkills.put(Profession.VANGUARD, List.of("quick_heal", "wisdom_boost", "agility_boost", "willpower_boost", "noise", "condensing_voice"));
        professionSkills.put(Profession.SPECIALIST, List.of("burnout", "inferno"));
        professionSkills.put(Profession.DEFENDER, List.of("hypothermia", "saturation_defense"));
                
        // 默认所有职业都可以使用基础技能
        for (Profession p : Profession.values()) {
            professionSkills.putIfAbsent(p, List.of("quick_heal", "strength_boost"));
        }
                
        List<String> jobSkills = professionSkills.getOrDefault(profession, List.of());
                
        // 自动解锁这些技能
        for (String skillId : jobSkills) {
            if (!skillData.isUnlocked(skillId)) {
                skillData.unlockSkill(skillId);
                player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a解锁技能：§f" + 
                        SkillRegistry.getSkill(skillId).getName()));
            }
        }
            
        // 发送同步包到客户端
        SyncSkillDataPacket syncPacket = new SyncSkillDataPacket(
            new ArrayList<>(skillData.getUnlockedSkillsSet()),
            skillData.getSkillLevelsMap(),
            skillData.getEquippedSkillsMap(),
            new HashMap<>()  // 空的冷却时间映射
        );
        PacketDistributor.sendToPlayer(player, syncPacket);
    }
        
    /**
     * 根据职业调整属性
     */
    private static void applyJobAttributes(ServerPlayer player, Profession profession) {
        // 获取当前属性
        AttributeDataAttachment.PlayerAttributes currentAttrs = AttributeDataAttachment.getAttributes(player);
            
        // 默认属性值
        int wisdom = AttributeDataAttachment.DEFAULT_WISDOM;
        int strength = AttributeDataAttachment.DEFAULT_STRENGTH;
        int agility = AttributeDataAttachment.DEFAULT_AGILITY;
        int willpower = AttributeDataAttachment.DEFAULT_WILLPOWER;
            
        // 根据职业调整属性（明日方舟八大职业）
        if (profession == Profession.VANGUARD) {
            // 先锋干员：智识 12，力量 8，敏捷 14，意志 11
            wisdom = 12;
            strength = 8;
            agility = 14;
            willpower = 11;
        } else if (profession == Profession.GUARD) {
            // 近卫干员：主/副能力为敏捷或力量
            wisdom = 10;
            strength = 14;
            agility = 13;
            willpower = 8;
        } else if (profession == Profession.DEFENDER) {
            // 重装干员：主/副能力为力量或意志
            wisdom = 8;
            strength = 13;
            agility = 7;
            willpower = 14;
        } else if (profession == Profession.SNIPER) {
            // 狙击干员：主/副能力为敏捷或智识
            wisdom = 12;
            strength = 9;
            agility = 15;
            willpower = 7;
        } else if (profession == Profession.SPECIALIST) {
            // 特种干员：没有明确倾向性
            wisdom = 11;
            strength = 10;
            agility = 11;
            willpower = 10;
        } else if (profession == Profession.MEDIC) {
            // 医疗干员：主/副能力为意志或智识
            wisdom = 13;
            strength = 6;
            agility = 8;
            willpower = 15;
        } else if (profession == Profession.CASTER) {
            // 术师干员：主/副能力为智识或意志
            wisdom = 15;
            strength = 6;
            agility = 8;
            willpower = 12;
        } else if (profession == Profession.SUPPORTER) {
            // 辅助干员：主/副能力为意志或智识
            wisdom = 13;
            strength = 7;
            agility = 9;
            willpower = 14;
        }
            
        // 应用新属性
        AttributeDataAttachment.PlayerAttributes newAttributes = new AttributeDataAttachment.PlayerAttributes(
            wisdom, strength, agility, willpower
        );
        AttributeDataAttachment.setAttributes(player, newAttributes);
            
        // 发送同步包到客户端
        SyncAttributePacket packet = new SyncAttributePacket(wisdom, strength, agility, willpower);
        PacketDistributor.sendToPlayer(player, packet);
            
        // 通知玩家属性变化
        player.sendSystemMessage(
            net.minecraft.network.chat.Component.literal(
                "§a 属性调整：智识 §f" + wisdom + 
                "§a, 力量 §f" + strength + 
                "§a, 敏捷 §f" + agility + 
                "§a, 意志 §f" + willpower
            )
        );
    }
    
    /**
     * 同步职业数据到客户端
     */
    private static void syncJobToClient(ServerPlayer player, Profession profession) {
        int jobLevel = JobDataAttachment.getJobLevel(player);
        SyncJobPacket syncPacket = new SyncJobPacket(profession.name(), jobLevel);
        PacketDistributor.sendToPlayer(player, syncPacket);
    }
}
