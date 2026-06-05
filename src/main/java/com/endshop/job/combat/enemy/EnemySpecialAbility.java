package com.endshop.job.combat.enemy;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 敌人特殊能力系统 - 为精英和首领敌人添加特殊技能
 */
public class EnemySpecialAbility {
    
    private static final Random RANDOM = new Random();
    
    // 特殊能力类型
    public enum AbilityType {
        ENRAGE("暴怒", "§c"),           // 生命值低于50%时大幅提升攻击力
        REGEN("再生", "§a"),            // 周期性恢复生命
        THORNS("荆棘", "§6"),           // 反弹伤害
        FROST_AURA("冰霜光环", "§b"),   // 减速周围玩家
        FIRE_AURA("火焰光环", "§4"),    // 灼烧周围玩家
        TELEPORT("瞬移", "§d"),         // 随机瞬移
        SUMMON("召唤", "§5");           // 召唤小怪
        
        private final String name;
        private final String color;
        
        AbilityType(String name, String color) {
            this.name = name;
            this.color = color;
        }
        
        public String getName() {
            return name;
        }
        
        public String getColor() {
            return color;
        }
    }
    
    /**
     * 为敌人分配特殊能力
     */
    public static void assignAbilities(LivingEntity entity, int rarity) {
        if (rarity == 0) {
            return; // 普通敌人没有特殊能力
        }
        
        // 获取或创建能力数据附件
        com.endshop.job.data.EnemyAbilityData abilityData = com.endshop.job.data.EnemyAbilityData.get(entity);
        
        // 精英：1个能力，首领：2-3个能力
        int abilityCount = rarity == 1 ? 1 : (2 + RANDOM.nextInt(2));
        
        for (int i = 0; i < abilityCount; i++) {
            AbilityType ability = getRandomAbility();
            abilityData.addAbility(ability);
            applyInstantAbility(entity, ability);
        }
    }
    
    /**
     * 获取随机能力（排除瞬移，避免影响游戏体验）
     */
    private static AbilityType getRandomAbility() {
        // 排除瞬移能力，只保留其他6种
        AbilityType[] availableAbilities = {
            AbilityType.ENRAGE,
            AbilityType.REGEN,
            AbilityType.THORNS,
            AbilityType.FROST_AURA,
            AbilityType.FIRE_AURA,
            AbilityType.SUMMON
        };
        return availableAbilities[RANDOM.nextInt(availableAbilities.length)];
    }
    
    /**
     * 应用即时生效的能力（如再生、荆棘）
     */
    private static void applyInstantAbility(LivingEntity entity, AbilityType ability) {
        switch (ability) {
            case REGEN -> applyRegen(entity);
            case THORNS -> applyThorns(entity);
            default -> {} // 其他能力在tick中处理
        }
    }
    
    /**
     * 暴怒能力 - 低血量时提升攻击
     */
    private static void applyEnrage(LivingEntity entity) {
        // 这里需要在tick中检测血量并动态调整
        // 可以通过数据附件存储这个能力
    }
    
    /**
     * 再生能力 - 持续回血
     */
    private static void applyRegen(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(
            MobEffects.REGENERATION,
            Integer.MAX_VALUE,
            1,
            false,
            false
        ));
    }
    
    /**
     * 荆棘能力 - 反弹伤害
     */
    private static void applyThorns(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(
            MobEffects.DAMAGE_RESISTANCE,
            Integer.MAX_VALUE,
            0,
            false,
            false
        ));
    }
    
    /**
     * 冰霜光环 - 减速周围敌人
     */
    private static void applyFrostAura(LivingEntity entity) {
        // 需要在tick中实现光环效果
    }
    
    /**
     * 火焰光环 - 灼烧周围敌人
     */
    private static void applyFireAura(LivingEntity entity) {
        // 需要在tick中实现光环效果
    }
    
    /**
     * 瞬移能力 - 定期瞬移
     */
    private static void applyTeleport(LivingEntity entity) {
        // 需要在tick中实现瞬移逻辑
    }
    
    /**
     * 召唤能力 - 召唤小怪
     */
    private static void applySummon(LivingEntity entity) {
        // 需要在tick中实现召唤逻辑
    }
    
    /**
     * Tick更新 - 处理需要持续检测的能力
     */
    public static void tick(LivingEntity entity) {
        // 这里可以处理暴怒、光环等需要每tick检测的能力
    }
}
