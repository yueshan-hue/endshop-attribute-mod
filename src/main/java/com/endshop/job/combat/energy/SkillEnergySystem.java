package com.endshop.job.combat.energy;

import net.minecraft.nbt.CompoundTag;

/**
 * 技能能量系统 - 管理战技、连携技和终结技的能量
 */
public class SkillEnergySystem {
    
    // 技力配置
    private float currentSkillEnergy;
    private float maxSkillEnergy;
    private float skillEnergyRegenRate; // 每tick恢复量
    
    // 终结技能量配置
    private float currentUltimateEnergy;
    private float maxUltimateEnergy;
    
    // 默认值
    private static final float DEFAULT_MAX_SKILL_ENERGY = 100.0f;
    private static final float DEFAULT_SKILL_ENERGY_REGEN = 0.2f; // 每秒4点
    private static final float DEFAULT_MAX_ULTIMATE_ENERGY = 100.0f;
    
    // 重击恢复量
    private static final float HEAVY_ATTACK_ENERGY_RESTORE = 5.0f;
    
    public SkillEnergySystem() {
        this.maxSkillEnergy = DEFAULT_MAX_SKILL_ENERGY;
        this.currentSkillEnergy = maxSkillEnergy;
        this.skillEnergyRegenRate = DEFAULT_SKILL_ENERGY_REGEN;
        this.maxUltimateEnergy = DEFAULT_MAX_ULTIMATE_ENERGY;
        this.currentUltimateEnergy = 0.0f;
    }
    
    /**
     * 每tick更新
     */
    public void tick() {
        // 技力自动恢复
        if (currentSkillEnergy < maxSkillEnergy) {
            currentSkillEnergy = Math.min(maxSkillEnergy, currentSkillEnergy + skillEnergyRegenRate);
        }
    }
    
    /**
     * 消耗技力
     * @param amount 消耗量
     * @return 是否成功
     */
    public boolean consumeSkillEnergy(float amount) {
        if (currentSkillEnergy >= amount) {
            currentSkillEnergy -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 恢复技力
     * @param amount 恢复量
     */
    public void restoreSkillEnergy(float amount) {
        currentSkillEnergy = Math.min(maxSkillEnergy, currentSkillEnergy + amount);
    }
    
    /**
     * 重击命中恢复技力
     */
    public void onHeavyAttackHit() {
        restoreSkillEnergy(HEAVY_ATTACK_ENERGY_RESTORE);
    }
    
    /**
     * 获取当前技力
     */
    public float getCurrentSkillEnergy() {
        return currentSkillEnergy;
    }
    
    /**
     * 获取最大技力
     */
    public float getMaxSkillEnergy() {
        return maxSkillEnergy;
    }
    
    /**
     * 获取技力百分比
     */
    public float getSkillEnergyPercent() {
        return maxSkillEnergy > 0 ? currentSkillEnergy / maxSkillEnergy : 0;
    }
    
    /**
     * 添加终结技能量
     * @param amount 添加量
     */
    public void addUltimateEnergy(float amount) {
        currentUltimateEnergy = Math.min(maxUltimateEnergy, currentUltimateEnergy + amount);
    }
    
    /**
     * 消耗所有终结技能量
     * @return 消耗的能量值
     */
    public float consumeAllUltimateEnergy() {
        float energy = currentUltimateEnergy;
        currentUltimateEnergy = 0;
        return energy;
    }
    
    /**
     * 检查终结技能量是否充满
     */
    public boolean isUltimateReady() {
        return currentUltimateEnergy >= maxUltimateEnergy;
    }
    
    /**
     * 获取当前终结技能量
     */
    public float getCurrentUltimateEnergy() {
        return currentUltimateEnergy;
    }
    
    /**
     * 获取最大终结技能量
     */
    public float getMaxUltimateEnergy() {
        return maxUltimateEnergy;
    }
    
    /**
     * 获取终结技能量百分比
     */
    public float getUltimateEnergyPercent() {
        return maxUltimateEnergy > 0 ? currentUltimateEnergy / maxUltimateEnergy : 0;
    }
    
    /**
     * 设置最大技力
     */
    public void setMaxSkillEnergy(float amount) {
        float oldMax = maxSkillEnergy;
        maxSkillEnergy = amount;
        // 保持当前比例
        if (oldMax > 0) {
            currentSkillEnergy = currentSkillEnergy * (maxSkillEnergy / oldMax);
        }
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("currentSkillEnergy", currentSkillEnergy);
        tag.putFloat("maxSkillEnergy", maxSkillEnergy);
        tag.putFloat("skillEnergyRegenRate", skillEnergyRegenRate);
        tag.putFloat("currentUltimateEnergy", currentUltimateEnergy);
        tag.putFloat("maxUltimateEnergy", maxUltimateEnergy);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        currentSkillEnergy = tag.getFloat("currentSkillEnergy");
        maxSkillEnergy = tag.getFloat("maxSkillEnergy");
        skillEnergyRegenRate = tag.getFloat("skillEnergyRegenRate");
        currentUltimateEnergy = tag.getFloat("currentUltimateEnergy");
        maxUltimateEnergy = tag.getFloat("maxUltimateEnergy");
    }
}
