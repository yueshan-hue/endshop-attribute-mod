package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import com.endshop.job.attribute.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Map;

/**
 * 天赋属性聚合器 — 借鉴 M&S 的 StatContext 思路，
 * 将天赋效果统一映射到原版与自定义属性。
 */
public final class TalentStatAggregator {

    private TalentStatAggregator() {}

    public static void applyAggregatedStats(Player player, Map<ResourceLocation, Integer> unlockedTalents) {
        clearTalentAttributeModifiers(player);

        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            if (entry.getValue() <= 0) continue;
            TalentNode node = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (node == null || node.getEffect() == null) continue;

            double totalValue = node.getEffect().getValue() * entry.getValue();
            applyEffect(player, node, totalValue);
        }
    }

    private static void applyEffect(Player player, TalentNode node, double totalValue) {
        TalentNode.TalentEffect effect = node.getEffect();
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, "talent_stat_" + node.getId().getPath()
        );

        switch (effect.getType()) {
            case ATTRIBUTE_MODIFIER -> applyAttributeById(player, effect.getAttribute(), totalValue, modifierId);
            case DEFENSE_BONUS -> applyAttributeById(player, "armor", totalValue, modifierId);
            case SPEED_BONUS -> applyAttributeById(player, "movement_speed", totalValue, modifierId, true);
            case COOLDOWN_REDUCTION -> SkillTalentHandler.registerCooldownReduction(player, totalValue / 100.0);
            default -> { /* 战斗/特殊效果由其他 Handler 处理 */ }
        }
    }

    private static void applyAttributeById(Player player, String attributeId, double value, ResourceLocation modifierId) {
        applyAttributeById(player, attributeId, value, modifierId, false);
    }

    private static void applyAttributeById(Player player, String attributeId, double value,
                                           ResourceLocation modifierId, boolean multiplyBase) {
        var attribute = resolveAttribute(attributeId);
        if (attribute == null) return;

        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;

        instance.removeModifier(modifierId);
        AttributeModifier.Operation op = multiplyBase
            ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            : AttributeModifier.Operation.ADD_VALUE;

        // 百分比类属性（crit_chance 等）value 为百分数，需换算为小数
        double appliedValue = value;
        if ("crit_chance".equalsIgnoreCase(attributeId) || attributeId.toLowerCase().contains("resistance")) {
            appliedValue = value / 100.0;
        }

        instance.addPermanentModifier(new AttributeModifier(modifierId, appliedValue, op));
    }

    private static net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> resolveAttribute(String attributeId) {
        return switch (attributeId.toLowerCase()) {
            case "attack_damage" -> Attributes.ATTACK_DAMAGE;
            case "armor" -> Attributes.ARMOR;
            case "movement_speed" -> Attributes.MOVEMENT_SPEED;
            case "max_health" -> Attributes.MAX_HEALTH;
            case "attack_speed" -> Attributes.ATTACK_SPEED;
            case "crit_chance" -> ModAttributes.CRITICAL_HIT_CHANCE;
            case "crit_damage" -> ModAttributes.CRITICAL_HIT_DAMAGE;
            case "spell_resistance" -> ModAttributes.SPELL_RESISTANCE;
            default -> null;
        };
    }

    private static void clearTalentAttributeModifiers(Player player) {
        for (var attribute : new net.minecraft.core.Holder[]{
            Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.MOVEMENT_SPEED,
            Attributes.MAX_HEALTH, Attributes.ATTACK_SPEED,
            ModAttributes.CRITICAL_HIT_CHANCE, ModAttributes.CRITICAL_HIT_DAMAGE,
            ModAttributes.SPELL_RESISTANCE
        }) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) continue;
            for (AttributeModifier modifier : instance.getModifiers()) {
                if (modifier.id().getNamespace().equals(EndshopJob.MODID)
                    && modifier.id().getPath().startsWith("talent_stat_")) {
                    instance.removeModifier(modifier.id());
                }
            }
        }
        SkillTalentHandler.clearSkillData(player);
    }
}
