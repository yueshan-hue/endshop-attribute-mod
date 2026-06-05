package com.endshop.job.combat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * 失衡节点系统 - 强大敌人特有机制
 * 在失衡值满之前，累积到特定节点数值可打断敌人动作
 */
public class ImbalanceNodeSystem {
    
    // 失衡节点配置（百分比）
    private static final float[] IMBALANCE_NODES = {0.25f, 0.5f, 0.75f}; // 25%, 50%, 75%
    // 节点触发后的冷却时间（tick）
    private static final int NODE_COOLDOWN = 120; // 6秒
    
    private final List<Integer> triggeredNodes = new ArrayList<>();
    private int lastTriggerTick = 0;
    
    /**
     * 检查并触发失衡节点
     * @param entity 目标实体
     * @param currentImbalance 当前失衡值
     * @param maxImbalance 最大失衡值
     * @param currentTick 当前tick
     * @return 是否触发了节点
     */
    public boolean checkAndTriggerNode(LivingEntity entity, int currentImbalance, 
                                       int maxImbalance, int currentTick) {
        // 检查冷却
        if (currentTick - lastTriggerTick < NODE_COOLDOWN) {
            return false;
        }
        
        // 计算当前失衡百分比
        float imbalanceRatio = (float) currentImbalance / maxImbalance;
        
        // 检查每个节点
        for (int i = 0; i < IMBALANCE_NODES.length; i++) {
            float nodeThreshold = IMBALANCE_NODES[i];
            int nodeValue = (int) (maxImbalance * nodeThreshold);
            
            // 如果达到节点阈值且未触发过
            if (currentImbalance >= nodeValue && !triggeredNodes.contains(i)) {
                triggerNode(entity, i, nodeValue, currentTick);
                triggeredNodes.add(i);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 触发失衡节点
     */
    private void triggerNode(LivingEntity entity, int nodeIndex, int nodeValue, int currentTick) {
        Level level = entity.level();
        
        // 根据节点等级执行不同效果
        switch (nodeIndex) {
            case 0: // 25% - 轻微硬直
                triggerMinorStagger(entity, level);
                break;
            case 1: // 50% - 中等硬直+打断动作
                triggerModerateStagger(entity, level);
                break;
            case 2: // 75% - 严重硬直+长时间打断
                triggerMajorStagger(entity, level);
                break;
        }
        
        lastTriggerTick = currentTick;
        
        // 发送提示消息
        if (!level.isClientSide && entity instanceof net.minecraft.world.entity.player.Player player) {
            String nodeLevel = switch (nodeIndex) {
                case 0 -> "§e初级";
                case 1 -> "§6中级";
                case 2 -> "§c高级";
                default -> "";
            };
            player.sendSystemMessage(
                Component.literal("§b§l✦ 失衡节点 " + nodeLevel + " §r已触发！")
            );
        }
    }
    
    /**
     * 触发轻微硬直（25%节点）
     */
    private void triggerMinorStagger(LivingEntity entity, Level level) {
        // 播放音效
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.5f, 1.2f);
        
        // 生成粒子
        spawnNodeParticles(level, entity, ParticleTypes.CRIT, 10);
        
        // 短暂减速
        entity.setDeltaMovement(
            entity.getDeltaMovement().x * 0.5,
            entity.getDeltaMovement().y,
            entity.getDeltaMovement().z * 0.5
        );
    }
    
    /**
     * 触发中等硬直（50%节点）
     */
    private void triggerModerateStagger(LivingEntity entity, Level level) {
        // 播放音效
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.GENERIC_HURT, SoundSource.PLAYERS, 0.8f, 1.0f);
        
        // 生成粒子
        spawnNodeParticles(level, entity, ParticleTypes.ENCHANTED_HIT, 20);
        
        // 停止移动
        entity.setDeltaMovement(0, entity.getDeltaMovement().y, 0);
        
        // 添加短暂的缓慢效果
        if (!level.isClientSide) {
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                40, // 2秒
                2,  // 等级3
                false,
                false
            ));
        }
    }
    
    /**
     * 触发严重硬直（75%节点）
     */
    private void triggerMajorStagger(LivingEntity entity, Level level) {
        // 播放音效
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 0.8f);
        
        // 生成大量粒子
        spawnNodeParticles(level, entity, ParticleTypes.EXPLOSION, 30);
        spawnNodeParticles(level, entity, ParticleTypes.ENCHANTED_HIT, 25);
        
        // 完全停止移动
        entity.setDeltaMovement(0, 0, 0);
        
        // 添加较长时间的眩晕效果
        if (!level.isClientSide) {
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.endshop.job.effect.ModEffects.STUN,
                60, // 3秒
                0,
                false,
                false
            ));
        }
    }
    
    /**
     * 生成节点触发粒子
     */
    private void spawnNodeParticles(Level level, LivingEntity entity, 
                                   net.minecraft.core.particles.ParticleOptions particleType, 
                                   int count) {
        double x = entity.getX();
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ();
        
        for (int i = 0; i < count; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                particleType,
                x + offsetX,
                y + offsetY,
                z + offsetZ,
                offsetX * 0.05,
                offsetY * 0.05,
                offsetZ * 0.05
            );
        }
    }
    
    /**
     * 重置所有节点状态
     */
    public void reset() {
        triggeredNodes.clear();
        lastTriggerTick = 0;
    }
    
    /**
     * 当失衡值重置时调用（例如进入失衡状态后）
     */
    public void onImbalanceReset() {
        reset();
    }
    
    /**
     * 获取已触发的节点数量
     */
    public int getTriggeredNodeCount() {
        return triggeredNodes.size();
    }
    
    /**
     * 检查指定节点是否已触发
     */
    public boolean isNodeTriggered(int nodeIndex) {
        return triggeredNodes.contains(nodeIndex);
    }
    
    /**
     * 获取所有节点阈值
     */
    public static float[] getNodeThresholds() {
        return IMBALANCE_NODES.clone();
    }
    
    /**
     * 获取节点冷却剩余时间
     */
    public int getNodeCooldownRemaining(int currentTick) {
        int remaining = NODE_COOLDOWN - (currentTick - lastTriggerTick);
        return Math.max(0, remaining);
    }
}
