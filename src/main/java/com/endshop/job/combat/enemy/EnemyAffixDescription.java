package com.endshop.job.combat.enemy;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * 敌人词缀描述工具类
 * 提供词缀的详细说明文本
 */
public class EnemyAffixDescription {
    
    /**
     * 获取词缀的详细描述
     */
    public static List<Component> getAffixDescription(String affixName) {
        List<Component> descriptions = new ArrayList<>();
        
        switch (affixName.toUpperCase()) {
            // ========== 攻击类 ==========
            case "BERSERKER" -> {
                descriptions.add(Component.literal("§c狂战士").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击力 +30%"));
            }
            case "PRECISION" -> {
                descriptions.add(Component.literal("§a精准").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7暴击率 +20%"));
            }
            case "VAMPIRE" -> {
                descriptions.add(Component.literal("§4吸血").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时恢复15%伤害的生命值"));
            }
            case "DEVASTATOR" -> {
                descriptions.add(Component.literal("§c§l毁灭者").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击力 +50%"));
                descriptions.add(Component.literal("§7攻击速度 -20%"));
                descriptions.add(Component.literal("§e高爆发但慢节奏"));
            }
            case "ASSASSIN" -> {
                descriptions.add(Component.literal("§8§l刺客").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7背刺伤害 +40%"));
                descriptions.add(Component.literal("§e从背后攻击时造成巨额伤害"));
            }
            
            // ========== 防御类 ==========
            case "TANK" -> {
                descriptions.add(Component.literal("§8坦克").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7生命值 +40%"));
            }
            case "ARMORED" -> {
                descriptions.add(Component.literal("§7重甲").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7护甲 +3点"));
            }
            case "REGENERATION" -> {
                descriptions.add(Component.literal("§2再生").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7持续恢复生命值"));
                descriptions.add(Component.literal("§e难以被消耗战击败"));
            }
            case "PHANTOM" -> {
                descriptions.add(Component.literal("§d幻影").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7闪避率 +30%"));
                descriptions.add(Component.literal("§e有概率完全躲避攻击"));
            }
            case "UNDEAD" -> {
                descriptions.add(Component.literal("§5§l不死").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7生命值 +50%"));
                descriptions.add(Component.literal("§7死亡时有50%概率复活"));
                descriptions.add(Component.literal("§c极其难缠，需要多次击杀"));
            }
            
            // ========== 速度类 ==========
            case "SWIFT" -> {
                descriptions.add(Component.literal("§b迅捷").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7移动速度 +35%"));
            }
            case "AGILE" -> {
                descriptions.add(Component.literal("§e敏捷").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7闪避率 +20%"));
            }
            case "TELEPORTER" -> {
                descriptions.add(Component.literal("§d§l瞬移者").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7每5秒随机瞬移一次"));
                descriptions.add(Component.literal("§e难以锁定，战斗节奏快"));
            }
            
            // ========== 元素类 ==========
            case "INFERNO" -> {
                descriptions.add(Component.literal("§6§l地狱火").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时使目标着火3秒"));
                descriptions.add(Component.literal("§c每秒造成火焰伤害"));
            }
            case "STORM" -> {
                descriptions.add(Component.literal("§b§l风暴").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时召唤闪电劈向目标"));
                descriptions.add(Component.literal("§e直接造成5点闪电伤害"));
            }
            case "VOID" -> {
                descriptions.add(Component.literal("§5§l虚空").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击无视护甲"));
                descriptions.add(Component.literal("§7伤害增加50%"));
                descriptions.add(Component.literal("§c高护甲也无法抵挡"));
            }
            case "CURSED" -> {
                descriptions.add(Component.literal("§4§l诅咒").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时给玩家施加:"));
                descriptions.add(Component.literal("§7  • 虚弱II (10秒)"));
                descriptions.add(Component.literal("§7  • 缓慢I (10秒)"));
                descriptions.add(Component.literal("§e携带牛奶可解除效果"));
            }
            
            // ========== 特殊类 ==========
            case "EXPLOSIVE" -> {
                descriptions.add(Component.literal("§6爆炸").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7死亡时产生爆炸"));
                descriptions.add(Component.literal("§7威力: 3.0 (相当于苦力怕)"));
                descriptions.add(Component.literal("§c保持距离！"));
            }
            case "POISONOUS" -> {
                descriptions.add(Component.literal("§5剧毒").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时给目标施加中毒II"));
                descriptions.add(Component.literal("§7持续5秒，每秒2点伤害"));
            }
            case "FREEZING" -> {
                descriptions.add(Component.literal("§9冰冻").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7攻击时给目标施加缓慢II"));
                descriptions.add(Component.literal("§7持续3秒"));
                descriptions.add(Component.literal("§7周围有冰霜粒子环绕"));
            }
            case "SUMMONER" -> {
                descriptions.add(Component.literal("§e§l召唤师").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7生命值低于50%时激活"));
                descriptions.add(Component.literal("§7每20秒召唤2-3个小怪"));
                descriptions.add(Component.literal("§e优先清理小怪！"));
            }
            case "REFLECTOR" -> {
                descriptions.add(Component.literal("§f§l反射").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7反弹50%受到的伤害"));
                descriptions.add(Component.literal("§c近战玩家的噩梦"));
                descriptions.add(Component.literal("§e建议使用远程攻击"));
            }
            case "TIMEWARP" -> {
                descriptions.add(Component.literal("§d§l时空扭曲").withStyle(s -> s.withBold(true)));
                descriptions.add(Component.literal("§7每10秒触发一次"));
                descriptions.add(Component.literal("§7让周围10格内玩家时间停止3秒"));
                descriptions.add(Component.literal("§7施加缓慢V + 挖掘疲劳V"));
                descriptions.add(Component.literal("§c极度危险！"));
            }
            
            default -> {
                descriptions.add(Component.literal("§f未知词缀"));
            }
        }
        
        return descriptions;
    }
    
    /**
     * 获取词缀的危险等级（1-5星）
     */
    public static int getDangerLevel(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "BERSERKER", "PRECISION", "VAMPIRE" -> 2;
            case "TANK", "ARMORED", "SWIFT", "AGILE" -> 2;
            case "REGENERATION", "PHANTOM" -> 3;
            case "DEVASTATOR", "ASSASSIN", "TELEPORTER" -> 3;
            case "INFERNO", "POISONOUS", "FREEZING", "EXPLOSIVE" -> 3;
            case "STORM", "CURSED", "SUMMONER" -> 4;
            case "VOID", "REFLECTOR", "TIMEWARP" -> 5;
            case "UNDEAD" -> 4;
            default -> 1;
        };
    }
    
    /**
     * 获取危险等级的显示文本
     */
    public static String getDangerLevelText(String affixName) {
        int level = getDangerLevel(affixName);
        return getDangerLevelText(level);
    }
    
    /**
     * 根据危险等级获取显示文本
     */
    public static String getDangerLevelText(int level) {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < 5; i++) {
            if (i < level) {
                sb.append("§c★");
            } else {
                sb.append("§7☆");
            }
        }
        
        return sb.toString();
    }
}
