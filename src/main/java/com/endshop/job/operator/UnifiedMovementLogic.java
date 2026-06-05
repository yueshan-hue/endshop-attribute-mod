package com.endshop.job.operator;

import com.endshop.job.entity.EndshopEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class UnifiedMovementLogic {

    /** 与原版 Steve 一致的地面移速基数（LivingEntity.travel 会再乘地面系数） */
    private static final float PLAYER_WALK_SPEED = 0.1f;

    private UnifiedMovementLogic() {}

    public static void applyMovementToEntity(EndshopEntity entity, PlayerInputState input) {
        entity.setYRot(input.yRot);
        entity.setXRot(input.xRot);
        entity.setYHeadRot(input.yRot);
        entity.yBodyRot = input.yRot;

        if (input.jump && entity.onGround()) {
            entity.jumpFromGround();
        }

        entity.setSpeed(PLAYER_WALK_SPEED);
        entity.travel(new Vec3(input.strafe, 0.0, input.forward));
    }

    public static boolean isIdle(PlayerInputState input) {
        return Math.abs(input.forward) < 0.01f
            && Math.abs(input.strafe) < 0.01f
            && !input.jump;
    }

    /** 站立时清零水平速度，避免 HumanoidMobRenderer 误判为在走路 */
    public static void applyIdleMovementState(LivingEntity entity) {
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(0, motion.y, 0);
        entity.setOldPosAndRot();
    }

    public static PlayerInputState createIdleInput(float yRot, float xRot) {
        PlayerInputState state = new PlayerInputState();
        state.forward = 0;
        state.strafe = 0;
        state.jump = false;
        state.yRot = yRot;
        state.xRot = xRot;
        state.deltaMovement = Vec3.ZERO;
        return state;
    }
}
