package com.endshop.job.combat.feedback;

import com.endshop.job.EndshopJob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 受击反馈系统 - 创建和管理受击反馈数据
 * 服务器端创建反馈，客户端接收并渲染
 */
public class HitFeedbackSystem {
    
    // 屏幕震动参数
    private static float shakeIntensity = 0.0f;
    private static int shakeDuration = 0;
    private static final float MAX_SHAKE_INTENSITY = 0.5f;
    private static final int MAX_SHAKE_DURATION = 10;
    
    /**
     * 创建受击反馈
     * @param target 目标实体
     * @param damage 伤害值
     * @param isCrit 是否暴击
     * @param isBlocked 是否被格挡
     * @param position 命中位置
     */
    public static HitFeedbackData createHitFeedback(LivingEntity target, float damage, 
            boolean isCrit, boolean isBlocked, Vec3 position) {
        
        HitFeedbackData data = new HitFeedbackData(
            target.getUUID(),
            target.getName().getString(),
            damage,
            isCrit,
            isBlocked,
            position,
            System.currentTimeMillis()
        );
        
        EndshopJob.LOGGER.debug("[受击反馈] 创建反馈: 目标={}, 伤害={}, 暴击={}, 格挡={}", 
            target.getName().getString(), damage, isCrit, isBlocked);
        
        return data;
    }
    
    /**
     * 向附近玩家发送受击反馈包
     * @param target 目标实体
     * @param damage 伤害值
     * @param isCrit 是否暴击
     * @param isBlocked 是否被格挡
     */
    public static void sendHitFeedbackToNearby(LivingEntity target, float damage, 
            boolean isCrit, boolean isBlocked) {
        
        HitFeedbackData data = createHitFeedback(target, damage, isCrit, isBlocked, target.position());
        
        // 创建并发送网络包
        HitFeedbackPacket packet = new HitFeedbackPacket(data);
        
        // 向附近玩家发送
        if (target.level().isClientSide()) {
            // 客户端：从服务器接收
            // 客户端会在HitFeedbackOverlay中处理
        } else {
            // 服务器：发送给所有可见玩家
            sendPacketToNearbyPlayers(target, packet);
        }
    }
    
    /**
     * 向附近玩家发送网络包
     */
    private static void sendPacketToNearbyPlayers(LivingEntity target, HitFeedbackPacket packet) {
        if (target.level() instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(target) < 256) { // 16 blocks squared
                    packet.sendToPlayer(player);
                }
            }
        }
    }
    
    /**
     * 生成受击粒子效果
     * @param entity 实体
     * @param isCrit 是否暴击
     */
    public static void spawnHitParticles(LivingEntity entity, boolean isCrit) {
        if (entity.level().isClientSide()) {
            int particleCount = isCrit ? 20 : 10;
            
            for (int i = 0; i < particleCount; i++) {
                double offsetX = (entity.level().random.nextDouble() - 0.5) * 1.5;
                double offsetY = entity.level().random.nextDouble() * 1.5 + 0.5;
                double offsetZ = (entity.level().random.nextDouble() - 0.5) * 1.5;
                
                entity.level().addParticle(
                    ParticleTypes.CRIT,
                    entity.getX() + offsetX,
                    entity.getY() + offsetY,
                    entity.getZ() + offsetZ,
                    0.0, 0.0, 0.0
                );
            }
        }
    }
    
    /**
     * 触发屏幕震动
     * @param player 玩家
     * @param intensity 强度 (0.0 - 1.0)
     */
    public static void triggerScreenShake(Player player, float intensity) {
        shakeIntensity = Math.min(intensity, MAX_SHAKE_INTENSITY);
        shakeDuration = MAX_SHAKE_DURATION;
        
        EndshopJob.LOGGER.debug("[受击反馈] 触发屏幕震动，强度: {}", intensity);
    }
    
    /**
     * 玩家受击时调用
     * @param player 玩家
     * @param damage 伤害值
     * @param isCrit 是否暴击
     */
    public static void onPlayerHit(Player player, float damage, boolean isCrit) {
        if (player.level().isClientSide()) {
            spawnHitParticles(player, isCrit);
            triggerScreenShake(player, isCrit ? 0.3f : 0.15f);
            HitFeedbackOverlay.triggerHitOverlay();
        }
    }
    
    /**
     * 玩家击杀敌人时调用
     * @param player 玩家
     * @param target 被击杀的实体
     */
    public static void onPlayerKill(Player player, LivingEntity target) {
        // 可以添加击杀特效
        EndshopJob.LOGGER.debug("[受击反馈] 玩家 {} 击杀 {}", 
            player.getName().getString(), target.getName().getString());
    }
    
    /**
     * 获取震动偏移
     */
    public static Vec3 getShakeOffset() {
        if (shakeDuration <= 0 || shakeIntensity <= 0) {
            return Vec3.ZERO;
        }
        
        shakeDuration--;
        shakeIntensity *= 0.8f;
        
        double offsetX = (Math.random() - 0.5) * 2.0 * shakeIntensity;
        double offsetY = (Math.random() - 0.5) * 2.0 * shakeIntensity;
        
        return new Vec3(offsetX, offsetY, 0.0);
    }
    
    /**
     * 清空所有效果
     */
    public static void clear() {
        shakeIntensity = 0.0f;
        shakeDuration = 0;
    }
    
    /**
     * 受击反馈数据
     */
    public static class HitFeedbackData {
        public final java.util.UUID targetUUID;
        public final String targetName;
        public final float damage;
        public final boolean isCrit;
        public final boolean isBlocked;
        public final Vec3 position;
        public final long timestamp;
        
        public HitFeedbackData(java.util.UUID targetUUID, String targetName, float damage,
                boolean isCrit, boolean isBlocked, Vec3 position, long timestamp) {
            this.targetUUID = targetUUID;
            this.targetName = targetName;
            this.damage = damage;
            this.isCrit = isCrit;
            this.isBlocked = isBlocked;
            this.position = position;
            this.timestamp = timestamp;
        }
        
        /**
         * 获取显示文本
         */
        public String getDisplayText() {
            String prefix = isBlocked ? "BLOCKED " : "";
            if (isCrit) {
                return prefix + String.format("%.0f!", damage);
            }
            return prefix + String.format("%.0f", damage);
        }
        
        /**
         * 获取颜色
         */
        public int getColor() {
            if (isBlocked) {
                return 0xFF888888; // 灰色
            }
            if (isCrit) {
                return 0xFFFFD700; // 金色
            }
            return 0xFFFFFFFF; // 白色
        }
        
        /**
         * 获取文本大小
         */
        public float getTextScale() {
            return isCrit ? 1.5f : 1.0f;
        }
        
        /**
         * 保存到NBT
         */
        public CompoundTag saveToNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("targetUUID", targetUUID);
            tag.putString("targetName", targetName);
            tag.putFloat("damage", damage);
            tag.putBoolean("isCrit", isCrit);
            tag.putBoolean("isBlocked", isBlocked);
            tag.putDouble("posX", position.x);
            tag.putDouble("posY", position.y);
            tag.putDouble("posZ", position.z);
            tag.putLong("timestamp", timestamp);
            return tag;
        }
        
        /**
         * 从NBT加载
         */
        public static HitFeedbackData loadFromNBT(CompoundTag tag) {
            return new HitFeedbackData(
                tag.getUUID("targetUUID"),
                tag.getString("targetName"),
                tag.getFloat("damage"),
                tag.getBoolean("isCrit"),
                tag.getBoolean("isBlocked"),
                new Vec3(tag.getDouble("posX"), tag.getDouble("posY"), tag.getDouble("posZ")),
                tag.getLong("timestamp")
            );
        }
    }
    
    /**
     * 网络包（用于发送受击反馈）
     */
    public static class HitFeedbackPacket {
        public final HitFeedbackData data;
        
        public HitFeedbackPacket(HitFeedbackData data) {
            this.data = data;
        }
        
        public void sendToPlayer(ServerPlayer player) {
            // 在实际实现中，这里会创建一个自定义网络包并发送
            // HitFeedbackPacket是一个标记类，实际网络传输由NeoForge处理
            CompoundTag tag = data.saveToNBT();
            // player.connection.send(new ClientboundCustomPayloadPacket(...));
        }
    }
}
