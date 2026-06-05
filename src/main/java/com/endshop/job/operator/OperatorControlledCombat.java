package com.endshop.job.operator;

import com.endshop.job.combat.ImbalanceSystem;
import com.endshop.job.data.CombatDataAttachment;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.OperatorSaveData;
import com.endshop.job.entity.ElectricBoltProjectileEntity;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.EndshopEntityTypes;
import com.endshop.job.trust.TrustEventHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

/**
 * 玩家接管干员时的手动战斗：普攻、重击、击杀成长。
 */
public final class OperatorControlledCombat {

    private static final double MELEE_RANGE = 6.5;
    private static final double RANGED_BOLT_SPEED = 2.4;

    private OperatorControlledCombat() {}

    public static void performNormalAttack(ServerPlayer player, boolean comboFinisher) {
        EndshopEntity operator = OperatorControlHandler.getControlledOperator(player);
        if (operator == null) {
            return;
        }

        LivingEntity target = OperatorCombatAiming.findCrosshairTarget(player, operator, MELEE_RANGE);
        if (target == null) {
            return;
        }

        float damage = calculateMeleeDamage(player, operator, comboFinisher ? 1.8f : 1.0f);
        target.hurt(player.damageSources().playerAttack(player), damage);
        operator.swing(InteractionHand.MAIN_HAND);

        if (comboFinisher && target instanceof Monster mob) {
            CombatDataAttachment combatData = CombatDataAttachment.get(player);
            ImbalanceSystem imbalance = combatData.getImbalanceSystem();
            if (imbalance != null) {
                imbalance.addImbalance(mob, 12, (int) player.level().getGameTime());
            }
        }
    }

    public static void performHeavyAttack(ServerPlayer player) {
        performNormalAttack(player, true);
    }

    public static void performRangedAttack(ServerPlayer player) {
        EndshopEntity operator = OperatorControlHandler.getControlledOperator(player);
        if (operator == null) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        float damage = calculateMeleeDamage(player, operator, 0.85f);
        Vec3 look = OperatorCombatAiming.getLookVector(player);
        Vec3 spawn = OperatorCombatAiming.getProjectileSpawn(player, look);

        ElectricBoltProjectileEntity bolt = new ElectricBoltProjectileEntity(
            EndshopEntityTypes.ELECTRIC_BOLT.get(),
            player,
            level
        );
        bolt.setPos(spawn.x, spawn.y, spawn.z);
        bolt.setDamage(damage);
        bolt.setNoGravity(true);
        bolt.setDeltaMovement(look.scale(RANGED_BOLT_SPEED));
        level.addFreshEntity(bolt);
        operator.swing(InteractionHand.OFF_HAND);
    }

    public static void grantKillRewards(ServerPlayer player, String operatorId, LivingEntity victim) {
        OperatorSaveData opData = OperatorDataAttachment.getOperatorData(player).getOperator(operatorId);
        if (opData == null) {
            return;
        }

        int xp = calculateKillExp(victim);
        int oldLevel = opData.level;
        opData.addCombatExp(xp);
        opData.addTrust(1);

        if (opData.level > oldLevel) {
            player.sendSystemMessage(Component.literal(
                "§6[干员升级] §e" + operatorId + " §f升至 §aLv." + opData.level));
            EndshopEntity operator = OperatorControlHandler.getControlledOperator(player);
            if (operator != null) {
                OperatorControlHandler.applyOperatorStats(player, operator, operatorId);
            }
        }
    }

    private static int calculateKillExp(LivingEntity victim) {
        if (victim.isInvertedHealAndHarm()) {
            return 25;
        }
        if (victim.getMaxHealth() > 100) {
            return 80;
        }
        return 12;
    }

    private static float calculateMeleeDamage(ServerPlayer player, EndshopEntity operator, float multiplier) {
        String operatorId = OperatorControlData.get(player).getControlledOperatorId();
        OperatorSaveData opData = OperatorDataAttachment.getOperatorData(player).getOperator(operatorId);
        int level = opData != null ? opData.level : 1;
        float[] trust = opData != null ? TrustEventHandler.getTrustBonuses(opData.trust) : new float[3];
        float base = 5f + level * 0.6f + trust[0];

        CombatDataAttachment combatData = CombatDataAttachment.get(player);
        float comboMul = combatData.getComboSystem() != null
            ? combatData.getComboSystem().getDamageMultiplier() : 1f;
        return base * comboMul * multiplier;
    }
}
