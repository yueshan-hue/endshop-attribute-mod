package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.SkillType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 终结技「万钧风雷」：召唤干员进入天理合真（参考 end.wiki 庄方宜）。
 */
public class ZhuangFangyiUltimateSkill extends ActiveSkill {

    public ZhuangFangyiUltimateSkill() {
        super(
            "zhuang_fangyi_ultimate",
            "万钧风雷",
            "进入天理合真约25秒：疾电法五段强化、战技惊霆诀与连携一息万变强化，首次战技免费并生成3柄青霆剑。",
            1,
            60,
            SkillType.ULTIMATE,
            100,
            "zhuang_fangyi_ultimate"
        );
    }

    @Override
    public void execute(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ZhuangFangyiUltimateHelper.beginTianliHezhen(serverPlayer);
        }
    }

    @Override
    public boolean isUnlocked() {
        return true;
    }

    @Override
    public ActiveSkill copy() {
        return new ZhuangFangyiUltimateSkill();
    }
}
