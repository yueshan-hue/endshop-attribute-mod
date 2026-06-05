package com.endshop.job.combat.parry;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 弹反系统 - 处理完美弹反和反击机制
 * 短按格挡键 = 弹反尝试（6 tick窗口）
 * 长按格挡键 = 格挡
 */
public class ParrySystem {
    
    private static final ParrySystem INSTANCE = new ParrySystem();
    
    // ===== 弹反参数 =====
    private static final int PARRY_WINDOW_TICKS = 6; // 0.3秒
    private static final int COUNTER_WINDOW_TICKS = 40; // 2秒
    private static final int PARRY_IMBALANCE = 30;
    private static final float PARRY_SUCCESS_ENERGY = 2.0f; // 弹反成功恢复能量
    
    // ===== 按键检测参数 =====
    private static final int LONG_PRESS_THRESHOLD = 10; // 长按阈值（0.5秒）
    
    // ===== 敌人攻击记录 =====
    private final Map<UUID, EnemyAttackData> enemyAttacks = new HashMap<>();
    
    // ===== 玩家弹反状态 =====
    private final Map<UUID, PlayerParryData> playerParryStates = new HashMap<>();
    
    // ===== 玩家按键状态 =====
    private final Map<UUID, KeyPressState> playerKeyStates = new HashMap<>();
    
    private ParrySystem() {}
    
    public static ParrySystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * 玩家按下格挡键
     * @param player 玩家
     * @param currentTick 当前tick
     */
    public void onKeyPress(Player player, int currentTick) {
        UUID uuid = player.getUUID();
        KeyPressState keyState = playerKeyStates.computeIfAbsent(uuid, k -> new KeyPressState());
        
        if (!keyState.isPressed) {
            keyState.isPressed = true;
            keyState.pressStartTick = currentTick;
            keyState.hasTriggeredAction = false;
            
            EndshopJob.LOGGER.debug("[弹反系统] {} 按下格挡键", player.getName().getString());
        }
    }
    
    /**
     * 玩家松开格挡键
     * @param player 玩家
     * @param currentTick 当前tick
     */
    public void onKeyRelease(Player player, int currentTick) {
        UUID uuid = player.getUUID();
        KeyPressState keyState = playerKeyStates.get(uuid);
        
        if (keyState != null && keyState.isPressed) {
            int pressDuration = currentTick - keyState.pressStartTick;
            keyState.isPressed = false;
            
            EndshopJob.LOGGER.debug("[弹反系统] {} 释放格挡键，按住 {} ticks", 
                player.getName().getString(), pressDuration);
            
            // 如果在长按之前释放，尝试弹反
            if (!keyState.hasTriggeredAction && pressDuration < LONG_PRESS_THRESHOLD) {
                attemptParry(player, currentTick);
            }
            
            // 停止格挡
            BlockSystem.getInstance().stopBlock(player);
            keyState.hasTriggeredAction = false;
        }
    }
    
    /**
     * 每tick更新
     * @param player 玩家
     * @param currentTick 当前tick
     */
    public void tick(Player player, int currentTick) {
        UUID uuid = player.getUUID();
        KeyPressState keyState = playerKeyStates.get(uuid);
        
        if (keyState != null && keyState.isPressed && !keyState.hasTriggeredAction) {
            int pressDuration = currentTick - keyState.pressStartTick;
            
            // 超过长按阈值，开始格挡
            if (pressDuration >= LONG_PRESS_THRESHOLD) {
                keyState.hasTriggeredAction = true;
                BlockSystem.getInstance().startBlock(player);
                EndshopJob.LOGGER.debug("[弹反系统] {} 长按触发格挡", player.getName().getString());
            }
        }
        
        // 更新格挡系统
        BlockSystem.getInstance().tick(player);
        
        // 更新弹反状态
        tickParryState(player, currentTick);
    }
    
    /**
     * 更新弹反状态
     */
    private void tickParryState(Player player, int currentTick) {
        // 清除过期的敌人攻击数据
        enemyAttacks.entrySet().removeIf(entry -> {
            EnemyAttackData data = entry.getValue();
            return currentTick - data.startTick > data.attackDuration;
        });
        
        // 清除过期的玩家弹反数据
        playerParryStates.entrySet().removeIf(entry -> {
            PlayerParryData data = entry.getValue();
            return currentTick - data.parryTick > COUNTER_WINDOW_TICKS;
        });
    }
    
    /**
     * 标记敌人正在攻击（由敌人AI或攻击逻辑调用）
     * @param enemy 敌人
     * @param currentTick 当前tick
     * @param attackDuration 攻击持续时间
     */
    public void markEnemyAttack(LivingEntity enemy, int currentTick, int attackDuration) {
        EnemyAttackData data = new EnemyAttackData(currentTick, attackDuration);
        enemyAttacks.put(enemy.getUUID(), data);
        
        EndshopJob.LOGGER.debug("[弹反系统] 敌人 {} 开始攻击，持续 {} ticks", 
            enemy.getName().getString(), attackDuration);
    }
    
    /**
     * 尝试弹反
     * @param player 玩家
     * @param currentTick 当前tick
     * @return 弹反结果
     */
    public ParryResult attemptParry(Player player, int currentTick) {
        UUID playerUUID = player.getUUID();
        
        // 检查附近是否有敌人在攻击窗口内
        for (Map.Entry<UUID, EnemyAttackData> entry : enemyAttacks.entrySet()) {
            EnemyAttackData attackData = entry.getValue();
            int ticksSinceAttackStart = currentTick - attackData.startTick;
            
            // 检查是否在弹反窗口内
            if (ticksSinceAttackStart >= 0 && ticksSinceAttackStart <= PARRY_WINDOW_TICKS) {
                // 找到正在攻击的敌人
                // 这里需要通过UUID查找敌人实体
                LivingEntity enemy = findEntityByUUID(player, entry.getKey());
                if (enemy != null) {
                    return executePerfectParry(player, enemy, currentTick);
                }
            }
        }
        
        // 没有可弹反的攻击
        EndshopJob.LOGGER.debug("[弹反系统] {} 弹反失败：无有效目标", player.getName().getString());
        return ParryResult.FAILED;
    }
    
    /**
     * 执行完美弹反
     */
    private ParryResult executePerfectParry(Player player, LivingEntity enemy, int currentTick) {
        UUID playerUUID = player.getUUID();
        UUID enemyUUID = enemy.getUUID();
        
        EndshopJob.LOGGER.debug("[完美弹反] {} 完美弹反了 {}！", 
            player.getName().getString(), enemy.getName().getString());
        
        // 1. 清除敌人的攻击状态
        enemyAttacks.remove(enemyUUID);
        
        // 2. 给敌人添加失衡
        try {
            var combatData = com.endshop.job.data.CombatDataAttachment.get(enemy);
            if (combatData != null) {
                var imbalanceSystem = combatData.getImbalanceSystem();
                if (imbalanceSystem != null) {
                    imbalanceSystem.addImbalance(enemy, PARRY_IMBALANCE, currentTick);
                }
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[弹反系统] 无法添加失衡: {}", e.getMessage());
        }
        
        // 3. 打开反击窗口
        PlayerParryData parryData = new PlayerParryData(currentTick, enemyUUID);
        playerParryStates.put(playerUUID, parryData);
        
        // 4. 敌人硬直
        enemy.setDeltaMovement(0, enemy.getDeltaMovement().y, 0);
        
        // 5. 触发战斗事件（CombatEventSystem暂未实现）
        // CombatEventSystem.getInstance().triggerEvent(CombatEventType.PARRY_SUCCESS, player, enemy);
        
        // 6. 恢复能量
        recoverEnergy(player);
        
        return ParryResult.PERFECT_PARRY;
    }
    
    /**
     * 检查是否可以反击
     */
    public boolean canCounterAttack(Player player, int currentTick) {
        UUID playerUUID = player.getUUID();
        PlayerParryData parryData = playerParryStates.get(playerUUID);
        
        if (parryData == null) return false;
        
        int ticksSinceParry = currentTick - parryData.parryTick;
        return ticksSinceParry <= COUNTER_WINDOW_TICKS;
    }
    
    /**
     * 执行反击
     * @return 反击伤害倍率
     */
    public float executeCounterAttack(Player player, LivingEntity target, int currentTick) {
        UUID playerUUID = player.getUUID();
        PlayerParryData parryData = playerParryStates.get(playerUUID);
        
        if (parryData == null || target == null) {
            return 1.0f;
        }
        
        // 检查反击目标是否是弹反的敌人
        if (target.getUUID().equals(parryData.targetUUID)) {
            playerParryStates.remove(playerUUID);
            
            EndshopJob.LOGGER.debug("[反击] {} 对 {} 执行完美反击！", 
                player.getName().getString(), target.getName().getString());
            
            // 触发战斗事件（CombatEventSystem暂未实现）
            // CombatEventSystem.getInstance().triggerEvent(CombatEventType.COUNTER_ATTACK, player, target);
            
            return 2.0f;
        }
        
        return 1.0f;
    }
    
    /**
     * 获取弹反窗口剩余时间
     */
    public int getParryWindowRemaining(Player player, int currentTick) {
        for (Map.Entry<UUID, EnemyAttackData> entry : enemyAttacks.entrySet()) {
            EnemyAttackData attackData = entry.getValue();
            int ticksSinceAttackStart = currentTick - attackData.startTick;
            
            if (ticksSinceAttackStart >= 0 && ticksSinceAttackStart <= PARRY_WINDOW_TICKS) {
                return PARRY_WINDOW_TICKS - ticksSinceAttackStart;
            }
        }
        return 0;
    }
    
    /**
     * 恢复能量
     */
    private void recoverEnergy(Player player) {
        try {
            var energyData = com.endshop.job.combat.energy.SkillEnergyDataAttachment.get(player);
            if (energyData != null) {
                energyData.onParrySuccess();
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[弹反系统] 无法恢复能量: {}", e.getMessage());
        }
    }
    
    /**
     * 通过UUID查找实体
     */
    private LivingEntity findEntityByUUID(Player player, UUID targetUUID) {
        if (player.level() == null) return null;
        
        return player.level().getEntitiesOfClass(LivingEntity.class, 
            player.getBoundingBox().inflate(10), 
            entity -> entity.getUUID().equals(targetUUID)
        ).stream().findFirst().orElse(null);
    }
    
    /**
     * 清除所有数据
     */
    public void clear() {
        enemyAttacks.clear();
        playerParryStates.clear();
        playerKeyStates.clear();
    }
    
    /**
     * 清除指定玩家的数据
     */
    public void clearPlayer(UUID uuid) {
        playerParryStates.remove(uuid);
        playerKeyStates.remove(uuid);
    }
    
    // ===== NBT序列化 =====
    
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        return tag;
    }
    
    public void loadFromNBT(CompoundTag tag) {
        // 弹反状态是临时状态，不需要持久化
    }
    
    /**
     * 弹反结果
     */
    public enum ParryResult {
        PERFECT_PARRY, // 完美弹反
        FAILED         // 弹反失败
    }
    
    /**
     * 敌人攻击数据
     */
    private static class EnemyAttackData {
        final int startTick;
        final int attackDuration;
        
        EnemyAttackData(int startTick, int attackDuration) {
            this.startTick = startTick;
            this.attackDuration = attackDuration;
        }
    }
    
    /**
     * 玩家弹反数据
     */
    private static class PlayerParryData {
        final int parryTick;
        final UUID targetUUID;
        
        PlayerParryData(int parryTick, UUID targetUUID) {
            this.parryTick = parryTick;
            this.targetUUID = targetUUID;
        }
    }
    
    /**
     * 玩家按键状态
     */
    private static class KeyPressState {
        boolean isPressed = false;
        int pressStartTick = 0;
        boolean hasTriggeredAction = false;
    }
    
    /**
     * 获取状态描述
     */
    public String getStatusDescription(Player player, int currentTick) {
        int parryWindow = getParryWindowRemaining(player, currentTick);
        if (parryWindow > 0) {
            return String.format("弹反窗口 (%d ticks)", parryWindow);
        }
        if (canCounterAttack(player, currentTick)) {
            return "反击窗口";
        }
        return "就绪";
    }
}
