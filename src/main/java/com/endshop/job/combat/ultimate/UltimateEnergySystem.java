package com.endshop.job.combat.ultimate;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * 终结技能量系统 - 管理终结技能量积累和释放（简化版本）
 */
public class UltimateEnergySystem {
    
    private static final float MAX_ENERGY = 100.0f;  // 最大终结能量
    private static final float ENERGY_PER_ATTACK = 2.0f;  // 每次攻击恢复能量
    private static final float ENERGY_PER_DODGE = 5.0f;  // 闪避恢复能量
    private static final float ENERGY_PER_ELEMENTAL = 10.0f;  // 元素反应恢复能量
    
    private float currentEnergy = 0.0f;
    private boolean isUltimateReady = false;
    
    public UltimateEnergySystem() {}
    
    /**
     * 每tick更新
     */
    public void tick() {
        // 检查是否可以使用终结技
        isUltimateReady = currentEnergy >= MAX_ENERGY;
    }
    
    /**
     * 积累能量（攻击时）
     */
    public void onAttack() {
        addEnergy(ENERGY_PER_ATTACK);
    }
    
    /**
     * 积累能量（闪避时）
     */
    public void onDodge() {
        addEnergy(ENERGY_PER_DODGE);
    }
    
    /**
     * 积累能量（完美闪避时）
     */
    public void onPerfectDodge() {
        addEnergy(ENERGY_PER_DODGE * 2.0f);
    }
    
    /**
     * 积累能量（元素反应时）
     */
    public void onElementalReaction() {
        addEnergy(ENERGY_PER_ELEMENTAL);
    }
    
    /**
     * 添加能量
     */
    private void addEnergy(float amount) {
        currentEnergy = Math.min(MAX_ENERGY, currentEnergy + amount);
        EndshopJob.LOGGER.debug("[终结技] 能量更新: {}/{}", currentEnergy, MAX_ENERGY);
    }
    
    /**
     * 使用终结技
     * @return 是否成功释放
     */
    public boolean useUltimate(Player player) {
        if (!isUltimateReady) {
            return false;
        }
        
        // 消耗所有能量
        currentEnergy = 0.0f;
        isUltimateReady = false;
        
        // 释放终结技效果
        activateUltimate(player);
        
        EndshopJob.LOGGER.debug("[终结技] {} 释放了终结技！", player.getName().getString());
        
        return true;
    }
    
    /**
     * 激活终结技效果
     */
    private void activateUltimate(Player player) {
        // 在实际实现中，这里应该：
        // 1. 根据武器类型播放不同的终结技动画
        // 2. 对周围敌人造成大量伤害
        // 3. 播放特效和音效
        // 4. 触发事件（CombatEventSystem）
        
        // 简化版本：对周围敌人造成伤害
        float ultimateDamage = (float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 3.0f;
        
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class,
            player.getBoundingBox().inflate(10.0)
        )) {
            if (entity != player && !entity.isAlliedTo(player)) {
                entity.hurt(player.damageSources().playerAttack(player), ultimateDamage);
            }
        }
        
        // TODO: 触发战斗事件（待任务43完善后启用）
        // CombatEventSystem.getInstance().triggerEvent(
        //     CombatEventType.ULTIMATE_ACTIVATED,
        //     player,
        //     null
        // );
    }
    
    /**
     * 获取当前能量
     */
    public float getCurrentEnergy() {
        return currentEnergy;
    }
    
    /**
     * 获取最大能量
     */
    public float getMaxEnergy() {
        return MAX_ENERGY;
    }
    
    /**
     * 获取能量百分比
     */
    public float getEnergyPercent() {
        return currentEnergy / MAX_ENERGY;
    }
    
    /**
     * 检查是否可以使用终结技
     */
    public boolean isUltimateReady() {
        return isUltimateReady;
    }
    
    /**
     * 获取当前能量槽数量（0-5）
     */
    public int getEnergyBars() {
        return (int) (getEnergyPercent() * 5.0f);
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("currentEnergy", currentEnergy);
        tag.putBoolean("isUltimateReady", isUltimateReady);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        currentEnergy = tag.getFloat("currentEnergy");
        isUltimateReady = tag.getBoolean("isUltimateReady");
    }
}
