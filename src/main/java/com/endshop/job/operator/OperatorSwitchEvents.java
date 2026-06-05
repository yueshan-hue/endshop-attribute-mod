package com.endshop.job.operator;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import net.minecraft.server.level.ServerPlayer;

public final class OperatorSwitchEvents {

    private OperatorSwitchEvents() {}

    public static PlayerInputState captureCurrentInputState(ServerPlayer player) {
        PlayerInputState state = OperatorControlHandler.getClientInput(player.getId());
        if (state != null) {
            return new PlayerInputState(
                state.forward,
                state.strafe,
                state.jump,
                state.yRot,
                state.xRot,
                player.getDeltaMovement()
            );
        }
        return new PlayerInputState(
            player.zza,
            player.xxa,
            false,
            player.getYRot(),
            player.getXRot(),
            player.getDeltaMovement()
        );
    }

    public static PlayerInputState capturePlayerInput(float forward, float strafe, boolean jump, float yRot, float xRot) {
        return PlayerInputState.fromPlayerInput(forward, strafe, jump, yRot, xRot);
    }

    public static PlayerSwitchOperatorEvent postSwitchToOperatorEvent(
        ServerPlayer player,
        EndshopEntity operator,
        PlayerInputState previousState
    ) {
        PlayerSwitchOperatorEvent event = new PlayerSwitchOperatorEvent(player, operator, previousState);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            EndshopJob.LOGGER.debug("[OperatorSwitch] Switch to operator {} was cancelled", operator.getStringUUID());
            return null;
        }
        return event;
    }

    public static void fireSwitchBackToSelfEvent(ServerPlayer player, PlayerInputState previousOperatorState) {
        PlayerSwitchBackToSelfEvent event = new PlayerSwitchBackToSelfEvent(player, previousOperatorState);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
    }
}