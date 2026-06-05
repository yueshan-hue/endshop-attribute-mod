package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;

/**
 * 天赋战斗事件处理器
 * 监听战斗事件并应用天赋效果
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class TalentCombatEventHandler {
    
    /**
     * 处理玩家受伤事件 - 应用反弹、护盾、闪避
     */
    @SubscribeEvent
    public static void onPlayerHurt(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.isCreative()) return;  // 创造模式不处理
        
        // 获取玩家天赋数据
        Map<ResourceLocation, Integer> unlockedTalents = getPlayerTalents(player);
        if (unlockedTalents.isEmpty()) return;
        
        float damage = event.getOriginalDamage();
        
        // 处理闪避效果
        String dodgeAttribute = getTalentAttribute(unlockedTalents, "dodge", "flex", "aoe_dodge", 
            "all_dodge", "dodge_invincible", "dodge_master", "phantom");
        if (dodgeAttribute != null && DodgeTalentHandler.processDodge(player, dodgeAttribute)) {
            event.setNewDamage(0);  // 完全闪避
            
            // 处理反击
            String counterAttribute = getTalentAttribute(unlockedTalents, "counter", "counter_boost", 
                "counter_stun", "counter_master", "dodge_counter", "counter_teleport");
            if (counterAttribute != null && event.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker) {
                DodgeTalentHandler.processCounterAttack(player, attacker, damage, counterAttribute);
            }
            return;
        }
        
        // 处理不死重生效果
        damage = ImmortalTalentHandler.processFatalDamage(player, damage, 
            getTalentAttribute(unlockedTalents, "rebirth", "immortal", "eternal", "ultimate_immortal", "ultimate_immortal_tier7"));
        
        // 处理护盾吸收
        double absorbedDamage = CombatTalentHandler.processShieldAbsorption(player, damage);
        
        // 处理伤害反弹
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node != null && node.getEffect() != null) {
                TalentNode.TalentEffect effect = node.getEffect();
                
                // 检查是否是反弹相关天赋
                if (effect.getType() == TalentNode.TalentEffect.EffectType.DAMAGE_BONUS) {
                    String attribute = effect.getAttribute();
                    if (attribute.toLowerCase().contains("reflect")) {
                        CombatTalentHandler.processDamageReflect(player, event.getSource(), absorbedDamage, attribute);
                    }
                }
            }
        }
        
        // 设置新伤害
        if (absorbedDamage < damage) {
            event.setNewDamage((float)absorbedDamage);
        }
    }
    
    /**
     * 处理玩家攻击事件 - 应用暴击、突袭、连击效果
     */
    @SubscribeEvent
    public static void onPlayerAttack(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player.isCreative()) return;
        
        double damage = event.getOriginalDamage();
        
        // 获取玩家天赋数据
        Map<ResourceLocation, Integer> unlockedTalents = getPlayerTalents(player);
        if (unlockedTalents.isEmpty()) return;
        
        double finalDamage = damage;
        
        // 应用突袭效果
        String surgeAttribute = getTalentAttribute(unlockedTalents, "surge", "surge_stun", "surge_kill", 
            "surge_pierce", "instant_kill", "pierce_kill", "death_strike");
        if (surgeAttribute != null && event.getEntity() instanceof net.minecraft.world.entity.LivingEntity target) {
            finalDamage = SurgeTalentHandler.processSurgeAttack(player, target, finalDamage, surgeAttribute);
        }
        
        // 应用连击效果
        String comboAttribute = getTalentAttribute(unlockedTalents, "surge_combo", "infinite_combo", 
            "endless_combo", "combo_boost", "combo_mastery", "combo_drain", "combo_eternal");
        if (comboAttribute != null && event.getEntity() instanceof net.minecraft.world.entity.LivingEntity target) {
            finalDamage = SurgeTalentHandler.processComboAttack(player, target, finalDamage, comboAttribute);
        }
        
        // 应用暴击效果
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node != null && node.getEffect() != null) {
                TalentNode.TalentEffect effect = node.getEffect();
                
                // 检查是否是暴击相关天赋
                if (effect.getType() == TalentNode.TalentEffect.EffectType.DAMAGE_BONUS) {
                    String attribute = effect.getAttribute();
                    if (attribute.toLowerCase().contains("crit") || 
                        attribute.toLowerCase().contains("melee_crit") ||
                        attribute.toLowerCase().contains("spell_crit")) {
                        finalDamage = CombatTalentHandler.processCriticalHit(player, finalDamage, attribute);
                    }
                }
            }
        }
        
        if (finalDamage != damage) {
            event.setNewDamage((float)finalDamage);
        }
    }
    
    /**
     * 获取玩家天赋数据
     */
    private static Map<ResourceLocation, Integer> getPlayerTalents(Player player) {
        try {
            PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
            return talentData.getUnlockedTalents();
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋战斗] 获取玩家天赋数据失败", e);
            return Map.of();
        }
    }
    
    /**
     * 获取特定天赋属性
     */
    private static String getTalentAttribute(Map<ResourceLocation, Integer> unlockedTalents, String... attributes) {
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node != null && node.getEffect() != null) {
                String attr = node.getEffect().getAttribute();
                for (String targetAttr : attributes) {
                    if (attr.toLowerCase().equals(targetAttr)) {
                        return attr;
                    }
                }
            }
        }
        return null;
    }
}
