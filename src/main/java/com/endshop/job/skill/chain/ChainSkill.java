package com.endshop.job.skill.chain;

import com.endshop.job.EndshopJob;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * 连携技 - 满足特定条件时自动触发，无需消耗技力，有冷却
 */
public class ChainSkill {
    
    private final String id;
    private final String name;
    private final List<ChainSkillTrigger> triggers;
    private final float cooldownTicks;
    private float currentCooldown;
    private final boolean requiresTarget;
    
    public ChainSkill(String id, String name, float cooldownSeconds, boolean requiresTarget) {
        this.id = id;
        this.name = name;
        this.triggers = new ArrayList<>();
        this.cooldownTicks = cooldownSeconds * 20.0f; // 转换为tick
        this.currentCooldown = 0;
        this.requiresTarget = requiresTarget;
    }
    
    /**
     * 添加触发条件
     */
    public ChainSkill addTrigger(ChainSkillTrigger trigger) {
        triggers.add(trigger);
        return this;
    }
    
    /**
     * 检查是否可以触发连携技
     */
    public boolean canTrigger(Player player, LivingEntity target) {
        // 检查冷却
        if (currentCooldown > 0) {
            return false;
        }
        
        // 检查是否需要目标
        if (requiresTarget && target == null) {
            return false;
        }
        
        // 检查所有触发条件
        for (ChainSkillTrigger trigger : triggers) {
            if (!trigger.checkCondition(player, target)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 触发连携技
     * @return 是否成功触发
     */
    public boolean trigger(Player player, LivingEntity target) {
        if (!canTrigger(player, target)) {
            return false;
        }
        
        // 执行连携技效果
        executeEffect(player, target);
        
        // 设置冷却
        currentCooldown = cooldownTicks;
        
        // 发送提示消息
        player.sendSystemMessage(
            Component.literal("§b§l✦ 连携技触发：§r" + name)
        );
        
        EndshopJob.LOGGER.debug("[连携技] 玩家 {} 触发了连携技 {}", 
                player.getName().getString(), name);
        
        return true;
    }
    
    /**
     * 执行连携技效果（子类重写）
     */
    protected void executeEffect(Player player, LivingEntity target) {
        // 基础实现：对目标造成伤害并恢复能量
        if (target != null) {
            float damage = 10.0f;
            target.hurt(target.damageSources().playerAttack(player), damage);
        }
        
        // 恢复终极能量
        var energyData = com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(player);
        if (energyData != null) {
            energyData.getTacticalEnergySystem().addUltimateEnergy(20.0f);
        }
    }
    
    /**
     * 每tick更新冷却
     */
    public void tick() {
        if (currentCooldown > 0) {
            currentCooldown--;
        }
    }
    
    /**
     * 获取冷却进度（0.0-1.0）
     */
    public float getCooldownProgress() {
        if (cooldownTicks <= 0) return 1.0f;
        return 1.0f - (currentCooldown / cooldownTicks);
    }
    
    /**
     * 检查是否在冷却中
     */
    public boolean isOnCooldown() {
        return currentCooldown > 0;
    }
    
    /**
     * 重置冷却
     */
    public void resetCooldown() {
        currentCooldown = 0;
    }
    
    /**
     * 强制设置冷却
     */
    public void setCooldown(float seconds) {
        currentCooldown = seconds * 20.0f;
    }
    
    // =================== Getter ===================
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public float getCooldownSeconds() {
        return cooldownTicks / 20.0f;
    }
    
    public float getCurrentCooldownSeconds() {
        return currentCooldown / 20.0f;
    }
    
    public boolean requiresTarget() {
        return requiresTarget;
    }
    
    public List<ChainSkillTrigger> getTriggers() {
        return new ArrayList<>(triggers);
    }
}
