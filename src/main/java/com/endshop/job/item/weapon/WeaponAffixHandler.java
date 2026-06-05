package com.endshop.job.item.weapon;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.AttributeAffix;
import com.endshop.job.attribute.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 武器副词条事件处理器
 * 监听玩家持握武器变化，应用武器副词条属性
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class WeaponAffixHandler {

    // 存储每个玩家的武器副词条修改器ResourceLocation，用于清除旧效果
    private static final Map<UUID, Set<ResourceLocation>> playerWeaponModifierIds = new ConcurrentHashMap<>();

    // 武器副词条修改器命名空间前缀
    private static final String WEAPON_MODIFIER_PREFIX = "weapon_affix_";

    // 上次检测的武器状态，用于检测变化
    private static final Map<UUID, ItemStack> lastMainHand = new ConcurrentHashMap<>();
    private static final Map<UUID, ItemStack> lastOffHand = new ConcurrentHashMap<>();

    /**
     * 监听装备变化事件
     */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        // 检查是否为主手或副手装备变化
        boolean mainHandChanged = event.getSlot().getIndex() == 0; // 0 = main hand
        boolean offHandChanged = event.getSlot().getIndex() == 4; // 4 = off hand

        if (mainHandChanged || offHandChanged) {
            updateWeaponAffixes(player);
        }
    }

    /**
     * 玩家tick事件 - 检测持握武器变化
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        // 每10tick检测一次（约0.5秒），减少性能开销
        if (player.tickCount % 10 != 0) return;

        ItemStack currentMainHand = player.getMainHandItem();
        ItemStack currentOffHand = player.getOffhandItem();

        UUID uuid = player.getUUID();
        ItemStack lastMH = lastMainHand.getOrDefault(uuid, ItemStack.EMPTY);
        ItemStack lastOH = lastOffHand.getOrDefault(uuid, ItemStack.EMPTY);

        // 检测武器变化
        boolean mainHandChanged = !ItemStack.matches(lastMH, currentMainHand);
        boolean offHandChanged = !ItemStack.matches(lastOH, currentOffHand);

        if (mainHandChanged || offHandChanged) {
            lastMainHand.put(uuid, currentMainHand.copy());
            lastOffHand.put(uuid, currentOffHand.copy());
            updateWeaponAffixes(player);
        }
    }

    /**
     * 更新玩家武器副词条
     */
    private static void updateWeaponAffixes(Player player) {
        // 清除旧的武器副词条
        clearWeaponAffixes(player);

        // 获取主手和副手的武器
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        int index = 0;

        // 应用主手武器副词条
        if (mainHand.getItem() instanceof WeaponItem mainWeapon) {
            for (AttributeAffix affix : mainWeapon.getAffixes()) {
                applyAffix(player, affix, index++);
            }
        }

        // 应用副手武器副词条
        if (offHand.getItem() instanceof WeaponItem offWeapon) {
            for (AttributeAffix affix : offWeapon.getAffixes()) {
                applyAffix(player, affix, index++);
            }
        }
    }

    /**
     * 应用单个副词条属性
     */
    private static void applyAffix(Player player, AttributeAffix affix, int index) {
        var attrHolder = affix.getAttributeHolder();
        if (attrHolder == null) return;

        // 计算实际值
        double value = affix.getMappedValue(affix.getMinValue());
        if (value == 0) return;

        // 创建唯一的修改器ID
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
            EndshopJob.MODID,
            WEAPON_MODIFIER_PREFIX + player.getUUID().toString().substring(0, 8) + "_" + index
        );

        AttributeInstance instance = player.getAttribute(attrHolder);
        if (instance != null) {
            AttributeModifier modifier = new AttributeModifier(modifierId, value, AttributeModifier.Operation.ADD_VALUE);
            instance.addPermanentModifier(modifier);
            playerWeaponModifierIds.computeIfAbsent(player.getUUID(), k -> new HashSet<>()).add(modifierId);

            EndshopJob.LOGGER.debug("[武器副词条] 应用属性: {} +{} 到玩家 {}", attrHolder.value().getDescriptionId(), value, player.getName().getString());
        }
    }

    /**
     * 清除玩家所有武器副词条属性
     */
    private static void clearWeaponAffixes(Player player) {
        Set<ResourceLocation> modifierIds = playerWeaponModifierIds.get(player.getUUID());
        if (modifierIds == null || modifierIds.isEmpty()) return;

        for (ResourceLocation modifierId : new HashSet<>(modifierIds)) {
            removeModifierFromAllAttributes(player, modifierId);
            modifierIds.remove(modifierId);
        }
    }

    /**
     * 从所有常见属性中移除指定修改器
     */
    private static void removeModifierFromAllAttributes(Player player, ResourceLocation modifierId) {
        removeModifierFromAttribute(player, Attributes.ATTACK_DAMAGE, modifierId);
        removeModifierFromAttribute(player, Attributes.ATTACK_SPEED, modifierId);
        removeModifierFromAttribute(player, Attributes.ARMOR, modifierId);
        removeModifierFromAttribute(player, Attributes.MOVEMENT_SPEED, modifierId);
        removeModifierFromAttribute(player, Attributes.MAX_HEALTH, modifierId);
        removeModifierFromAttribute(player, Attributes.ARMOR_TOUGHNESS, modifierId);
        removeModifierFromAttribute(player, Attributes.KNOCKBACK_RESISTANCE, modifierId);
        removeModifierFromAttribute(player, Attributes.LUCK, modifierId);
        removeModifierFromAttribute(player, ModAttributes.CRITICAL_HIT_CHANCE, modifierId);
        removeModifierFromAttribute(player, ModAttributes.CRITICAL_HIT_DAMAGE, modifierId);
    }

    /**
     * 从指定属性移除修改器
     */
    private static void removeModifierFromAttribute(Player player, net.minecraft.core.Holder<Attribute> attrHolder, ResourceLocation modifierId) {
        AttributeInstance instance = player.getAttribute(attrHolder);
        if (instance != null) {
            instance.removeModifier(modifierId);
        }
    }

    /**
     * 玩家登出时清理
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof Player player) {
            clearWeaponAffixes(player);
            lastMainHand.remove(player.getUUID());
            lastOffHand.remove(player.getUUID());
        }
    }
}
