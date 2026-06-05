package com.endshop.job.client;

import com.endshop.job.task.TaskType;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;

/**
 * 客户端干员接管状态（供 HUD 与输入驱动使用）
 */
public final class OperatorControlClientState {

    private static boolean controlling;
    private static int controlledEntityId = -1;
    private static String operatorId = "";
    private static TaskType delegatedTask = TaskType.NONE;
    private static BlockPos workAnchor = BlockPos.ZERO;
    private static CameraType previousCameraType = CameraType.FIRST_PERSON;

    private OperatorControlClientState() {}

    public static void update(boolean controlling, int entityId, String operatorId, String taskName, BlockPos anchor) {
        boolean wasControlling = OperatorControlClientState.controlling;
        int previousOperatorEntityId = OperatorControlClientState.controlledEntityId;
        OperatorControlClientState.controlling = controlling;
        OperatorControlClientState.controlledEntityId = entityId;
        OperatorControlClientState.operatorId = operatorId == null ? "" : operatorId;
        try {
            delegatedTask = TaskType.valueOf(taskName);
        } catch (IllegalArgumentException e) {
            delegatedTask = TaskType.NONE;
        }
        workAnchor = anchor == null ? BlockPos.ZERO : anchor;

        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.options == null) {
            return;
        }
        if (controlling && !wasControlling) {
            previousCameraType = mc.options.getCameraType();
        } else if (!controlling && wasControlling) {
            mc.options.setCameraType(previousCameraType);
            restoreAfterControlEnd(mc, previousOperatorEntityId);
        }
    }

    /**
     * 收到退出视角包或本地确认已退出接管时，立即恢复显示（避免 sync 包晚到导致镜头卡在干员上）。
     */
    public static void onExitViewPacket(net.minecraft.client.Minecraft mc) {
        int previousOperatorEntityId = controlledEntityId;
        controlling = false;
        controlledEntityId = -1;
        restoreAfterControlEnd(mc, previousOperatorEntityId);
    }

    /** 退出干员接管后恢复玩家与干员显示、镜头 */
    public static void restoreAfterControlEnd(net.minecraft.client.Minecraft mc, int operatorEntityId) {
        restoreLocalPlayerAppearance(mc);
        restoreOperatorAppearance(mc, operatorEntityId);
    }

    /** 退出干员接管后恢复玩家显示与镜头 */
    public static void restoreLocalPlayerAppearance(net.minecraft.client.Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        if (ZhuangFangyiUltimateClientState.isActive() && ZhuangFangyiUltimateClientState.canControl()) {
            return;
        }
        mc.player.setInvisible(false);
        if (mc.getCameraEntity() != mc.player) {
            mc.setCameraEntity(mc.player);
        }
    }

    private static void restoreOperatorAppearance(net.minecraft.client.Minecraft mc, int operatorEntityId) {
        if (operatorEntityId < 0 || mc.level == null) {
            return;
        }
        var entity = mc.level.getEntity(operatorEntityId);
        if (entity instanceof com.endshop.job.entity.EndshopEntity operator) {
            operator.setInvisible(false);
            operator.setNoAi(false);
        }
    }

    public static boolean isControlling() {
        return controlling;
    }

    public static int getControlledEntityId() {
        return controlledEntityId;
    }

    public static String getOperatorId() {
        return operatorId;
    }

    public static TaskType getDelegatedTask() {
        return delegatedTask;
    }

    public static BlockPos getWorkAnchor() {
        return workAnchor;
    }
}
