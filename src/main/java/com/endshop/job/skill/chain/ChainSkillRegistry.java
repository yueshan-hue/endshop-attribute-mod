package com.endshop.job.skill.chain;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * 连携技注册表 - 管理所有连携技
 */
public class ChainSkillRegistry {
    
    private static final ChainSkillRegistry INSTANCE = new ChainSkillRegistry();
    private final List<ChainSkill> chainSkills = new ArrayList<>();
    
    private ChainSkillRegistry() {
        registerDefaultChainSkills();
    }
    
    public static ChainSkillRegistry getInstance() {
        return INSTANCE;
    }
    
    /**
     * 注册默认连携技
     */
    private void registerDefaultChainSkills() {
        // 示例：低血量连携技
        ChainSkill lowHealthChain = new ChainSkill(
            "low_health_chain",
            "§a生命救援",
            30.0f, // 30秒冷却
            true    // 需要目标
        );
        lowHealthChain.addTrigger(new HealthPercentTrigger(0.3f)); // 血量低于30%
        chainSkills.add(lowHealthChain);
        
        // 示例：高连击连携技
        ChainSkill highComboChain = new ChainSkill(
            "high_combo_chain",
            "§b连击风暴",
            20.0f, // 20秒冷却
            true    // 需要目标
        );
        highComboChain.addTrigger(new ComboCountTrigger(10)); // 连击数达到10
        chainSkills.add(highComboChain);
    }
    
    /**
     * 注册连携技
     */
    public void registerChainSkill(ChainSkill chainSkill) {
        chainSkills.add(chainSkill);
        EndshopJob.LOGGER.info("[连携技] 注册连携技: {}", chainSkill.getName());
    }
    
    /**
     * 获取所有连携技
     */
    public List<ChainSkill> getAllChainSkills() {
        return new ArrayList<>(chainSkills);
    }
    
    /**
     * 根据ID获取连携技
     */
    public ChainSkill getChainSkill(String id) {
        for (ChainSkill skill : chainSkills) {
            if (skill.getId().equals(id)) {
                return skill;
            }
        }
        return null;
    }
    
    /**
     * 尝试触发所有可用的连携技
     * @return 触发的连携技数量
     */
    public int tryTriggerChainSkills(Player player, LivingEntity target) {
        int triggeredCount = 0;
        
        for (ChainSkill chainSkill : chainSkills) {
            if (chainSkill.trigger(player, target)) {
                triggeredCount++;
            }
        }
        
        return triggeredCount;
    }
    
    /**
     * 每tick更新所有连携技的冷却
     */
    public void tickAll() {
        for (ChainSkill chainSkill : chainSkills) {
            chainSkill.tick();
        }
    }
}
