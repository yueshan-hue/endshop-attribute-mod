package com.endshop.job.talent;

import com.endshop.job.EndshopJob;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * 天赋注册表 - 统一管理所有天赋
 */
public class TalentRegistry {

    private static final Map<String, Talent> REGISTRY = new HashMap<>();

    /**
     * 注册一个天赋
     */
    public static void register(Talent talent) {
        if (REGISTRY.containsKey(talent.getId())) {
            EndshopJob.LOGGER.warn("[天赋] 重复注册天赋 ID: {}", talent.getId());
            return;
        }
        REGISTRY.put(talent.getId(), talent);
    }

    public static Talent get(String id) {
        return REGISTRY.get(id);
    }

    public static boolean has(String id) {
        return REGISTRY.containsKey(id);
    }

    public static Collection<Talent> getAll() {
        return REGISTRY.values();
    }

    /**
     * 初始化内置天赋
     */
    public static void init() {
        // 近卫通用天赋
        register(new Talent("precise_strike", "精准打击", "普攻有15%概率造成双倍伤害", 0) {
            @Override
            public double onAttack(net.minecraft.world.entity.LivingEntity attacker,
                                   net.minecraft.world.entity.LivingEntity target,
                                   double damage) {
                if (Math.random() < 0.15) {
                    EndshopJob.LOGGER.debug("[天赋] 精准打击触发！");
                    return damage * 2.0;
                }
                return damage;
            }
        });

        // 重装通用天赋
        register(new Talent("iron_will", "铁壁意志", "受到伤害时有20%概率减少50%伤害", 0) {
            @Override
            public double onDefend(net.minecraft.world.entity.LivingEntity defender,
                                    net.minecraft.world.entity.LivingEntity attacker,
                                    double damage) {
                if (Math.random() < 0.20) {
                    EndshopJob.LOGGER.debug("[天赋] 铁壁意志触发！");
                    return damage * 0.5;
                }
                return damage;
            }
        });

        // 医疗通用天赋
        register(new Talent("lifeline", "生命脉络", "击杀敌人时恢复少量生命值", 0) {
            @Override
            public void onKill(net.minecraft.world.entity.LivingEntity attacker,
                               net.minecraft.world.entity.LivingEntity killed) {
                attacker.heal(3.0f);
            }
        });

        // 术师高阶天赋（精英2解锁）
        register(new Talent("mana_surge", "法力涌现", "【精英2】技能伤害额外提升20%", 2) {
            @Override
            public double onAttack(net.minecraft.world.entity.LivingEntity attacker,
                                   net.minecraft.world.entity.LivingEntity target,
                                   double damage) {
                return damage * 1.2;
            }
        });

        // 狙击通用天赋
        register(new Talent("eagle_eye", "鹰眼", "攻击范围内的敌人受到暴击概率提升10%", 0) {});

        // 辅助通用天赋
        register(new Talent("morale_boost", "士气提升", "附近友方攻击力提升5%", 0) {});

        // 先锋特质天赋（精英1解锁）
        register(new Talent("vanguard_charge", "先锋冲锋", "【精英1】部署后首次攻击伤害提升30%", 1) {
            private boolean firstAttack = true;
            @Override
            public double onAttack(net.minecraft.world.entity.LivingEntity attacker,
                                   net.minecraft.world.entity.LivingEntity target,
                                   double damage) {
                if (firstAttack) {
                    firstAttack = false;
                    return damage * 1.3;
                }
                return damage;
            }
        });

        EndshopJob.LOGGER.info("[天赋系统] 已注册 {} 个天赋", REGISTRY.size());
    }
}
