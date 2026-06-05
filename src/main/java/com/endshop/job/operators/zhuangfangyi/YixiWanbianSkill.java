package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.SkillType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * 庄方宜连携技 - 一息万变
 * 对范围内敌人造成电磁伤害，天理合真状态下伤害提升且冷却恢复加快
 */
public class YixiWanbianSkill extends ActiveSkill {

    public static final String SKILL_ID = ZhuangFangyiHelper.YIXI_WANBIAN_ID;
    private static final double BASE_RANGE = 5.0;
    private static final float BASE_DAMAGE = 18.0f;

    public YixiWanbianSkill() {
        super(SKILL_ID, "一息万变",
            "对范围内敌人造成电磁伤害。天理合真状态下伤害倍率提高，冷却恢复速度提升至4倍。",
            10, 20, SkillType.CHAIN, 0, SKILL_ID);
    }

    @Override
    public void execute(Player player) {
        if (player == null || player.level().isClientSide) {
            return;
        }

        boolean tianliHezhen = ZhuangFangyiHelper.isInTianliHezhen(player);
        double range = tianliHezhen ? BASE_RANGE * 1.4 : BASE_RANGE;
        float damageMultiplier = tianliHezhen ? 1.5f : 1.0f;
        float damage = BASE_DAMAGE * damageMultiplier;

        int hitCount = 0;
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range), Mob::isAlive)) {
            mob.hurt(player.damageSources().lightningBolt(), damage);
            hitCount++;
        }

        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getY() + 1.0, player.getZ(),
                30, range * 0.5, 0.5, range * 0.5, 0.1);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1.2f);
        }

        player.sendSystemMessage(Component.literal(
            "§d§l一息万变 §7- 对 §e" + hitCount + "§7 名敌人造成 §c" + (int) damage + "§7 点电磁伤害"
                + (tianliHezhen ? " §6（天理合真）" : "")));
    }

    @Override
    public boolean isUnlocked() {
        return true;
    }

    @Override
    public ActiveSkill copy() {
        return new YixiWanbianSkill();
    }
}
