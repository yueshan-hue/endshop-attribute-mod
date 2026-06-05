package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.combat.element.ElementAttachmentHelper;
import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.SkillType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * 庄方宜战技 - 惊霆诀
 * 对范围内敌人进行多次雷击，天理合真状态下伤害与范围提升
 */
public class JingtingJueSkill extends ActiveSkill {

    public static final String SKILL_ID = ZhuangFangyiHelper.JINGTING_JUE_ID;
    private static final int STRIKE_COUNT = 5;
    private static final double BASE_RANGE = 6.0;
    private static final float BASE_DAMAGE = 12.0f;

    public JingtingJueSkill() {
        super(SKILL_ID, "惊霆诀",
            "召唤雷击打击敌人。天理合真状态下伤害倍率提高、范围扩大，末段雷击施加电磁附着。",
            10, 12, SkillType.TACTICAL, 0, SKILL_ID);
    }

    @Override
    public void execute(Player player) {
        if (player == null || player.level().isClientSide) {
            return;
        }

        boolean tianliHezhen = ZhuangFangyiHelper.isInTianliHezhen(player);
        double range = tianliHezhen ? BASE_RANGE * 1.5 : BASE_RANGE;
        float damageMultiplier = tianliHezhen ? 1.5f : 1.0f;

        Vec3 look = player.getLookAngle();
        Vec3 center = player.position().add(look.scale(2.0));
        AABB area = new AABB(center, center).inflate(range, 2.0, range);

        List<Monster> targets = player.level().getEntitiesOfClass(Monster.class, area, Monster::isAlive);
        if (targets.isEmpty()) {
            player.sendSystemMessage(Component.literal("§e惊霆诀：§7未找到可雷击的目标"));
            return;
        }

        Monster primaryTarget = targets.stream()
            .min(Comparator.comparingDouble(m -> m.distanceToSqr(player)))
            .orElse(targets.get(0));

        for (int i = 0; i < STRIKE_COUNT; i++) {
            Monster target = targets.get(i % targets.size());
            float damage = BASE_DAMAGE * damageMultiplier * (1.0f + i * 0.1f);
            target.hurt(player.damageSources().lightningBolt(), damage);
            spawnLightningEffect(player, target);

            if (i == STRIKE_COUNT - 1) {
                ElementAttachmentHelper.applyElectromagnetic(target, 100, 6.0f);
            }
        }

        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        boolean firstFreeCast = tianliHezhen && !data.hasUsedFreeJingtingJue();
        if (firstFreeCast) {
            data.markFreeJingtingUsed();
            QingtingSwordManager.spawnSwords(player, primaryTarget, 3);
            player.sendSystemMessage(Component.literal("§b§l惊霆诀 §7- §e首次施放免费，§a生成3柄青霆剑！"));
        } else if (tianliHezhen) {
            QingtingSwordManager.spawnSwords(player, primaryTarget, 1);
            player.sendSystemMessage(Component.literal("§b§l惊霆诀 §7- 雷击造成 §c" + (int)(BASE_DAMAGE * damageMultiplier) + "§7 点伤害（天理合真强化）"));
        } else {
            player.sendSystemMessage(Component.literal("§b§l惊霆诀 §7- 雷击造成 §c" + (int)(BASE_DAMAGE * damageMultiplier) + "§7 点伤害"));
        }
    }

    private static void spawnLightningEffect(Player player, LivingEntity target) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
            target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
            12, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.5f, 1.4f);
    }

    @Override
    public boolean isUnlocked() {
        return true;
    }

    @Override
    public ActiveSkill copy() {
        return new JingtingJueSkill();
    }
}
