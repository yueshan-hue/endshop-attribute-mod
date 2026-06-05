package com.endshop.job.ai;

import com.endshop.job.entity.EndshopEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * 干员战斗目标判定：只攻击敌对怪物，永不攻击玩家、召唤者或其他干员。
 */
public final class CombatTargeting {

    private CombatTargeting() {}

    public static boolean isHostileCombatTarget(@Nullable LivingEntity attacker, LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (attacker != null && target == attacker) {
            return false;
        }

        if (target instanceof Player) {
            return false;
        }
        if (target instanceof EndshopEntity) {
            return false;
        }
        if (!(target instanceof Monster)) {
            return false;
        }
        if (attacker != null && target.isAlliedTo(attacker)) {
            return false;
        }

        if (attacker instanceof EndshopEntity operator) {
            Player owner = operator.getOwner();
            if (owner != null) {
                if (target == owner) {
                    return false;
                }
                if (target.isAlliedTo(owner)) {
                    return false;
                }
            }
        }

        return true;
    }
}
