package com.endshop.job.client;

import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiHelper;
import net.minecraft.client.Minecraft;

/**
 * 庄方宜客户端战斗条件判定
 */
public final class ZhuangFangyiClientHelper {

    private ZhuangFangyiClientHelper() {}

    public static boolean canUseElectricBolt(Minecraft mc) {
        if (mc.player == null) {
            return false;
        }
        if (ZhuangFangyiUltimateClientState.isActive()) {
            return false;
        }
        if (OperatorControlClientState.isControlling()) {
            return ZhuangFangyiHelper.OPERATOR_ID.equals(OperatorControlClientState.getOperatorId());
        }
        return ZhuangFangyiHelper.isMainOperator(mc.player);
    }
}
