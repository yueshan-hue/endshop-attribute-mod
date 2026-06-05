package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.skill.SkillDataAttachment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 同步技能数据到客户端
 */
public record SyncSkillDataPacket(
    List<String> unlockedSkills,
    Map<String, Integer> skillLevels,
    Map<Integer, String> equippedSkills,
    Map<String, Integer> skillCooldowns
) implements CustomPacketPayload {
    
    public static final Type<SyncSkillDataPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "sync_skill_data")
    );
    
    public static final StreamCodec<FriendlyByteBuf, SyncSkillDataPacket> CODEC = new StreamCodec<FriendlyByteBuf, SyncSkillDataPacket>() {
        @Override
        public SyncSkillDataPacket decode(FriendlyByteBuf buf) {
            return SyncSkillDataPacket.decode(buf);
        }

        @Override
        public void encode(FriendlyByteBuf buf, SyncSkillDataPacket packet) {
            SyncSkillDataPacket.encode(packet, buf);
        }
    };
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    public static void encode(SyncSkillDataPacket packet, FriendlyByteBuf buf) {
        // 写入已解锁技能
        buf.writeInt(packet.unlockedSkills.size());
        for (String skill : packet.unlockedSkills) {
            buf.writeUtf(skill);
        }
        
        // 写入技能等级
        buf.writeInt(packet.skillLevels.size());
        for (Map.Entry<String, Integer> entry : packet.skillLevels.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeInt(entry.getValue());
        }
        
        // 写入装备技能
        buf.writeInt(packet.equippedSkills.size());
        for (Map.Entry<Integer, String> entry : packet.equippedSkills.entrySet()) {
            buf.writeInt(entry.getKey());
            buf.writeUtf(entry.getValue());
        }
        
        // 写入冷却时间
        buf.writeInt(packet.skillCooldowns.size());
        for (Map.Entry<String, Integer> entry : packet.skillCooldowns.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeInt(entry.getValue());
        }
    }
    
    public static SyncSkillDataPacket decode(FriendlyByteBuf buf) {
        // 读取已解锁技能
        int skillCount = buf.readInt();
        List<String> skills = new java.util.ArrayList<>();
        for (int i = 0; i < skillCount; i++) {
            skills.add(buf.readUtf());
        }
        
        // 读取技能等级
        int levelCount = buf.readInt();
        Map<String, Integer> levels = new HashMap<>();
        for (int i = 0; i < levelCount; i++) {
            levels.put(buf.readUtf(), buf.readInt());
        }
        
        // 读取装备技能
        int equipCount = buf.readInt();
        Map<Integer, String> equipped = new HashMap<>();
        for (int i = 0; i < equipCount; i++) {
            equipped.put(buf.readInt(), buf.readUtf());
        }
        
        // 读取冷却时间
        int cooldownCount = buf.readInt();
        Map<String, Integer> cooldowns = new HashMap<>();
        for (int i = 0; i < cooldownCount; i++) {
            cooldowns.put(buf.readUtf(), buf.readInt());
        }
        
        return new SyncSkillDataPacket(skills, levels, equipped, cooldowns);
    }
    
    public static void handle(SyncSkillDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
                
                // 设置完整的技能数据
                skillData.setSkillData(
                    new java.util.HashSet<>(packet.unlockedSkills),
                    packet.skillLevels,
                    packet.equippedSkills,
                    packet.skillCooldowns
                );
                
                // 添加调试日志
                EndshopJob.LOGGER.info("[客户端] 同步了 {} 个技能", packet.unlockedSkills.size());
                EndshopJob.LOGGER.info("[客户端] 装备技能: {}", packet.equippedSkills);
                
                // 验证槽位3（索引3，对应F键）
                String slot3Skill = skillData.getEquippedSkill(3);
                EndshopJob.LOGGER.info("[客户端] 槽位3技能: {}", slot3Skill);
            }
        });
    }
}
