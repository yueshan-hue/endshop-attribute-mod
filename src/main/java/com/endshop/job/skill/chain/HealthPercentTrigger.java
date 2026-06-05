package com.endshop.job.skill.chain;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 血量百分比触发条件 - 目标血量低于指定百分比时触发
 */
public class HealthPercentTrigger implements ChainSkillTrigger {
    
    private final float threshold; // 血量阈值(0-1)
    
    public HealthPercentTrigger(float threshold) {
        this.threshold = threshold;
    }
    
    @Override
    public boolean checkCondition(Player player, LivingEntity target) {
        if (target.getMaxHealth() <= 0) return false;
        float healthPercent = target.getHealth() / target.getMaxHealth();
        return healthPercent <= threshold;
    }
    
    @Override
    public String getDescription() {
        return String.format("目标血量低于%.0f%%", threshold * 100);
    }
}
