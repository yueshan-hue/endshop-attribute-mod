package com.endshop.job.item.gem;

import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.Map;

/**
 * 宝石物品注册表（单例）
 * 实际 DeferredItem 在 EndshopJob 中注册，注册完成后调用 register() 填入本表。
 */
public class GemRegistry {

    private static final GemRegistry INSTANCE = new GemRegistry();

    private final Map<GemType, GemItem> items = new EnumMap<>(GemType.class);

    private GemRegistry() {}

    public static GemRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * 由 EndshopJob 在物品注册完成后调用，将 DeferredItem 的实例存入本表。
     */
    public void register(GemType type, GemItem item) {
        items.put(type, item);
    }

    public GemItem getItem(GemType type) {
        return items.get(type);
    }

    public boolean isGem(net.minecraft.world.item.Item item) {
        return items.containsValue(item);
    }

    /** 从物品反查 GemType；若非宝石物品则返回 null */
    public GemType getTypeByItem(net.minecraft.world.item.Item item) {
        for (Map.Entry<GemType, GemItem> entry : items.entrySet()) {
            if (entry.getValue() == item) return entry.getKey();
        }
        return null;
    }
}
