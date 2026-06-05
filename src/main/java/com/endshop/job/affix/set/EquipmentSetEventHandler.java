package com.endshop.job.affix.set;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.endshop.job.EndshopJob;
import com.endshop.job.talent.extended.TalentAttachments;
import com.endshop.job.talent.extended.TalentEffectManager;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 套装效果事件处理器
 * 监听玩家装备变更，应用套装效果
 */
public class EquipmentSetEventHandler {
    
    // 存储每个玩家的套装属性修改器ResourceLocation，用于清除旧效果
    private static final Map<UUID, Set<ResourceLocation>> playerSetModifierIds = new ConcurrentHashMap<>();
    
    // 套装属性修改器命名空间前缀
    private static final String SET_MODIFIER_PREFIX = "endshopattribute:set_";

    public static void register() {
        NeoForge.EVENT_BUS.register(EquipmentSetEventHandler.class);
        EndshopJob.LOGGER.info("[套装系统] 事件监听器已注册");
    }
    
    /**
     * 获取或创建玩家的修改器ID集合
     */
    private static Set<ResourceLocation> getPlayerModifierIds(Player player) {
        return playerSetModifierIds.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
    }

    /**
     * 玩家登录时应用套装效果和天赋效果
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        applyAllSetBonuses(player);
        
        // 重新应用天赋效果（deserializeNBT时player可能为null）
        try {
            var talentData = TalentAttachments.getPlayerTalentData(player);
            if (talentData != null && player != null) {
                TalentEffectManager.applyAllTalents(player, talentData.getUnlockedTalents());
                EndshopJob.LOGGER.info("[套装系统] 已为玩家 {} 应用天赋效果", player.getName().getString());
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[套装系统] 应用天赋效果失败: {}", e.getMessage());
        }
    }

    /**
     * 玩家装备变更时重新计算套装效果
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        
        // 每秒检查一次装备
        if (player.tickCount % 20 != 0) return;
        
        applyAllSetBonuses(player);
    }

    /**
     * 应用所有激活的套装效果
     */
    private static void applyAllSetBonuses(Player player) {
        // 获取玩家当前装备
        Set<Item> equippedItems = getEquippedItems(player);
        
        // 计算激活的套装效果
        Map<EquipmentSet, SetBonus> activeBonuses = 
            EquipmentSetRegistry.getInstance().calculateSetBonuses(equippedItems);
        
        // 清除旧的效果
        clearAllSetModifiers(player);
        
        // 应用新的效果
        int bonusIndex = 0;
        for (Map.Entry<EquipmentSet, SetBonus> entry : activeBonuses.entrySet()) {
            applySetBonus(player, entry.getKey(), entry.getValue(), bonusIndex++);
        }
    }

    /**
     * 获取玩家当前装备的物品集合
     */
    private static Set<Item> getEquippedItems(Player player) {
        Set<Item> items = new HashSet<>();
        
        // 主手
        addIfNotEmpty(items, player.getMainHandItem());
        
        // 副手
        addIfNotEmpty(items, player.getOffhandItem());
        
        // 盔甲
        for (ItemStack armor : player.getArmorSlots()) {
            addIfNotEmpty(items, armor);
        }
        
        return items;
    }

    private static void addIfNotEmpty(Set<Item> set, ItemStack stack) {
        if (!stack.isEmpty()) {
            set.add(stack.getItem());
        }
    }

    /**
     * 应用单个套装效果
     */
    private static void applySetBonus(Player player, EquipmentSet set, SetBonus bonus, int bonusIndex) {
        // 应用属性加成
        int effectIndex = 0;
        for (SetBonus.BonusEffect effect : bonus.getEffects()) {
            applyBonusEffect(player, effect, bonusIndex * 10 + effectIndex++);
        }
        
        // 发送消息通知玩家
        if (!bonus.getEffects().isEmpty()) {
            String message = String.format("§a[套装] §f%s §7(%d件)", 
                set.getName(), getEquippedCount(player, set));
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(message));
        }
    }

    /**
     * 应用单个效果
     */
    private static void applyBonusEffect(Player player, SetBonus.BonusEffect effect, int effectIndex) {
        Set<ResourceLocation> modifierIds = getPlayerModifierIds(player);
        
        switch (effect.getType()) {
            case ATTRIBUTE:
                // 应用属性修改器
                Holder<Attribute> attrHolder = effect.getAttribute();
                if (attrHolder == null) break;
                
                double value = effect.getValue();
                
                // 创建唯一的修改器ResourceLocation
                ResourceLocation modifierId = createModifierId(player, "attr_" + effectIndex);
                
                AttributeInstance instance = player.getAttribute(attrHolder);
                if (instance != null) {
                    AttributeModifier modifier = new AttributeModifier(modifierId, value, AttributeModifier.Operation.ADD_VALUE);
                    instance.addPermanentModifier(modifier);
                    modifierIds.add(modifierId);
                    
                    EndshopJob.LOGGER.debug("[套装系统] 应用属性效果: {} +{}", attrHolder.value(), value);
                }
                break;
                
            case DAMAGE_TYPE:
                // 伤害类型特殊处理（如元素伤害）
                EndshopJob.LOGGER.debug("[套装系统] 伤害类型效果: {}", effect.getDescription());
                break;
                
            case STATUS_EFFECT:
                // 状态效果（如抗性、增益）
                EndshopJob.LOGGER.debug("[套装系统] 状态效果: {}", effect.getDescription());
                break;
                
            case SKILL:
                // 技能相关效果
                EndshopJob.LOGGER.debug("[套装系统] 技能效果: {}", effect.getDescription());
                break;
                
            case SPECIAL:
                // 特殊效果（如冷却缩减、暴击率等）
                List<SetBonus.BonusEffect> specialEffects = effect.getSpecialEffects();
                for (SetBonus.BonusEffect special : specialEffects) {
                    applyBonusEffect(player, special, effectIndex);
                }
                break;
        }
    }
    
    /**
     * 创建唯一的修改器ResourceLocation
     */
    private static ResourceLocation createModifierId(Player player, String identifier) {
        return ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            SET_MODIFIER_PREFIX + player.getUUID().toString().substring(0, 8) + "_" + identifier
        );
    }

    /**
     * 清除所有套装属性修改器
     */
    private static void clearAllSetModifiers(Player player) {
        Set<ResourceLocation> modifierIds = getPlayerModifierIds(player);
        
        if (modifierIds.isEmpty()) {
            return;
        }
        
        // 移除所有跟踪的修改器
        for (ResourceLocation modifierId : new HashSet<>(modifierIds)) {
            // 尝试从常见属性中移除
            removeModifierFromAttribute(player, Attributes.ATTACK_DAMAGE, modifierId);
            removeModifierFromAttribute(player, Attributes.ARMOR, modifierId);
            removeModifierFromAttribute(player, Attributes.MAX_HEALTH, modifierId);
            removeModifierFromAttribute(player, Attributes.MOVEMENT_SPEED, modifierId);
            
            modifierIds.remove(modifierId);
        }
        
        EndshopJob.LOGGER.debug("[套装系统] 清除旧套装效果 ({}个修改器)", modifierIds.size());
    }
    
    /**
     * 从指定属性移除修改器 - 使用Holder<Attribute>
     */
    private static void removeModifierFromAttribute(Player player, Holder<Attribute> attrHolder, ResourceLocation modifierId) {
        AttributeInstance instance = player.getAttribute(attrHolder);
        if (instance != null) {
            instance.removeModifier(modifierId);
        }
    }
    
    /**
     * 获取玩家装备的套装件数
     */
    private static int getEquippedCount(Player player, EquipmentSet set) {
        int count = 0;
        Set<Item> equipped = getEquippedItems(player);
        
        for (Item piece : set.getPieces()) {
            if (equipped.contains(piece)) {
                count++;
            }
        }
        
        return count;
    }
    
    /**
     * 玩家登出时清理
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        clearAllSetModifiers(player);
        playerSetModifierIds.remove(player.getUUID());
    }
}
