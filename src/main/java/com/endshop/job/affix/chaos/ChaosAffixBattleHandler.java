package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.AttributeDataAttachment;
import com.endshop.job.item.weapon.WeaponItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 混沌词缀战斗效果处理器
 * 处理那些无法通过属性修改器实现的词缀效果
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ChaosAffixBattleHandler {

    // 闪避效果持续时间（tick）
    private static final int DODGE_COOLDOWN_TICKS = 20;

    // 冷却缩减修饰符ID
    private static final ResourceLocation COOLDOWN_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "chaos_cooldown_reduction");

    // 护甲穿透修饰符ID
    private static final ResourceLocation ARMOR_PEN_ID =
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "chaos_armor_pen");

    // 生命偷取标记
    private static final Map<String, Float> LIFE_STEAL_COOLDOWN = new HashMap<>();

    /**
     * 玩家Tick事件 - 处理冷却缩减和生命回复词缀
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        // 收集所有装备的混沌词缀
        List<ChaosAffixEffect> allEffects = collectChaosAffixEffects(player);
        if (allEffects.isEmpty()) return;

        // 处理冷却缩减词缀
        handleCooldownReduction(player, allEffects);

        // 处理生命回复词缀（意志系）
        handleWillRegen(player, allEffects);
    }

    /**
     * 收集玩家所有装备上的混沌词缀效果
     */
    private static List<ChaosAffixEffect> collectChaosAffixEffects(Player player) {
        List<ChaosAffixEffect> effects = new java.util.ArrayList<>();

        // 检查主手武器
        ItemStack mainhand = player.getMainHandItem();
        collectEffectsFromStack(mainhand, effects);

        // 检查副手物品
        ItemStack offhand = player.getOffhandItem();
        collectEffectsFromStack(offhand, effects);

        // 检查盔甲装备
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (slot.isArmor()) {
                collectEffectsFromStack(player.getItemBySlot(slot), effects);
            }
        }

        return effects;
    }

    /**
     * 从物品上收集混沌词缀效果
     */
    private static void collectEffectsFromStack(ItemStack stack, List<ChaosAffixEffect> effects) {
        if (stack.isEmpty() || !ChaosModifier.hasChaosData(stack)) return;

        for (ChaosAffix affix : ChaosModifier.getAffixes(stack)) {
            ChaosAffixType type = affix.getType();
            double value = affix.getValue();

            switch (type) {
                case INTELLECT_COOLDOWN -> effects.add(new ChaosAffixEffect(type, value, stack));
                case WILL_REGEN -> effects.add(new ChaosAffixEffect(type, value, stack));
                case WILL_LIFE_STEAL -> effects.add(new ChaosAffixEffect(type, value, stack));
                case CHAOS_CURSED -> effects.add(new ChaosAffixEffect(type, value, stack));
                case CHAOS_VOID -> effects.add(new ChaosAffixEffect(type, value, stack));
                case CHAOS_BLOOD -> effects.add(new ChaosAffixEffect(type, value, stack));
                default -> {
                    // 其他词缀在属性修改器中处理
                }
            }
        }
    }

    /**
     * 处理冷却缩减词缀
     */
    private static void handleCooldownReduction(Player player, List<ChaosAffixEffect> effects) {
        double cooldownReduction = 0;

        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.INTELLECT_COOLDOWN) {
                cooldownReduction += effect.value();
            }
        }

        if (cooldownReduction <= 0) return;

        // 获取攻击速度属性（用于显示冷却缩减效果）
        var attackSpeedAttr = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            // 移除旧的冷却缩减修饰符
            attackSpeedAttr.removeModifier(COOLDOWN_MODIFIER_ID);

            // 添加新的修饰符（冷却缩减通过攻击速度体现）
            AttributeModifier modifier = new AttributeModifier(
                    COOLDOWN_MODIFIER_ID,
                    cooldownReduction * 0.1, // 10%移速加成代表冷却缩减
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            );
            attackSpeedAttr.addTransientModifier(modifier);
        }
    }

    /**
     * 处理生命回复词缀（意志系）
     */
    private static void handleWillRegen(Player player, List<ChaosAffixEffect> effects) {
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.WILL_REGEN) {
                // 每秒回复（value * 0.5 点生命）
                float regenPerSecond = (float) (effect.value() * 0.5);
                if (regenPerSecond > 0 && player.tickCount % 20 == 0) { // 每秒一次
                    player.heal(regenPerSecond);

                    // 生成回复粒子
                    if (player.level().isClientSide == false) {
                        for (int i = 0; i < 3; i++) {
                            player.level().addParticle(
                                    ParticleTypes.HEART,
                                    player.getX() + (Math.random() - 0.5) * 0.5,
                                    player.getY() + Math.random() * 1.5,
                                    player.getZ() + (Math.random() - 0.5) * 0.5,
                                    0, 0.1, 0
                            );
                        }
                    }
                }
            }
        }
    }

    /**
     * 攻击伤害事件 - 处理护甲穿透、技能伤害、生命偷取、虚空、血液词缀
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerAttack(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        List<ChaosAffixEffect> effects = collectChaosAffixEffects(player);
        if (effects.isEmpty()) return;

        LivingEntity target = event.getEntity();
        float originalDamage = event.getNewDamage();

        // 处理护甲穿透（力量系）
        float armorPenBonus = 0;
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.STRENGTH_ARMOR_PEN) {
                armorPenBonus += effect.value();
            }
        }
        if (armorPenBonus > 0) {
            // 护甲穿透：增加伤害，模拟忽略护甲
            float penDamage = originalDamage * (1 + armorPenBonus);
            event.setNewDamage(penDamage);

            // 生成穿透粒子
            for (int i = 0; i < 5; i++) {
                player.level().addParticle(
                        ParticleTypes.CRIT,
                        target.getX() + (Math.random() - 0.5) * 0.5,
                        target.getY() + Math.random() * 1.5,
                        target.getZ() + (Math.random() - 0.5) * 0.5,
                        0, 0, 0
                );
            }
        }

        // 处理技能伤害加成（智识系）
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.INTELLECT_SKILL_DAMAGE) {
                // 检查是否是技能伤害（通过伤害来源判断）
                if (isSkillDamage(event)) {
                    float skillBonus = event.getNewDamage() * (float) effect.value();
                    event.setNewDamage(event.getNewDamage() + skillBonus);
                }
            }
        }

        // 处理血液词缀（消耗生命换取伤害）
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.CHAOS_BLOOD) {
                float healthCost = player.getHealth() * (float) effect.value() * 0.1f;
                if (healthCost > 0 && player.getHealth() > healthCost + 2) {
                    player.hurt(player.damageSources().magic(), healthCost);
                    // 伤害增加100%
                    event.setNewDamage(event.getNewDamage() * 2f);

                    // 生成血液粒子
                    for (int i = 0; i < 10; i++) {
                        player.level().addParticle(
                                ParticleTypes.DRIPPING_DRIPSTONE_LAVA,
                                player.getX() + (Math.random() - 0.5) * 0.5,
                                player.getY() + Math.random(),
                                player.getZ() + (Math.random() - 0.5) * 0.5,
                                0, 0.1, 0
                        );
                    }
                }
            }
        }

        // 处理虚空词缀（混沌特殊）
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.CHAOS_VOID) {
                // 虚空伤害加成
                float voidBonus = event.getNewDamage() * (float) effect.value();
                event.setNewDamage(event.getNewDamage() + voidBonus);

                // 生成虚空粒子
                for (int i = 0; i < 8; i++) {
                    player.level().addParticle(
                            ParticleTypes.REVERSE_PORTAL,
                            target.getX() + (Math.random() - 0.5) * 1,
                            target.getY() + Math.random() * 2,
                            target.getZ() + (Math.random() - 0.5) * 1,
                            0, 0.05, 0
                    );
                }
            }
        }
    }

    /**
     * 伤害结算后事件 - 处理生命偷取
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        List<ChaosAffixEffect> effects = collectChaosAffixEffects(player);
        if (effects.isEmpty()) return;

        // 处理生命偷取（意志系）
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.WILL_LIFE_STEAL) {
                String cooldownKey = player.getStringUUID();
                Float lastSteal = LIFE_STEAL_COOLDOWN.get(cooldownKey);
                int currentTick = player.tickCount;

                // 冷却检查（每10tick最多触发一次）
                if (lastSteal != null && currentTick - lastSteal < 10) continue;

                float damage = event.getNewDamage();
                float healAmount = damage * (float) effect.value();

                if (healAmount > 0 && player.getHealth() < player.getMaxHealth()) {
                    player.heal(healAmount);
                    LIFE_STEAL_COOLDOWN.put(cooldownKey, (float) currentTick);

                    // 生成生命偷取粒子
                    for (int i = 0; i < 5; i++) {
                        player.level().addParticle(
                                ParticleTypes.HEART,
                                player.getX() + (Math.random() - 0.5) * 0.5,
                                player.getY() + Math.random(),
                                player.getZ() + (Math.random() - 0.5) * 0.5,
                                0, 0.1, 0
                        );
                    }
                }
            }
        }
    }

    /**
     * 受到伤害事件 - 处理闪避和诅咒词缀
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        List<ChaosAffixEffect> effects = collectChaosAffixEffects(player);
        if (effects.isEmpty()) return;

        Entity attacker = event.getSource().getEntity();
        String cooldownKey = player.getStringUUID() + "_dodge";

        // 处理闪避词缀（敏捷系）
        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.AGILITY_DODGE) {
                // 检查冷却
                Integer lastDodgeTick = DODGE_COOLDOWN_MAP.get(cooldownKey);
                int currentTick = player.tickCount;

                if (lastDodgeTick != null && currentTick - lastDodgeTick < DODGE_COOLDOWN_TICKS) {
                    continue; // 还在冷却中
                }

                // 判定是否闪避（根据词缀数值）
                if (player.getRandom().nextDouble() < effect.value()) {
                    // 闪避成功
                    event.setAmount(0);
                    event.setCanceled(true);
                    DODGE_COOLDOWN_MAP.put(cooldownKey, currentTick);

                    // 生成闪避粒子
                    for (int i = 0; i < 15; i++) {
                        player.level().addParticle(
                                ParticleTypes.CLOUD,
                                player.getX() + (Math.random() - 0.5) * 1,
                                player.getY() + Math.random() * 2,
                                player.getZ() + (Math.random() - 0.5) * 1,
                                0, 0.1, 0
                        );
                    }

                    EndshopJob.LOGGER.debug("[混沌词缀] 玩家 {} 闪避了攻击！", player.getName().getString());
                    return;
                }
            }
        }

        // 处理诅咒词缀（混沌特殊）- 对攻击者施加负面效果
        if (attacker != null && attacker instanceof LivingEntity livingAttacker) {
            for (ChaosAffixEffect effect : effects) {
                if (effect.type() == ChaosAffixType.CHAOS_CURSED) {
                    // 给攻击者施加虚弱和缓慢效果
                    livingAttacker.addEffect(new MobEffectInstance(
                            MobEffects.WEAKNESS,
                            100, // 5秒
                            0,
                            false, true
                    ));

                    livingAttacker.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN,
                            60, // 3秒
                            0,
                            false, true
                    ));

                    // 生成诅咒粒子
                    for (int i = 0; i < 10; i++) {
                        player.level().addParticle(
                                ParticleTypes.SOUL,
                                livingAttacker.getX() + (Math.random() - 0.5) * 1,
                                livingAttacker.getY() + Math.random() * 2,
                                livingAttacker.getZ() + (Math.random() - 0.5) * 1,
                                0, 0.05, 0
                        );
                    }

                    EndshopJob.LOGGER.debug("[混沌词缀] 诅咒效果触发！");
                }
            }
        }
    }

    /**
     * 治疗事件 - 处理意志系生命回复加成
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onPlayerHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        List<ChaosAffixEffect> effects = collectChaosAffixEffects(player);
        if (effects.isEmpty()) return;

        float originalHeal = event.getAmount();

        for (ChaosAffixEffect effect : effects) {
            if (effect.type() == ChaosAffixType.WILL_REGEN) {
                // 意志回复加成（叠加在基础回复上）
                float regenBonus = originalHeal * (float) effect.value();
                event.setAmount(event.getAmount() + regenBonus);
            }
        }
    }

    /**
     * 判断是否为技能伤害
     */
    private static boolean isSkillDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        // 技能伤害通常不是普通攻击，可以通过以下方式判断：
        // 1. 来自魔法伤害
        // 2. 来自特殊来源
        return source.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)
                || source.getDirectEntity() != event.getSource().getEntity();
    }

    // 闪避冷却映射
    private static final Map<String, Integer> DODGE_COOLDOWN_MAP = new HashMap<>();

    // 词缀效果记录
    private record ChaosAffixEffect(ChaosAffixType type, double value, ItemStack source) {}
}
