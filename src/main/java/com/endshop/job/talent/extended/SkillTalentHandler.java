package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 技能增强天赋处理器
 * 处理技能冷却、技能伤害、技能威力等效果
 */
public class SkillTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家技能数据
    private static final Map<String, SkillData> skillDataMap = new HashMap<>();
    
    /**
     * 技能数据结构
     */
    public static class SkillData {
        public double cooldownReduction;    // 冷却缩减百分比
        public double skillDamageBonus;     // 技能伤害加成
        public double skillPowerBonus;      // 技能威力加成
        public int extraSkillSlots;         // 额外技能栏位
        
        public SkillData() {
            this.cooldownReduction = 0;
            this.skillDamageBonus = 0;
            this.skillPowerBonus = 0;
            this.extraSkillSlots = 0;
        }
    }
    
    /**
     * 应用技能天赋效果
     */
    public static void applySkillTalents(Player player) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.get(playerId);
        
        if (data == null) return;
        
        if (data.cooldownReduction > 0) {
            EndshopJob.LOGGER.debug("[技能天赋] 冷却缩减: +{}%", (int)(data.cooldownReduction * 100));
        }
        
        if (data.skillDamageBonus > 0) {
            EndshopJob.LOGGER.debug("[技能天赋] 技能伤害加成: +{}%", (int)(data.skillDamageBonus * 100));
        }
    }
    
    /**
     * 注册玩家冷却缩减（由天赋 StatAggregator 写入）
     */
    public static void registerCooldownReduction(Player player, double reductionPercent) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.computeIfAbsent(playerId, k -> new SkillData());
        data.cooldownReduction = Math.min(0.75, data.cooldownReduction + reductionPercent);
    }

    /**
     * 获取玩家当前冷却缩减比例（0~0.75）
     */
    public static double getCooldownReduction(Player player) {
        SkillData data = skillDataMap.get(player.getUUID().toString());
        return data != null ? data.cooldownReduction : 0;
    }

    /**
     * 应用冷却缩减到基础冷却（tick）
     */
    public static int applyCooldownReduction(Player player, int baseCooldownTicks) {
        double reduction = getCooldownReduction(player);
        return Math.max(0, (int) (baseCooldownTicks * (1.0 - reduction)));
    }
    
    /**
     * 处理技能冷却缩减
     */
    public static int processCooldownReduction(Player player, int baseCooldown, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.computeIfAbsent(playerId, k -> new SkillData());
        
        double reductionPercent = 0.0;
        
        // 根据天赋属性设置冷却缩减
        switch (talentAttribute.toLowerCase()) {
            case "skill_cooldown" -> reductionPercent = 0.10;
            case "cooldown_master" -> reductionPercent = 0.20;
            case "skill_god" -> reductionPercent = 0.35;
            case "skill_immortal" -> reductionPercent = 0.45;
            case "skill_eternal" -> reductionPercent = 0.60;
            case "skill_supreme" -> reductionPercent = 0.75;
        }
        
        data.cooldownReduction = reductionPercent;
        
        // 计算新的冷却时间
        int newCooldown = (int)(baseCooldown * (1.0 - reductionPercent));
        
        if (newCooldown != baseCooldown) {
            EndshopJob.LOGGER.debug("[技能天赋] 冷却缩减：从 {} 秒减少到 {} 秒", 
                baseCooldown / 20, newCooldown / 20);
        }
        
        return Math.max(0, newCooldown);
    }
    
    /**
     * 处理技能伤害加成
     */
    public static double processSkillDamage(Player player, double baseDamage, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.computeIfAbsent(playerId, k -> new SkillData());
        
        double damageMultiplier = 1.0;
        
        // 根据天赋属性设置技能伤害加成
        switch (talentAttribute.toLowerCase()) {
            case "skill_damage" -> damageMultiplier += 0.15;
            case "skill_power" -> damageMultiplier += 0.20;
            case "ultimate_spell" -> damageMultiplier += 0.30;
            case "all_skills" -> damageMultiplier += 0.25;
            case "team_damage" -> damageMultiplier += 0.18;
        }
        
        data.skillDamageBonus = damageMultiplier - 1.0;
        
        return baseDamage * damageMultiplier;
    }
    
    /**
     * 处理技能威力提升
     */
    public static double processSkillPower(Player player, double basePower, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.computeIfAbsent(playerId, k -> new SkillData());
        
        double powerMultiplier = 1.0;
        
        // 根据天赋属性设置技能威力加成
        switch (talentAttribute.toLowerCase()) {
            case "skill_power" -> powerMultiplier += 0.10;
            case "power_boost" -> powerMultiplier += 0.15;
            case "skill_god" -> powerMultiplier += 0.25;
        }
        
        data.skillPowerBonus = powerMultiplier - 1.0;
        
        return basePower * powerMultiplier;
    }
    
    /**
     * 处理额外技能栏位
     */
    public static int processExtraSkillSlots(Player player, int baseSlots, String talentAttribute) {
        String playerId = player.getUUID().toString();
        SkillData data = skillDataMap.computeIfAbsent(playerId, k -> new SkillData());
        
        int extraSlots = 0;
        
        // 根据天赋属性设置额外栏位
        switch (talentAttribute.toLowerCase()) {
            case "extra_skill_slot" -> extraSlots = 1;
            case "dual_wield" -> extraSlots = 2;
            case "master_skills" -> extraSlots = 3;
        }
        
        data.extraSkillSlots = extraSlots;
        
        return baseSlots + extraSlots;
    }
    
    /**
     * 处理战吼终极技
     */
    public static boolean processBattleCry(Player player, String talentAttribute) {
        if (talentAttribute.toLowerCase().equals("battle_cry_ultimate")) {
            // 战吼：提升周围队友的攻击力和防御力
            EndshopJob.LOGGER.debug("[技能天赋] 战吼终极技触发！提升团队战力");
            return true;
        }
        return false;
    }
    
    /**
     * 清除玩家技能数据
     */
    public static void clearSkillData(Player player) {
        skillDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家技能数据
     */
    public static SkillData getSkillData(Player player) {
        return skillDataMap.get(player.getUUID().toString());
    }
}
