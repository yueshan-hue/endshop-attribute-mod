package com.endshop.job.combat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * 失衡值系统 - 管理敌人的失衡状态
 */
public class ImbalanceSystem {
    
    // 最大失衡值
    private static final int MAX_IMBALANCE = 100;
    // 失衡状态持续时间（tick），5秒
    private static final int IMBALANCE_DURATION = 100;
    // 失衡值自然恢复时间（tick），10秒
    private static final int RECOVERY_TIME = 200;
    // 短时间内多次失衡的阈值（tick），30秒
    private static final int QUICK_IMBALANCE_THRESHOLD = 600;
    // 快速失衡后的衰减系数
    private static final float DECAY_FACTOR = 0.5F;
    
    private int currentImbalance = 0; // 当前失衡值
    private boolean isImbalanced = false; // 是否处于失衡状态
    private int imbalanceTimer = 0; // 失衡状态计时器
    private int lastImbalanceTick = 0; // 上次进入失衡状态的tick
    private float imbalanceAccumulationRate = 1.0F; // 失衡值累积速率
    private final ImbalanceNodeSystem nodeSystem = new ImbalanceNodeSystem(); // 失衡节点系统
    
    /**
     * 累积失衡值
     * @param target 目标实体
     * @param amount 累积量
     * @param currentTick 当前tick
     * @return 是否触发了失衡状态
     */
    public boolean addImbalance(LivingEntity target, int amount, int currentTick) {
        // 如果已经在失衡状态，不累积
        if (isImbalanced) {
            return false;
        }
        
        // 检查是否是快速失衡（短时间内多次失衡）
        if (currentTick - lastImbalanceTick < QUICK_IMBALANCE_THRESHOLD && lastImbalanceTick > 0) {
            // 降低累积效率
            imbalanceAccumulationRate = Math.max(0.2F, imbalanceAccumulationRate * DECAY_FACTOR);
        } else {
            // 逐渐恢复累积速率
            imbalanceAccumulationRate = Math.min(1.0F, imbalanceAccumulationRate + 0.01F);
        }
        
        // 应用累积速率
        int actualAmount = (int)(amount * imbalanceAccumulationRate);
        currentImbalance += actualAmount;
        
        // 检查是否触发失衡节点（在达到最大值之前）
        if (!isImbalanced && currentImbalance < MAX_IMBALANCE) {
            nodeSystem.checkAndTriggerNode(target, currentImbalance, MAX_IMBALANCE, currentTick);
        }
        
        // 检查是否达到最大失衡值
        if (currentImbalance >= MAX_IMBALANCE) {
            triggerImbalance(target, currentTick);
            return true;
        }
        
        return false;
    }
    
    /**
     * 触发失衡状态
     */
    private void triggerImbalance(LivingEntity target, int currentTick) {
        isImbalanced = true;
        imbalanceTimer = IMBALANCE_DURATION;
        lastImbalanceTick = currentTick;
        currentImbalance = 0;
        
        // 重置节点系统
        nodeSystem.onImbalanceReset();
        
        // 可以在这里添加失衡状态的视觉效果或音效
        if (!target.level().isClientSide) {
            // 播放失衡音效
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), 
                net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT, 
                target.getSoundSource(), 1.0F, 1.5F);
        }
    }
    
    /**
     * 更新失衡状态（每tick调用）
     */
    public void tick(LivingEntity entity, int currentTick) {
        if (isImbalanced) {
            // 失衡状态中
            imbalanceTimer--;
            
            if (imbalanceTimer <= 0) {
                // 失衡状态结束
                isImbalanced = false;
                currentImbalance = 0;
            }
        } else {
            // 不在失衡状态，逐渐恢复失衡值
            if (currentImbalance > 0) {
                // 每20tick(1秒)减少1点失衡值
                if (currentTick % 20 == 0) {
                    currentImbalance = Math.max(0, currentImbalance - 1);
                }
            }
        }
    }
    
    /**
     * 获取当前失衡值
     */
    public int getCurrentImbalance() {
        return currentImbalance;
    }
    
    /**
     * 获取最大失衡值
     */
    public int getMaxImbalance() {
        return MAX_IMBALANCE;
    }
    
    /**
     * 是否处于失衡状态
     */
    public boolean isImbalanced() {
        return isImbalanced;
    }
    
    /**
     * 获取失衡状态剩余时间
     */
    public int getImbalanceRemainingTime() {
        return imbalanceTimer;
    }
    
    /**
     * 获取失衡值累积速率
     */
    public float getAccumulationRate() {
        return imbalanceAccumulationRate;
    }
    
    /**
     * 获取失衡节点系统
     */
    public ImbalanceNodeSystem getNodeSystem() {
        return nodeSystem;
    }
    
    /**
     * 重置失衡系统
     */
    public void reset() {
        currentImbalance = 0;
        isImbalanced = false;
        imbalanceTimer = 0;
        lastImbalanceTick = 0;
        imbalanceAccumulationRate = 1.0F;
        nodeSystem.reset();
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.putInt("CurrentImbalance", currentImbalance);
        tag.putBoolean("IsImbalanced", isImbalanced);
        tag.putInt("ImbalanceTimer", imbalanceTimer);
        tag.putInt("LastImbalanceTick", lastImbalanceTick);
        tag.putFloat("AccumulationRate", imbalanceAccumulationRate);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        currentImbalance = tag.getInt("CurrentImbalance");
        isImbalanced = tag.getBoolean("IsImbalanced");
        imbalanceTimer = tag.getInt("ImbalanceTimer");
        lastImbalanceTick = tag.getInt("LastImbalanceTick");
        imbalanceAccumulationRate = tag.getFloat("AccumulationRate");
    }
}
