package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 怪物混沌词缀战斗效果处理器
 * 处理怪物身上词缀的战斗效果
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class MonsterChaosAffixHandler {

    // 冷却时间映射
    private static final Map<String, Integer> COOLDOWN_MAP = new HashMap<>();
    private static final int DODGE_COOLDOWN_TICKS = 30;
    private static final int LIFE_STEAL_COOLDOWN_TICKS = 15;

    /**
     * 实体Tick事件 - 处理怪物的持续性词缀效果
     */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof LivingEntity living)) return;

        // 检查是否是怪物（或者是否配置了词缀）
        MonsterChaosAffixAttachment.MonsterAffixData affixData =
                MonsterChaosAffixAttachment.getAffixData(entity);

        if (affixData.getAffixes().isEmpty()) return;

        // 处理生命回复词缀
        handleMonsterRegen(living, affixData);

        // 处理冷却缩减（通过攻击速度属性体现）
        handleMonsterCooldownReduction(living, affixData);
    }

    /**
     * 处理怪物生命回复
     */
    private static void handleMonsterRegen(LivingEntity entity, MonsterChaosAffixAttachment.MonsterAffixData data) {
        double regen = data.getTotalValueByType(ChaosAffixType.WILL_REGEN);
        if (regen > 0 && entity.tickCount % 20 == 0) { // 每秒一次
            float healAmount = (float) (regen * 0.5);
            if (healAmount > 0 && entity.getHealth() < entity.getMaxHealth()) {
                entity.heal(healAmount);

                // 生成回复粒子
                ServerLevel level = (ServerLevel) entity.level();
                level.sendParticles(
                        ParticleTypes.HEART,
                        entity.getX() + (level.random.nextDouble() - 0.5) * 0.5,
                        entity.getY() + level.random.nextDouble() * 1.5,
                        entity.getZ() + (level.random.nextDouble() - 0.5) * 0.5,
                        2, 0, 0.1, 0, 0
                );
            }
        }
    }

    /**
     * 处理怪物冷却缩减
     */
    private static void handleMonsterCooldownReduction(LivingEntity entity, MonsterChaosAffixAttachment.MonsterAffixData data) {
        double cooldownRed = data.getTotalValueByType(ChaosAffixType.INTELLECT_COOLDOWN);
        if (cooldownRed > 0) {
            // 通过攻击速度属性体现冷却缩减效果
            var attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
            if (attackSpeedAttr != null) {
                attackSpeedAttr.getValue(); // 确保属性存在
                // 注意：这里需要更复杂的实现来持久化冷却缩减效果
            }
        }
    }

    /**
     * 怪物攻击事件 - 处理攻击相关的词缀效果
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMonsterAttack(LivingDamageEvent.Pre event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)) return;
        if (attacker.level().isClientSide()) return;

        MonsterChaosAffixAttachment.MonsterAffixData data =
                MonsterChaosAffixAttachment.getAffixData(attacker);

        if (data.getAffixes().isEmpty()) return;

        float originalDamage = event.getNewDamage();

        // 处理护甲穿透（力量系）
        double armorPen = data.getTotalValueByType(ChaosAffixType.STRENGTH_ARMOR_PEN);
        if (armorPen > 0) {
            float penDamage = originalDamage * (1 + (float) armorPen);
            event.setNewDamage(penDamage);

            // 生成穿透粒子
            ServerLevel level = (ServerLevel) livingAttacker.level();
            LivingEntity target = event.getEntity();
            for (int i = 0; i < 3; i++) {
                level.sendParticles(
                        ParticleTypes.CRIT,
                        target.getX() + (level.random.nextDouble() - 0.5) * 0.5,
                        target.getY() + level.random.nextDouble() * 1.5,
                        target.getZ() + (level.random.nextDouble() - 0.5) * 0.5,
                        1, 0, 0, 0, 0
                );
            }
        }

        // 处理技能伤害加成（智识系）
        double skillDamage = data.getTotalValueByType(ChaosAffixType.INTELLECT_SKILL_DAMAGE);
        if (skillDamage > 0 && isSkillDamage(event)) {
            float bonusDamage = originalDamage * (float) skillDamage;
            event.setNewDamage(originalDamage + bonusDamage);
        }

        // 处理虚空词缀（混沌特殊）
        double voidBonus = data.getTotalValueByType(ChaosAffixType.CHAOS_VOID);
        if (voidBonus > 0) {
            float voidDamage = originalDamage * (float) voidBonus;
            event.setNewDamage(originalDamage + voidDamage);

            // 生成虚空粒子
            ServerLevel level = (ServerLevel) livingAttacker.level();
            LivingEntity target = event.getEntity();
            for (int i = 0; i < 5; i++) {
                level.sendParticles(
                        ParticleTypes.REVERSE_PORTAL,
                        target.getX() + (level.random.nextDouble() - 0.5) * 1,
                        target.getY() + level.random.nextDouble() * 2,
                        target.getZ() + (level.random.nextDouble() - 0.5) * 1,
                        1, 0, 0.05, 0, 0
                );
            }
        }

        // 处理血液词缀（消耗生命换取伤害）
        double bloodBonus = data.getTotalValueByType(ChaosAffixType.CHAOS_BLOOD);
        if (bloodBonus > 0) {
            float healthCost = livingAttacker.getHealth() * (float) bloodBonus * 0.1f;
            if (healthCost > 0 && livingAttacker.getHealth() > healthCost + 2) {
                livingAttacker.hurt(livingAttacker.damageSources().magic(), healthCost);
                // 伤害增加
                event.setNewDamage(event.getNewDamage() * 1.5f);

                // 生成血液粒子
                ServerLevel level = (ServerLevel) livingAttacker.level();
                for (int i = 0; i < 5; i++) {
                    level.sendParticles(
                            ParticleTypes.DRIPPING_DRIPSTONE_LAVA,
                            livingAttacker.getX() + (level.random.nextDouble() - 0.5) * 0.5,
                            livingAttacker.getY() + level.random.nextDouble(),
                            livingAttacker.getZ() + (level.random.nextDouble() - 0.5) * 0.5,
                            1, 0, 0.1, 0, 0
                    );
                }
            }
        }

        // 处理生命偷取（意志系）- 在伤害结算后处理
        double lifeSteal = data.getTotalValueByType(ChaosAffixType.WILL_LIFE_STEAL);
        if (lifeSteal > 0) {
            String cooldownKey = livingAttacker.getStringUUID() + "_life_steal";
            Integer lastStealTick = COOLDOWN_MAP.get(cooldownKey);
            int currentTick = livingAttacker.tickCount;

            if (lastStealTick == null || currentTick - lastStealTick >= LIFE_STEAL_COOLDOWN_TICKS) {
                float healAmount = event.getNewDamage() * (float) lifeSteal;
                if (healAmount > 0) {
                    livingAttacker.heal(healAmount);
                    COOLDOWN_MAP.put(cooldownKey, currentTick);

                    // 生成生命偷取粒子
                    ServerLevel level = (ServerLevel) livingAttacker.level();
                    for (int i = 0; i < 3; i++) {
                        level.sendParticles(
                                ParticleTypes.HEART,
                                livingAttacker.getX() + (level.random.nextDouble() - 0.5) * 0.5,
                                livingAttacker.getY() + level.random.nextDouble(),
                                livingAttacker.getZ() + (level.random.nextDouble() - 0.5) * 0.5,
                                1, 0, 0.1, 0, 0
                        );
                    }
                }
            }
        }
    }

    /**
     * 怪物受到伤害事件 - 处理防御相关的词缀效果
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMonsterHurt(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        MonsterChaosAffixAttachment.MonsterAffixData data =
                MonsterChaosAffixAttachment.getAffixData(entity);

        if (data.getAffixes().isEmpty()) return;

        Entity attacker = event.getSource().getEntity();

        // 处理闪避词缀（敏捷系）
        double dodgeChance = data.getTotalValueByType(ChaosAffixType.AGILITY_DODGE);
        if (dodgeChance > 0) {
            String cooldownKey = entity.getStringUUID() + "_monster_dodge";
            Integer lastDodgeTick = COOLDOWN_MAP.get(cooldownKey);
            int currentTick = entity.tickCount;

            if (lastDodgeTick == null || currentTick - lastDodgeTick >= DODGE_COOLDOWN_TICKS) {
                if (entity.getRandom().nextDouble() < dodgeChance) {
                    // 闪避成功
                    event.setAmount(0);
                    event.setCanceled(true);
                    COOLDOWN_MAP.put(cooldownKey, currentTick);

                    // 生成闪避粒子
                    ServerLevel level = (ServerLevel) entity.level();
                    for (int i = 0; i < 10; i++) {
                        level.sendParticles(
                                ParticleTypes.CLOUD,
                                entity.getX() + (level.random.nextDouble() - 0.5) * 1,
                                entity.getY() + level.random.nextDouble() * 2,
                                entity.getZ() + (level.random.nextDouble() - 0.5) * 1,
                                1, 0, 0.1, 0, 0
                        );
                    }

                    EndshopJob.LOGGER.debug("[怪物混沌词缀] {} 闪避了攻击！", entity.getName().getString());
                    return;
                }
            }
        }

        // 处理诅咒词缀（混沌特殊）- 对攻击者施加负面效果
        double cursedChance = data.getTotalValueByType(ChaosAffixType.CHAOS_CURSED);
        if (cursedChance > 0 && attacker instanceof LivingEntity livingAttacker) {
            // 给攻击者施加虚弱效果
            livingAttacker.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    60, // 3秒
                    0,
                    false, true
            ));

            // 生成诅咒粒子
            ServerLevel level = (ServerLevel) entity.level();
            for (int i = 0; i < 8; i++) {
                level.sendParticles(
                        ParticleTypes.SOUL,
                        livingAttacker.getX() + (level.random.nextDouble() - 0.5) * 1,
                        livingAttacker.getY() + level.random.nextDouble() * 2,
                        livingAttacker.getZ() + (level.random.nextDouble() - 0.5) * 1,
                        1, 0, 0.05, 0, 0
                );
            }

            EndshopJob.LOGGER.debug("[怪物混沌词缀] {} 的诅咒效果触发！", entity.getName().getString());
        }
    }

    /**
     * 怪物死亡事件 - 清理数据
     */
    @SubscribeEvent
    public static void onMonsterDeath(LivingDeathEvent event) {
        // 死亡时不需要特别处理，附件会自动清理
    }

    /**
     * 判断是否为技能伤害
     */
    private static boolean isSkillDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        // 检查伤害来源是否是技能相关
        return source.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)
                || source.getDirectEntity() != event.getSource().getEntity();
    }
}
