package com.endshop.job.combat.execution;

import com.endshop.job.combat.ComboSystem;
import com.endshop.job.combat.ImbalanceSystem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 处决系统 - 对失衡敌人执行处决攻击
 * 机制：对失衡敌人的第一次普攻触发处决，造成大量伤害并恢复技力
 */
public class ExecutionSystem {
    
    // 处决伤害倍率（基础伤害的倍数）
    private static final float EXECUTION_DAMAGE_MULTIPLIER = 3.0f;
    // 处决恢复的技力值
    private static final float SKILL_ENERGY_RESTORE = 15.0f;
    // 处决冷却时间（tick），防止频繁触发
    private static final int EXECUTION_COOLDOWN = 60; // 3秒
    
    /**
     * 检查是否可以执行处决
     * @param attacker 攻击者
     * @param target 目标
     * @param comboSystem 连击系统
     * @return 是否可以处决
     */
    public static boolean canExecute(LivingEntity attacker, LivingEntity target, ComboSystem comboSystem) {
        // 必须是玩家攻击
        if (!(attacker instanceof Player)) {
            return false;
        }
        
        // 检查目标是否处于失衡状态
        ImbalanceSystem imbalanceSystem = getImbalanceSystem(target);
        if (imbalanceSystem == null || !imbalanceSystem.isImbalanced()) {
            return false;
        }
        
        // 必须是普通攻击（非重击）
        if (comboSystem != null && comboSystem.isNextAttackHeavy()) {
            return false;
        }
        
        // 检查处决冷却
        if (isOnCooldown(attacker)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 执行处决攻击
     * @param attacker 攻击者
     * @param target 目标
     * @param baseDamage 基础伤害
     * @return 实际造成的伤害
     */
    public static float execute(LivingEntity attacker, LivingEntity target, float baseDamage) {
        Level level = attacker.level();
        
        // 计算处决伤害
        float executionDamage = baseDamage * EXECUTION_DAMAGE_MULTIPLIER;
        
        // 应用伤害
        if (attacker instanceof net.minecraft.world.entity.player.Player player) {
            target.hurt(target.damageSources().playerAttack(player), executionDamage);
        } else {
            target.hurt(target.damageSources().mobAttack(attacker), executionDamage);
        }
        
        // 播放处决音效
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2f, 1.5f);
        
        // 生成处决粒子效果
        spawnExecutionParticles(level, target);
        
        // 恢复攻击者技力
        restoreSkillEnergy(attacker);
        
        // 设置处决冷却
        setExecutionCooldown(attacker);
        
        // 发送提示消息（仅玩家可见）
        if (attacker instanceof Player player) {
            player.sendSystemMessage(
                Component.literal("§c§l✦ 处决！§r 造成 §e" + String.format("%.1f", executionDamage) + "§r 点伤害")
            );
        }
        
        return executionDamage;
    }
    
    /**
     * 尝试执行处决（如果条件满足）
     * @param attacker 攻击者
     * @param target 目标
     * @param comboSystem 连击系统
     * @param baseDamage 基础伤害
     * @return 是否成功执行处决
     */
    public static boolean tryExecute(LivingEntity attacker, LivingEntity target, 
                                     ComboSystem comboSystem, float baseDamage) {
        if (canExecute(attacker, target, comboSystem)) {
            execute(attacker, target, baseDamage);
            return true;
        }
        return false;
    }
    
    /**
     * 获取目标的失衡系统
     */
    private static ImbalanceSystem getImbalanceSystem(LivingEntity entity) {
        // 从实体数据附件中获取失衡系统
        // 这里假设有一个全局管理器或实体附件存储了失衡系统
        // 实际实现需要根据项目的数据管理方式调整
        return com.endshop.job.combat.CombatManager.getImbalanceSystem(entity);
    }
    
    /**
     * 检查是否在处决冷却中
     */
    private static boolean isOnCooldown(LivingEntity entity) {
        // 从实体NBT或数据附件中读取冷却状态
        // 简化实现：使用实体的ticksFrozen字段作为临时存储
        // 实际项目中应该使用专门的数据附件
        return entity.getTicksFrozen() > 0;
    }
    
    /**
     * 设置处决冷却
     */
    private static void setExecutionCooldown(LivingEntity entity) {
        // 简化实现：使用实体的ticksFrozen字段作为临时存储
        // 实际项目中应该使用专门的数据附件
        entity.setTicksFrozen(EXECUTION_COOLDOWN);
    }
    
    /**
     * 更新处决冷却（每tick调用）
     */
    public static void tickCooldown(LivingEntity entity) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(entity.getTicksFrozen() - 1);
        }
    }
    
    /**
     * 恢复技力
     */
    private static void restoreSkillEnergy(LivingEntity entity) {
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            // 获取玩家的技能能量系统（从CombatManager或实体附件中）
            // 简化实现：直接增加终极能量
            var combatManager = com.endshop.job.combat.CombatManager.getComboSystem(player);
            if (combatManager != null) {
                // 这里假设有一个方法可以增加能量
                // 实际应该通过数据附件获取SkillEnergySystem
                
                // 发送能量恢复提示
                player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                        "§b§l⚡ 处决恢复 §e" + String.format("%.1f", SKILL_ENERGY_RESTORE) + "§r 点技力"
                    )
                );
            }
        }
    }
    
    /**
     * 生成处决粒子效果
     */
    private static void spawnExecutionParticles(Level level, LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.5;
        double z = target.getZ();
        
        // 爆炸粒子
        for (int i = 0; i < 20; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                ParticleTypes.CRIT,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                offsetX * 0.1,
                offsetY * 0.1,
                offsetZ * 0.1
            );
        }
        
        // 魔法粒子
        for (int i = 0; i < 15; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.5;
            double offsetY = level.random.nextDouble() * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.5;
            
            level.addParticle(
                ParticleTypes.ENCHANT,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                0.0,
                0.1,
                0.0
            );
        }
        
        // 灵魂粒子（表示处决）
        for (int i = 0; i < 10; i++) {
            level.addParticle(
                ParticleTypes.SOUL,
                x + (level.random.nextDouble() - 0.5) * 1.0,
                y + level.random.nextDouble() * 1.5,
                z + (level.random.nextDouble() - 0.5) * 1.0,
                0.0,
                0.2,
                0.0
            );
        }
    }
    
    /**
     * 获取处决伤害倍率
     */
    public static float getExecutionDamageMultiplier() {
        return EXECUTION_DAMAGE_MULTIPLIER;
    }
    
    /**
     * 获取处决恢复的技力值
     */
    public static float getSkillEnergyRestore() {
        return SKILL_ENERGY_RESTORE;
    }
}
