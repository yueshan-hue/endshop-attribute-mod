package com.endshop.job.combat.energy;

import com.endshop.job.item.weapon.WeaponType;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 战术能量系统 - 终末地风格3格战术能量 + 终极能量
 * 存储于玩家Capability，全小队共享
 */
public class TacticalEnergySystem {

    // NBT版本号（向前兼容）
    private static final int NBT_VERSION = 2;

    // 战术能量配置
    private float currentEnergy;      // 当前能量（0-3，每段33.33）
    private static final float MAX_ENERGY = 3.0f;  // 3格能量
    private static final float ENERGY_PER_BAR = 1.0f;  // 每格能量值

    // 自动恢复配置
    private static final float ENERGY_REGEN_RATE = 0.05f;  // 每tick恢复量（约6.7秒回满）
    private int tickCounter = 0;

    // 重击/完美闪避恢复量
    private static final float HEAVY_ATTACK_RESTORE = 1.0f;  // 重击恢复1格
    private static final float PERFECT_DODGE_RESTORE = 1.0f;  // 完美闪避恢复1格

    // 战技消耗
    private static final float SKILL_COST = 1.0f;  // 战技消耗1格

    // 终极能量
    private float ultimateEnergy = 0.0f;
    private static final float MAX_ULTIMATE_ENERGY = 100.0f;
    /** 每 tick 被动恢复终结能量（约 5 秒回满） */
    private static final float ULTIMATE_REGEN_PER_TICK = 0.04f;
    /** 重击/闪避等行为补充的终结能量 */
    private static final float ULTIMATE_GAIN_ON_HEAVY = 4.0f;
    private static final float ULTIMATE_GAIN_ON_PERFECT_DODGE = 8.0f;

    // 溢出转换比例：超出最大战术能量的部分以50%比例转化为终极能量
    private static final float OVERFLOW_TO_ULTIMATE_RATE = 0.5f;

    // 武器类型恢复倍率
    private static final Map<WeaponType, Float> WEAPON_REGEN_MULTIPLIERS = Map.of(
        WeaponType.SINGLE_SWORD, 1.0f,
        WeaponType.TWO_HANDED_SWORD, 0.8f,
        WeaponType.PISTOL, 1.2f,
        WeaponType.CASTING_UNIT, 0.9f,
        WeaponType.POLEARM, 1.0f,
        WeaponType.PICKAXE, 0.7f,
        WeaponType.AXE, 1.1f,
        WeaponType.SHOVEL, 0.7f,
        WeaponType.HOE, 0.6f
    );

    // 缓存的武器类型
    private WeaponType cachedWeaponType = WeaponType.SINGLE_SWORD;

    // 能量变化监听器
    private final List<EnergyChangeListener> energyChangeListeners = new ArrayList<>();

    /**
     * 能量变化监听器接口
     */
    @FunctionalInterface
    public interface EnergyChangeListener {
        void onEnergyChanged(float oldEnergy, float newEnergy, float ultimateEnergy);
    }

    /**
     * 注册能量变化监听器
     */
    public void addEnergyChangeListener(EnergyChangeListener listener) {
        energyChangeListeners.add(listener);
    }

    /**
     * 移除能量变化监听器
     */
    public void removeEnergyChangeListener(EnergyChangeListener listener) {
        energyChangeListeners.remove(listener);
    }

    /**
     * 通知所有监听器
     */
    private void notifyEnergyChanged(float oldEnergy, float newEnergy) {
        for (EnergyChangeListener listener : energyChangeListeners) {
            listener.onEnergyChanged(oldEnergy, newEnergy, ultimateEnergy);
        }
    }
    
    public TacticalEnergySystem() {
        this.currentEnergy = MAX_ENERGY;  // 初始满能量
    }
    
    /**
     * 每tick更新（自动恢复，受武器类型倍率影响）
     */
    public void tick() {
        tickCounter++;

        // 获取当前武器类型的恢复倍率
        float multiplier = getRegenMultiplier();

        // 自动恢复能量（应用武器类型倍率）
        if (currentEnergy < MAX_ENERGY) {
            float oldEnergy = currentEnergy;
            float regenAmount = ENERGY_REGEN_RATE * multiplier;
            currentEnergy = Math.min(MAX_ENERGY, currentEnergy + regenAmount);
            if (currentEnergy != oldEnergy) {
                notifyEnergyChanged(oldEnergy, currentEnergy);
            }
        }

        if (ultimateEnergy < MAX_ULTIMATE_ENERGY) {
            float oldUltimate = ultimateEnergy;
            ultimateEnergy = Math.min(MAX_ULTIMATE_ENERGY, ultimateEnergy + ULTIMATE_REGEN_PER_TICK);
            if (ultimateEnergy != oldUltimate) {
                notifyEnergyChanged(currentEnergy, currentEnergy);
            }
        }
    }

    /**
     * 获取当前武器类型的能量恢复倍率
     */
    public float getRegenMultiplier() {
        return WEAPON_REGEN_MULTIPLIERS.getOrDefault(cachedWeaponType, 1.0f);
    }

    /**
     * 设置武器类型（影响能量恢复速率）
     */
    public void setWeaponType(WeaponType type) {
        this.cachedWeaponType = type;
    }

    /**
     * 获取当前武器类型
     */
    public WeaponType getCachedWeaponType() {
        return cachedWeaponType;
    }
    
    /**
     * 消耗能量释放战技
     * @return 是否成功释放（能量是否足够）
     */
    public boolean consumeForSkill() {
        if (currentEnergy >= SKILL_COST) {
            currentEnergy -= SKILL_COST;
            return true;
        }
        return false;
    }
    
    /**
     * 消耗指定量战术能量（供外部调用）
     * @return 是否成功消耗
     */
    public boolean consumeSkillEnergy(float cost) {
        if (currentEnergy >= cost) {
            currentEnergy -= cost;
            return true;
        }
        return false;
    }
    
    /**
     * 恢复（增加）战术能量，超出最大值的部分以50%比例转化为终极能量
     */
    public void restoreSkillEnergy(float amount) {
        float oldEnergy = currentEnergy;
        float newEnergy = currentEnergy + amount;

        if (newEnergy > MAX_ENERGY) {
            // 计算溢出量并转化为终极能量
            float overflow = newEnergy - MAX_ENERGY;
            currentEnergy = MAX_ENERGY;
            float ultimateGain = overflow * OVERFLOW_TO_ULTIMATE_RATE;
            if (ultimateGain > 0) {
                addUltimateEnergy(ultimateGain);
            }
        } else {
            currentEnergy = newEnergy;
        }
        if (currentEnergy != oldEnergy) {
            notifyEnergyChanged(oldEnergy, currentEnergy);
        }
    }
    
    /**
     * 增加终极能量
     */
    public void addUltimateEnergy(float amount) {
        if (amount <= 0) {
            return;
        }
        float old = this.ultimateEnergy;
        this.ultimateEnergy = Math.min(MAX_ULTIMATE_ENERGY, this.ultimateEnergy + amount);
        if (this.ultimateEnergy != old) {
            notifyEnergyChanged(currentEnergy, currentEnergy);
        }
    }

    /**
     * 释放终结技：消耗全部终结能量，不消耗技力。
     */
    public boolean consumeUltimateEnergy() {
        if (!isUltimateReady()) {
            return false;
        }
        this.ultimateEnergy = 0.0f;
        notifyEnergyChanged(currentEnergy, currentEnergy);
        return true;
    }

    public void fillUltimateEnergy() {
        this.ultimateEnergy = MAX_ULTIMATE_ENERGY;
        notifyEnergyChanged(currentEnergy, currentEnergy);
    }

    public void setUltimateEnergy(float energy) {
        float old = this.ultimateEnergy;
        this.ultimateEnergy = Math.max(0, Math.min(MAX_ULTIMATE_ENERGY, energy));
        if (this.ultimateEnergy != old) {
            notifyEnergyChanged(currentEnergy, currentEnergy);
        }
    }
    
    /**
     * 获取终极能量值
     */
    public float getUltimateEnergy() {
        return ultimateEnergy;
    }
    
    /**
     * 获取终极能量百分比
     */
    public float getUltimateEnergyPercent() {
        return MAX_ULTIMATE_ENERGY > 0 ? ultimateEnergy / MAX_ULTIMATE_ENERGY : 0;
    }
    
    /**
     * 检查终极能量是否已满
     */
    public boolean isUltimateReady() {
        return ultimateEnergy >= MAX_ULTIMATE_ENERGY;
    }
    
    /**
     * 重击命中时恢复能量（含溢出转换）
     */
    public void onHeavyAttackHit() {
        restoreSkillEnergy(HEAVY_ATTACK_RESTORE);
        addUltimateEnergy(ULTIMATE_GAIN_ON_HEAVY);
    }

    /**
     * 完美闪避时恢复能量（含溢出转换）
     */
    public void onPerfectDodge() {
        restoreSkillEnergy(PERFECT_DODGE_RESTORE);
        addUltimateEnergy(ULTIMATE_GAIN_ON_PERFECT_DODGE);
    }
    
    /**
     * 获取当前能量值（0-3）
     */
    public float getCurrentEnergy() {
        return currentEnergy;
    }
    
    /**
     * 获取当前能量格数（整数，0-3）
     */
    public int getEnergyBars() {
        return (int) Math.floor(currentEnergy);
    }
    
    /**
     * 获取当前能量百分比（用于UI显示）
     */
    public float getEnergyPercent() {
        return MAX_ENERGY > 0 ? currentEnergy / MAX_ENERGY : 0;
    }
    
    /**
     * 检查是否有足够能量释放战技
     */
    public boolean canUseSkill() {
        return currentEnergy >= SKILL_COST;
    }
    
    /**
     * 获取最大能量值
     */
    public float getMaxEnergy() {
        return MAX_ENERGY;
    }
    
    /**
     * 直接设置能量（用于网络同步）
     */
    public void setEnergy(float energy) {
        float oldEnergy = this.currentEnergy;
        this.currentEnergy = Math.max(0, Math.min(MAX_ENERGY, energy));
        if (this.currentEnergy != oldEnergy) {
            notifyEnergyChanged(oldEnergy, this.currentEnergy);
        }
    }
    
    /**
     * 恢复满能量（用于特殊场景）
     */
    public void fillEnergy() {
        this.currentEnergy = MAX_ENERGY;
    }
    
    /**
     * 获取战技消耗（常量）
     */
    public static float getSkillCost() {
        return SKILL_COST;
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("nbtVersion", NBT_VERSION);
        tag.putFloat("currentEnergy", currentEnergy);
        tag.putFloat("ultimateEnergy", ultimateEnergy);
        tag.putString("weaponType", cachedWeaponType.getId());
        return tag;
    }

    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        if (tag != null) {
            int version = tag.contains("nbtVersion") ? tag.getInt("nbtVersion") : 1;
            currentEnergy = tag.contains("currentEnergy") ? tag.getFloat("currentEnergy") : MAX_ENERGY;
            ultimateEnergy = tag.contains("ultimateEnergy") ? tag.getFloat("ultimateEnergy") : 0.0f;

            // 加载武器类型（v2+）
            if (version >= 2 && tag.contains("weaponType")) {
                String weaponId = tag.getString("weaponType");
                try {
                    cachedWeaponType = WeaponType.valueOf(weaponId.toUpperCase());
                } catch (IllegalArgumentException e) {
                    cachedWeaponType = WeaponType.SINGLE_SWORD;
                }
            } else {
                cachedWeaponType = WeaponType.SINGLE_SWORD;
            }
        } else {
            currentEnergy = MAX_ENERGY;
            ultimateEnergy = 0.0f;
            cachedWeaponType = WeaponType.SINGLE_SWORD;
        }
    }
}
