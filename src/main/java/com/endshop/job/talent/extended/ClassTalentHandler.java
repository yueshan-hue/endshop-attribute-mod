package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 职业技能天赋处理器
 * 处理各职业专属被动技能和特殊能力
 */
public class ClassTalentHandler {
    
    private static final Random RANDOM = new Random();
    
    // 玩家职业数据
    private static final Map<String, ClassData> classDataMap = new HashMap<>();
    
    /**
     * 职业数据结构
     */
    public static class ClassData {
        public String className;            // 职业名称
        public int passiveLevel;            // 被动技能等级
        public double damageBonus;          // 伤害加成
        public double defenseBonus;         // 防御加成
        public double speedBonus;           // 速度加成
        public boolean hasUltimateSkill;    // 是否解锁终极技能
        
        public ClassData() {
            this.className = "";
            this.passiveLevel = 0;
            this.damageBonus = 0;
            this.defenseBonus = 0;
            this.speedBonus = 0;
            this.hasUltimateSkill = false;
        }
    }
    
    /**
     * 应用职业被动技能
     */
    public static void applyClassPassive(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.computeIfAbsent(playerId, k -> new ClassData());
        
        // 根据天赋属性设置职业被动效果
        switch (talentAttribute.toLowerCase()) {
            case "class_passive" -> {
                data.className = "基础职业";
                data.passiveLevel = 1;
                EndshopJob.LOGGER.debug("[职业天赋] 应用基础职业被动");
            }
            case "warrior_mastery" -> {
                data.className = "战士精通";
                data.damageBonus = 0.10;
                data.defenseBonus = 0.15;
                EndshopJob.LOGGER.debug("[职业天赋] 战士精通：伤害+10%，防御+15%");
            }
            case "mage_mastery" -> {
                data.className = "法师精通";
                data.damageBonus = 0.20;
                data.speedBonus = 0.05;
                EndshopJob.LOGGER.debug("[职业天赋] 法师精通：法术伤害+20%，移速+5%");
            }
            case "archer_mastery" -> {
                data.className = "射手精通";
                data.damageBonus = 0.15;
                data.speedBonus = 0.10;
                EndshopJob.LOGGER.debug("[职业天赋] 射手精通：伤害+15%，移速+10%");
            }
            case "assassin_mastery" -> {
                data.className = "刺客精通";
                data.damageBonus = 0.25;
                data.speedBonus = 0.15;
                EndshopJob.LOGGER.debug("[职业天赋] 刺客精通：暴击伤害+25%，移速+15%");
            }
            case "paladin_mastery" -> {
                data.className = "圣骑士精通";
                data.defenseBonus = 0.25;
                EndshopJob.LOGGER.debug("[职业天赋] 圣骑士精通：防御+25%");
            }
            case "necromancer_mastery" -> {
                data.className = "死灵法师精通";
                data.damageBonus = 0.18;
                EndshopJob.LOGGER.debug("[职业天赋] 死灵法师精通：暗影伤害+18%");
            }
        }
    }
    
    /**
     * 处理职业终极技能解锁
     */
    public static boolean unlockUltimateSkill(Player player, String talentAttribute) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.computeIfAbsent(playerId, k -> new ClassData());
        
        boolean unlocked = false;
        
        // 根据天赋属性解锁终极技能
        switch (talentAttribute.toLowerCase()) {
            case "ultimate_skill" -> {
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁终极技能！");
            }
            case "warrior_ult" -> {
                data.className = "战士";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁战士终极技能：狂暴战吼");
            }
            case "mage_ult" -> {
                data.className = "法师";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁法师终极技能：陨石术");
            }
            case "archer_ult" -> {
                data.className = "射手";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁射手终极技能：万箭齐发");
            }
            case "assassin_ult" -> {
                data.className = "刺客";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁刺客终极技能：影袭");
            }
            case "paladin_ult" -> {
                data.className = "圣骑士";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁圣骑士终极技能：神圣审判");
            }
            case "necromancer_ult" -> {
                data.className = "死灵法师";
                data.hasUltimateSkill = true;
                unlocked = true;
                EndshopJob.LOGGER.debug("[职业天赋] 解锁死灵法师终极技能：亡灵天灾");
            }
        }
        
        return unlocked;
    }
    
    /**
     * 获取职业伤害加成
     */
    public static double getClassDamageBonus(Player player) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.get(playerId);
        
        if (data == null) return 0;
        return data.damageBonus;
    }
    
    /**
     * 获取职业防御加成
     */
    public static double getClassDefenseBonus(Player player) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.get(playerId);
        
        if (data == null) return 0;
        return data.defenseBonus;
    }
    
    /**
     * 获取职业速度加成
     */
    public static double getClassSpeedBonus(Player player) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.get(playerId);
        
        if (data == null) return 0;
        return data.speedBonus;
    }
    
    /**
     * 检查是否解锁终极技能
     */
    public static boolean hasUltimateSkill(Player player) {
        String playerId = player.getUUID().toString();
        ClassData data = classDataMap.get(playerId);
        
        if (data == null) return false;
        return data.hasUltimateSkill;
    }
    
    /**
     * 清除玩家职业数据
     */
    public static void clearClassData(Player player) {
        classDataMap.remove(player.getUUID().toString());
    }
    
    /**
     * 获取玩家职业数据
     */
    public static ClassData getClassData(Player player) {
        return classDataMap.get(player.getUUID().toString());
    }
}
