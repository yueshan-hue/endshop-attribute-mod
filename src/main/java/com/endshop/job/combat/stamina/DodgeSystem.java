package com.endshop.job.combat.stamina;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.dodge.PerfectDodgeDetector;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 闪避系统 - 处理闪避、完美闪避和极限闪避
 */
public class DodgeSystem {
    
    // 闪避配置
    private static final double DODGE_DISTANCE = 3.0; // 普通闪避距离
    private static final double PERFECT_DODGE_DISTANCE = 5.0; // 完美闪避距离
    private static final int INVULNERABILITY_TICKS = 10; // 无敌帧持续时间(0.5秒)
    private static final int PERFECT_INVULNERABILITY_TICKS = 20; // 完美闪避无敌帧(1秒)
    
    // 极限闪避窗口（攻击前多少tick内闪避算极限闪避）
    private static final int PERFECT_DODGE_WINDOW = 5;
    
    /**
     * 执行普通闪避
     * @param player 玩家
     * @param staminaSystem 体力系统
     * @return 是否成功
     */
    public static boolean performDodge(Player player, StaminaSystem staminaSystem) {
        if (!staminaSystem.canDodge()) {
            return false;
        }
        
        if (!staminaSystem.dodge()) {
            return false;
        }
        
        // 计算闪避方向
        Vec3 lookVec = player.getLookAngle();
        Vec3 dodgeDirection = new Vec3(lookVec.x, 0, lookVec.z).normalize();
        
        // 如果没有朝向，使用后退方向
        if (dodgeDirection.length() < 0.1) {
            dodgeDirection = player.position().subtract(player.getEyePosition()).normalize();
        }
        
        // 应用位移
        Vec3 newPos = player.position().add(dodgeDirection.scale(DODGE_DISTANCE));
        player.teleportTo(newPos.x, newPos.y, newPos.z);
        
        // 添加无敌帧
        setInvulnerability(player, INVULNERABILITY_TICKS);
        
        // 播放音效和粒子
        playDodgeEffects(player, false);
        
        EndshopJob.LOGGER.debug("[闪避系统] 玩家 {} 执行了普通闪避", player.getName().getString());
        return true;
    }
    
    /**
     * 执行完美闪避（极限闪避）
     * @param player 玩家
     * @param staminaSystem 体力系统
     * @param attacker 攻击者（可选）
     * @return 是否成功
     */
    public static boolean performPerfectDodge(Player player, StaminaSystem staminaSystem, LivingEntity attacker) {
        if (!staminaSystem.canPerfectDodge()) {
            return false;
        }
        
        if (!staminaSystem.perfectDodge()) {
            return false;
        }
        
        // 计算闪避方向
        Vec3 lookVec = player.getLookAngle();
        Vec3 dodgeDirection = new Vec3(lookVec.x, 0, lookVec.z).normalize();
        
        // 如果没有朝向，使用后退方向
        if (dodgeDirection.length() < 0.1) {
            dodgeDirection = player.position().subtract(player.getEyePosition()).normalize();
        }
        
        // 应用位移（更远距离）
        Vec3 newPos = player.position().add(dodgeDirection.scale(PERFECT_DODGE_DISTANCE));
        player.teleportTo(newPos.x, newPos.y, newPos.z);
        
        // 添加更长的无敌帧
        setInvulnerability(player, PERFECT_INVULNERABILITY_TICKS);
        
        // 播放特效
        playDodgeEffects(player, true);
        
        // 恢复少量技力（极限闪避奖励）
        restoreSkillEnergy(player);
        
        // 检查是否是真正的极限闪避
        if (attacker != null) {
            int currentTick = (int) player.level().getGameTime();
            boolean isTruePerfect = PerfectDodgeDetector.getInstance()
                .checkPerfectDodge(player, attacker, currentTick);
            
            if (isTruePerfect) {
                EndshopJob.LOGGER.info("[极限闪避] ✨ 玩家 {} 对 {} 触发了极限闪避! 获得额外奖励!", 
                    player.getName().getString(), attacker.getName().getString());
                // 额外恢复更多技力
                restoreExtraSkillEnergy(player);
            }
        }
        
        EndshopJob.LOGGER.debug("[闪避系统] 玩家 {} 执行了完美闪避", player.getName().getString());
        return true;
    }
    
    /**
     * 执行冲刺
     * @param player 玩家
     * @param staminaSystem 体力系统
     * @return 是否成功
     */
    public static boolean performDash(Player player, StaminaSystem staminaSystem) {
        if (!staminaSystem.canDash()) {
            return false;
        }
        
        if (!staminaSystem.dash()) {
            return false;
        }
        
        // 冲刺方向
        Vec3 lookVec = player.getLookAngle();
        Vec3 dashDirection = new Vec3(lookVec.x, 0, lookVec.z).normalize();
        
        // 冲刺距离比闪避短但速度快
        double dashDistance = 6.0;
        Vec3 newPos = player.position().add(dashDirection.scale(dashDistance));
        player.teleportTo(newPos.x, newPos.y, newPos.z);
        
        // 短暂加速效果
        player.setDeltaMovement(dashDirection.scale(2.0));
        
        // 播放冲刺音效
        player.level().playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_ATTACK_SWEEP,
            SoundSource.PLAYERS,
            0.5f,
            1.2f
        );
        
        EndshopJob.LOGGER.debug("[闪避系统] 玩家 {} 执行了冲刺", player.getName().getString());
        return true;
    }
    
    /**
     * 设置无敌帧
     */
    private static void setInvulnerability(LivingEntity entity, int ticks) {
        entity.invulnerableTime = ticks;
        // invulnerableDuration是final字段，不需要设置
    }
    
    /**
     * 播放闪避特效
     */
    private static void playDodgeEffects(Player player, boolean isPerfect) {
        var level = player.level();
        
        // 播放音效
        level.playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            isPerfect ? SoundEvents.ENDERMAN_TELEPORT : SoundEvents.PLAYER_ATTACK_WEAK,
            SoundSource.PLAYERS,
            0.7f,
            isPerfect ? 1.5f : 1.0f
        );
        
        // 生成粒子
        int particleCount = isPerfect ? 20 : 10;
        for (int i = 0; i < particleCount; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * 1.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            level.addParticle(
                isPerfect ? ParticleTypes.END_ROD : ParticleTypes.CLOUD,
                player.getX() + offsetX,
                player.getY() + offsetY,
                player.getZ() + offsetZ,
                0.0, 0.1, 0.0
            );
        }
    }
    
    /**
     * 恢复技力（极限闪避奖励）
     */
    private static void restoreSkillEnergy(Player player) {
        if (player.level().isClientSide) return;
        
        try {
            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
            // 恢复10点技力
            energyData.getTacticalEnergySystem().restoreSkillEnergy(10.0f);
            EndshopJob.LOGGER.debug("[闪避系统] 极限闪避触发！恢复10点技力");
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[闪避系统] 恢复技力失败: {}", e.getMessage());
        }
    }
    
    /**
     * 恢复额外技力（真正的极限闪避奖励）
     */
    private static void restoreExtraSkillEnergy(Player player) {
        if (player.level().isClientSide) return;
        
        try {
            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
            // 额外恢复20点技力
            energyData.getTacticalEnergySystem().restoreSkillEnergy(20.0f);
            EndshopJob.LOGGER.debug("[闪避系统] 真正极限闪避！额外恢复20点技力");
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[闪避系统] 恢复额外技力失败: {}", e.getMessage());
        }
    }
    
    /**
     * 检查是否处于无敌状态
     */
    public static boolean isInvulnerable(LivingEntity entity) {
        return entity.invulnerableTime > 0;
    }
}
