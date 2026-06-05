package com.endshop.job.skill;

import com.endshop.job.EndshopJob;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 被动技能管理器 — 在登录/解锁/天赋变更时统一应用被动效果。
 */
public final class PassiveSkillManager {

    private PassiveSkillManager() {}

    public static void applyAllPassiveSkills(Player player) {
        if (player == null || player.level().isClientSide()) return;

        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        for (String skillId : skillData.getUnlockedSkills()) {
            Skill skill = SkillRegistry.getSkill(skillId);
            if (!(skill instanceof PassiveSkill passive)) continue;

            passive.setCurrentLevel(skillData.getSkillLevel(skillId));
            passive.applyForPlayer(player);
        }

        EndshopJob.LOGGER.debug("[被动技能] 已为 {} 刷新被动技能效果", player.getName().getString());
    }

    public static void removeAllPassiveSkills(Player player) {
        if (player == null) return;

        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        for (String skillId : skillData.getUnlockedSkills()) {
            Skill skill = SkillRegistry.getSkill(skillId);
            if (skill instanceof PassiveSkill passive) {
                passive.remove(player);
            }
        }
    }

    public static void onSkillUnlocked(ServerPlayer player, String skillId) {
        Skill skill = SkillRegistry.getSkill(skillId);
        if (skill instanceof PassiveSkill passive) {
            SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
            passive.setCurrentLevel(skillData.getSkillLevel(skillId));
            passive.applyForPlayer(player);
        }
    }
}
