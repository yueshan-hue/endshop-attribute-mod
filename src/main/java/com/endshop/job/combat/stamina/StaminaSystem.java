package com.endshop.job.combat.stamina;

import com.endshop.job.combat.parry.ParrySystem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 体力系统 - 管理闪避、冲刺、格挡和弹反（添加无敌帧支持）
 */
public class StaminaSystem {
    
    private float currentStamina;
    private float maxStamina;
    private float staminaRegenRate; // 每tick恢复量
    private float staminaRegenDelay; // 消耗后恢复延迟(tick)
    private float timeSinceLastUse;
    
    // 无敌帧
    private int invincibilityTicks = 0; // 无敌帧剩余tick数
    private static final int DODGE_INVINCIBILITY_TICKS = 8; // 闪避无敌帧（0.4秒）
    private static final int PERFECT_DODGE_INVINCIBILITY_TICKS = 12; // 完美闪避无敌帧（0.6秒）
    
    // 格挡相关
    private boolean isBlocking = false; // 是否正在格挡
    private int blockDuration = 0; // 格挡持续tick数
    private int blockCooldown = 0; // 格挡冷却
    private static final int BLOCK_DURATION_MAX = 20; // 最大格挡持续时间（1秒）
    private static final int BLOCK_COOLDOWN_TICKS = 10; // 格挡后冷却（0.5秒）
    
    // 弹反相关
    private boolean parryWindow = false; // 是否处于弹反窗口
    private int parryWindowTicks = 0; // 弹反窗口剩余tick数
    private static final int PARRY_WINDOW_DURATION = 6; // 弹反窗口持续时间（0.3秒）
    
    // 消耗配置
    private static final float DASH_STAMINA_COST = 15.0f;
    private static final float DODGE_STAMINA_COST = 25.0f;
    private static final float BLOCK_STAMINA_COST = 5.0f; // 每秒消耗
    private static final float PERFECT_DODGE_STAMINA_COST = 35.0f;
    private static final float PARRY_STAMINA_COST = 10.0f; // 弹反消耗较少
    
    // 恢复配置
    private static final float BASE_STAMINA_REGEN = 0.5f;
    private static final float STAMINA_REGEN_DELAY_TICKS = 40; // 2秒
    
    // 最大体力上限
    private static final float MAX_STAMINA_CAP = 100.0f;
    
    // 格挡伤害减免
    private static final float BLOCK_DAMAGE_REDUCTION = 0.7f; // 格挡减免70%伤害
    private static final float PERFECT_PARRY_DAMAGE_REDUCTION = 1.0f; // 完美弹反免疫所有伤害
    
    public StaminaSystem() {
        this.maxStamina = MAX_STAMINA_CAP;
        this.currentStamina = maxStamina;
        this.staminaRegenRate = BASE_STAMINA_REGEN;
        this.staminaRegenDelay = 0;
        this.timeSinceLastUse = STAMINA_REGEN_DELAY_TICKS + 1;
    }
    
    public StaminaSystem(float maxStamina) {
        this();
        this.maxStamina = Math.min(maxStamina, MAX_STAMINA_CAP);
        this.currentStamina = this.maxStamina;
    }
    
    /**
     * 开始格挡
     * @return 是否成功开始格挡
     */
    public boolean startBlock() {
        if (isBlocking) {
            return true; // 已经在格挡中
        }
        
        if (blockCooldown > 0) {
            return false; // 格挡冷却中
        }
        
        if (currentStamina < BLOCK_STAMINA_COST) {
            return false; // 体力不足
        }
        
        isBlocking = true;
        blockDuration = 0;
        consumeStamina(BLOCK_STAMINA_COST);
        
        return true;
    }
    
    /**
     * 结束格挡
     */
    public void endBlock() {
        if (!isBlocking) {
            return;
        }
        
        isBlocking = false;
        blockCooldown = BLOCK_COOLDOWN_TICKS;
    }
    
    /**
     * 尝试弹反（在格挡状态下检测）
     * @param player 玩家
     * @param currentTick 当前tick
     * @return 弹反结果
     */
    public ParrySystem.ParryResult attemptParry(Player player, int currentTick) {
        if (!isBlocking) {
            return ParrySystem.ParryResult.FAILED;
        }
        
        // 调用ParrySystem检测完美弹反
        ParrySystem.ParryResult result = ParrySystem.getInstance()
            .attemptParry(player, currentTick);
        
        if (result == ParrySystem.ParryResult.PERFECT_PARRY) {
            // 完美弹反消耗较少体力
            consumeStamina(PARRY_STAMINA_COST);
            parryWindow = true;
            parryWindowTicks = PARRY_WINDOW_DURATION;
        }
        
        return result;
    }
    
    /**
     * 计算格挡伤害减免
     * @return 伤害减免比例（0.0-1.0）
     */
    public float getDamageReduction() {
        if (!isBlocking) {
            return 0.0f;
        }
        
        if (parryWindow && parryWindowTicks > 0) {
            return PERFECT_PARRY_DAMAGE_REDUCTION; // 完美弹反免疫伤害
        }
        
        return BLOCK_DAMAGE_REDUCTION; // 普通格挡减免70%
    }
    
    /**
     * 检查是否正在格挡
     */
    public boolean isBlocking() {
        return isBlocking;
    }
    
    /**
     * 检查是否处于弹反窗口
     */
    public boolean isParryWindow() {
        return parryWindow && parryWindowTicks > 0;
    }
    
    /**
     * 每tick更新
     */
    public void tick() {
        timeSinceLastUse++;
        
        // 无敌帧递减
        if (invincibilityTicks > 0) {
            invincibilityTicks--;
        }
        
        // 格挡状态更新
        if (isBlocking) {
            blockDuration++;
            if (blockDuration >= BLOCK_DURATION_MAX) {
                endBlock(); // 格挡超时自动结束
            }
        }
        
        // 格挡冷却递减
        if (blockCooldown > 0) {
            blockCooldown--;
        }
        
        // 弹反窗口递减
        if (parryWindow && parryWindowTicks > 0) {
            parryWindowTicks--;
            if (parryWindowTicks <= 0) {
                parryWindow = false;
            }
        }
        
        // 延迟后开始恢复
        if (timeSinceLastUse >= staminaRegenDelay) {
            currentStamina = Math.min(maxStamina, currentStamina + staminaRegenRate);
        }
    }
    
    /**
     * 执行闪避
     * @return 是否成功闪避
     */
    public boolean dodge() {
        if (!canDodge()) {
            return false;
        }
        
        consumeStamina(DODGE_STAMINA_COST);
        this.invincibilityTicks = DODGE_INVINCIBILITY_TICKS;
        return true;
    }
    
    /**
     * 执行完美闪避（更远的位移，无敌帧更长）
     * @return 是否成功完美闪避
     */
    public boolean perfectDodge() {
        if (!canPerfectDodge()) {
            return false;
        }
        
        consumeStamina(PERFECT_DODGE_STAMINA_COST);
        this.invincibilityTicks = PERFECT_DODGE_INVINCIBILITY_TICKS;
        return true;
    }
    
    /**
     * 检查是否处于无敌帧
     */
    public boolean isInvincible() {
        return invincibilityTicks > 0;
    }
    
    /**
     * 获取剩余无敌帧
     */
    public int getInvincibilityTicks() {
        return invincibilityTicks;
    }
    
    /**
     * 执行冲刺
     * @return 是否成功冲刺
     */
    public boolean dash() {
        if (!canDash()) {
            return false;
        }
        
        consumeStamina(DASH_STAMINA_COST);
        return true;
    }
    
    /**
     * 执行格挡
     * @param duration 格挡持续时间
     * @return 是否成功开始格挡
     */
    public boolean startBlock(int duration) {
        float cost = BLOCK_STAMINA_COST * duration / 20.0f; // 每秒消耗
        if (!canBlock(cost)) {
            return false;
        }
        
        consumeStamina(cost);
        return true;
    }
    
    /**
     * 消耗体力
     */
    public void consumeStamina(float amount) {
        currentStamina = Math.max(0, currentStamina - amount);
        timeSinceLastUse = 0;
    }
    
    /**
     * 恢复体力
     */
    public void restoreStamina(float amount) {
        currentStamina = Math.min(maxStamina, currentStamina + amount);
    }
    
    /**
     * 设置最大体力
     */
    public void setMaxStamina(float amount) {
        float oldMax = maxStamina;
        maxStamina = Math.min(amount, MAX_STAMINA_CAP);
        // 保持当前体力比例
        currentStamina = currentStamina * (maxStamina / oldMax);
    }
    
    /**
     * 检查是否能闪避
     */
    public boolean canDodge() {
        return currentStamina >= DODGE_STAMINA_COST;
    }
    
    /**
     * 检查是否能完美闪避
     */
    public boolean canPerfectDodge() {
        return currentStamina >= PERFECT_DODGE_STAMINA_COST;
    }
    
    /**
     * 检查是否能冲刺
     */
    public boolean canDash() {
        return currentStamina >= DASH_STAMINA_COST;
    }
    
    /**
     * 检查是否能格挡
     */
    public boolean canBlock(float cost) {
        return currentStamina >= cost;
    }
    
    /**
     * 获取当前体力
     */
    public float getCurrentStamina() {
        return currentStamina;
    }
    
    /**
     * 获取最大体力
     */
    public float getMaxStamina() {
        return maxStamina;
    }
    
    /**
     * 获取体力百分比
     */
    public float getStaminaPercent() {
        return maxStamina > 0 ? currentStamina / maxStamina : 0;
    }
    
    /**
     * 是否处于体力恢复中
     */
    public boolean isRecovering() {
        return timeSinceLastUse >= staminaRegenDelay && currentStamina < maxStamina;
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("currentStamina", currentStamina);
        tag.putFloat("maxStamina", maxStamina);
        tag.putFloat("staminaRegenRate", staminaRegenRate);
        tag.putFloat("timeSinceLastUse", timeSinceLastUse);
        tag.putInt("invincibilityTicks", invincibilityTicks);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        currentStamina = tag.getFloat("currentStamina");
        maxStamina = tag.getFloat("maxStamina");
        staminaRegenRate = tag.getFloat("staminaRegenRate");
        timeSinceLastUse = tag.getFloat("timeSinceLastUse");
        invincibilityTicks = tag.getInt("invincibilityTicks");
    }
}
