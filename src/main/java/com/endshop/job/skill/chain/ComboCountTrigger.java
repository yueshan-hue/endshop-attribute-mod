package com.endshop.job.skill.chain;

import com.endshop.job.combat.ComboSystem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 连击数触发条件 - 连击数达到指定数量时触发
 */
public class ComboCountTrigger implements ChainSkillTrigger {
    
    private final int requiredComboCount;
    
    public ComboCountTrigger(int requiredComboCount) {
        this.requiredComboCount = requiredComboCount;
    }
    
    @Override
    public boolean checkCondition(Player player, LivingEntity target) {
        ComboSystem comboSystem = com.endshop.job.combat.CombatManager.getComboSystem(player);
        if (comboSystem == null) {
            return false;
        }
        
        return comboSystem.getComboCount() >= requiredComboCount;
    }
    
    @Override
    public String getDescription() {
        return "连击数达到 " + requiredComboCount + " 次";
    }
    
    public int getRequiredComboCount() {
        return requiredComboCount;
    }
}
