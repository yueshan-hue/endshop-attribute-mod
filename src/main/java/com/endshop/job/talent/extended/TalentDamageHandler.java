package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;

/**
 * 天赋伤害加成处理器
 * 监听攻击事件，根据天赋增加伤害百分比
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class TalentDamageHandler {
    
    /**
     * 实体受伤事件 - 应用天赋伤害加成
     */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        
        // 获取攻击者
        if (event.getSource().getEntity() instanceof Player attacker) {
            applyTalentDamageBonus(attacker, target, event);
        }
    }
    
    /**
     * 应用天赋伤害加成
     */
    private static void applyTalentDamageBonus(Player attacker, LivingEntity target, LivingDamageEvent.Pre event) {
        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(attacker);
        Map<net.minecraft.resources.ResourceLocation, Integer> unlockedTalents = talentData.getUnlockedTalents();
        
        float originalDamage = event.getOriginalDamage();
        float bonusMultiplier = 1.0f;
        
        // 遍历所有已解锁的天赋，计算伤害加成
        for (Map.Entry<net.minecraft.resources.ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            net.minecraft.resources.ResourceLocation nodeId = entry.getKey();
            int rank = entry.getValue();
            
            if (rank > 0) {
                TalentNode node = ExtendedTalentTree.getInstance().getNode(nodeId);
                if (node != null && node.getEffect() != null) {
                    TalentNode.TalentEffect effect = node.getEffect();
                    
                    // 处理伤害加成类天赋
                    if (effect.getType() == TalentNode.TalentEffect.EffectType.DAMAGE_BONUS) {
                        // 每等级增加 effect.getValue() 的伤害倍率
                        float bonusPerRank = (float) effect.getValue();
                        bonusMultiplier += bonusPerRank * rank;
                        
                        EndshopJob.LOGGER.debug("[天赋伤害] 节点 {} 等级 {} 提供 {:.2f}% 伤害加成", 
                            nodeId, rank, bonusPerRank * rank * 100);
                    }
                }
            }
        }
        
        // 应用伤害加成
        if (bonusMultiplier > 1.0f) {
            float newDamage = originalDamage * bonusMultiplier;
            event.setNewDamage(newDamage);
            
            EndshopJob.LOGGER.debug("[天赋伤害] 原始伤害: {:.2f}, 加成后: {:.2f} (倍率: {:.2f}x)", 
                originalDamage, newDamage, bonusMultiplier);
        }
    }
}
