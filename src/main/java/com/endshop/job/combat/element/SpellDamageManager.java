package com.endshop.job.combat.element;

import com.endshop.job.damage.ModDamageTypes;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

/**
 * 法术伤害暂存管理器
 * 用于存储延迟应用的法术伤害（5tick后生效）
 */
public class SpellDamageManager {
    private static final SpellDamageManager INSTANCE = new SpellDamageManager();
    
    // 存储待处理的法术伤害：<实体UUID, 伤害列表>
    private final Map<UUID, List<PendingSpellDamage>> pendingDamages = new HashMap<>();
    
    private SpellDamageManager() {}
    
    public static SpellDamageManager getInstance() {
        return INSTANCE;
    }
    
    /**
     * 添加一个待处理的法术伤害
     * @param entity 目标实体
     * @param damage 伤害值
     * @param sourceName 伤害来源名称（用于显示）
     */
    public void addPendingDamage(LivingEntity entity, float damage, String sourceName) {
        UUID uuid = entity.getUUID();
        long currentTick = entity.level().getGameTime();
        
        PendingSpellDamage pendingDamage = new PendingSpellDamage(damage, sourceName, currentTick + 5);
        
        pendingDamages.computeIfAbsent(uuid, k -> new ArrayList<>()).add(pendingDamage);
    }
    
    /**
     * 每tick更新，处理到期的法术伤害
     */
    public void tick(LivingEntity entity) {
        UUID uuid = entity.getUUID();
        List<PendingSpellDamage> damages = pendingDamages.get(uuid);
        
        if (damages == null || damages.isEmpty()) return;
        
        long currentTick = entity.level().getGameTime();
        Iterator<PendingSpellDamage> iterator = damages.iterator();
        
        while (iterator.hasNext()) {
            PendingSpellDamage damage = iterator.next();
            
            if (currentTick >= damage.applyTick) {
                // 应用伤害
                applySpellDamage(entity, damage);
                iterator.remove();
            }
        }
        
        // 如果列表为空，移除该实体的记录
        if (damages.isEmpty()) {
            pendingDamages.remove(uuid);
        }
    }
    
    /**
     * 应用法术伤害
     */
    private void applySpellDamage(LivingEntity entity, PendingSpellDamage damage) {
        // 根据反应类型使用对应的伤害源
        var damageSource = getDamageSourceForReaction(entity, damage.sourceName);
        
        // 计算考虑抗性后的最终伤害
        float finalDamage = SpellDamageCalculator.calculateWithSpecificResistance(
            entity, damage.amount, damage.sourceName);
        
        // 应用伤害
        entity.hurt(damageSource, finalDamage);
    }
    
    /**
     * 根据反应类型获取伤害源
     */
    private net.minecraft.world.damagesource.DamageSource getDamageSourceForReaction(
            LivingEntity entity, String reactionType) {
        var registry = entity.level().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        
        return switch (reactionType) {
            case "灼燃爆发" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.BURNING_BURST));
            case "电磁爆发" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.ELECTROMAGNETIC_BURST));
            case "寒冷爆发" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.COLD_BURST));
            case "自然爆发" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.NATURE_BURST));
            case "燃烧初始" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.COMBUSTION));
            case "导电初始" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.CONDUCTION));
            case "冻结初始" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.FREEZE));
            case "腐蚀初始" -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.CORROSION));
            default -> new net.minecraft.world.damagesource.DamageSource(
                registry.getHolderOrThrow(ModDamageTypes.SPELL));
        };
    }
    
    /**
     * 清除实体的所有待处理伤害
     */
    public void clearPendingDamages(LivingEntity entity) {
        pendingDamages.remove(entity.getUUID());
    }
    
    /**
     * 获取待处理伤害数量
     */
    public int getPendingDamageCount(LivingEntity entity) {
        List<PendingSpellDamage> damages = pendingDamages.get(entity.getUUID());
        return damages != null ? damages.size() : 0;
    }
    
    /**
     * 待处理的法术伤害数据
     */
    private static class PendingSpellDamage {
        final float amount;
        final String sourceName;
        final long applyTick;
        
        PendingSpellDamage(float amount, String sourceName, long applyTick) {
            this.amount = amount;
            this.sourceName = sourceName;
            this.applyTick = applyTick;
        }
    }
}
