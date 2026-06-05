package com.endshop.job.operator;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PlayerInputState {

    public float forward;
    public float strafe;
    public boolean jump;
    public float yRot;
    public float xRot;
    public Vec3 deltaMovement;

    public PlayerInputState() {}

    public PlayerInputState(float forward, float strafe, boolean jump, float yRot, float xRot, Vec3 deltaMovement) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.yRot = yRot;
        this.xRot = xRot;
        this.deltaMovement = deltaMovement;
    }

    public void set(float forward, float strafe, boolean jump, float yRot, float xRot, Vec3 deltaMovement) {
        this.forward = forward;
        this.strafe = strafe;
        this.jump = jump;
        this.yRot = yRot;
        this.xRot = xRot;
        this.deltaMovement = deltaMovement;
    }

    public void copyFrom(PlayerInputState other) {
        this.forward = other.forward;
        this.strafe = other.strafe;
        this.jump = other.jump;
        this.yRot = other.yRot;
        this.xRot = other.xRot;
        this.deltaMovement = other.deltaMovement;
    }

    public static PlayerInputState fromPlayerInput(float forward, float strafe, boolean jump, float yRot, float xRot) {
        return new PlayerInputState(forward, strafe, jump, yRot, xRot, Vec3.ZERO);
    }
}