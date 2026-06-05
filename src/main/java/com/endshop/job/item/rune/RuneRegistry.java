package com.endshop.job.item.rune;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.rune.RuneType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.*;

/**
 * 符文注册表 - 管理所有符文物品
 */
public class RuneRegistry {
    private static final RuneRegistry INSTANCE = new RuneRegistry();
    
    private final Map<ResourceLocation, RuneItem> runes = new LinkedHashMap<>();
    
    private RuneRegistry() {
        registerDefaultRunes();
    }
    
    public static RuneRegistry getInstance() {
        return INSTANCE;
    }
    
    private void registerDefaultRunes() {
        // 基础符文
        register("rune_el", new RuneItem(new Item.Properties(), RuneType.EL));
        register("rune_tir", new RuneItem(new Item.Properties(), RuneType.TIR));
        register("rune_sol", new RuneItem(new Item.Properties(), RuneType.SOL));
        register("rune_neo", new RuneItem(new Item.Properties(), RuneType.NEO));
        
        // 高级符文
        register("rune_eth", new RuneItem(new Item.Properties(), RuneType.ETH));
        register("rune_kal", new RuneItem(new Item.Properties(), RuneType.KAL));
        register("rune_ral", new RuneItem(new Item.Properties(), RuneType.RAL));
        register("rune_lum", new RuneItem(new Item.Properties(), RuneType.LUM));
        
        // 传说符文
        register("rune_pul", new RuneItem(new Item.Properties(), RuneType.PUL));
        register("rune_ist", new RuneItem(new Item.Properties(), RuneType.IST));
        register("rune_gul", new RuneItem(new Item.Properties(), RuneType.GUL));
        register("rune_vex", new RuneItem(new Item.Properties(), RuneType.VEX));
        
        // 混沌符文
        register("rune_chao", new RuneItem(new Item.Properties(), RuneType.CHAO));
        register("rune_void", new RuneItem(new Item.Properties(), RuneType.VOID));
    }
    
    public void register(String id, RuneItem rune) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id);
        runes.put(location, rune);
    }
    
    public RuneItem get(ResourceLocation id) {
        return runes.get(id);
    }
    
    public RuneItem get(String id) {
        return get(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id));
    }
    
    public Collection<RuneItem> getAll() {
        return runes.values();
    }
    
    public Set<ResourceLocation> getAllIds() {
        return runes.keySet();
    }
    
    /**
     * 根据符文类型获取符文
     */
    public RuneItem getByType(RuneType type) {
        for (RuneItem rune : runes.values()) {
            if (rune.getRuneType() == type) {
                return rune;
            }
        }
        return null;
    }
    
    /**
     * 获取指定稀有度的符文
     */
    public List<RuneItem> getByTier(int tier) {
        List<RuneItem> result = new ArrayList<>();
        for (RuneItem rune : runes.values()) {
            double power = rune.getRuneType().getPower();
            int runeTier = getTierFromPower(power);
            if (runeTier == tier) {
                result.add(rune);
            }
        }
        return result;
    }
    
    private int getTierFromPower(double power) {
        if (power <= 1.0) return 1;
        if (power <= 2.5) return 2;
        if (power <= 5.0) return 3;
        return 4;
    }
}
