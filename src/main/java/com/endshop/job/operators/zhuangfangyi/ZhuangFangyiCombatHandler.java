package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.ai.CombatTargeting;
import com.endshop.job.combat.ImbalanceSystem;
import com.endshop.job.combat.element.ElementAttachmentHelper;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.data.CombatDataAttachment;
import com.endshop.job.entity.ElectricBoltProjectileEntity;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.EndshopEntityTypes;
import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import com.endshop.job.operator.OperatorCombatAiming;
import com.endshop.job.operator.OperatorControlHandler;
import com.endshop.job.skill.SkillDataAttachment;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 庄方宜战斗：疾电法五段单体近战（末段重击），天理合真期间强化。
 */
public final class ZhuangFangyiCombatHandler {

    private static final float TIANLI_ATTACK_MULTIPLIER = 1.35f;
    private static final float BASE_JIDIANFA_DAMAGE = 12.0f;
    private static final float BASE_RANGED_DAMAGE = 11.0f;
    private static final double RANGED_BOLT_SPEED = 2.8;
    private static final double MELEE_RANGE_NORMAL = 3.8;
    private static final double MELEE_RANGE_TIANLI = 5.5;
    private static final int HEAVY_HIT_IMBALANCE = 18;
    private static final int CONDUCTION_COST = 2;
    private static final int COOLDOWN_RECOVERY_BONUS = 3;
    /** 疾电法 1~5 段单体伤害倍率，第 5 段为重击 */
    private static final float[] SEGMENT_MULTIPLIERS = {1.0f, 1.08f, 1.16f, 1.24f, 1.75f};

    private ZhuangFangyiCombatHandler() {}

    /**
     * 疾电法：最多五段单体电磁伤害，第 5 段为重击（非范围伤害）。
     */
    public static void onNormalAttack(Player player, CombatDataAttachment combatData) {
        if (!ZhuangFangyiHelper.isInTianliHezhen(player) && !ZhuangFangyiHelper.isControllingOperator(player)) {
            return;
        }

        ZhuangFangyiUltimateData ultimateData = ZhuangFangyiUltimateData.get(player);
        if (ultimateData.isUltimateActive() && !ultimateData.canControlCombat()) {
            return;
        }

        boolean tianli = ZhuangFangyiHelper.isInTianliHezhen(player);
        EndshopEntity operator = resolveOperator(player);
        ZhuangFangyiTransformedEntity visual = ultimateData.getTransformedVisual(player);

        int tick = (int) player.level().getGameTime();
        int segment = ultimateData.advanceJidianfaSegment(tick);
        boolean isHeavyAttack = segment >= 5;

        if (visual != null) {
            visual.playAttackAnimation(segment);
        }
        if (operator != null) {
            operator.swing(InteractionHand.MAIN_HAND);
        }

        float segmentMul = SEGMENT_MULTIPLIERS[Math.min(segment - 1, 4)];
        float attackMul = tianli ? TIANLI_ATTACK_MULTIPLIER : 1.0f;
        float damage = BASE_JIDIANFA_DAMAGE * segmentMul * attackMul;

        double meleeRange = tianli ? MELEE_RANGE_TIANLI : MELEE_RANGE_NORMAL;
        LivingEntity target = findMeleeTarget(player, operator, meleeRange);

        if (target == null) {
            player.swing(InteractionHand.MAIN_HAND);
            spawnWhiffFx(player, operator);
            return;
        }

        target.hurt(player.damageSources().playerAttack(player), damage);
        ElementAttachmentHelper.applyElectromagnetic(target, 80, 3.0f + segment * 0.4f);
        spawnHitFx(player, target, segment, isHeavyAttack);

        if (isHeavyAttack) {
            restoreTacticalEnergyOnHeavy(player);
            if (tianli && ZhuangFangyiHelper.isMainOperator(player) && target instanceof Monster mob) {
                applyImbalance(player, mob, HEAVY_HIT_IMBALANCE);
            }
        }

        if (tianli || ZhuangFangyiHelper.isControllingOperator(player)) {
            ultimateData.addConduction(1);
        }
    }

    /**
     * 右键远程攻击：常态庄方宜射出电磁弹（非天理合真变身期间）
     */
    public static void onRangedAttack(Player player) {
        if (!ZhuangFangyiHelper.canUseElectricBolt(player)) {
            return;
        }

        ZhuangFangyiUltimateData ultimateData = ZhuangFangyiUltimateData.get(player);
        EndshopEntity operator = resolveOperator(player);

        if (operator != null) {
            operator.swing(InteractionHand.OFF_HAND);
        } else {
            player.swing(InteractionHand.OFF_HAND);
        }

        float damage = BASE_RANGED_DAMAGE;
        spawnRangedBolt(player, operator, damage);
        ultimateData.addConduction(1);

        if (player.level() instanceof ServerLevel level) {
            LivingEntity origin = operator != null ? operator : player;
            level.playSound(
                null,
                origin.getX(),
                origin.getY(),
                origin.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.PLAYERS,
                0.35f,
                1.45f
            );
        }
    }

    private static void spawnRangedBolt(Player player, EndshopEntity operator, float damage) {
        if (!(player.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        Vec3 look = OperatorCombatAiming.getLookVector(serverPlayer);
        Vec3 spawn = OperatorCombatAiming.getProjectileSpawn(serverPlayer, look);

        ElectricBoltProjectileEntity bolt = new ElectricBoltProjectileEntity(
            EndshopEntityTypes.ELECTRIC_BOLT.get(),
            serverPlayer,
            level
        );
        bolt.setPos(spawn.x, spawn.y, spawn.z);
        bolt.setDamage(damage);
        bolt.setNoGravity(true);
        bolt.setDeltaMovement(look.scale(RANGED_BOLT_SPEED));
        level.addFreshEntity(bolt);
    }

    private static EndshopEntity resolveOperator(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return null;
        }
        if (ZhuangFangyiHelper.isControllingOperator(player)) {
            return OperatorControlHandler.getControlledOperator(serverPlayer);
        }
        if (ZhuangFangyiHelper.isMainOperator(player)) {
            return OperatorControlHandler.findNearestOperator(serverPlayer);
        }
        return null;
    }

    private static void restoreTacticalEnergyOnHeavy(Player player) {
        SkillEnergyDataAttachment energy = SkillEnergyDataAttachment.get(player);
        if (energy != null) {
            energy.onHeavyAttackHit();
            if (player instanceof ServerPlayer serverPlayer) {
                com.endshop.job.network.TacticalEnergySyncPacket.syncToPlayer(serverPlayer);
            }
        }
    }

    private static void spawnHitFx(Player player, LivingEntity target, int segment, boolean heavy) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        int particleCount = heavy ? 16 : 6 + segment;
        level.sendParticles(
            ParticleTypes.ELECTRIC_SPARK,
            target.getX(),
            target.getY() + target.getBbHeight() * 0.55,
            target.getZ(),
            particleCount,
            0.35,
            0.25,
            0.35,
            0.04
        );
        level.playSound(
            null,
            target.getX(),
            target.getY(),
            target.getZ(),
            heavy ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.LIGHTNING_BOLT_IMPACT,
            SoundSource.PLAYERS,
            heavy ? 0.55f : 0.35f,
            1.2f + segment * 0.05f
        );
    }

    private static void spawnWhiffFx(Player player, EndshopEntity operator) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity origin = operator != null ? operator : player;
        level.sendParticles(
            ParticleTypes.SWEEP_ATTACK,
            origin.getX(),
            origin.getY() + 1.0,
            origin.getZ(),
            2,
            0.2,
            0.1,
            0.2,
            0.0
        );
    }

    private static LivingEntity findMeleeTarget(Player player, EndshopEntity operator, double range) {
        if (player instanceof ServerPlayer serverPlayer) {
            return OperatorCombatAiming.findCrosshairTarget(serverPlayer, operator, range);
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f);
        Vec3 end = eye.add(look.scale(range));
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
            player.level(),
            player,
            eye,
            end,
            box,
            entity -> entity instanceof LivingEntity living
                && entity != player
                && entity != operator
                && CombatTargeting.isHostileCombatTarget(operator != null ? operator : player, living)
        );
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    public static boolean shouldSkipSkillEnergy(Player player, String skillId) {
        return JingtingJueSkill.SKILL_ID.equals(skillId) && canCastJingtingJueFree(player);
    }

    public static boolean canCastJingtingJueFree(Player player) {
        return ZhuangFangyiHelper.isInTianliHezhen(player)
            && !ZhuangFangyiUltimateData.get(player).hasUsedFreeJingtingJue();
    }

    public static boolean tryConsumeJingtingCost(Player player) {
        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        if (canCastJingtingJueFree(player)) {
            return true;
        }
        return data.consumeConduction(CONDUCTION_COST);
    }

    public static void tickTianliHezhen(Player player) {
        if (!ZhuangFangyiHelper.isInTianliHezhen(player)) {
            return;
        }

        if (player.level() instanceof ServerLevel serverLevel) {
            QingtingSwordManager.tick(serverLevel);
        }

        accelerateYixiWanbianCooldown(player);
    }

    private static void accelerateYixiWanbianCooldown(Player player) {
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        int cooldown = skillData.getSkillCooldown(YixiWanbianSkill.SKILL_ID);
        if (cooldown <= 0) {
            return;
        }

        int newCooldown = Math.max(0, cooldown - COOLDOWN_RECOVERY_BONUS);
        if (newCooldown != cooldown) {
            skillData.setSkillCooldown(YixiWanbianSkill.SKILL_ID, newCooldown);
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(serverPlayer,
                    new com.endshop.job.network.SyncSkillDataPacket(
                        new java.util.ArrayList<>(skillData.getUnlockedSkillsSet()),
                        skillData.getSkillLevelsMap(),
                        skillData.getEquippedSkillsMap(),
                        java.util.Map.of(YixiWanbianSkill.SKILL_ID, newCooldown)
                    ));
            }
        }
    }

    private static void applyImbalance(Player player, LivingEntity target, int amount) {
        if (target instanceof net.minecraft.world.entity.monster.Monster) {
            CombatDataAttachment targetCombat = CombatDataAttachment.get(target);
            ImbalanceSystem imbalance = targetCombat.getImbalanceSystem();
            imbalance.addImbalance(target, amount, (int) player.level().getGameTime());
        }
    }

    public static float getAttackDamageMultiplier(Player player) {
        return ZhuangFangyiHelper.isInTianliHezhen(player) ? TIANLI_ATTACK_MULTIPLIER : 1.0f;
    }

    public static boolean resistInterrupt(Player player) {
        return ZhuangFangyiHelper.isInTianliHezhen(player);
    }
}
