package com.endshop.job.combat.enemy;

import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.*;
import java.util.function.Supplier;

/**
 * 玩家词缀装备数据附件
 * 用于存储玩家当前装备的词缀精华（JSON格式字符串）
 */
public class PlayerAffixData {
    
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "endshopattribute");
    
    /** 玩家词缀数据附件类型 - 存储为JSON字符串 */
    public static final Supplier<AttachmentType<String>> PLAYER_AFFIX_DATA = 
        ATTACHMENT_TYPES.register("player_affix_data", () ->
            AttachmentType.builder(() -> "{}").build());
    
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取玩家的词缀数据
     */
    public static Map<String, Integer> getEquippedAffixes(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return new HashMap<>();
        }
        try {
            String json = player.getData(PLAYER_AFFIX_DATA.get());
            return parseJsonToMap(json);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }
    
    /**
     * 设置玩家的词缀数据
     */
    public static void setEquippedAffixes(net.minecraft.world.entity.player.Player player, Map<String, Integer> affixes) {
        if (player == null) return;
        try {
            String json = mapToJson(affixes);
            player.setData(PLAYER_AFFIX_DATA.get(), json);
        } catch (Exception e) {
            // 忽略错误
        }
    }
    
    /**
     * 装备词缀
     */
    public static void equipAffix(net.minecraft.world.entity.player.Player player, String affixName, int level) {
        if (player == null || affixName == null || affixName.isEmpty()) return;
        
        Map<String, Integer> affixes = getEquippedAffixes(player);
        affixes.put(affixName.toUpperCase(), Math.max(1, Math.min(5, level)));
        setEquippedAffixes(player, affixes);
    }
    
    /**
     * 卸下词缀
     */
    public static void unequipAffix(net.minecraft.world.entity.player.Player player, String affixName) {
        if (player == null || affixName == null) return;
        
        Map<String, Integer> affixes = getEquippedAffixes(player);
        affixes.remove(affixName.toUpperCase());
        setEquippedAffixes(player, affixes);
    }
    
    /**
     * 检查是否装备了指定词缀
     */
    public static boolean hasAffix(net.minecraft.world.entity.player.Player player, String affixName) {
        if (player == null || affixName == null) return false;
        Map<String, Integer> affixes = getEquippedAffixes(player);
        return affixes.containsKey(affixName.toUpperCase());
    }
    
    /**
     * 获取词缀等级
     */
    public static int getAffixLevel(net.minecraft.world.entity.player.Player player, String affixName) {
        if (player == null || affixName == null) return 0;
        Map<String, Integer> affixes = getEquippedAffixes(player);
        return affixes.getOrDefault(affixName.toUpperCase(), 0);
    }
    
    /**
     * 简单的JSON序列化
     */
    private static String mapToJson(Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * 简单的JSON反序列化
     */
    private static Map<String, Integer> parseJsonToMap(String json) {
        Map<String, Integer> result = new HashMap<>();
        if (json == null || json.isEmpty() || json.equals("{}")) {
            return result;
        }
        
        // 移除花括号
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);
        
        // 解析键值对
        String[] pairs = json.split(",");
        for (String pair : pairs) {
            pair = pair.trim();
            if (pair.isEmpty()) continue;
            
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                String key = kv[0].trim().replace("\"", "");
                int value = Integer.parseInt(kv[1].trim());
                result.put(key, value);
            }
        }
        
        return result;
    }
}
