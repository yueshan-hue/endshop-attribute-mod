package com.endshop.job.combat;

import com.endshop.job.combat.CombatManager;
import com.endshop.job.item.weapon.WeaponType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * 连击系统 - 管理普通攻击连段和重击（支持按武器类型配置）
 */
public class ComboSystem {
    
    private int comboCount = 0; // 当前连击数
    private int lastAttackTick = 0; // 上次攻击的tick
    private WeaponType currentWeaponType; // 当前武器类型
    private Integer comboTimeout = null; // 延迟初始化，避免配置未加载
    
    public ComboSystem() {
        this.currentWeaponType = null; // 默认无武器类型
    }
    
    public ComboSystem(WeaponType weaponType) {
        this();
        this.currentWeaponType = weaponType;
    }
    
    /**
     * 获取连击超时时间（延迟读取配置）
     */
    private int getComboTimeout() {
        if (comboTimeout == null) {
            try {
                comboTimeout = ComboConfig.COMBO_TIMEOUT.get();
            } catch (IllegalStateException e) {
                // 配置未加载时使用默认值
                comboTimeout = 60;
            }
        }
        return comboTimeout;
    }
    
    /**
     * 设置当前武器类型（用于获取连击配置）
     */
    public void setWeaponType(WeaponType weaponType) {
        this.currentWeaponType = weaponType;
    }
    
    /**
     * 获取当前武器类型的最大连击段数
     */
    private int getMaxCombo() {
        return ComboConfig.getMaxComboForWeapon(currentWeaponType);
    }
    
    /**
     * 执行一次攻击，返回是否为重击
     * @param attacker 攻击者
     * @param currentTick 当前tick
     * @return 是否为重击
     */
    public boolean performAttack(LivingEntity attacker, int currentTick) {
        // 检查是否超时
        if (currentTick - lastAttackTick > getComboTimeout()) {
            comboCount = 0; // 重置连击
        }
        
        // 增加连击数
        comboCount++;
        lastAttackTick = currentTick;
        
        // 判断是否为重击（最后一段）
        boolean isHeavyAttack = (comboCount >= getMaxCombo());
        
        // 如果是重击，重置连击并触发重击效果
        if (isHeavyAttack) {
            onHeavyAttack(attacker);
            comboCount = 0;
        }
        
        return isHeavyAttack;
    }
    
    /**
     * 重击命中时的处理
     */
    private void onHeavyAttack(LivingEntity attacker) {
        // 恢复战术能量
        if (attacker != null) {
            com.endshop.job.combat.energy.SkillEnergyDataAttachment energyData = 
                com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(
                    attacker instanceof net.minecraft.world.entity.player.Player ? 
                    (net.minecraft.world.entity.player.Player) attacker : null
                );
            if (energyData != null) {
                energyData.onHeavyAttackHit();
            }
        }
        
        // 给目标叠加失衡值（通过CombatManager）
        // 这个会在攻击逻辑中调用，这里只是标记重击状态
    }
    
    /**
     * 获取当前连击数
     */
    public int getComboCount() {
        return comboCount;
    }
    
    /**
     * 获取当前连击的伤害倍率
     */
    public float getDamageMultiplier() {
        int maxCombo = getMaxCombo();
        return ComboConfig.getDamageMultiplier(comboCount, maxCombo);
    }
    
    /**
     * 获取下次攻击是否为重击
     */
    public boolean isNextAttackHeavy() {
        return comboCount >= getMaxCombo() - 1;
    }
    
    /**
     * 重置连击
     */
    public void resetCombo() {
        comboCount = 0;
    }
    
    /**
     * 更新连击超时时间（从配置重新读取）
     */
    public void updateConfig() {
        try {
            this.comboTimeout = ComboConfig.COMBO_TIMEOUT.get();
        } catch (IllegalStateException e) {
            // 配置未加载时保持null，下次使用时再读取
            this.comboTimeout = null;
        }
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.putInt("ComboCount", comboCount);
        tag.putInt("LastAttackTick", lastAttackTick);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        comboCount = tag.getInt("ComboCount");
        lastAttackTick = tag.getInt("LastAttackTick");
    }
}
