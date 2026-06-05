package com.endshop.job.sanity;

import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * 理智值系统
 * 每小时恢复40点,上限240点
 */
public class SanitySystem implements INBTSerializable<CompoundTag> {
    
    public static final int MAX_SANITY = 240;          // 理智值上限
    public static final int HOURLY_REGEN = 40;         // 每小时恢复量
    public static final int TICKS_PER_HOUR = 72000;    // 1小时 = 72000 ticks (20 ticks/秒)
    public static final int REGEN_INTERVAL = TICKS_PER_HOUR / HOURLY_REGEN; // 每1800 ticks恢复1点
    
    private int currentSanity;     // 当前理智值
    private int maxSanity;         // 最大理智值
    private int regenTimer;        // 恢复计时器
    
    public SanitySystem() {
        this.currentSanity = MAX_SANITY;
        this.maxSanity = MAX_SANITY;
        this.regenTimer = 0;
    }
    
    /**
     * 每tick更新
     */
    public void tick() {
        regenTimer++;
        
        // 达到恢复间隔且理智未满时恢复
        if (regenTimer >= REGEN_INTERVAL && currentSanity < maxSanity) {
            currentSanity = Math.min(maxSanity, currentSanity + 1);
            regenTimer = 0;
        }
    }
    
    /**
     * 消耗理智值
     * @param amount 消耗量
     * @return 是否成功消耗
     */
    public boolean consumeSanity(int amount) {
        if (currentSanity >= amount) {
            currentSanity -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 恢复理智值
     * @param amount 恢复量
     */
    public void restoreSanity(int amount) {
        currentSanity = Math.min(maxSanity, currentSanity + amount);
    }
    
    /**
     * 设置理智值
     */
    public void setSanity(int value) {
        this.currentSanity = Math.max(0, Math.min(maxSanity, value));
    }
    
    /**
     * 获取当前理智值
     */
    public int getCurrentSanity() {
        return currentSanity;
    }
    
    /**
     * 获取最大理智值
     */
    public int getMaxSanity() {
        return maxSanity;
    }
    
    /**
     * 获取理智值百分比 (0.0 - 1.0)
     */
    public float getSanityPercentage() {
        return (float) currentSanity / maxSanity;
    }
    
    /**
     * 检查是否有足够的理智值
     */
    public boolean hasEnoughSanity(int amount) {
        return currentSanity >= amount;
    }
    
    /**
     * 获取距离下次恢复的ticks
     */
    public int getTicksUntilNextRegen() {
        return REGEN_INTERVAL - regenTimer;
    }
    
    /**
     * 是否处于低理智状态 (< 60点)
     */
    public boolean isLowSanity() {
        return currentSanity < 60;
    }
    
    /**
     * 是否处于极低理智状态 (< 30点)
     */
    public boolean isCriticalSanity() {
        return currentSanity < 30;
    }
    
    @Override
    public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("currentSanity", currentSanity);
        tag.putInt("maxSanity", maxSanity);
        tag.putInt("regenTimer", regenTimer);
        return tag;
    }
    
    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
        this.currentSanity = tag.getInt("currentSanity");
        this.maxSanity = tag.getInt("maxSanity");
        this.regenTimer = tag.getInt("regenTimer");
        
        // 确保数值在合理范围内
        this.currentSanity = Math.max(0, Math.min(maxSanity, currentSanity));
    }
}
