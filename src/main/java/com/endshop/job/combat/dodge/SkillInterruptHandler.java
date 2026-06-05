package com.endshop.job.combat.dodge;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.ImbalanceSystem;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 技能打断处理器 - 处理玩家使用技能打断敌人攻击的逻辑
 */
public class SkillInterruptHandler {
    
    // 僵直持续时间 (tick) - 3秒
    private static final int STAGGER_DURATION = 60;
    
    // 技力奖励
    private static final float SKILL_ENERGY_REWARD = 25.0f;
    
    // 失衡值增加
    private static final int IMBALANCE_INCREASE = 15;
    
    /**
     * 尝试打断敌人攻击
     * @param player 玩家
     * @param target 目标敌人
     * @return 是否成功打断
     */
    public static boolean attemptInterrupt(Player player, LivingEntity target) {
        if (player.level().isClientSide) {
            return false;
        }
        
        int currentTick = (int) player.level().getGameTime();
        
        // 检查敌人是否处于攻击预警的红色阶段
        if (!PerfectDodgeDetector.getInstance().hasAttackWarning(target)) {
            return false;
        }
        
        float warningProgress = PerfectDodgeDetector.getInstance()
            .getWarningProgress(target, currentTick);
        
        // 只有在红色阶段(progress > 0.8)才能打断
        if (warningProgress < 0.8f) {
            EndshopJob.LOGGER.debug("[技能打断] 敌人预警进度不足 ({:.1f}%), 无法打断", 
                warningProgress * 100);
            return false;
        }
        
        // 执行打断!
        performInterrupt(player, target);
        return true;
    }
    
    /**
     * 执行打断效果
     */
    private static void performInterrupt(Player player, LivingEntity target) {
        // 1. 给敌人添加僵直效果 (3秒 = 60 tick)
        target.addEffect(new MobEffectInstance(
            ModEffects.STAGGER,
            STAGGER_DURATION,
            0,
            false,  // 不显示粒子
            true    // 显示图标
        ));
        
        // 2. 清除敌人的攻击预警
        PerfectDodgeDetector.getInstance().clearWarning(target);
        
        // 3. 玩家获得25点技力奖励
        grantSkillEnergyReward(player);
        
        // 4. 敌人增加15点失衡值
        addImbalanceToEnemy(target);
        
        // 5. 播放打断特效
        playInterruptEffects(player, target);
        
        EndshopJob.LOGGER.info("[技能打断] ✨ 玩家 {} 成功打断 {} 的攻击!", 
            player.getName().getString(), target.getName().getString());
        EndshopJob.LOGGER.info("[技能打断] 奖励: +{} 技力, +{} 失衡值, {}秒僵直", 
            SKILL_ENERGY_REWARD, IMBALANCE_INCREASE, STAGGER_DURATION / 20);
    }
    
    /**
     * 给予玩家技力奖励
     */
    private static void grantSkillEnergyReward(Player player) {
        try {
            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
            energyData.getTacticalEnergySystem().restoreSkillEnergy(SKILL_ENERGY_REWARD);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[技能打断] 恢复技力失败: {}", e.getMessage());
        }
    }
    
    /**
     * 增加敌人失衡值
     */
    private static void addImbalanceToEnemy(LivingEntity enemy) {
        // 获取敌人的战斗数据附件并增加失衡值
        try {
            var combatData = com.endshop.job.data.CombatDataAttachment.get(enemy);
            var imbalanceSystem = combatData.getImbalanceSystem();
            
            int currentTick = (int) enemy.level().getGameTime();
            imbalanceSystem.addImbalance(enemy, IMBALANCE_INCREASE, currentTick);
            
            EndshopJob.LOGGER.debug("[技能打断] 敌人 {} 增加 {} 点失衡值", 
                enemy.getName().getString(), IMBALANCE_INCREASE);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[技能打断] 增加失衡值失败: {}", e.getMessage());
        }
    }
    
    /**
     * 播放打断特效
     */
    private static void playInterruptEffects(Player player, LivingEntity target) {
        var level = target.level();
        
        // 播放音效
        level.playSound(
            null,
            target.getX(), target.getY(), target.getZ(),
            net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT,
            net.minecraft.sounds.SoundSource.PLAYERS,
            1.0f,
            1.8f
        );
        
        // 生成大量粒子效果
        for (int i = 0; i < 30; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = level.random.nextDouble() * target.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                net.minecraft.core.particles.ParticleTypes.CRIT,
                target.getX() + offsetX,
                target.getY() + offsetY,
                target.getZ() + offsetZ,
                0.0, 0.2, 0.0
            );
        }
        
        // 额外的爆炸粒子
        for (int i = 0; i < 15; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.5;
            double offsetY = level.random.nextDouble() * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.5;
            
            level.addParticle(
                net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                target.getX() + offsetX,
                target.getY() + offsetY,
                target.getZ() + offsetZ,
                0.0, 0.0, 0.0
            );
        }
    }
}
