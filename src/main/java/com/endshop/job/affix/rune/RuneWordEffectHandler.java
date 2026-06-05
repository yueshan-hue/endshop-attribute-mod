package com.endshop.job.affix.rune;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.endshop.job.EndshopJob;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 符文之语效果处理器
 * 监听物品装备变更，应用符文之语效果
 */
public class RuneWordEffectHandler {
    
    // 存储每个玩家的符文之语效果修改器ID
    private static final Map<UUID, Set<ResourceLocation>> playerRuneModifierIds = new ConcurrentHashMap<>();
    
    // 符文之语修改器命名空间前缀
    private static final String RUNE_MODIFIER_PREFIX = "endshopattribute:rune_";
    
    public static void register() {
        NeoForge.EVENT_BUS.register(RuneWordEffectHandler.class);
        EndshopJob.LOGGER.info("[符文之语] 效果处理器已注册");
    }
    
    /**
     * 获取玩家的符文修改器ID集合
     */
    private static Set<ResourceLocation> getPlayerModifierIds(Player player) {
        return playerRuneModifierIds.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
    }
    
    /**
     * 玩家登录时重新应用符文之语效果
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        // 延迟1秒后应用（等待物品数据加载完成）
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                applyAllRuneWordEffects(player);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    /**
     * 玩家登出时清理效果
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        clearAllRuneEffects(player);
        playerRuneModifierIds.remove(player.getUUID());
    }
    
    /**
     * 玩家tick时检查装备变更
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        
        // 每秒检查一次
        if (player.tickCount % 20 != 0) return;
        
        applyAllRuneWordEffects(player);
    }
    
    /**
     * 应用所有激活的符文之语效果
     */
    private static void applyAllRuneWordEffects(Player player) {
        // 清除旧效果
        clearAllRuneEffects(player);
        
        // 检查主手和副手武器
        checkAndApplyWeaponRuneWord(player, player.getMainHandItem(), "mainhand");
        checkAndApplyWeaponRuneWord(player, player.getOffhandItem(), "offhand");
        
        // 检查盔甲
        for (ItemStack armor : player.getArmorSlots()) {
            checkAndApplyArmorRuneWord(player, armor);
        }
    }
    
    /**
     * 检查并应用武器符文之语效果
     */
    private static void checkAndApplyWeaponRuneWord(Player player, ItemStack stack, String slot) {
        if (stack.isEmpty()) return;
        
        // 获取镶嵌的符文
        List<String> socketedRunes = getSocketedRunes(stack);
        if (socketedRunes.isEmpty()) return;
        
        // 转换为RuneType列表
        List<RuneType> runeTypes = convertToRuneTypes(socketedRunes);
        
        // 检查是否激活符文之语
        RuneWord runeWord = RuneWordRegistry.getInstance().checkRuneWordMatch(runeTypes, stack);
        if (runeWord == null) return;
        
        // 应用符文之语效果
        applyRuneWordEffects(player, runeWord, stack, slot);
        
        EndshopJob.LOGGER.debug("[符文之语] 激活: {} ({})", runeWord.getName(), slot);
    }
    
    /**
     * 检查并应用盔甲符文之语效果
     */
    private static void checkAndApplyArmorRuneWord(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        
        List<String> socketedRunes = getSocketedRunes(stack);
        if (socketedRunes.isEmpty()) return;
        
        List<RuneType> runeTypes = convertToRuneTypes(socketedRunes);
        RuneWord runeWord = RuneWordRegistry.getInstance().checkRuneWordMatch(runeTypes, stack);
        if (runeWord == null) return;
        
        applyRuneWordEffects(player, runeWord, stack, "armor");
        
        EndshopJob.LOGGER.debug("[符文之语] 激活: {} (armor)", runeWord.getName());
    }
    
    /**
     * 转换字符串列表为RuneType列表
     */
    private static List<RuneType> convertToRuneTypes(List<String> runeStrings) {
        List<RuneType> result = new ArrayList<>();
        for (String runeStr : runeStrings) {
            try {
                result.add(RuneType.valueOf(runeStr));
            } catch (IllegalArgumentException e) {
                EndshopJob.LOGGER.warn("[符文之语] 未知的符文类型: {}", runeStr);
            }
        }
        return result;
    }
    
    /**
     * 应用符文之语效果
     */
    private static void applyRuneWordEffects(Player player, RuneWord runeWord, ItemStack stack, String slot) {
        Set<ResourceLocation> modifierIds = getPlayerModifierIds(player);
        
        // 获取激活的奖励
        List<String> socketedRuneStrings = getSocketedRunes(stack);
        List<RuneType> socketedRunes = convertToRuneTypes(socketedRuneStrings);
        List<RuneWordBonus> activeBonuses = runeWord.getActiveBonuses(socketedRunes);
        
        String effectKey = runeWord.getId().toString() + "_" + slot;
        
        for (int i = 0; i < activeBonuses.size(); i++) {
            RuneWordBonus bonus = activeBonuses.get(i);
            applyRuneWordBonus(player, bonus, modifierIds, effectKey, i);
        }
    }
    
    /**
     * 应用单个符文之语奖励
     */
    private static void applyRuneWordBonus(Player player, RuneWordBonus bonus, 
                                           Set<ResourceLocation> modifierIds,
                                           String effectKey, int index) {
        RuneWordBonus.BonusType type = bonus.getType();
        double value = bonus.getValue();
        
        // 获取属性Holder
        Holder<Attribute> attrHolder = bonus.getAttribute();
        
        switch (type) {
            case ATTRIBUTE:
                // ATTRIBUTE类型使用bonus自带的属性
                if (attrHolder != null) {
                    applyAttributeModifierHolder(player, attrHolder, value, modifierIds, effectKey, index);
                }
                break;
                
            case DAMAGE:
                applyAttributeModifierHolder(player, Attributes.ATTACK_DAMAGE, value, modifierIds, effectKey, index);
                break;
                
            case DEFENSE:
                applyAttributeModifierHolder(player, Attributes.ARMOR, value, modifierIds, effectKey, index);
                break;
                
            case SPECIAL:
                // 特殊效果（如吸血、元素伤害等）
                EndshopJob.LOGGER.debug("[符文之语] 特殊效果: {}", bonus.getDescription());
                break;
                
            case SKILL:
                // 技能相关效果
                EndshopJob.LOGGER.debug("[符文之语] 技能效果: {}", bonus.getDescription());
                break;
        }
    }
    
    /**
     * 应用属性修改器 - 使用Holder<Attribute>版本
     */
    private static void applyAttributeModifierHolder(Player player, Holder<Attribute> attrHolder, double value,
                                                      Set<ResourceLocation> modifierIds, 
                                                      String effectKey, int index) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID, 
            RUNE_MODIFIER_PREFIX + effectKey + "_" + index
        );
        
        AttributeInstance instance = player.getAttribute(attrHolder);
        if (instance != null) {
            AttributeModifier modifier = new AttributeModifier(modifierId, value, AttributeModifier.Operation.ADD_VALUE);
            instance.addPermanentModifier(modifier);
            modifierIds.add(modifierId);
            
            EndshopJob.LOGGER.debug("[符文之语] 应用属性: {} +{}", attrHolder.value(), value);
        }
    }
    
    /**
     * 清除所有符文之语效果
     */
    private static void clearAllRuneEffects(Player player) {
        Set<ResourceLocation> modifierIds = getPlayerModifierIds(player);
        
        if (modifierIds.isEmpty()) return;
        
        // 移除所有修改器
        for (ResourceLocation modifierId : new HashSet<>(modifierIds)) {
            // 从常见属性中移除
            removeModifierFromAttribute(player, Attributes.ATTACK_DAMAGE, modifierId);
            removeModifierFromAttribute(player, Attributes.ARMOR, modifierId);
            removeModifierFromAttribute(player, Attributes.MAX_HEALTH, modifierId);
            removeModifierFromAttribute(player, Attributes.MOVEMENT_SPEED, modifierId);
            
            modifierIds.remove(modifierId);
        }
    }
    
    /**
     * 从指定属性移除修改器
     */
    private static void removeModifierFromAttribute(Player player, Holder<Attribute> attrHolder, ResourceLocation modifierId) {
        AttributeInstance instance = player.getAttribute(attrHolder);
        if (instance != null) {
            instance.removeModifier(modifierId);
        }
    }
    
    /**
     * 从物品获取镶嵌的符文（使用DataComponents.CUSTOM_DATA）
     */
    private static List<String> getSocketedRunes(ItemStack stack) {
        List<String> runes = new ArrayList<>();
        
        if (stack.isEmpty()) return runes;
        
        try {
            var customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, 
                net.minecraft.world.item.component.CustomData.EMPTY);
            CompoundTag tag = customData.copyTag();
            
            if (tag.isEmpty() || !tag.contains("socketed_runes")) {
                return runes;
            }
            
            ListTag list = tag.getList("socketed_runes", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                runes.add(list.getString(i));
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[符文之语] 读取符文数据失败: {}", e.getMessage());
        }
        
        return runes;
    }
    
    /**
     * 检查物品是否激活了符文之语（用于UI显示）
     */
    public static RuneWord getActiveRuneWord(ItemStack stack) {
        if (stack.isEmpty()) return null;
        
        List<String> socketedRunes = getSocketedRunes(stack);
        if (socketedRunes.isEmpty()) return null;
        
        List<RuneType> runeTypes = convertToRuneTypes(socketedRunes);
        return RuneWordRegistry.getInstance().checkRuneWordMatch(runeTypes, stack);
    }
    
    /**
     * 手动激活符文之语（用于命令或GUI）
     */
    public static boolean activateRuneWord(Player player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        
        List<String> socketedRunes = getSocketedRunes(stack);
        if (socketedRunes.isEmpty()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c[符文之语] §f物品上没有镶嵌符文"));
            return false;
        }
        
        List<RuneType> runeTypes = convertToRuneTypes(socketedRunes);
        RuneWord runeWord = RuneWordRegistry.getInstance().checkRuneWordMatch(runeTypes, stack);
        if (runeWord == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c[符文之语] §f符文组合未激活任何符文之语"));
            return false;
        }
        
        applyAllRuneWordEffects(player);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
            "§a[符文之语] §f已激活: " + runeWord.getName()
        ));
        return true;
    }
}
