package com.endshop.job.combat;

import net.minecraft.nbt.CompoundTag;

/**
 * 破防管理器 - 统一管理破防状态的叠加和消耗
 * 
 * 机制说明：
 * - 当敌人首次受到物理异常时，进入破防状态（不触发实际效果）
 * - 击飞和倒地可以叠加破防层数（最多4层）
 * - 猛击和碎甲会消耗所有破防层数并触发实际效果
 */
public class BreakDefenseManager {
    
    // 最大破防层数
    private static final int MAX_BREAK_DEFENSE = 4;
    
    private int breakDefenseStacks = 0; // 当前破防层数
    
    /**
     * 添加破防层数（由击飞或倒地调用）
     * @return 当前的破防层数
     */
    public int addBreakDefense() {
        if (breakDefenseStacks < MAX_BREAK_DEFENSE) {
            breakDefenseStacks++;
        }
        return breakDefenseStacks;
    }
    
    /**
     * 检查是否已破防
     * @return true表示已破防（至少有1层）
     */
    public boolean isBroken() {
        return breakDefenseStacks > 0;
    }
    
    /**
     * 获取当前破防层数
     */
    public int getStacks() {
        return breakDefenseStacks;
    }
    
    /**
     * 消耗所有破防层数（由猛击或碎甲调用）
     * @return 消耗前的破防层数
     */
    public int consumeAll() {
        int stacks = breakDefenseStacks;
        breakDefenseStacks = 0;
        return stacks;
    }
    
    /**
     * 清除破防状态
     */
    public void clear() {
        breakDefenseStacks = 0;
    }
    
    /**
     * 重置破防管理器
     */
    public void reset() {
        breakDefenseStacks = 0;
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.putInt("BreakDefenseStacks", breakDefenseStacks);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        breakDefenseStacks = tag.getInt("BreakDefenseStacks");
    }
}
