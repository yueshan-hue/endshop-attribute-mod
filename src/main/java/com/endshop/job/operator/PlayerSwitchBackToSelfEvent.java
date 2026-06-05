package com.endshop.job.operator;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class PlayerSwitchBackToSelfEvent extends Event implements ICancellableEvent {

    private final ServerPlayer player;
    private final PlayerInputState previousOperatorInputState;

    public PlayerSwitchBackToSelfEvent(ServerPlayer player, PlayerInputState previousOperatorInputState) {
        this.player = player;
        this.previousOperatorInputState = previousOperatorInputState;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public PlayerInputState getPreviousOperatorInputState() {
        return previousOperatorInputState;
    }
}