package com.endshop.job.affix.set;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import com.endshop.job.EndshopJob;
import java.util.*;

/**
 * 套装注册表 - 管理所有装备套装
 */
public class EquipmentSetRegistry {
    private static final EquipmentSetRegistry INSTANCE = new EquipmentSetRegistry();
    
    private final Map<ResourceLocation, EquipmentSetBuilder> setBuilders = new LinkedHashMap<>();
    private final Map<ResourceLocation, EquipmentSet> sets = new LinkedHashMap<>();
    private final Multimap<Item, ResourceLocation> setsByItem = ArrayListMultimap.create();
    private boolean initialized = false;
    
    private EquipmentSetRegistry() {
        registerDefaultSets();
    }
    
    public static EquipmentSetRegistry getInstance() {
        return INSTANCE;
    }
    
    /**
     * 获取套装构建器（在物品注册前使用）
     */
    public EquipmentSetBuilder createSet(String id) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id);
        EquipmentSetBuilder builder = new EquipmentSetBuilder(location);
        setBuilders.put(location, builder);
        return builder;
    }
    
    private void registerDefaultSets() {
        // ===== 战术先锋套装 =====
        createSet("tactical_vanguard")
                .name("战术先锋")
                .icon("⚔")
                .color(ChatFormatting.YELLOW)
                .addPieceId("endshopattribute:tactical_gauntlets_mk1")
                .addPieceId("endshopattribute:light_armor")
                .addPieceId("endshopattribute:tactical_helmet")
                .addBonus(2, SetBonus.damage(10.0))
                .addBonus(3, 10.0, 0.0, 0.0, 0.05, 0.0);
        
        // ===== 重装守护套装 =====
        createSet("heavy_guardian")
                .name("重装守护")
                .icon("🛡")
                .color(ChatFormatting.GREEN)
                .addPieceId("endshopattribute:heavy_armor_mk1")
                .addPieceId("endshopattribute:shield_module")
                .addPieceId("endshopattribute:guardian_helmet")
                .addBonus(2, SetBonus.defense(15.0))
                .addBonus(3, 0.0, 30.0, 50.0, 0.0, 0.0);
        
        // ===== 医疗支援套装 =====
        createSet("medical_support")
                .name("医疗支援")
                .icon("💚")
                .color(ChatFormatting.AQUA)
                .addPieceId("endshopattribute:basic_armor")
                .addPieceId("endshopattribute:basic_accessory")
                .addBonus(2, SetBonus.health(30.0));
        
        // ===== 混沌使者套装 =====
        createSet("chaos_wielder")
                .name("混沌使者")
                .icon("🌟")
                .color(ChatFormatting.DARK_PURPLE)
                .addPieceId("endshopattribute:basic_gauntlet")
                .addPieceId("endshopattribute:short_blade")
                .addBonus(2, 8.0, 0.0, 0.0, 0.0, 0.03);
    }
    
    /**
     * 后期初始化 - 在所有物品注册完成后调用
     */
    public void finalizeRegistration() {
        if (initialized) return;
        initialized = true;
        
        for (Map.Entry<ResourceLocation, EquipmentSetBuilder> entry : setBuilders.entrySet()) {
            ResourceLocation id = entry.getKey();
            EquipmentSetBuilder builder = entry.getValue();
            
            // 解析物品ID为实际物品
            Set<Item> resolvedPieces = new HashSet<>();
            for (String pieceId : builder.pieceIds) {
                Item item = resolveItem(pieceId);
                if (item != null) {
                    resolvedPieces.add(item);
                } else {
                    EndshopJob.LOGGER.warn("[套装系统] 无法解析物品ID: {}", pieceId);
                }
            }
            
            if (!resolvedPieces.isEmpty()) {
                EquipmentSet set = builder.build(resolvedPieces);
                sets.put(id, set);
                
                // 建立物品与套装的映射
                for (Item piece : resolvedPieces) {
                    setsByItem.put(piece, id);
                }
                
                EndshopJob.LOGGER.info("[套装系统] 注册套装: {} ({}件)", builder.name, resolvedPieces.size());
            }
        }
    }
    
    private Item resolveItem(String itemId) {
        try {
            String[] parts = itemId.split(":");
            if (parts.length == 2) {
                String namespace = parts[0];
                String path = parts[1];
                ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(namespace, path);
                return BuiltInRegistries.ITEM.get(loc);
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[套装系统] 解析物品失败 {}: {}", itemId, e.getMessage());
        }
        return null;
    }
    
    public EquipmentSet get(ResourceLocation id) {
        return sets.get(id);
    }
    
    public Collection<EquipmentSet> getAll() {
        return sets.values();
    }
    
    public List<EquipmentSet> getSetsForItem(Item item) {
        List<EquipmentSet> result = new ArrayList<>();
        for (ResourceLocation setId : setsByItem.get(item)) {
            EquipmentSet set = sets.get(setId);
            if (set != null) {
                result.add(set);
            }
        }
        return result;
    }
    
    /**
     * 计算装备的套装效果
     */
    public Map<EquipmentSet, SetBonus> calculateSetBonuses(Set<Item> equippedItems) {
        Map<EquipmentSet, SetBonus> activeBonuses = new HashMap<>();
        
        for (EquipmentSet set : sets.values()) {
            int equippedCount = 0;
            for (Item piece : set.getPieces()) {
                if (equippedItems.contains(piece)) {
                    equippedCount++;
                }
            }
            
            SetBonus bonus = set.getBonusForPieceCount(equippedCount);
            if (bonus != null) {
                activeBonuses.put(set, bonus);
            }
        }
        
        return activeBonuses;
    }
    
    /**
     * 获取所有激活的套装奖励效果
     */
    public List<SetBonus.BonusEffect> getAllActiveEffects(Set<Item> equippedItems) {
        List<SetBonus.BonusEffect> effects = new ArrayList<>();
        
        for (Map.Entry<EquipmentSet, SetBonus> entry : calculateSetBonuses(equippedItems).entrySet()) {
            effects.addAll(entry.getValue().getEffects());
        }
        
        return effects;
    }
    
    /**
     * 套装构建器（用于延迟物品解析）
     */
    public static class EquipmentSetBuilder {
        private final ResourceLocation id;
        private String name = "";
        private String icon = "⚔";
        private ChatFormatting color = ChatFormatting.GOLD;
        private final Set<String> pieceIds = new HashSet<>();
        private final Map<Integer, SetBonusBuilder> bonusBuilders = new LinkedHashMap<>();
        
        EquipmentSetBuilder(ResourceLocation id) {
            this.id = id;
        }
        
        public EquipmentSetBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public EquipmentSetBuilder icon(String icon) {
            this.icon = icon;
            return this;
        }
        
        public EquipmentSetBuilder color(ChatFormatting color) {
            this.color = color;
            return this;
        }
        
        public EquipmentSetBuilder addPieceId(String itemId) {
            this.pieceIds.add(itemId);
            return this;
        }
        
        public EquipmentSetBuilder addBonus(int pieceCount, SetBonus bonus) {
            this.bonusBuilders.put(pieceCount, new SetBonusBuilder(bonus));
            return this;
        }
        
        public EquipmentSetBuilder addBonus(int pieceCount, double damage, double defense, double health, double speed, double crit) {
            this.bonusBuilders.put(pieceCount, new SetBonusBuilder(damage, defense, health, speed, crit));
            return this;
        }
        
        public EquipmentSet build(Set<Item> pieces) {
            Map<Integer, SetBonus> bonuses = new LinkedHashMap<>();
            for (Map.Entry<Integer, SetBonusBuilder> entry : bonusBuilders.entrySet()) {
                bonuses.put(entry.getKey(), entry.getValue().build());
            }
            return new EquipmentSet(id, name, bonuses, pieces, color, icon);
        }
        
        public ResourceLocation getId() {
            return id;
        }
    }
    
    /**
     * SetBonus构建器辅助类
     */
    private static class SetBonusBuilder {
        private double damage = 0;
        private double defense = 0;
        private double health = 0;
        private double speed = 0;
        private double crit = 0;
        private final List<SetBonus.BonusEffect> effects = new ArrayList<>();
        
        SetBonusBuilder(SetBonus bonus) {
            for (SetBonus.BonusEffect effect : bonus.getEffects()) {
                this.effects.add(effect);
            }
        }
        
        SetBonusBuilder(double damage, double defense, double health, double speed, double crit) {
            this.damage = damage;
            this.defense = defense;
            this.health = health;
            this.speed = speed;
            this.crit = crit;
        }
        
        SetBonusBuilder damage(double value) {
            this.damage = value;
            return this;
        }
        
        SetBonusBuilder defense(double value) {
            this.defense = value;
            return this;
        }
        
        SetBonusBuilder health(double value) {
            this.health = value;
            return this;
        }
        
        SetBonusBuilder speed(double value) {
            this.speed = value;
            return this;
        }
        
        SetBonusBuilder crit(double value) {
            this.crit = value;
            return this;
        }
        
        SetBonus build() {
            SetBonus bonus = new SetBonus(0, new ArrayList<>(), net.minecraft.network.chat.Component.literal(""));
            if (this.damage != 0) bonus = bonus.addDamage(this.damage);
            if (this.defense != 0) bonus = bonus.addDefense(this.defense);
            if (this.health != 0) bonus = bonus.addHealth(this.health);
            if (this.speed != 0 || this.crit != 0) {
                // 速度/暴击通过特殊效果处理
            }
            return bonus;
        }
    }
}
