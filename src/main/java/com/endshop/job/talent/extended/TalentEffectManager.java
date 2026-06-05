package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import java.util.*;

/**
 * 天赋效果管理器 - 应用天赋效果到玩家
 */
public class TalentEffectManager {
    
    /**
     * 应用所有已解锁的天赋效果到玩家
     */
    public static void applyAllTalents(Player player, Map<ResourceLocation, Integer> unlockedTalents) {
        // 先清除旧的天赋效果
        clearTalentEffects(player);
        
        // 应用新的天赋效果
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            ResourceLocation nodeId = entry.getKey();
            int rank = entry.getValue();
            
            if (rank > 0) {
                TalentNode node = ExtendedTalentTree.getInstance().getNode(nodeId);
                if (node != null) {
                    applyTalentEffect(player, node, rank);
                }
            }
        }
        
        // 应用战斗天赋效果（暴击、反弹、护盾等）
        applyCombatTalents(player, unlockedTalents);
        
        // 应用魔法法术天赋
        MagicTalentHandler.applyMagicTalents(player);
        
        // 应用经验值天赋
        ExperienceTalentHandler.applyExperienceTalents(player);
        
        // 应用掉落率天赋
        LootTalentHandler.applyLootTalents(player);
        
        // 应用速度机动天赋
        SpeedTalentHandler.applySpeedTalents(player);
        
        // 应用技能增强天赋
        SkillTalentHandler.applySkillTalents(player);
        
        // 应用被动技能天赋
        PassiveTalentHandler.applyPassiveTalents(player);
        
        // 应用职业精通天赋
        ProfessionTalentHandler.applyProfessionTalents(player);
        
        // 应用智慧魔法天赋
        WisdomTalentHandler.applyWisdomTalents(player);
        
        // 应用生存恢复天赋
        SurvivalTalentHandler.applySurvivalTalents(player);
        
        EndshopJob.LOGGER.debug("[天赋效果] 已为 {} 应用 {} 个天赋效果", player.getName().getString(), unlockedTalents.size());
    }
    
    /**
     * 应用战斗天赋效果
     */
    private static void applyCombatTalents(Player player, Map<ResourceLocation, Integer> unlockedTalents) {
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            ResourceLocation nodeId = entry.getKey();
            int rank = entry.getValue();
            
            if (rank > 0) {
                TalentNode node = ExtendedTalentTree.getInstance().getNode(nodeId);
                if (node != null && node.getEffect() != null) {
                    TalentNode.TalentEffect effect = node.getEffect();
                    String attribute = effect.getAttribute();
                    
                    // 处理暴击天赋
                    if (attribute.toLowerCase().contains("crit") || 
                        attribute.toLowerCase().contains("melee_crit") ||
                        attribute.toLowerCase().contains("spell_crit")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用暴击天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理反弹天赋
                    if (attribute.toLowerCase().contains("reflect")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用反弹天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理护盾天赋
                    if (attribute.toLowerCase().contains("shield")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用护盾天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理突袭天赋
                    if (attribute.toLowerCase().contains("surge") || 
                        attribute.toLowerCase().contains("instant_kill") ||
                        attribute.toLowerCase().contains("pierce_kill") ||
                        attribute.toLowerCase().contains("death_strike")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用突袭天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理连击天赋
                    if (attribute.toLowerCase().contains("combo")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用连击天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理不死重生天赋
                    if (attribute.toLowerCase().contains("rebirth") || 
                        attribute.toLowerCase().contains("immortal") ||
                        attribute.toLowerCase().contains("eternal")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用不死重生天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理闪避反击天赋
                    if (attribute.toLowerCase().contains("dodge") || 
                        attribute.toLowerCase().contains("counter") ||
                        attribute.toLowerCase().contains("phantom")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用闪避反击天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理残影天赋
                    if (attribute.toLowerCase().contains("image") || 
                        attribute.toLowerCase().contains("afterimage")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用残影天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理锻造采矿天赋
                    if (attribute.toLowerCase().contains("mining") || 
                        attribute.toLowerCase().contains("craft") ||
                        attribute.toLowerCase().contains("enchant") ||
                        attribute.toLowerCase().contains("ore") ||
                        attribute.toLowerCase().contains("material") ||
                        attribute.toLowerCase().contains("repair")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用锻造采矿天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理魔法法术天赋
                    if (attribute.toLowerCase().contains("spell") || 
                        attribute.toLowerCase().contains("magic") ||
                        attribute.toLowerCase().contains("mana") ||
                        attribute.toLowerCase().contains("arcane") ||
                        attribute.toLowerCase().contains("elemental")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用魔法法术天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理职业天赋
                    if (attribute.toLowerCase().contains("class_") || 
                        attribute.toLowerCase().contains("mastery") ||
                        attribute.toLowerCase().contains("ultimate_skill") ||
                        attribute.toLowerCase().contains("warrior") ||
                        attribute.toLowerCase().contains("mage") ||
                        attribute.toLowerCase().contains("archer") ||
                        attribute.toLowerCase().contains("assassin") ||
                        attribute.toLowerCase().contains("paladin") ||
                        attribute.toLowerCase().contains("necromancer")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用职业天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理经验值天赋
                    if (attribute.toLowerCase().contains("exp_") || 
                        attribute.toLowerCase().contains("double_exp") ||
                        attribute.toLowerCase().contains("level_")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用经验值天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理掉落率天赋
                    if (attribute.toLowerCase().contains("drop_") || 
                        attribute.toLowerCase().contains("loot_") ||
                        attribute.toLowerCase().contains("fortune_") ||
                        attribute.toLowerCase().contains("rare_") ||
                        attribute.toLowerCase().contains("treasure") ||
                        attribute.toLowerCase().contains("auto_pickup") ||
                        attribute.toLowerCase().contains("magnet") ||
                        attribute.toLowerCase().contains("vacuum")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用掉落率天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理速度机动天赋
                    if (attribute.toLowerCase().contains("speed") || 
                        attribute.toLowerCase().contains("movement") ||
                        attribute.toLowerCase().contains("attack_speed") ||
                        attribute.toLowerCase().contains("agile") ||
                        attribute.toLowerCase().contains("rush_")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用速度机动天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理技能增强天赋
                    if (attribute.toLowerCase().contains("skill_") || 
                        attribute.toLowerCase().contains("cooldown") ||
                        attribute.toLowerCase().contains("ultimate_spell") ||
                        attribute.toLowerCase().contains("all_skills") ||
                        attribute.toLowerCase().contains("extra_skill") ||
                        attribute.toLowerCase().contains("battle_cry")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用技能增强天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理被动技能天赋
                    if (attribute.toLowerCase().contains("passive_") || 
                        attribute.toLowerCase().contains("passive_boost")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用被动技能天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理职业精通天赋
                    if (attribute.toLowerCase().contains("profession_") || 
                        attribute.toLowerCase().contains("weapon_master") ||
                        attribute.toLowerCase().contains("bonus_god") ||
                        attribute.toLowerCase().contains("boost_god") ||
                        attribute.toLowerCase().contains("stack_god")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用职业精通天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理智慧魔法天赋
                    if (attribute.toLowerCase().contains("wisdom_") || 
                        attribute.toLowerCase().contains("wisdom_boost")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用智慧魔法天赋: {} (等级 {})", attribute, rank);
                    }
                    
                    // 处理生存恢复天赋
                    if (attribute.toLowerCase().contains("regen") || 
                        attribute.toLowerCase().contains("fall_") ||
                        attribute.toLowerCase().contains("lossless") ||
                        attribute.toLowerCase().contains("transform_bonus") ||
                        attribute.toLowerCase().contains("survival")) {
                        EndshopJob.LOGGER.debug("[天赋效果] 应用生存恢复天赋: {} (等级 {})", attribute, rank);
                    }
                }
            }
        }
    }
    
    /**
     * 应用单个天赋效果
     */
    private static void applyTalentEffect(Player player, TalentNode node, int rank) {
        TalentNode.TalentEffect effect = node.getEffect();
        if (effect == null) return;
        
        double totalValue = effect.getValue() * rank;
        
        switch (effect.getType()) {
            case ATTRIBUTE_MODIFIER, DEFENSE_BONUS, SPEED_BONUS, COOLDOWN_REDUCTION, LEARN_SKILL -> {
                // 由 TalentStatAggregator / TalentSkillBridge 统一处理
            }
            case DAMAGE_BONUS -> applyDamageBonus(player, totalValue);
            case MANA_REGEN -> applyManaRegen(player, totalValue);
            case SPECIAL_ABILITY -> applySpecialAbility(player, node, rank);
        }
    }
    
    /**
     * 应用属性修改器
     */
    private static void applyAttributeModifier(Player player, String attributeId, double value, ResourceLocation nodeId) {
        net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute = getAttributeHolderById(attributeId);
        if (attribute == null) {
            EndshopJob.LOGGER.warn("[天赋效果] 未找到属性: {}", attributeId);
            return;
        }
        
        net.minecraft.world.entity.ai.attributes.AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        
        // 创建唯一的修饰符ID
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID,
            "talent_" + nodeId.getPath()
        );
        
        // 移除旧的修饰符（如果存在）
        removeModifier(instance, modifierId);
        
        // 添加新的修饰符
        AttributeModifier modifier = new AttributeModifier(
            modifierId,
            value,
            AttributeModifier.Operation.ADD_VALUE
        );
        
        instance.addPermanentModifier(modifier);
    }
    
    /**
     * 应用伤害加成
     */
    private static void applyDamageBonus(Player player, double value) {
        // 伤害加成已通过TalentDamageHandler在攻击事件中处理
        EndshopJob.LOGGER.debug("[天赋效果] 伤害加成: +{}", value);
    }
    
    /**
     * 应用防御加成
     */
    private static void applyDefenseBonus(Player player, double value) {
        AttributeInstance armor = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        if (armor != null) {
            ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                EndshopJob.MODID,
                "talent_defense_bonus"
            );
            removeModifier(armor, modifierId);
            
            AttributeModifier modifier = new AttributeModifier(
                modifierId,
                value,
                AttributeModifier.Operation.ADD_VALUE
            );
            armor.addPermanentModifier(modifier);
        }
    }
    
    /**
     * 应用速度加成
     */
    private static void applySpeedBonus(Player player, double value) {
        AttributeInstance speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                EndshopJob.MODID,
                "talent_speed_bonus"
            );
            removeModifier(speed, modifierId);
            
            AttributeModifier modifier = new AttributeModifier(
                modifierId,
                value,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            );
            speed.addPermanentModifier(modifier);
        }
    }
    
    /**
     * 应用冷却缩减
     */
    private static void applyCooldownReduction(Player player, double value) {
        // 获取玩家的技能数据
        com.endshop.job.skill.SkillDataAttachment.SkillData skillData = 
            com.endshop.job.skill.SkillDataAttachment.getSkillData(player);
        
        // 遍历所有已装备的技能，减少冷却时间
        for (Map.Entry<Integer, String> entry : skillData.getEquippedSkillsMap().entrySet()) {
            String skillId = entry.getValue();
            if (skillId != null && !skillId.isEmpty()) {
                int currentCooldown = skillData.getSkillCooldown(skillId);
                if (currentCooldown > 0) {
                    // 计算新的冷却时间（value是百分比，如0.1表示10%）
                    int newCooldown = (int) (currentCooldown * (1.0 - value));
                    skillData.setSkillCooldown(skillId, Math.max(0, newCooldown));
                    
                    EndshopJob.LOGGER.debug("[天赋效果] 技能 {} 冷却缩减: {} -> {}", 
                        skillId, currentCooldown, newCooldown);
                }
            }
        }
    }
    
    /**
     * 应用魔力恢复
     */
    private static void applyManaRegen(Player player, double value) {
        // 获取玩家的魔力数据
        ManaDataAttachment manaData = ManaDataAttachment.get(player);
        
        // value是每tick恢复的魔力值
        float regenRate = (float) value;
        manaData.setManaRegenRate(regenRate);
        
        EndshopJob.LOGGER.debug("[天赋效果] 魔力恢复速率: {} 每tick", regenRate);
    }
    
    /**
     * 应用特殊能力
     */
    private static void applySpecialAbility(Player player, TalentNode node, int rank) {
        String abilityId = node.getEffect().getAttribute();
        
        switch (abilityId.toLowerCase()) {
            case "crafting_unlock" -> {
                // 解锁锻造能力 - 设置玩家数据标记
                player.getPersistentData().putBoolean("talent_crafting_unlocked", true);
                EndshopJob.LOGGER.debug("[天赋效果] 已解锁锻造能力");
            }
            case "class_passive" -> {
                // 职业被动 - 根据玩家职业应用不同效果
                applyClassPassive(player, node, rank);
            }
            default -> {
                EndshopJob.LOGGER.warn("[天赋效果] 未知的特殊能力: {}", abilityId);
            }
        }
    }
    
    /**
     * 应用职业被动效果
     */
    private static void applyClassPassive(Player player, TalentNode node, int rank) {
        String playerClass = getPlayerClass(player);
        
        if (playerClass != null) {
            switch (playerClass.toLowerCase()) {
                case "warrior" -> {
                    // 战士被动：增加防御力
                    applyDefenseBonus(player, rank * 2.0);
                }
                case "mage" -> {
                    // 法师被动：增加魔力上限
                    ManaDataAttachment manaData = ManaDataAttachment.get(player);
                    manaData.setMaxMana(manaData.getMaxMana() + rank * 20);
                }
                case "archer" -> {
                    // 射手被动：增加攻击速度
                    applyAttributeModifier(player, "attack_speed", rank * 0.1, node.getId());
                }
                default -> {
                    EndshopJob.LOGGER.debug("[天赋效果] 职业 {} 的被动效果", playerClass);
                }
            }
        }
    }
    
    /**
     * 获取玩家职业
     */
    private static String getPlayerClass(Player player) {
        // 从职业系统获取玩家职业
        com.endshop.job.profession.Profession profession = com.endshop.job.data.JobDataAttachment.getJob(player);
        return profession.name().toLowerCase();
    }
    
    /**
     * 清除所有天赋效果
     */
    public static void clearTalentEffects(Player player) {
        // 移除所有天赋相关的属性修饰符
        for (net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute : getAllAttributeHolders()) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                removeTalentModifiers(instance);
            }
        }
    }
    
    /**
     * 移除天赋修饰符
     */
    private static void removeTalentModifiers(AttributeInstance instance) {
        List<AttributeModifier> toRemove = new ArrayList<>();
        
        for (AttributeModifier modifier : instance.getModifiers()) {
            if (modifier.id().getNamespace().equals(EndshopJob.MODID) && 
                modifier.id().getPath().startsWith("talent_")) {
                toRemove.add(modifier);
            }
        }
        
        for (AttributeModifier modifier : toRemove) {
            instance.removeModifier(modifier.id());
        }
    }
    
    /**
     * 移除指定修饰符
     */
    private static void removeModifier(AttributeInstance instance, ResourceLocation modifierId) {
        instance.removeModifier(modifierId);
    }
    
    /**
     * 根据ID获取属性Holder
     */
    private static net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> getAttributeHolderById(String attributeId) {
        return switch (attributeId.toLowerCase()) {
            case "attack_damage" -> net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
            case "armor" -> net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
            case "movement_speed" -> net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
            case "max_health" -> net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
            default -> null;
        };
    }
    
    /**
     * 获取所有可能的属性Holders
     */
    private static java.util.List<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>> getAllAttributeHolders() {
        return java.util.Arrays.asList(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
            net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,
            net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,
            net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED
        );
    }
}
