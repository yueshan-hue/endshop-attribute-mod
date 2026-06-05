package com.endshop.job.client;

/**
 * 天理合真客户端状态（由服务端同步）。
 */
public final class ZhuangFangyiUltimateClientState {

    private static boolean active;
    private static boolean transforming;
    private static int operatorEntityId = -1;
    private static int visualEntityId = -1;

    private ZhuangFangyiUltimateClientState() {}

    public static void update(boolean active, int operatorEntityId, int visualEntityId, boolean transforming) {
        ZhuangFangyiUltimateClientState.active = active;
        ZhuangFangyiUltimateClientState.operatorEntityId = operatorEntityId;
        ZhuangFangyiUltimateClientState.visualEntityId = visualEntityId;
        ZhuangFangyiUltimateClientState.transforming = transforming;
    }

    public static void clear() {
        update(false, -1, -1, false);
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isTransforming() {
        return transforming;
    }

    public static boolean canControl() {
        return active && !transforming;
    }

    public static int getOperatorEntityId() {
        return operatorEntityId;
    }

    public static int getVisualEntityId() {
        return visualEntityId;
    }
}
