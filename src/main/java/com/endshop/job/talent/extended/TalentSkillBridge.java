package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import com.endshop.job.network.SyncSkillDataPacket;
import com.endshop.job.skill.PassiveSkill;
import com.endshop.job.skill.Skill;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import com.endshop.job.skill.PassiveSkillManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 天赋与技能系统的桥接层 — 借鉴 M&S 的 LearnSpellStat 机制，
 * 天赋节点可解锁技能并同步被动效果。
 */
public final class TalentSkillBridge {

    private TalentSkillBridge() {}

    /**
     * 根据已解锁天赋重新计算天赋授予的技能
     */
    public static void syncSkillsFromTalents(Player player, Map<ResourceLocation, Integer> unlockedTalents) {
        Set<String> desiredSkills = collectLearnedSkills(unlockedTalents);
        Set<String> currentGranted = getGrantedSkills(player);
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);

        // 撤销不再由天赋提供的技能
        for (String skillId : new HashSet<>(currentGranted)) {
            if (!desiredSkills.contains(skillId)) {
                revokeTalentSkill(player, skillData, skillId);
                currentGranted.remove(skillId);
            }
        }

        // 授予新技能
        for (String skillId : desiredSkills) {
            if (!skillData.isUnlocked(skillId)) {
                grantTalentSkill(player, skillData, skillId, unlockedTalents);
            } else {
                updateSkillLevelFromTalents(skillId, skillData, unlockedTalents);
            }
        }

        saveGrantedSkills(player, desiredSkills);

        if (player instanceof ServerPlayer serverPlayer) {
            PassiveSkillManager.applyAllPassiveSkills(serverPlayer);
            syncSkillData(serverPlayer, skillData);
        }
    }

    private static Set<String> collectLearnedSkills(Map<ResourceLocation, Integer> unlockedTalents) {
        Set<String> skills = new HashSet<>();
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            if (entry.getValue() <= 0) continue;
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node == null || node.getEffect() == null) continue;
            if (node.getEffect().getType() != TalentNode.TalentEffect.EffectType.LEARN_SKILL) continue;

            String skillId = node.getEffect().getAttribute();
            if (skillId != null && !skillId.isEmpty() && SkillRegistry.getSkill(skillId) != null) {
                skills.add(skillId);
            }
        }
        return skills;
    }

    private static void grantTalentSkill(Player player, SkillDataAttachment.SkillData skillData,
                                         String skillId, Map<ResourceLocation, Integer> unlockedTalents) {
        skillData.unlockSkill(skillId);
        updateSkillLevelFromTalents(skillId, skillData, unlockedTalents);
        EndshopJob.LOGGER.debug("[天赋技能] 玩家 {} 通过天赋解锁技能: {}", player.getName().getString(), skillId);
    }

    private static void revokeTalentSkill(Player player, SkillDataAttachment.SkillData skillData, String skillId) {
        Skill skill = SkillRegistry.getSkill(skillId);
        if (skill instanceof PassiveSkill passive) {
            passive.remove(player);
        }

        for (int slot = 0; slot < SkillDataAttachment.MAX_SKILL_SLOTS; slot++) {
            if (skillId.equals(skillData.getEquippedSkill(slot))) {
                skillData.unequipSkill(slot);
            }
        }

        skillData.lockSkill(skillId);
        EndshopJob.LOGGER.debug("[天赋技能] 撤销天赋授予的技能: {}", skillId);
    }

    private static void updateSkillLevelFromTalents(String skillId, SkillDataAttachment.SkillData skillData,
                                                    Map<ResourceLocation, Integer> unlockedTalents) {
        int bonusLevel = 0;
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node == null || node.getEffect() == null) continue;
            if (node.getEffect().getType() != TalentNode.TalentEffect.EffectType.LEARN_SKILL) continue;
            if (!skillId.equals(node.getEffect().getAttribute())) continue;
            bonusLevel += Math.max(1, (int) node.getEffect().getValue()) * entry.getValue();
        }
        skillData.setSkillLevel(skillId, Math.max(1, bonusLevel));
    }

    @SuppressWarnings("unchecked")
    private static Set<String> getGrantedSkills(Player player) {
        var tag = player.getPersistentData();
        if (!tag.contains("talent_granted_skills")) {
            return new HashSet<>();
        }
        var listTag = tag.getList("talent_granted_skills", 8);
        Set<String> skills = new HashSet<>();
        for (int i = 0; i < listTag.size(); i++) {
            skills.add(listTag.getString(i));
        }
        return skills;
    }

    private static void saveGrantedSkills(Player player, Set<String> skills) {
        var listTag = new net.minecraft.nbt.ListTag();
        for (String skillId : skills) {
            listTag.add(net.minecraft.nbt.StringTag.valueOf(skillId));
        }
        player.getPersistentData().put("talent_granted_skills", listTag);
    }

    private static void syncSkillData(ServerPlayer player, SkillDataAttachment.SkillData skillData) {
        PacketDistributor.sendToPlayer(
            player,
            new SyncSkillDataPacket(
                new java.util.ArrayList<>(skillData.getUnlockedSkillsSet()),
                skillData.getSkillLevelsMap(),
                skillData.getEquippedSkillsMap(),
                new java.util.HashMap<>()
            )
        );
    }
}
