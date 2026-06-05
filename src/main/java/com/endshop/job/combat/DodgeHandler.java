package com.endshop.job.combat;

import com.endshop.job.combat.stamina.StaminaDataAttachment;
import com.endshop.job.combat.stamina.StaminaSystem;
import com.endshop.job.network.DodgePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 闪避处理器 - 处理闪避逻辑和完美闪避检测
 */
public class DodgeHandler {
    
    // 完美闪避检测窗口（tick）
    private static final int PERFECT_DODGE_WINDOW = 10; // 0.5秒
    private static final int ATTACK_WARNING_DURATION = 15; // 攻击预警持续时间
    
    // 存储最近受到攻击的时间
    private int lastAttackWarningTick = -1000;
    private LivingEntity lastAttacker = null;
    
    /**
     * 标记攻击预警（敌人即将攻击时调用）
     * @param attacker 攻击者
     * @param currentTick 当前tick
     */
    public static void markAttackWarning(LivingEntity attacker, int currentTick) {
        if (attacker instanceof Player) {
            return; // 不标记玩家攻击
        }
        
        // 通知附近的玩家
        for (ServerPlayer player : attacker.level().getEntitiesOfClass(
                ServerPlayer.class, 
                attacker.getBoundingBox().inflate(10.0)
            )) {
            // 设置玩家的攻击预警
            // TODO: 在Player的CombatData中存储预警信息
        }
    }
    
    /**
     * 检查玩家是否完美闪避
     * @param player 玩家
     * @param currentTick 当前tick
     * @return 是否完美闪避
     */
    public static boolean checkPerfectDodge(Player player, int currentTick) {
        // 检查玩家是否在攻击预警窗口内闪避
        StaminaDataAttachment staminaData = StaminaDataAttachment.get(player);
        if (staminaData == null || staminaData.getStaminaSystem() == null) {
            return false;
        }
        
        // TODO: 实现完美闪避检测逻辑
        // 1. 检查玩家是否在攻击预警窗口内（攻击即将命中前0.5秒）
        // 2. 如果是，返回true并触发完美闪避奖励
        
        return false; // 暂时返回false
    }
    
    /**
     * 处理完美闪避奖励
     * @param player 玩家
     */
    public static void onPerfectDodge(Player player) {
        // 恢复1格战术能量
        com.endshop.job.combat.energy.SkillEnergyDataAttachment energyData = 
            com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(player);
        if (energyData != null) {
            energyData.onPerfectDodge();
            
            // 同步能量到客户端
            if (player instanceof ServerPlayer serverPlayer) {
                com.endshop.job.network.TacticalEnergySyncPacket.syncToPlayer(serverPlayer);
            }
        }
        
        // TODO: 添加子弹时间效果（减缓周围实体速度）
        
        // TODO: 添加完美闪避特效和音效
    }
    
    /**
     * 处理闪避无敌帧
     * @param player 玩家
     * @param isPerfect 是否为完美闪避
     * @return 是否成功闪避
     */
    public static boolean performDodge(Player player, boolean isPerfect) {
        StaminaDataAttachment staminaData = StaminaDataAttachment.get(player);
        if (staminaData == null || staminaData.getStaminaSystem() == null) {
            return false;
        }
        
        StaminaSystem staminaSystem = staminaData.getStaminaSystem();
        
        // 执行闪避
        boolean success;
        if (isPerfect) {
            success = staminaSystem.perfectDodge();
        } else {
            success = staminaSystem.dodge();
        }
        
        if (success && isPerfect) {
            onPerfectDodge(player);
        }
        
        return success;
    }
}
