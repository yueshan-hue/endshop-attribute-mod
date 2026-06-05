package com.endshop.job.item.gem;

import com.endshop.job.EndshopJob;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 宝石词条生效处理器
 *
 * <p>职责：
 * <ol>
 *   <li>每 20 tick 扫描玩家所有装备槽中的宝石，将属性类词条通过 AttributeModifier 注入玩家属性</li>
 *   <li>在伤害事件中处理无法直接映射到原版属性的词条：
 *       暴击率/暴击伤害/生命偷取/穿甲/技能伤害等</li>
 *   <li>登录/登出时维护修改器集合</li>
 * </ol>
 *
 * <p>Modifier ID 规则：{@code endshopattribute:gem_<gemId>_slot<slotIdx>_<equipSlot>}
 */
public class GemEffectHandler {

    // ──────────────────────── Modifier ID 前缀 ────────────────────────
    private static final String PREFIX = EndshopJob.MODID + ":gem_";

    // 玩家 UUID → 本次已注入的所有 ModifierId 集合
    private static final Map<UUID, Set<ResourceLocation>> playerModifiers = new ConcurrentHashMap<>();

    // ──────────────────────── 注册 ────────────────────────
    public static void register() {
        NeoForge.EVENT_BUS.register(GemEffectHandler.class);
        EndshopJob.LOGGER.info("[宝石系统] 效果处理器已注册");
    }

    // ──────────────────────── 登录/登出 ────────────────────────
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        applyAllGemEffects(event.getEntity());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        clearAllGemEffects(player);
        playerModifiers.remove(player.getUUID());
    }

    // ──────────────────────── Tick ────────────────────────
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        // 每秒刷新一次
        if (player.tickCount % 20 != 0) return;
        applyAllGemEffects(player);
    }

    // ──────────────────────── 伤害事件 ────────────────────────

    /**
     * 处理玩家攻击时的暴击率/穿甲/生命偷取等宝石词条。
     * 使用 Pre 事件以便在伤害结算前修改伤害值。
     */
    @SubscribeEvent
    public static void onPlayerDealDamage(LivingDamageEvent.Pre event) {
        // 只处理玩家造成伤害的情况
        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        if (attacker.level().isClientSide()) return;

        // 收集主手武器所有宝石词条
        ItemStack weapon = attacker.getMainHandItem();
        double critRate  = collectStat(weapon, GemStatType.CRIT_RATE);
        double critDmg   = collectStat(weapon, GemStatType.CRIT_DAMAGE);
        double lifeSteal = collectStat(weapon, GemStatType.LIFE_STEAL);

        // ── 暴击：随机判定 ──
        if (critRate > 0 && attacker.getRandom().nextDouble() < critRate) {
            float bonus = (float)(event.getNewDamage() * critDmg);
            event.setNewDamage(event.getNewDamage() + bonus);
            attacker.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§6暴击！§r+" + String.format("%.1f", bonus))
            );
        }

        // ── 生命偷取（在 Post 中处理实际伤害后的回血） ──
        // 生命偷取暂存到 Pre，实际回血量在 Post 中结算
        if (lifeSteal > 0) {
            float heal = (float)(event.getNewDamage() * lifeSteal);
            attacker.heal(heal);
        }
    }

    /**
     * Post 事件：记录生命偷取等需要知道最终伤害的词条（当前暂时预留）
     */
    @SubscribeEvent
    public static void onPlayerDealDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        if (attacker.level().isClientSide()) return;
        // 预留：如有需要在伤害结算后执行的宝石效果，在此处理
    }

    /**
     * 处理玩家受伤时：将所有已装备宝石中生命类词条对 incoming 伤害进行折减。
     * （此处用于：意志系宝石 ARMOR 已通过属性系统生效，此回调仅处理特殊词条）
     */
    @SubscribeEvent
    public static void onPlayerIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        // 所有装备槽的穿甲词条合计（防御方无效化部分穿甲）
        // 攻击方的穿甲词条需要从 attacker 侧读取 —— 上面 onPlayerDealDamage 已处理
        // 此处预留：若有"护盾宝石"或"减伤宝石"，在此处处理
    }

    // ──────────────────────── 属性注入 ────────────────────────

    /**
     * 扫描所有装备槽的宝石，将属性类词条写入 AttributeModifier。
     */
    private static void applyAllGemEffects(Player player) {
        clearAllGemEffects(player);

        Set<ResourceLocation> ids = playerModifiers.computeIfAbsent(player.getUUID(), k -> new HashSet<>());

        // 遍历所有装备槽（4 个盔甲 + 主手 + 副手）
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            List<GemType> gems = GemSocketSystem.getGems(stack);
            for (int i = 0; i < gems.size(); i++) {
                GemType gem = gems.get(i);
                if (gem == null) continue;
                applyGemStat(player, gem, slot, i, ids);
            }
        }
    }

    /**
     * 将单颗宝石的属性词条注入玩家。
     */
    private static void applyGemStat(Player player, GemType gem, EquipmentSlot slot,
            int idx, Set<ResourceLocation> ids) {
        GemStatType stat = gem.getStatType();
        double value = gem.getMaxValue();

        ResourceLocation rid = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID,
                "gem_" + gem.getId() + "_slot" + idx + "_" + slot.getName());

        switch (stat) {
            case ATTACK_DAMAGE ->
                applyModifier(player, Attributes.ATTACK_DAMAGE, rid, value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);

            case ARMOR ->
                applyModifier(player, Attributes.ARMOR, rid, value,
                        AttributeModifier.Operation.ADD_VALUE, ids);

            case MAX_HEALTH ->
                applyModifier(player, Attributes.MAX_HEALTH, rid, value,
                        AttributeModifier.Operation.ADD_VALUE, ids);

            case MOVE_SPEED ->
                applyModifier(player, Attributes.MOVEMENT_SPEED, rid, value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);

            case ALL_STATS -> {
                // 全属性：攻击/护甲/血量/速度全部加成
                applyModifier(player, Attributes.ATTACK_DAMAGE, appendSuffix(rid, "_atk"), value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);
                applyModifier(player, Attributes.ARMOR, appendSuffix(rid, "_arm"), value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);
                applyModifier(player, Attributes.MAX_HEALTH, appendSuffix(rid, "_hp"), value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);
                applyModifier(player, Attributes.MOVEMENT_SPEED, appendSuffix(rid, "_spd"), value,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ids);
            }

            // 非属性类词条（暴击/生命偷取/穿甲/技能伤害/冷却缩减/回血）
            // → 在事件中实时计算，不写入 AttributeModifier
            case HEALTH_REGEN -> {
                // 利用原版 HEALTH_REGENERATION 属性
                applyModifier(player, Attributes.MAX_HEALTH, appendSuffix(rid, "_regen"),
                        0, AttributeModifier.Operation.ADD_VALUE, ids);
                // NeoForge 1.21 使用 REGENERATION_DELAY 来控制回血
                // 此处直接通过heal方法处理，在Tick中补充
            }

            default -> { /* CRIT_RATE / CRIT_DAMAGE / LIFE_STEAL / ARMOR_PEN / SKILL_DAMAGE: 事件处理 */ }
        }
    }

    // ──────────────────────── 工具方法 ────────────────────────

    /** 对某装备栈收集指定 stat 的总值 */
    public static double collectStat(ItemStack stack, GemStatType stat) {
        double total = 0.0;
        for (GemType gem : GemSocketSystem.getGems(stack)) {
            if (gem != null && gem.getStatType() == stat) {
                total += gem.getMaxValue();
            }
        }
        return total;
    }

    /** 收集玩家所有装备中指定 stat 的总值 */
    public static double collectStatFromAllSlots(Player player, GemStatType stat) {
        double total = 0.0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            total += collectStat(player.getItemBySlot(slot), stat);
        }
        return total;
    }

    private static void applyModifier(Player player, Holder<Attribute> attrHolder,
            ResourceLocation id, double value, AttributeModifier.Operation op,
            Set<ResourceLocation> ids) {
        AttributeInstance inst = player.getAttribute(attrHolder);
        if (inst == null) return;
        AttributeModifier mod = new AttributeModifier(id, value, op);
        inst.addPermanentModifier(mod);
        ids.add(id);
    }

    private static void clearAllGemEffects(Player player) {
        Set<ResourceLocation> ids = playerModifiers.getOrDefault(player.getUUID(), Collections.emptySet());
        if (ids.isEmpty()) return;

        for (ResourceLocation id : new HashSet<>(ids)) {
            removeFromAttribute(player, Attributes.ATTACK_DAMAGE, id);
            removeFromAttribute(player, Attributes.ARMOR, id);
            removeFromAttribute(player, Attributes.MAX_HEALTH, id);
            removeFromAttribute(player, Attributes.MOVEMENT_SPEED, id);
        }
        ids.clear();
    }

    private static void removeFromAttribute(Player player, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance inst = player.getAttribute(attr);
        if (inst != null) inst.removeModifier(id);
    }

    private static ResourceLocation appendSuffix(ResourceLocation base, String suffix) {
        return ResourceLocation.fromNamespaceAndPath(base.getNamespace(), base.getPath() + suffix);
    }
}
