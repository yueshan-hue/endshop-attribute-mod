package com.endshop.job.damage;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 伤害类型工具类
 * 提供便捷方法创建自定义伤害来源
 * 
 * 伤害分类:
 * - 物理伤害: Minecraft 自带的 playerAttack 等
 * - 源石伤害: 冰霜、热能、电磁、自然四种元素
 * - 法术伤害: 术师/辅助干员的普通攻击及通用法术效果（独立于原版 magic）
 */
public class DamageHelper {
    
    // ========== 源石伤害 ==========
    
    /**
     * 创建冰霜伤害来源(源石-冰霜元素)
     */
    public static DamageSource frost(ServerLevel level) {
        return new DamageSource(level.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.FROST));
    }
    
    /**
     * 创建热能伤害来源(源石-热能元素)
     */
    public static DamageSource thermal(ServerLevel level) {
        return new DamageSource(level.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.THERMAL));
    }
    
    /**
     * 创建电磁伤害来源(源石-电磁元素)
     */
    public static DamageSource electromagnetic(ServerLevel level) {
        return new DamageSource(level.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.ELECTROMAGNETIC));
    }
    
    /**
     * 创建自然伤害来源(源石-自然元素)
     */
    public static DamageSource nature(ServerLevel level) {
        return new DamageSource(level.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.NATURE));
    }
    
    /**
     * 对实体造成冰霜伤害(源石-冰霜元素)
     */
    public static boolean dealFrostDamage(LivingEntity target, ServerLevel level, float amount) {
        return target.hurt(frost(level), amount);
    }
    
    /**
     * 对实体造成热能伤害(源石-热能元素)
     */
    public static boolean dealThermalDamage(LivingEntity target, ServerLevel level, float amount) {
        return target.hurt(thermal(level), amount);
    }
    
    /**
     * 对实体造成电磁伤害(源石-电磁元素)
     */
    public static boolean dealElectromagneticDamage(LivingEntity target, ServerLevel level, float amount) {
        return target.hurt(electromagnetic(level), amount);
    }
    
    /**
     * 对实体造成自然伤害(源石-自然元素)
     */
    public static boolean dealNatureDamage(LivingEntity target, ServerLevel level, float amount) {
        return target.hurt(nature(level), amount);
    }
    
    // ========== 法术伤害 ==========
    
    /**
     * 创建法术伤害来源
     * 术师/辅助干员的普通攻击及通用法术效果，独立于原版 magic 伤害，
     * 受智识属性（法术减免）影响
     */
    public static DamageSource spell(ServerLevel level) {
        return new DamageSource(level.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.SPELL));
    }
    
    /**
     * 对实体造成法术伤害
     */
    public static boolean dealSpellDamage(LivingEntity target, ServerLevel level, float amount) {
        return target.hurt(spell(level), amount);
    }
    
    /**
     * 从 LivingEntity 的 Level 自动推导 ServerLevel 并造成法术伤害
     * 仅在服务端调用时有效，客户端调用无效果
     */
    public static boolean dealSpellDamage(LivingEntity target, float amount) {
        if (target.level() instanceof ServerLevel serverLevel) {
            return target.hurt(spell(serverLevel), amount);
        }
        return false;
    }
}
