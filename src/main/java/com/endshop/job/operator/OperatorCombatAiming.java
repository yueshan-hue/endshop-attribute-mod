package com.endshop.job.operator;

import com.endshop.job.ai.CombatTargeting;
import com.endshop.job.entity.EndshopEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 接管干员时的战斗瞄准：镜头绑定玩家，索敌/射击必须以玩家准星为准。
 */
public final class OperatorCombatAiming {

    private static final double DEFAULT_MELEE_RANGE = 6.5;
    private static final double AIM_CONE_DOT = 0.25;

    private OperatorCombatAiming() {}

    public static void syncOperatorAimFromPlayer(ServerPlayer player, @Nullable EndshopEntity operator) {
        if (operator == null) {
            return;
        }
        operator.setYRot(player.getYRot());
        operator.setXRot(player.getXRot());
        operator.setYHeadRot(player.getYHeadRot());
        operator.yBodyRot = player.yBodyRot;
    }

    public static Vec3 getEyePosition(ServerPlayer player) {
        return player.getEyePosition(1.0f);
    }

    public static Vec3 getLookVector(ServerPlayer player) {
        return player.getViewVector(1.0f);
    }

    @Nullable
    public static LivingEntity findCrosshairTarget(ServerPlayer player, @Nullable EndshopEntity operator) {
        return findCrosshairTarget(player, operator, DEFAULT_MELEE_RANGE);
    }

    @Nullable
    public static LivingEntity findCrosshairTarget(ServerPlayer player, @Nullable EndshopEntity operator, double range) {
        LivingEntity attacker = operator != null ? operator : player;
        Vec3 eye = getEyePosition(player);
        Vec3 look = getLookVector(player);
        Vec3 end = eye.add(look.scale(range));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
            player.level(),
            player,
            eye,
            end,
            searchBox,
            candidate -> candidate instanceof LivingEntity living
                && candidate != player
                && candidate != operator
                && CombatTargeting.isHostileCombatTarget(attacker, living)
        );
        if (hit != null && hit.getEntity() instanceof LivingEntity living) {
            return living;
        }

        return findNearestHostileInCone(player, operator, attacker, eye, look, range);
    }

    @Nullable
    private static LivingEntity findNearestHostileInCone(
        ServerPlayer player,
        @Nullable EndshopEntity operator,
        LivingEntity attacker,
        Vec3 eye,
        Vec3 look,
        double range
    ) {
        double rangeSqr = range * range;
        return player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(range),
                LivingEntity::isAlive
            )
            .stream()
            .filter(candidate -> candidate != player && candidate != operator)
            .filter(candidate -> CombatTargeting.isHostileCombatTarget(attacker, candidate))
            .filter(candidate -> eye.distanceToSqr(candidate.getEyePosition()) <= rangeSqr)
            .filter(candidate -> look.dot(candidate.getEyePosition().subtract(eye).normalize()) >= AIM_CONE_DOT)
            .min(java.util.Comparator.comparingDouble(candidate -> candidate.distanceToSqr(player)))
            .orElse(null);
    }

    public static Vec3 getProjectileSpawn(ServerPlayer player, Vec3 look) {
        return getEyePosition(player).add(look.scale(1.2));
    }
}
