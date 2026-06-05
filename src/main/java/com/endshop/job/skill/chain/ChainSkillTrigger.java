package com.endshop.job.skill.chain;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 连携技触发条件接口
 */
public interface ChainSkillTrigger {
    
    /**
     * 检查是否满足触发条件
     * @param player 玩家
     * @param target 目标实体
     * @return 是否满足条件
     */
    boolean checkCondition(Player player, LivingEntity target);
    
    /**
     * 获取条件描述
     */
    String getDescription();
}
