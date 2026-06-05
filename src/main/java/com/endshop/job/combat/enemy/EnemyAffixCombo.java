package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Set;

/**
 * 敌人词缀组合系统
 * 当敌人拥有特定词缀组合时，触发额外的协同效果
 */
public class EnemyAffixCombo {
    
    /**
     * 检查并应用词缀组合效果
     */
    public static void checkAndApplyCombos(LivingEntity entity, List<String> affixList) {
        if (affixList.size() < 2) {
            return; // 至少需要2个词缀才能触发组合
        }
        
        Set<String> affixSet = Set.copyOf(affixList);
        
        // 检查各种组合
        checkInfernalStorm(entity, affixSet);      // 地狱火 + 风暴
        checkVoidCurse(entity, affixSet);          // 虚空 + 诅咒
        checkUndeadRegen(entity, affixSet);        // 不死 + 再生
        checkAssassinPhantom(entity, affixSet);    // 刺客 + 幻影
        checkDevastatorTank(entity, affixSet);     // 毁灭者 + 坦克
    }
    
    /**
     * 炼狱风暴组合：地狱火 + 风暴
     * 效果：攻击时同时触发火焰和闪电，造成范围伤害
     */
    private static void checkInfernalStorm(LivingEntity entity, Set<String> affixSet) {
        if (affixSet.contains("INFERNO") && affixSet.contains("STORM")) {
            EndshopJob.LOGGER.info("[词缀组合] {} 触发了【炼狱风暴】组合！", entity.getName().getString());
            // 这个组合的效果在攻击事件中处理
            // 标记实体拥有此组合
            entity.getPersistentData().putBoolean("HasInfernalStormCombo", true);
        }
    }
    
    /**
     * 虚空诅咒组合：虚空 + 诅咒
     * 效果：攻击时无视护甲且降低玩家属性，持续时间加倍
     */
    private static void checkVoidCurse(LivingEntity entity, Set<String> affixSet) {
        if (affixSet.contains("VOID") && affixSet.contains("CURSED")) {
            EndshopJob.LOGGER.info("[词缀组合] {} 触发了【虚空诅咒】组合！", entity.getName().getString());
            entity.getPersistentData().putBoolean("HasVoidCurseCombo", true);
        }
    }
    
    /**
     * 不死再生组合：不死 + 再生
     * 效果：生命恢复速度翻倍，复活概率提升到75%
     */
    private static void checkUndeadRegen(LivingEntity entity, Set<String> affixSet) {
        if (affixSet.contains("UNDEAD") && affixSet.contains("REGENERATION")) {
            EndshopJob.LOGGER.info("[词缀组合] {} 触发了【不死再生】组合！", entity.getName().getString());
            
            // 提升再生效果等级
            var regenEffect = entity.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
            if (regenEffect != null) {
                entity.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.REGENERATION,
                    Integer.MAX_VALUE,
                    2,  // 提升到等级3
                    false,
                    false
                ));
            }
            
            entity.getPersistentData().putBoolean("HasUndeadRegenCombo", true);
        }
    }
    
    /**
     * 刺客幻影组合：刺客 + 幻影
     * 效果：闪避率提升到45%，背刺时有概率隐身
     */
    private static void checkAssassinPhantom(LivingEntity entity, Set<String> affixSet) {
        if (affixSet.contains("ASSASSIN") && affixSet.contains("PHANTOM")) {
            EndshopJob.LOGGER.info("[词缀组合] {} 触发了【刺客幻影】组合！", entity.getName().getString());
            entity.getPersistentData().putBoolean("HasAssassinPhantomCombo", true);
        }
    }
    
    /**
     * 毁灭坦克组合：毁灭者 + 坦克
     * 效果：高攻击+高血量，成为真正的Boss
     */
    private static void checkDevastatorTank(LivingEntity entity, Set<String> affixSet) {
        if (affixSet.contains("DEVASTATOR") && affixSet.contains("TANK")) {
            EndshopJob.LOGGER.info("[词缀组合] {} 触发了【毁灭坦克】组合 - Boss级敌人！", 
                entity.getName().getString());
            
            // 额外增加20%生命值
            var healthAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                double bonusHealth = healthAttr.getValue() * 0.2;
                healthAttr.setBaseValue(healthAttr.getBaseValue() + bonusHealth);
                entity.setHealth(entity.getMaxHealth());
            }
            
            entity.getPersistentData().putBoolean("HasDevastatorTankCombo", true);
        }
    }
    
    /**
     * 获取组合名称列表
     */
    public static java.util.List<String> getActiveCombos(LivingEntity entity) {
        java.util.List<String> combos = new java.util.ArrayList<>();
        
        if (entity.getPersistentData().getBoolean("HasInfernalStormCombo")) {
            combos.add("§6§l炼狱风暴");
        }
        if (entity.getPersistentData().getBoolean("HasVoidCurseCombo")) {
            combos.add("§5§l虚空诅咒");
        }
        if (entity.getPersistentData().getBoolean("HasUndeadRegenCombo")) {
            combos.add("§2§l不死再生");
        }
        if (entity.getPersistentData().getBoolean("HasAssassinPhantomCombo")) {
            combos.add("§8§l刺客幻影");
        }
        if (entity.getPersistentData().getBoolean("HasDevastatorTankCombo")) {
            combos.add("§c§l毁灭坦克");
        }
        
        return combos;
    }
}
