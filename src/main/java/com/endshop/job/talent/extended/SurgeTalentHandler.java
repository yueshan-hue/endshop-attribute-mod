package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 突袭连击天赋处理器
 * 处理近战突袭、连击、秒杀等战斗效果
 */
public class SurgeTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 连击计数器（按玩家UUID）
    private static final Map<String, ComboData> comboDataMap = new HashMap<>();
    
    /**
     * 连击数据结构
     */
    public static class ComboData {
        public int comboCount;      // 当前连击数
        public long lastHitTime;    // 上次命中时间
        public double totalDamage;  // 总伤害
        
        public ComboData() {
            this.comboCount = 0;
            this.lastHitTime = System.currentTimeMillis();
            this.totalDamage = 0;
        }
    }
    
    /**
     * 处理突袭效果
     */
    public static double processSurgeAttack(Player player, LivingEntity target, double damage, String talentAttribute) {
        double finalDamage = damage;
        boolean shouldKnockback = false;
        boolean shouldStun = false;
        double stunDuration = 0;
        
        // 根据天赋属性设置突袭效果
        switch (talentAttribute.toLowerCase()) {
            case "surge" -> {
                if (RANDOM.nextDouble() < 0.05) {  // 5%触发概率
                    finalDamage = damage * 1.3;
                    shouldKnockback = true;
                }
            }
            case "surge_stun" -> {
                if (RANDOM.nextDouble() < 0.08) {
                    finalDamage = damage * 1.5;
                    shouldKnockback = true;
                    shouldStun = true;
                    stunDuration = 0.8;  // 0.8秒眩晕
                }
            }
            case "surge_kill" -> {
                if (RANDOM.nextDouble() < 0.10) {
                    finalDamage = damage * 1.8;
                    shouldKnockback = true;
                    shouldStun = true;
                    stunDuration = 1.2;
                    
                    // 秒杀低血量目标（3%概率）
                    if (RANDOM.nextDouble() < 0.03 && target.getHealth() / target.getMaxHealth() < 0.3) {
                        finalDamage = target.getHealth() + 1;  // 直接秒杀
                        EndshopJob.LOGGER.debug("[战斗天赋] 突袭秒杀触发！");
                    }
                }
            }
            case "surge_pierce" -> {
                if (RANDOM.nextDouble() < 0.12) {
                    finalDamage = damage * 2.0;
                    // 无视20%防御（通过增加伤害模拟）
                    finalDamage *= 1.2;
                    shouldKnockback = true;
                }
            }
            case "instant_kill" -> {
                if (RANDOM.nextDouble() < 0.15) {
                    finalDamage = damage * 2.0;
                    shouldKnockback = true;
                    
                    // 秒杀概率8%，血量低于30%
                    if (RANDOM.nextDouble() < 0.08 && target.getHealth() / target.getMaxHealth() < 0.3) {
                        finalDamage = target.getHealth() + 1;
                        EndshopJob.LOGGER.debug("[战斗天赋] 瞬杀突袭触发！");
                    }
                }
            }
            case "pierce_kill" -> {
                if (RANDOM.nextDouble() < 0.18) {
                    finalDamage = damage * 1.8;
                    // 无视30%防御
                    finalDamage *= 1.3;
                    shouldKnockback = true;
                }
            }
            case "death_strike" -> {
                if (RANDOM.nextDouble() < 0.20) {
                    finalDamage = damage * 2.5;
                    shouldKnockback = true;
                    
                    // 秒杀概率12%，血量低于40%
                    if (RANDOM.nextDouble() < 0.12 && target.getHealth() / target.getMaxHealth() < 0.4) {
                        finalDamage = target.getHealth() + 1;
                        EndshopJob.LOGGER.debug("[战斗天赋] 致命突袭触发！");
                    }
                }
            }
        }
        
        // 应用击退效果
        if (shouldKnockback) {
            applyKnockback(player, target);
        }
        
        // 应用眩晕效果
        if (shouldStun && !target.level().isClientSide) {
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.endshop.job.effect.ModEffects.STUN,
                (int)(stunDuration * 20),  // 转换为tick
                0,
                false,  // 不显示粒子
                true    // 显示图标
            ));
            EndshopJob.LOGGER.debug("[战斗天赋] 突袭眩晕触发！持续 {} 秒", stunDuration);
        }
        
        return finalDamage;
    }
    
    /**
     * 处理连击效果
     */
    public static double processComboAttack(Player player, LivingEntity target, double damage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ComboData combo = comboDataMap.computeIfAbsent(playerId, k -> new ComboData());
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastHit = currentTime - combo.lastHitTime;
        
        // 检查是否在连击时间内（2秒内）
        if (timeSinceLastHit < 2000) {
            combo.comboCount++;
        } else {
            combo.comboCount = 1;
        }
        
        combo.lastHitTime = currentTime;
        
        double finalDamage = damage;
        
        // 根据天赋属性处理连击
        switch (talentAttribute.toLowerCase()) {
            case "surge_combo" -> {
                // 突袭连击：可连续发动第二次突袭
                if (combo.comboCount >= 2 && RANDOM.nextDouble() < 0.3) {
                    finalDamage = damage * 0.8;  // 第二次伤害降低20%
                    EndshopJob.LOGGER.debug("[战斗天赋] 突袭连击触发！第 {} 连击", combo.comboCount);
                }
            }
            case "infinite_combo" -> {
                // 无限连击：可连续3次
                if (combo.comboCount >= 2 && combo.comboCount <= 4) {
                    double reduction = 0.15 * (combo.comboCount - 1);
                    finalDamage = damage * Math.max(0.7, 1.0 - reduction);
                }
            }
            case "endless_combo" -> {
                // 无尽连击：可连续5次
                if (combo.comboCount >= 2 && combo.comboCount <= 6) {
                    double reduction = 0.10 * (combo.comboCount - 1);
                    finalDamage = damage * Math.max(0.8, 1.0 - reduction);
                }
            }
            case "combo_boost" -> {
                // 连击增幅：每连击1次，伤害提升3%
                if (combo.comboCount > 1) {
                    double bonus = Math.min(0.10, (combo.comboCount - 1) * 0.03);
                    finalDamage = damage * (1.0 + bonus);
                }
            }
            case "combo_mastery" -> {
                // 连击精通：每连击1次，伤害提升5%
                if (combo.comboCount > 1) {
                    double bonus = Math.min(0.20, (combo.comboCount - 1) * 0.05);
                    finalDamage = damage * (1.0 + bonus);
                }
            }
            case "combo_drain" -> {
                // 连击吸血：吸收8%伤害转化为生命
                if (combo.comboCount > 1) {
                    double drainAmount = damage * 0.08;
                    player.heal((float)drainAmount);
                    EndshopJob.LOGGER.debug("[战斗天赋] 连击吸血触发！恢复 {} 生命", drainAmount);
                }
            }
            case "combo_eternal" -> {
                // 连击永生：吸收12%伤害转化为生命
                if (combo.comboCount > 1) {
                    double drainAmount = damage * 0.12;
                    player.heal((float)drainAmount);
                }
            }
        }
        
        combo.totalDamage += finalDamage;
        
        return finalDamage;
    }
    
    /**
     * 应用击退效果
     */
    private static void applyKnockback(Player player, LivingEntity target) {
        Vec3 direction = target.position().subtract(player.position()).normalize();
        Vec3 knockback = direction.scale(1.5);  // 击退力度
        
        target.setDeltaMovement(target.getDeltaMovement().add(knockback.x, 0.5, knockback.z));
        target.hurtMarked = true;
    }
    
    /**
     * 检查是否应该刷新技能（突袭秒杀后）
     */
    public static boolean shouldRefreshSkill(String talentAttribute, boolean isKill) {
        if (!isKill) return false;
        
        return switch (talentAttribute.toLowerCase()) {
            case "surge_pierce" -> RANDOM.nextDouble() < 0.3;  // 30%概率刷新1个技能
            case "pierce_kill" -> RANDOM.nextDouble() < 0.5;   // 50%概率刷新2个技能
            default -> false;
        };
    }
    
    /**
     * 清除玩家连击数据
     */
    public static void clearComboData(Player player) {
        comboDataMap.remove(player.getUUID().toString());
    }
}
