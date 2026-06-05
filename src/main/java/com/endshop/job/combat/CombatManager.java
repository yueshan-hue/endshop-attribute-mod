package com.endshop.job.combat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * 战斗系统管理器 - 统一管理连击、失衡和碎甲系统
 */
public class CombatManager {
    
    private final ComboSystem comboSystem;
    private final ImbalanceSystem imbalanceSystem;
    private final ArmorBreakSystem armorBreakSystem;
    
    public CombatManager() {
        this.comboSystem = new ComboSystem();
        this.imbalanceSystem = new ImbalanceSystem();
        this.armorBreakSystem = new ArmorBreakSystem();
    }
    
    /**
     * 执行攻击（由攻击者调用）
     * @param attacker 攻击者
     * @param target 目标
     * @param currentTick 当前tick
     * @return 是否为重击
     */
    public boolean performAttack(LivingEntity attacker, LivingEntity target, int currentTick) {
        // 执行连击逻辑
        boolean isHeavyAttack = comboSystem.performAttack(attacker, currentTick);
        
        // 如果是重击，恢复技力并累积更多失衡值
        if (isHeavyAttack && attacker instanceof com.endshop.job.entity.EndshopEntity endshopEntity) {
            // 恢复技力（这里假设EndshopEntity有相关方法）
            // endshopEntity.addSkillEnergy(10);
            
            // 重击造成更高的失衡值
            imbalanceSystem.addImbalance(target, 25, currentTick);
        } else {
            // 普通攻击累积较少失衡值
            imbalanceSystem.addImbalance(target, 10, currentTick);
        }
        
        return isHeavyAttack;
    }
    
    /**
     * 执行碎甲攻击（消耗破防层数）
     * @param attacker 攻击者
     * @param target 目标
     * @param breakDefenseStacks 当前破防层数
     * @return 造成的总伤害
     */
    public float performArmorBreak(LivingEntity attacker, LivingEntity target, int breakDefenseStacks) {
        return armorBreakSystem.performArmorBreak(attacker, target, breakDefenseStacks);
    }
    
    /**
     * 计算碎甲伤害（不实际执行）
     * @param breakDefenseStacks 破防层数
     * @return 预期伤害值
     */
    public float calculateArmorBreakDamage(int breakDefenseStacks) {
        return armorBreakSystem.calculateArmorBreakDamage(breakDefenseStacks);
    }
    
    /**
     * 获取物理伤害提高比例（碎甲效果）
     * @return 伤害提高比例（例如0.3表示提高30%）
     */
    public float getPhysicalDamageIncrease() {
        return armorBreakSystem.getDamageIncrease();
    }
    
    /**
     * 更新战斗状态（每tick调用）
     */
    public void tick(LivingEntity entity, int currentTick) {
        imbalanceSystem.tick(entity, currentTick);
        armorBreakSystem.tick(entity, currentTick);
    }
    
    /**
     * 获取连击系统
     */
    public ComboSystem getComboSystem() {
        return comboSystem;
    }
    
    /**
     * 获取失衡系统
     */
    public ImbalanceSystem getImbalanceSystem() {
        return imbalanceSystem;
    }
    
    /**
     * 获取碎甲系统
     */
    public ArmorBreakSystem getArmorBreakSystem() {
        return armorBreakSystem;
    }
    
    /**
     * 是否处于失衡状态（用于检查目标是否可以行动）
     */
    public boolean isTargetImbalanced() {
        return imbalanceSystem.isImbalanced();
    }
    
    /**
     * 是否处于碎甲状态
     */
    public boolean isTargetArmorBroken() {
        return armorBreakSystem.isArmorBroken();
    }
    
    /**
     * 获取受到的伤害倍率（考虑失衡和碎甲效果）
     */
    public float getDamageMultiplier() {
        float multiplier = 1.0F;
        
        // 失衡状态下伤害增加50%
        if (imbalanceSystem.isImbalanced()) {
            multiplier *= 1.5F;
        }
        
        // 碎甲状态下物理伤害额外增加
        float armorBreakIncrease = armorBreakSystem.getDamageIncrease();
        if (armorBreakIncrease > 0) {
            multiplier *= (1.0F + armorBreakIncrease);
        }
        
        return multiplier;
    }
    
    /**
     * 从实体获取失衡系统（静态辅助方法）
     */
    public static ImbalanceSystem getImbalanceSystem(LivingEntity entity) {
        return com.endshop.job.data.CombatDataAttachment.get(entity).getImbalanceSystem();
    }
    
    /**
     * 从实体获取连击系统（静态辅助方法）
     */
    public static ComboSystem getComboSystem(LivingEntity entity) {
        return com.endshop.job.data.CombatDataAttachment.get(entity).getComboSystem();
    }
    
    /**
     * 重置战斗系统
     */
    public void reset() {
        comboSystem.resetCombo();
        imbalanceSystem.reset();
        armorBreakSystem.reset();
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.put("ComboSystem", comboSystem.saveToNBT(new CompoundTag()));
        tag.put("ImbalanceSystem", imbalanceSystem.saveToNBT(new CompoundTag()));
        tag.put("ArmorBreakSystem", armorBreakSystem.saveToNBT(new CompoundTag()));
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        if (tag.contains("ComboSystem")) {
            comboSystem.loadFromNBT(tag.getCompound("ComboSystem"));
        }
        if (tag.contains("ImbalanceSystem")) {
            imbalanceSystem.loadFromNBT(tag.getCompound("ImbalanceSystem"));
        }
        if (tag.contains("ArmorBreakSystem")) {
            armorBreakSystem.loadFromNBT(tag.getCompound("ArmorBreakSystem"));
        }
    }
}
