package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 魔法法术天赋处理器
 * 处理法术伤害、法术暴击、魔法护盾、魔力等效果
 */
public class MagicTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家魔法数据
    private static final Map<String, MagicData> magicDataMap = new HashMap<>();
    
    /**
     * 魔法数据结构
     */
    public static class MagicData {
        public double spellDamageBonus;      // 法术伤害加成
        public double spellCritChance;       // 法术暴击率
        public int manaMaxBonus;             // 魔力上限加成
        public int manaRegenBonus;           // 魔力恢复加成
        public int shieldAmount;             // 魔法护盾吸收量
        
        public MagicData() {
            this.spellDamageBonus = 0;
            this.spellCritChance = 0;
            this.manaMaxBonus = 0;
            this.manaRegenBonus = 0;
            this.shieldAmount = 0;
        }
    }
    
    /**
     * 应用魔法天赋效果
     */
    public static void applyMagicTalents(Player player) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.get(playerId);
        
        if (data == null) return;
        
        // 应用法术伤害加成
        if (data.spellDamageBonus > 0) {
            EndshopJob.LOGGER.debug("[魔法天赋] 法术伤害加成: +{}%", (int)(data.spellDamageBonus * 100));
        }
        
        // 应用法术暴击率
        if (data.spellCritChance > 0) {
            EndshopJob.LOGGER.debug("[魔法天赋] 法术暴击率: +{}%", (int)(data.spellCritChance * 100));
        }
    }
    
    /**
     * 处理法术伤害
     */
    public static double processSpellDamage(Player player, double baseDamage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.computeIfAbsent(playerId, k -> new MagicData());
        
        double damageMultiplier = 1.0;
        
        // 根据天赋属性设置法术伤害加成
        switch (talentAttribute.toLowerCase()) {
            case "spell_damage" -> damageMultiplier += 0.15;
            case "spell_power" -> damageMultiplier += 0.10;
            case "elemental_damage" -> damageMultiplier += 0.15;
            case "magic_boost_1" -> damageMultiplier += 0.04;
            case "magic_boost_2" -> damageMultiplier += 0.08;
            case "magic_boost_3" -> damageMultiplier += 0.12;
            case "magic_boost_4" -> damageMultiplier += 0.16;
            case "magic_boost_5" -> damageMultiplier += 0.20;
            case "magic_boost_6" -> damageMultiplier += 0.24;
            case "magic_boost_7" -> damageMultiplier += 0.28;
            case "magic_boost_8" -> damageMultiplier += 0.32;
            case "magic_boost_9" -> damageMultiplier += 0.36;
            case "magic_boost_10" -> damageMultiplier += 0.40;
            case "magic_god" -> damageMultiplier += 0.20;
            case "magic_immortal" -> damageMultiplier += 0.30;
            case "magic_eternal" -> damageMultiplier += 0.42;
            case "magic_supreme" -> damageMultiplier += 0.60;
        }
        
        data.spellDamageBonus = damageMultiplier - 1.0;
        
        return baseDamage * damageMultiplier;
    }
    
    /**
     * 处理法术暴击
     */
    public static double processSpellCrit(Player player, double damage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.computeIfAbsent(playerId, k -> new MagicData());
        
        double critChance = 0.0;
        double critMultiplier = 1.5;
        
        // 根据天赋属性设置法术暴击
        switch (talentAttribute.toLowerCase()) {
            case "spell_crit" -> {
                critChance = 0.10;
                critMultiplier = 1.8;
            }
            case "arcane" -> {
                critChance = 0.10;
                critMultiplier = 2.0;
            }
        }
        
        data.spellCritChance = critChance;
        
        // 检查是否暴击
        if (RANDOM.nextDouble() < critChance) {
            EndshopJob.LOGGER.debug("[魔法天赋] 法术暴击触发！伤害从 {} 提升至 {}", damage, damage * critMultiplier);
            return damage * critMultiplier;
        }
        
        return damage;
    }
    
    /**
     * 处理魔法护盾
     */
    public static double processMagicShield(Player player, double damage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.computeIfAbsent(playerId, k -> new MagicData());
        
        int shieldAmount = 0;
        
        // 根据天赋属性设置魔法护盾
        switch (talentAttribute.toLowerCase()) {
            case "magic_shield" -> shieldAmount = 50;
            case "mana_barrier" -> shieldAmount = 100;
            case "eternal_barrier" -> shieldAmount = 200;
        }
        
        data.shieldAmount = shieldAmount;
        
        // 护盾吸收伤害
        if (shieldAmount > 0) {
            if (damage <= shieldAmount) {
                EndshopJob.LOGGER.debug("[魔法天赋] 魔法护盾吸收 {} 伤害", damage);
                return 0;
            } else {
                double remainingDamage = damage - shieldAmount;
                EndshopJob.LOGGER.debug("[魔法天赋] 魔法护盾破碎！吸收了 {} 伤害", shieldAmount);
                return remainingDamage;
            }
        }
        
        return damage;
    }
    
    /**
     * 处理魔力上限
     */
    public static int processManaMax(Player player, int baseMana, String talentAttribute) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.computeIfAbsent(playerId, k -> new MagicData());
        
        int manaBonus = 0;
        
        // 根据天赋属性设置魔力上限加成
        switch (talentAttribute.toLowerCase()) {
            case "mana_max" -> manaBonus = 20;
            case "mana_flow" -> manaBonus = 30;
            case "mana_eternal" -> manaBonus = 50;
        }
        
        data.manaMaxBonus = manaBonus;
        
        return baseMana + manaBonus;
    }
    
    /**
     * 处理魔力恢复
     */
    public static float processManaRegen(Player player, float baseRegen, String talentAttribute) {
        String playerId = player.getUUID().toString();
        MagicData data = magicDataMap.computeIfAbsent(playerId, k -> new MagicData());
        
        float regenBonus = 0;
        
        // 根据天赋属性设置魔力恢复加成
        switch (talentAttribute.toLowerCase()) {
            case "mana_regen" -> regenBonus = 0.5f;
            case "mana_flow" -> regenBonus = 1.0f;
            case "mana_eternal" -> regenBonus = 2.0f;
        }
        
        data.manaRegenBonus = (int)(regenBonus * 10);
        
        return baseRegen + regenBonus;
    }
    
    /**
     * 处理终极法术
     */
    public static boolean processUltimateSpell(Player player, String talentAttribute) {
        // 检查是否解锁终极法术
        return switch (talentAttribute.toLowerCase()) {
            case "ultimate_spell" -> true;
            case "archmage" -> true;
            case "magic_dancer" -> true;
            default -> false;
        };
    }
    
    /**
     * 处理魔法舞者效果
     */
    public static void processMagicDancer(Player player, String talentAttribute) {
        // 魔法舞者：施法时移动速度提升
        if (talentAttribute.toLowerCase().equals("magic_dancer")) {
            EndshopJob.LOGGER.debug("[魔法天赋] 魔法舞者触发！施法时移动速度提升");
        }
    }
    
    /**
     * 处理魔法剑士效果
     */
    public static double processSpellblade(Player player, double physicalDamage, double spellDamage, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("spellblade")) {
            // 物理伤害和法术伤害混合
            double totalDamage = physicalDamage + spellDamage * 0.5;
            EndshopJob.LOGGER.debug("[魔法天赋] 魔法剑士触发！混合伤害: {}", totalDamage);
            return totalDamage;
        }
        return physicalDamage;
    }
    
    /**
     * 清除玩家魔法数据
     */
    public static void clearMagicData(Player player) {
        magicDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家魔法数据
     */
    public static MagicData getMagicData(Player player) {
        return magicDataMap.get(player.getUUID().toString());
    }
}
