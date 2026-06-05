package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.operator.OperatorControlData;
import net.minecraft.world.entity.player.Player;

/**
 * 庄方宜干员工具类
 */
public final class ZhuangFangyiHelper {

    public static final String OPERATOR_ID = "zhuang_fangyi";
    public static final String JINGTING_JUE_ID = "jingting_jue";
    public static final String YIXI_WANBIAN_ID = "yixi_wanbian";

    private ZhuangFangyiHelper() {}

    /** 是否处于天理合真状态（终结技变身期间） */
    public static boolean isInTianliHezhen(Player player) {
        return ZhuangFangyiUltimateData.get(player).isUltimateActive();
    }

    /** 是否为编队主控干员（出战编队第1位） */
    public static boolean isMainOperator(Player player) {
        var team = OperatorDataAttachment.getOperatorData(player).getActiveTeam();
        return !team.isEmpty() && OPERATOR_ID.equals(team.get(0));
    }

    public static boolean isZhuangFangyiPlayer(Player player) {
        return OperatorDataAttachment.hasOperator(player, OPERATOR_ID);
    }

    /** 是否正在接管庄方宜干员 */
    public static boolean isControllingOperator(Player player) {
        OperatorControlData data = OperatorControlData.get(player);
        return data.isControllingOperator() && OPERATOR_ID.equals(data.getControlledOperatorId());
    }

    /**
     * 常态庄方宜：非天理合真变身期间，作为编队主控或正在接管庄方宜。
     * 电磁弹等常态战斗能力在此条件下生效。
     */
    public static boolean isNormalZhuangFangyi(Player player) {
        if (isInTianliHezhen(player)) {
            return false;
        }
        return isControllingOperator(player) || isMainOperator(player);
    }

    public static boolean canUseElectricBolt(Player player) {
        return isNormalZhuangFangyi(player);
    }
}
