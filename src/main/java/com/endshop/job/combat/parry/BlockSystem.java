package com.endshop.job.combat.parry;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 格挡系统 - 处理玩家格挡机制
 * 长按格挡键进入格挡状态
 * 格挡消耗体力，减免伤害
 * 重攻击无法被格挡（护盾破碎）
 */
public class BlockSystem {
    
    private static final BlockSystem INSTANCE = new BlockSystem();
    
    // ===== 格挡参数 =====
    private static final float BLOCK_STAMINA_COST_PER_TICK = 5.0f; // 每tick消耗体力
    private static final int MAX_BLOCK_DURATION_TICKS = 60; // 3秒 = 60 ticks
    private static final int BLOCK_COOLDOWN_TICKS = 10; // 0.5秒 = 10 ticks
    private static final float BLOCK_DAMAGE_REDUCTION = 0.70f; // 70%伤害减免
    
    // ===== 格挡状态 =====
    private final Map<UUID, BlockState> playerBlockStates = new HashMap<>();
    
    private BlockSystem() {}
    
    public static BlockSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * 开始格挡
     * @param player 玩家
     * @return 是否成功开始格挡
     */
    public boolean startBlock(Player player) {
        UUID uuid = player.getUUID();
        
        // 检查是否在冷却中
        BlockState state = playerBlockStates.get(uuid);
        if (state != null && state.cooldownTicks > 0) {
            EndshopJob.LOGGER.debug("[格挡系统] {} 在冷却中，无法格挡", player.getName().getString());
            return false;
        }
        
        // 检查体力是否足够
        float stamina = getPlayerStamina(player);
        if (stamina < BLOCK_STAMINA_COST_PER_TICK) {
            EndshopJob.LOGGER.debug("[格挡系统] {} 体力不足，无法格挡", player.getName().getString());
            return false;
        }
        
        // 开始格挡
        if (state == null) {
            state = new BlockState();
            playerBlockStates.put(uuid, state);
        }
        state.isBlocking = true;
        state.blockTicks = 0;
        state.cooldownTicks = 0;
        
        EndshopJob.LOGGER.debug("[格挡系统] {} 开始格挡", player.getName().getString());
        return true;
    }
    
    /**
     * 停止格挡
     * @param player 玩家
     */
    public void stopBlock(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        
        if (state != null && state.isBlocking) {
            state.isBlocking = false;
            state.cooldownTicks = BLOCK_COOLDOWN_TICKS;
            
            EndshopJob.LOGGER.debug("[格挡系统] {} 停止格挡，进入 {} tick冷却", 
                player.getName().getString(), BLOCK_COOLDOWN_TICKS);
        }
    }
    
    /**
     * 每tick更新
     * @param player 玩家
     */
    public void tick(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        
        if (state == null) return;
        
        // 更新冷却
        if (state.cooldownTicks > 0) {
            state.cooldownTicks--;
        }
        
        // 如果正在格挡
        if (state.isBlocking) {
            // 消耗体力
            float stamina = getPlayerStamina(player);
            if (stamina >= BLOCK_STAMINA_COST_PER_TICK) {
                consumeStamina(player, BLOCK_STAMINA_COST_PER_TICK);
                state.blockTicks++;
                
                // 检查最大持续时间
                if (state.blockTicks >= MAX_BLOCK_DURATION_TICKS) {
                    EndshopJob.LOGGER.debug("[格挡系统] {} 格挡超时，强制停止", player.getName().getString());
                    stopBlock(player);
                }
            } else {
                // 体力耗尽，强制停止格挡
                EndshopJob.LOGGER.debug("[格挡系统] {} 体力耗尽，停止格挡", player.getName().getString());
                stopBlock(player);
            }
        }
    }
    
    /**
     * 检查玩家是否正在格挡
     * @param player 玩家
     * @return 是否在格挡
     */
    public boolean isBlocking(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        return state != null && state.isBlocking;
    }
    
    /**
     * 获取格挡伤害减免
     * @return 伤害减免比例（0.0 - 1.0）
     */
    public float getBlockDamageReduction() {
        return BLOCK_DAMAGE_REDUCTION;
    }
    
    /**
     * 获取格挡减免后的实际伤害
     * @param originalDamage 原始伤害
     * @return 减免后的伤害
     */
    public float getReducedDamage(float originalDamage) {
        return originalDamage * (1.0f - BLOCK_DAMAGE_REDUCTION);
    }
    
    /**
     * 检查是否可以格挡（不考虑冷却）
     */
    public boolean canBlock(Player player) {
        float stamina = getPlayerStamina(player);
        return stamina >= BLOCK_STAMINA_COST_PER_TICK;
    }
    
    /**
     * 获取当前格挡持续时间（tick）
     */
    public int getBlockDuration(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        return state != null ? state.blockTicks : 0;
    }
    
    /**
     * 获取剩余冷却时间（tick）
     */
    public int getCooldownRemaining(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        return state != null ? state.cooldownTicks : 0;
    }
    
    /**
     * 获取玩家体力值
     */
    private float getPlayerStamina(Player player) {
        // 从能量系统获取体力
        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
        if (energyData != null) {
            return energyData.getCurrentEnergy();
        }
        return 100f; // 默认体力值
    }
    
    /**
     * 消耗体力
     */
    private void consumeStamina(Player player, float amount) {
        // 体力消耗直接标记能量使用（简化处理）
        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
        if (energyData != null) {
            energyData.consumeForSkill();
        }
    }
    
    /**
     * 检查是否是护盾破碎攻击（无法格挡）
     * @param attacker 攻击者
     * @return 是否是护盾破碎攻击
     */
    public boolean isGuardBreakAttack(Object attacker) {
        // 在实际实现中，检查攻击者是否使用双手武器等
        // 这里简化处理
        return false;
    }
    
    /**
     * 格挡失败处理（护盾破碎）
     * @param player 玩家
     */
    public void onGuardBreak(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        
        if (state != null) {
            state.isBlocking = false;
            state.cooldownTicks = BLOCK_COOLDOWN_TICKS * 2; // 加长冷却时间
            
            EndshopJob.LOGGER.debug("[格挡系统] {} 护盾破碎！", player.getName().getString());
        }
    }
    
    /**
     * 清空所有状态
     */
    public void clear() {
        playerBlockStates.clear();
    }
    
    /**
     * 清空指定玩家的状态
     */
    public void clearPlayer(UUID uuid) {
        playerBlockStates.remove(uuid);
    }
    
    // ===== NBT序列化 =====
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("playerCount", playerBlockStates.size());
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        // 格挡状态是临时状态，不需要持久化
        playerBlockStates.clear();
    }
    
    /**
     * 玩家格挡状态
     */
    private static class BlockState {
        boolean isBlocking = false;
        int blockTicks = 0;
        int cooldownTicks = 0;
        
        BlockState() {}
        
        /**
         * 保存到NBT
         */
        CompoundTag saveToNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("isBlocking", isBlocking);
            tag.putInt("blockTicks", blockTicks);
            tag.putInt("cooldownTicks", cooldownTicks);
            return tag;
        }
        
        /**
         * 从NBT加载
         */
        void loadFromNBT(CompoundTag tag) {
            isBlocking = tag.getBoolean("isBlocking");
            blockTicks = tag.getInt("blockTicks");
            cooldownTicks = tag.getInt("cooldownTicks");
        }
    }
    
    /**
     * 获取状态描述
     */
    public String getStatusDescription(Player player) {
        UUID uuid = player.getUUID();
        BlockState state = playerBlockStates.get(uuid);
        
        if (state == null) {
            return "未在格挡";
        }
        if (state.isBlocking) {
            float remainingPercent = (MAX_BLOCK_DURATION_TICKS - state.blockTicks) * 100f / MAX_BLOCK_DURATION_TICKS;
            return String.format("格挡中 (%.0f%%)", remainingPercent);
        }
        if (state.cooldownTicks > 0) {
            return String.format("冷却中 (%d ticks)", state.cooldownTicks);
        }
        return "就绪";
    }
}
