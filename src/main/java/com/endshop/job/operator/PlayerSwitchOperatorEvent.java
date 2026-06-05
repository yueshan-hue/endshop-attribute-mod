package com.endshop.job.operator;

import com.endshop.job.entity.EndshopEntity;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class PlayerSwitchOperatorEvent extends Event implements ICancellableEvent {

    private final ServerPlayer player;
    private final EndshopEntity targetOperator;
    private final PlayerInputState previousInputState;
    private boolean switchCamera;

    public PlayerSwitchOperatorEvent(ServerPlayer player, EndshopEntity targetOperator, PlayerInputState previousInputState) {
        this.player = player;
        this.targetOperator = targetOperator;
        this.previousInputState = previousInputState;
        this.switchCamera = true;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public EndshopEntity getTargetOperator() {
        return targetOperator;
    }

    public PlayerInputState getPreviousInputState() {
        return previousInputState;
    }

    public boolean shouldSwitchCamera() {
        return switchCamera;
    }

    public void setSwitchCamera(boolean switchCamera) {
        this.switchCamera = switchCamera;
    }
}