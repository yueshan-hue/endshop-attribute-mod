package com.endshop.job.combat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * 碎甲系统 - 消耗破防层数造成持续易伤效果
 */
public class ArmorBreakSystem {
    
    // 基础碎甲伤害
    private static final float BASE_ARMOR_BREAK_DAMAGE = 8.0F;
    // 每层破防增加的额外伤害
    private static final float DAMAGE_PER_STACK = 6.0F;
    // 基础持续时间（tick），2秒
    private static final int BASE_DURATION = 40;
    // 每层破防增加的持续时间（tick）
    private static final int DURATION_PER_STACK = 20;
    // 基础物理伤害提高比例（20%）
    private static final float BASE_DAMAGE_INCREASE = 0.2F;
    // 每层破防增加的伤害提高比例（10%）
    private static final float DAMAGE_INCREASE_PER_STACK = 0.1F;
    // 最大破防层数
    private static final int MAX_BREAK_DEFENSE = 4;
    
    private boolean isArmorBroken = false; // 是否处于碎甲状态
    private int armorBreakTimer = 0; // 碎甲计时器
    private float damageIncrease = 0.0F; // 当前物理伤害提高比例
    
    /**
     * 执行碎甲攻击
     * @param attacker 攻击者
     * @param target 目标
     * @param breakDefenseStacks 当前破防层数
     * @return 造成的总伤害
     */
    public float performArmorBreak(LivingEntity attacker, LivingEntity target, int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            // 没有破防层数，无法触发碎甲
            return 0.0F;
        }
        
        // 计算碎甲伤害：基础伤害 + 破防层数 × 每层伤害
        float totalDamage = BASE_ARMOR_BREAK_DAMAGE + (breakDefenseStacks * DAMAGE_PER_STACK);
        
        // 造成伤害
        target.hurt(target.damageSources().mobAttack(attacker), totalDamage);
        
        // 应用碎甲效果
        applyArmorBreakEffect(target, breakDefenseStacks);
        
        // 播放碎甲音效和粒子效果
        if (!target.level().isClientSide) {
            // 播放盔甲破碎音效
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON.value(),
                target.getSoundSource(), 1.0F, 0.6F);
            
            // 生成碎裂粒子效果
            spawnArmorBreakParticles(target);
        }
        
        return totalDamage;
    }
    
    /**
     * 应用碎甲效果（持续时间和易伤）
     */
    private void applyArmorBreakEffect(LivingEntity target, int breakDefenseStacks) {
        // 计算持续时间：基础时间 + 层数 × 每层时间
        int duration = BASE_DURATION + (breakDefenseStacks * DURATION_PER_STACK);
        
        // 计算伤害提高比例：基础比例 + 层数 × 每层比例
        damageIncrease = BASE_DAMAGE_INCREASE + (breakDefenseStacks * DAMAGE_INCREASE_PER_STACK);
        
        // 设置碎甲状态
        isArmorBroken = true;
        armorBreakTimer = duration;
        
        System.out.println("§e碎甲效果：持续" + (duration / 20.0F) + "秒，物理伤害提高" + (damageIncrease * 100) + "%");
    }
    
    /**
     * 生成碎甲粒子效果
     */
    private void spawnArmorBreakParticles(LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() / 2.0;
        double z = target.getZ();
        
        // 生成爆炸粒子（模拟盔甲碎片）
        for (int i = 0; i < 15; i++) {
            double offsetX = (target.level().random.nextDouble() - 0.5) * 1.2;
            double offsetY = (target.level().random.nextDouble() - 0.5) * 1.2;
            double offsetZ = (target.level().random.nextDouble() - 0.5) * 1.2;
            
            target.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.CRIT,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                offsetX * 0.1,
                offsetY * 0.1 + 0.2,
                offsetZ * 0.1
            );
        }
        
        // 生成火花粒子
        for (int i = 0; i < 10; i++) {
            double angle = (Math.PI * 2 * i) / 10;
            double radius = 0.8;
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            
            target.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.FLAME,
                px,
                y,
                pz,
                0.0,
                0.15,
                0.0
            );
        }
    }
    
    /**
     * 更新碎甲状态（每tick调用）
     */
    public void tick(LivingEntity entity, int currentTick) {
        if (isArmorBroken) {
            armorBreakTimer--;
            
            if (armorBreakTimer <= 0) {
                // 碎甲效果结束
                endArmorBreak();
            }
        }
    }
    
    /**
     * 结束碎甲效果
     */
    private void endArmorBreak() {
        isArmorBroken = false;
        armorBreakTimer = 0;
        damageIncrease = 0.0F;
    }
    
    /**
     * 获取物理伤害提高比例
     * @return 伤害提高比例（例如0.3表示提高30%）
     */
    public float getDamageIncrease() {
        return isArmorBroken ? damageIncrease : 0.0F;
    }
    
    /**
     * 是否处于碎甲状态
     */
    public boolean isArmorBroken() {
        return isArmorBroken;
    }
    
    /**
     * 获取碎甲剩余时间
     */
    public int getArmorBreakRemainingTime() {
        return armorBreakTimer;
    }
    
    /**
     * 计算碎甲伤害（不实际执行）
     * @param breakDefenseStacks 破防层数
     * @return 预期伤害值
     */
    public float calculateArmorBreakDamage(int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            return 0.0F;
        }
        return BASE_ARMOR_BREAK_DAMAGE + (breakDefenseStacks * DAMAGE_PER_STACK);
    }
    
    /**
     * 计算碎甲持续时间
     * @param breakDefenseStacks 破防层数
     * @return 持续时间（tick）
     */
    public int calculateDuration(int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            return 0;
        }
        return BASE_DURATION + (breakDefenseStacks * DURATION_PER_STACK);
    }
    
    /**
     * 计算伤害提高比例
     * @param breakDefenseStacks 破防层数
     * @return 伤害提高比例
     */
    public float calculateDamageIncrease(int breakDefenseStacks) {
        if (breakDefenseStacks <= 0) {
            return 0.0F;
        }
        return BASE_DAMAGE_INCREASE + (breakDefenseStacks * DAMAGE_INCREASE_PER_STACK);
    }
    
    /**
     * 重置碎甲系统
     */
    public void reset() {
        isArmorBroken = false;
        armorBreakTimer = 0;
        damageIncrease = 0.0F;
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        tag.putBoolean("IsArmorBroken", isArmorBroken);
        tag.putInt("ArmorBreakTimer", armorBreakTimer);
        tag.putFloat("DamageIncrease", damageIncrease);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        isArmorBroken = tag.getBoolean("IsArmorBroken");
        armorBreakTimer = tag.getInt("ArmorBreakTimer");
        damageIncrease = tag.getFloat("DamageIncrease");
    }
}
