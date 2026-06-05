package com.endshop.job.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.network.OperatorControlInputPacket;
import com.endshop.job.operator.UnifiedMovementLogic;
import com.endshop.job.operator.PlayerInputState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * 干员接管：镜头绑定玩家（位置跟干员），鼠标视角与 Steve 一致。
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class OperatorControlClientEvents {

    @Nullable
    private static PlayerInputState LAST_INPUT;

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (!shouldDrive(mc)) {
            LAST_INPUT = null;
            if (!OperatorControlClientState.isControlling() && !ZhuangFangyiUltimateClientState.isActive()) {
                OperatorControlClientState.restoreLocalPlayerAppearance(mc);
            }
            if (!OperatorControlClientState.isControlling()
                && !ZhuangFangyiUltimateClientState.canControl()
                && mc.getCameraEntity() instanceof EndshopEntity) {
                OperatorControlClientState.restoreLocalPlayerAppearance(mc);
            }
            return;
        }

        EndshopEntity operator = resolveControlledOperator(mc);
        if (operator == null) {
            return;
        }

        applyCamera(mc, operator);
        syncPlayerPositionToOperator(mc.player, operator);

        PlayerInputState input = captureInput(mc, operator);
        applyClientMovement(mc.player, input);
        LAST_INPUT = input;

        PacketDistributor.sendToServer(new OperatorControlInputPacket(
            input.forward,
            input.strafe,
            input.jump,
            input.yRot,
            input.xRot
        ));
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !shouldDrive(mc)) {
            return;
        }

        EndshopEntity operator = resolveControlledOperator(mc);
        if (operator == null) {
            return;
        }

        syncOperatorToPlayer(mc.player, operator, LAST_INPUT);
    }

    private static boolean shouldDrive(Minecraft mc) {
        boolean ultimateActive = ZhuangFangyiUltimateClientState.isActive();
        boolean controlling = OperatorControlClientState.isControlling();
        return controlling || (ultimateActive && ZhuangFangyiUltimateClientState.canControl());
    }

    /** 接管时用玩家镜头（位置与干员重合），原版鼠标转向才能生效 */
    private static void applyCamera(Minecraft mc, EndshopEntity operator) {
        if (OperatorControlClientState.isControlling()) {
            if (mc.getCameraEntity() != mc.player) {
                mc.setCameraEntity(mc.player);
            }
            return;
        }
        if (ZhuangFangyiUltimateClientState.isActive() && mc.getCameraEntity() != operator) {
            mc.setCameraEntity(operator);
        }
    }

    @Nullable
    private static EndshopEntity resolveControlledOperator(Minecraft mc) {
        boolean controlling = OperatorControlClientState.isControlling();
        if (controlling) {
            Entity tracked = mc.level.getEntity(OperatorControlClientState.getControlledEntityId());
            if (tracked instanceof EndshopEntity endshopEntity) {
                return endshopEntity;
            }
        }
        if (ZhuangFangyiUltimateClientState.isActive()) {
            int operatorId = ZhuangFangyiUltimateClientState.getOperatorEntityId();
            if (operatorId >= 0) {
                Entity tracked = mc.level.getEntity(operatorId);
                if (tracked instanceof EndshopEntity endshopEntity) {
                    return endshopEntity;
                }
            }
        }
        return null;
    }

    private static PlayerInputState captureInput(Minecraft mc, EndshopEntity operator) {
        var options = mc.options;
        float forward = movementAxis(options.keyUp.isDown(), options.keyDown.isDown());
        float strafe = movementAxis(options.keyLeft.isDown(), options.keyRight.isDown());
        boolean jump = options.keyJump.isDown() && operator.onGround();
        LocalPlayer player = mc.player;
        return new PlayerInputState(
            forward,
            strafe,
            jump,
            player.getYRot(),
            player.getXRot(),
            operator.getDeltaMovement()
        );
    }

    private static float movementAxis(boolean positive, boolean negative) {
        float value = 0;
        if (positive) {
            value++;
        }
        if (negative) {
            value--;
        }
        return value;
    }

    private static void applyClientMovement(LocalPlayer player, PlayerInputState input) {
        player.setYRot(input.yRot);
        player.setXRot(input.xRot);
        player.setYHeadRot(input.yRot);
        player.yBodyRot = input.yRot;
        player.zza = input.forward;
        player.xxa = input.strafe;

        if (UnifiedMovementLogic.isIdle(input)) {
            player.zza = 0;
            player.xxa = 0;
            UnifiedMovementLogic.applyIdleMovementState(player);
            player.travel(Vec3.ZERO);
            return;
        }

        if (input.jump && player.onGround()) {
            player.jumpFromGround();
        }
        player.travel(new Vec3(input.strafe, 0, input.forward));
    }

    /** 只同步位置，不覆盖玩家视角（视角由原版鼠标驱动） */
    private static void syncPlayerPositionToOperator(LocalPlayer player, EndshopEntity operator) {
        player.setPos(operator.getX(), operator.getY(), operator.getZ());
        player.setDeltaMovement(operator.getDeltaMovement());
    }

    private static void syncOperatorToPlayer(LocalPlayer player, EndshopEntity operator, @Nullable PlayerInputState input) {
        operator.setPos(player.getX(), player.getY(), player.getZ());
        operator.setYRot(player.getYRot());
        operator.setXRot(player.getXRot());
        operator.setYHeadRot(player.getYHeadRot());
        operator.yBodyRot = player.yBodyRot;
        if (input != null && UnifiedMovementLogic.isIdle(input)) {
            UnifiedMovementLogic.applyIdleMovementState(operator);
        } else {
            operator.setDeltaMovement(player.getDeltaMovement());
        }
    }

    public static void syncOperatorToPlayer(Entity player, Entity operator) {
        operator.setPos(player.getX(), player.getY(), player.getZ());
        operator.setYRot(player.getYRot());
        operator.setXRot(player.getXRot());
        if (player instanceof net.minecraft.world.entity.LivingEntity playerLiving
            && operator instanceof net.minecraft.world.entity.LivingEntity operatorLiving) {
            operatorLiving.setYHeadRot(playerLiving.getYHeadRot());
            operatorLiving.yBodyRot = playerLiving.yBodyRot;
            operatorLiving.yBodyRotO = playerLiving.yBodyRotO;
        }
        operator.yRotO = player.yRotO;
        operator.xRotO = player.xRotO;
        operator.setDeltaMovement(player.getDeltaMovement());
        if (operator instanceof EndshopEntity endshopEntity) {
            endshopEntity.setNoAi(true);
        }
    }
}
