package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.EndshopJob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 青霆剑管理器 - 追踪并处理青霆剑的持续雷击伤害
 */
public class QingtingSwordManager {

    private static final Map<UUID, QingtingSwordGroup> ACTIVE_GROUPS = new HashMap<>();

    private QingtingSwordManager() {}

    public static void spawnSwords(Player owner, LivingEntity target, int count) {
        if (owner == null || target == null || count <= 0) {
            return;
        }

        QingtingSwordGroup group = ACTIVE_GROUPS.computeIfAbsent(
            target.getUUID(),
            id -> new QingtingSwordGroup(owner.getUUID(), target.getUUID())
        );
        group.swordCount = Math.min(6, group.swordCount + count);
        group.remainingTicks = Math.max(group.remainingTicks, 20 * 8);
    }

    public static void tick(ServerLevel level) {
        Iterator<Map.Entry<UUID, QingtingSwordGroup>> iterator = ACTIVE_GROUPS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, QingtingSwordGroup> entry = iterator.next();
            QingtingSwordGroup group = entry.getValue();
            group.remainingTicks--;

            if (group.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }

            LivingEntity target = findEntity(level, group.targetId);
            Player owner = findPlayer(level, group.ownerId);
            if (target == null || !target.isAlive() || owner == null) {
                iterator.remove();
                continue;
            }

            group.damageTick++;
            if (group.damageTick % 15 != 0) {
                continue;
            }

            float damage = 4.0f + group.swordCount * 1.5f;
            target.hurt(owner.damageSources().lightningBolt(), damage);
            spawnLightningParticles(level, target, group.swordCount);
        }
    }

    private static void spawnLightningParticles(ServerLevel level, LivingEntity target, int swordCount) {
        for (int i = 0; i < swordCount; i++) {
            double angle = (Math.PI * 2 / swordCount) * i + level.getGameTime() * 0.1;
            double radius = 1.2;
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double y = target.getY() + target.getBbHeight() * 0.6;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 3, 0.05, 0.1, 0.05, 0.02);
        }
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.3f, 1.6f);
    }

    private static LivingEntity findEntity(ServerLevel level, UUID id) {
        var entity = level.getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    private static Player findPlayer(ServerLevel level, UUID id) {
        return level.getPlayerByUUID(id);
    }

    public static void clearAll() {
        ACTIVE_GROUPS.clear();
    }

    private static class QingtingSwordGroup {
        private final UUID ownerId;
        private final UUID targetId;
        private int swordCount;
        private int remainingTicks;
        private int damageTick;

        private QingtingSwordGroup(UUID ownerId, UUID targetId) {
            this.ownerId = ownerId;
            this.targetId = targetId;
        }
    }
}
