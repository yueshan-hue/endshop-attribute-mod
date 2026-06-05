package com.endshop.job.combat.dodge;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 极限闪避检测器 - 检测玩家是否在敌人攻击前瞬间闪避
 */
public class PerfectDodgeDetector {
    
    private static final PerfectDodgeDetector INSTANCE = new PerfectDodgeDetector();
    
    // 记录敌人的攻击预警状态 <实体UUID, 攻击预警tick>
    private final Map<UUID, Integer> attackWarnings = new HashMap<>();
    
    // 攻击预警持续时间（tick）
    private static final int ATTACK_WARNING_DURATION = 10;
    
    public static PerfectDodgeDetector getInstance() {
        return INSTANCE;
    }
    
    /**
     * 标记敌人即将攻击
     * @param attacker 攻击者
     * @param currentTick 当前tick
     */
    public void markAttackWarning(LivingEntity attacker, int currentTick) {
        attackWarnings.put(attacker.getUUID(), currentTick);
    }
    
    /**
     * 检查实体是否有攻击预警
     * @param entity 实体
     * @return 是否有预警
     */
    public boolean hasAttackWarning(LivingEntity entity) {
        return attackWarnings.containsKey(entity.getUUID());
    }
    
    /**
     * 获取预警进度 (0.0 - 1.0)
     * @param entity 实体
     * @return 进度值，0表示刚开始，1表示即将攻击
     */
    public float getWarningProgress(LivingEntity entity) {
        UUID entityUUID = entity.getUUID();
        if (!attackWarnings.containsKey(entityUUID)) {
            return 0.0f;
        }
        
        int warningTick = attackWarnings.get(entityUUID);
        // 假设当前时间是warningTick + 已过去的tick
        // 这里需要从外部传入当前tick，简化处理
        // 实际使用时需要在渲染时计算
        return 0.5f; // 临时返回中间值
    }
    
    /**
     * 获取预警进度（带当前tick）
     * @param entity 实体
     * @param currentTick 当前tick
     * @return 进度值 (0.0 - 1.0)
     */
    public float getWarningProgress(LivingEntity entity, int currentTick) {
        UUID entityUUID = entity.getUUID();
        if (!attackWarnings.containsKey(entityUUID)) {
            return 0.0f;
        }
        
        int warningTick = attackWarnings.get(entityUUID);
        int elapsedTicks = currentTick - warningTick;
        
        // 计算进度：0.0 (刚开始) -> 1.0 (即将攻击)
        float progress = Math.min(1.0f, (float) elapsedTicks / ATTACK_WARNING_DURATION);
        return progress;
    }
    
    /**
     * 检查是否触发了极限闪避
     * @param player 玩家
     * @param attacker 攻击者
     * @param currentTick 当前tick
     * @return 是否是极限闪避
     */
    public boolean checkPerfectDodge(Player player, LivingEntity attacker, int currentTick) {
        UUID attackerUUID = attacker.getUUID();
        
        if (!attackWarnings.containsKey(attackerUUID)) {
            return false;
        }
        
        int warningTick = attackWarnings.get(attackerUUID);
        int ticksSinceWarning = currentTick - warningTick;
        
        // 如果在预警后的5tick内闪避，算作极限闪避
        boolean isPerfect = ticksSinceWarning >= 0 && ticksSinceWarning <= 5;
        
        // 清除预警记录
        attackWarnings.remove(attackerUUID);
        
        if (isPerfect) {
            EndshopJob.LOGGER.debug("[极限闪避] 玩家 {} 对 {} 触发了极限闪避!", 
                player.getName().getString(), attacker.getName().getString());
        }
        
        return isPerfect;
    }
    
    /**
     * 更新检测器（每tick调用）
     * @param currentTick 当前tick
     */
    public void tick(int currentTick) {
        // 清除过期的预警记录
        attackWarnings.entrySet().removeIf(entry -> 
            currentTick - entry.getValue() > ATTACK_WARNING_DURATION
        );
    }
    
    /**
     * 清除所有预警
     */
    public void clear() {
        attackWarnings.clear();
    }
    
    /**
     * 清除特定实体的预警
     * @param entity 实体
     */
    public void clearWarning(LivingEntity entity) {
        attackWarnings.remove(entity.getUUID());
    }
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT(CompoundTag tag) {
        // 暂时不保存，因为预警是临时状态
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        // 暂时不加载
    }
}
