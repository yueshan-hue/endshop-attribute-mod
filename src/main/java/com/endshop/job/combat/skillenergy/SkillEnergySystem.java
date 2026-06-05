package com.endshop.job.combat.skillenergy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * 技力系统 - 管理技能能量
 */
public class SkillEnergySystem {
    
    private final Map<Integer, SkillEnergy> skillEnergies = new HashMap<>();
    private float ultimateEnergy;
    private float maxUltimateEnergy;
    
    // 能量恢复率
    private float skillEnergyRegenPerTick = 0.5f;
    private float ultimateEnergyRegenPerTick = 0.1f;
    
    // 最大能量上限
    private static final float MAX_SKILL_ENERGY = 100.0f;
    private static final float MAX_ULTIMATE_ENERGY = 100.0f;
    
    public SkillEnergySystem() {
        // 初始化4个技能槽的能量
        for (int i = 0; i < 4; i++) {
            skillEnergies.put(i, new SkillEnergy(MAX_SKILL_ENERGY));
        }
        this.ultimateEnergy = 0;
        this.maxUltimateEnergy = MAX_ULTIMATE_ENERGY;
    }
    
    /**
     * 每tick更新
     */
    public void tick() {
        // 恢复所有技能能量
        for (SkillEnergy energy : skillEnergies.values()) {
            if (!energy.isFull()) {
                energy.addEnergy(skillEnergyRegenPerTick);
            }
        }
        
        // 恢复终极能量
        if (ultimateEnergy < maxUltimateEnergy) {
            ultimateEnergy = Math.min(maxUltimateEnergy, ultimateEnergy + ultimateEnergyRegenPerTick);
        }
    }
    
    /**
     * 使用技能能量
     * @param slotIndex 技能槽索引
     * @param cost 消耗能量
     * @return 是否成功使用
     */
    public boolean useSkillEnergy(int slotIndex, float cost) {
        SkillEnergy energy = skillEnergies.get(slotIndex);
        if (energy == null || !energy.hasEnough(cost)) {
            return false;
        }
        
        energy.consume(cost);
        
        // 使用技能时也能恢复终极能量
        ultimateEnergy = Math.min(maxUltimateEnergy, ultimateEnergy + ultimateEnergyRegenPerTick * 2);
        
        return true;
    }
    
    /**
     * 检查技能能量是否足够
     */
    public boolean hasSkillEnergy(int slotIndex, float cost) {
        SkillEnergy energy = skillEnergies.get(slotIndex);
        return energy != null && energy.hasEnough(cost);
    }
    
    /**
     * 使用终极技能
     * @param cost 消耗终极能量
     * @return 是否成功使用
     */
    public boolean useUltimate(float cost) {
        if (!hasUltimateEnergy(cost)) {
            return false;
        }
        
        ultimateEnergy -= cost;
        return true;
    }
    
    /**
     * 检查终极能量是否足够
     */
    public boolean hasUltimateEnergy(float cost) {
        return ultimateEnergy >= cost;
    }
    
    /**
     * 添加终极能量（通过特殊行为获得）
     */
    public void addUltimateEnergy(float amount) {
        ultimateEnergy = Math.min(maxUltimateEnergy, ultimateEnergy + amount);
    }
    
    /**
     * 获取技能能量
     */
    public float getSkillEnergy(int slotIndex) {
        SkillEnergy energy = skillEnergies.get(slotIndex);
        return energy != null ? energy.getCurrent() : 0;
    }
    
    /**
     * 获取技能能量百分比
     */
    public float getSkillEnergyPercent(int slotIndex) {
        SkillEnergy energy = skillEnergies.get(slotIndex);
        return energy != null ? energy.getPercent() : 0;
    }
    
    /**
     * 获取终极能量
     */
    public float getUltimateEnergy() {
        return ultimateEnergy;
    }
    
    /**
     * 获取终极能量百分比
     */
    public float getUltimateEnergyPercent() {
        return maxUltimateEnergy > 0 ? ultimateEnergy / maxUltimateEnergy : 0;
    }
    
    /**
     * 强制设置技能能量（用于某些效果）
     */
    public void setSkillEnergy(int slotIndex, float amount) {
        SkillEnergy energy = skillEnergies.get(slotIndex);
        if (energy != null) {
            energy.setCurrent(amount);
        }
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        
        ListTag skillList = new ListTag();
        for (Map.Entry<Integer, SkillEnergy> entry : skillEnergies.entrySet()) {
            CompoundTag skillTag = new CompoundTag();
            skillTag.putInt("slot", entry.getKey());
            skillTag.putFloat("current", entry.getValue().getCurrent());
            skillList.add(skillTag);
        }
        tag.put("skillEnergies", skillList);
        
        tag.putFloat("ultimateEnergy", ultimateEnergy);
        tag.putFloat("maxUltimateEnergy", maxUltimateEnergy);
        
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        if (tag.contains("skillEnergies", Tag.TAG_LIST)) {
            ListTag skillList = tag.getList("skillEnergies", Tag.TAG_COMPOUND);
            for (int i = 0; i < skillList.size(); i++) {
                CompoundTag skillTag = skillList.getCompound(i);
                int slot = skillTag.getInt("slot");
                float current = skillTag.getFloat("current");
                
                SkillEnergy energy = skillEnergies.get(slot);
                if (energy != null) {
                    energy.setCurrent(current);
                }
            }
        }
        
        ultimateEnergy = tag.getFloat("ultimateEnergy");
        maxUltimateEnergy = tag.getFloat("maxUltimateEnergy");
    }
    
    /**
     * 技能能量数据类
     */
    public static class SkillEnergy {
        private float current;
        private final float max;
        
        public SkillEnergy(float max) {
            this.current = max;
            this.max = max;
        }
        
        public void addEnergy(float amount) {
            current = Math.min(max, current + amount);
        }
        
        public void consume(float amount) {
            current = Math.max(0, current - amount);
        }
        
        public void setCurrent(float amount) {
            current = Math.max(0, Math.min(max, amount));
        }
        
        public boolean hasEnough(float amount) {
            return current >= amount;
        }
        
        public boolean isFull() {
            return current >= max;
        }
        
        public float getCurrent() {
            return current;
        }
        
        public float getMax() {
            return max;
        }
        
        public float getPercent() {
            return max > 0 ? current / max : 0;
        }
    }
}
