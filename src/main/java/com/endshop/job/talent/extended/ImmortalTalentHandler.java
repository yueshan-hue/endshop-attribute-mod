package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 不死重生天赋处理器
 * 处理致命伤害残留、生命恢复、免疫控制等效果
 */
public class ImmortalTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家重生数据
    private static final Map<String, RebirthData> rebirthDataMap = new HashMap<>();
    
    /**
     * 重生数据结构
     */
    public static class RebirthData {
        public boolean isImmortal;        // 是否处于不死状态
        public int immortalDuration;      // 不死状态持续时间（tick）
        public int regenDuration;         // 生命恢复持续时间（tick）
        public double regenPercent;       // 恢复百分比
        public long lastTriggerTime;      // 上次触发时间
        public int cooldown;              // 冷却时间（tick）
        public boolean immuneToControl;   // 是否免疫控制
        
        public RebirthData() {
            this.isImmortal = false;
            this.immortalDuration = 0;
            this.regenDuration = 0;
            this.regenPercent = 0;
            this.lastTriggerTime = 0;
            this.cooldown = 0;
            this.immuneToControl = false;
        }
    }
    
    /**
     * 处理致命伤害 - 残留1点生命
     */
    public static float processFatalDamage(Player player, float damage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        RebirthData data = rebirthDataMap.computeIfAbsent(playerId, k -> new RebirthData());
        
        // 检查冷却
        if (data.cooldown > 0) {
            return damage;
        }
        
        // 检查是否会致死
        if (player.getHealth() - damage <= 0) {
            // 触发不死效果
            return triggerImmortalEffect(player, data, talentAttribute);
        }
        
        return damage;
    }
    
    /**
     * 触发不死效果
     */
    private static float triggerImmortalEffect(Player player, RebirthData data, String talentAttribute) {
        // 根据天赋属性设置效果
        int cooldown = 0;
        int regenDuration = 0;
        double regenPercent = 0;
        int immortalDuration = 0;
        boolean immuneControl = false;
        
        switch (talentAttribute.toLowerCase()) {
            case "rebirth" -> {
                cooldown = 1800;  // 90秒
                regenDuration = 160;  // 8秒
                regenPercent = 0.10;
            }
            case "immortal" -> {
                cooldown = 1400;  // 70秒
                regenDuration = 200;  // 10秒
                regenPercent = 0.20;
                immuneControl = true;
            }
            case "eternal" -> {
                cooldown = 1000;  // 50秒
                regenDuration = 200;  // 10秒
                regenPercent = 0.30;
                immortalDuration = 40;  // 2秒免疫伤害
                immuneControl = true;
            }
            case "ultimate_immortal" -> {
                cooldown = 700;  // 35秒
                regenDuration = 240;  // 12秒
                regenPercent = 0.45;
                immortalDuration = 40;  // 2秒免疫伤害
                immuneControl = true;
            }
            case "ultimate_immortal_tier7" -> {
                cooldown = 400;  // 20秒
                regenDuration = 300;  // 15秒
                regenPercent = 0.60;
                immortalDuration = 60;  // 3秒免疫伤害
                immuneControl = true;
            }
        }
        
        // 设置状态
        data.isImmortal = true;
        data.immortalDuration = immortalDuration;
        data.regenDuration = regenDuration;
        data.regenPercent = regenPercent;
        data.cooldown = cooldown;
        data.immuneToControl = immuneControl;
        data.lastTriggerTime = System.currentTimeMillis();
        
        // 残留1点生命
        player.setHealth(1.0f);
        
        EndshopJob.LOGGER.debug("[战斗天赋] 不死重生触发！恢复 {}% 生命，持续 {} tick", 
            regenPercent * 100, regenDuration);
        
        return 0;  // 完全免疫这次致命伤害
    }
    
    /**
     * 更新不死重生状态（每tick调用）
     */
    public static void updateRebirthState(Player player) {
        String playerId = player.getUUID().toString();
        
        if (!rebirthDataMap.containsKey(playerId)) return;
        
        RebirthData data = rebirthDataMap.get(playerId);
        
        // 减少冷却时间
        if (data.cooldown > 0) {
            data.cooldown--;
        }
        
        // 处理不死状态
        if (data.isImmortal) {
            // 免疫伤害时间
            if (data.immortalDuration > 0) {
                data.immortalDuration--;
            } else {
                data.isImmortal = false;
            }
            
            // 生命恢复
            if (data.regenDuration > 0) {
                data.regenDuration--;
                
                // 每20tick（1秒）恢复一次
                if (data.regenDuration % 20 == 0) {
                    float maxHealth = player.getMaxHealth();
                    float regenAmount = (float)(maxHealth * data.regenPercent / (data.regenDuration / 20 + 1));
                    player.heal(regenAmount);
                    
                    EndshopJob.LOGGER.debug("[战斗天赋] 不死恢复：恢复 {} 生命", regenAmount);
                }
            } else {
                // 恢复结束
                data.isImmortal = false;
                data.immuneToControl = false;
            }
        }
        
        // 清理过期数据
        if (!data.isImmortal && data.cooldown <= 0) {
            rebirthDataMap.remove(playerId);
        }
    }
    
    /**
     * 检查是否免疫控制效果
     */
    public static boolean isImmuneToControl(Player player) {
        String playerId = player.getUUID().toString();
        
        if (!rebirthDataMap.containsKey(playerId)) return false;
        
        return rebirthDataMap.get(playerId).immuneToControl;
    }
    
    /**
     * 清除玩家重生数据
     */
    public static void clearRebirthData(Player player) {
        rebirthDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取剩余冷却时间（秒）
     */
    public static int getRemainingCooldown(Player player) {
        String playerId = player.getUUID().toString();
        
        if (!rebirthDataMap.containsKey(playerId)) return 0;
        
        return rebirthDataMap.get(playerId).cooldown / 20;
    }
}
