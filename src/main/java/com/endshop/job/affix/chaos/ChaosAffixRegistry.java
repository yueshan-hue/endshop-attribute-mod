package com.endshop.job.affix.chaos;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public class ChaosAffixRegistry {
    private static final ChaosAffixRegistry INSTANCE = new ChaosAffixRegistry();
    
    // 所有注册的词缀类型（按稀有度分组）
    private final Multimap<ChaosRarity, ChaosAffixType> affixesByRarity = ArrayListMultimap.create();
    
    // 词缀组合限制（同一物品上不能同时出现的词缀）
    private final Set<ChaosAffixType> conflictingAffixes = new HashSet<>();
    
    private ChaosAffixRegistry() {
        registerDefaultAffixes();
    }
    
    public static ChaosAffixRegistry getInstance() {
        return INSTANCE;
    }
    
    private void registerDefaultAffixes() {
        // 普通词缀 (Common)
        addAffix(ChaosRarity.COMMON, ChaosAffixType.AGILITY_SPEED);
        addAffix(ChaosRarity.COMMON, ChaosAffixType.AGILITY_CRIT_RATE);
        addAffix(ChaosRarity.COMMON, ChaosAffixType.WILL_RESISTANCE);
        
        // 不凡词缀 (Uncommon)
        addAffix(ChaosRarity.UNCOMMON, ChaosAffixType.STRENGTH_DAMAGE);
        addAffix(ChaosRarity.UNCOMMON, ChaosAffixType.INTELLECT_COOLDOWN);
        addAffix(ChaosRarity.UNCOMMON, ChaosAffixType.WILL_REGEN);
        addAffix(ChaosRarity.UNCOMMON, ChaosAffixType.AGILITY_DODGE);
        
        // 稀有词缀 (Rare)
        addAffix(ChaosRarity.RARE, ChaosAffixType.STRENGTH_CRIT);
        addAffix(ChaosRarity.RARE, ChaosAffixType.STRENGTH_ARMOR_PEN);
        addAffix(ChaosRarity.RARE, ChaosAffixType.INTELLECT_SKILL_DAMAGE);
        addAffix(ChaosRarity.RARE, ChaosAffixType.WILL_LIFE_STEAL);
        
        // 传说词缀 (Legendary)
        addAffix(ChaosRarity.LEGENDARY, ChaosAffixType.CHAOS_CURSED);
        addAffix(ChaosRarity.LEGENDARY, ChaosAffixType.CHAOS_VOID);
        addAffix(ChaosRarity.LEGENDARY, ChaosAffixType.CHAOS_BLOOD);
        addAffix(ChaosRarity.LEGENDARY, ChaosAffixType.INTELLECT_MAX_MANA);
        
        // 注册冲突组
        registerConflict(ChaosAffixType.STRENGTH_DAMAGE, ChaosAffixType.STRENGTH_CRIT);
        registerConflict(ChaosAffixType.AGILITY_SPEED, ChaosAffixType.AGILITY_CRIT_RATE);
        registerConflict(ChaosAffixType.INTELLECT_COOLDOWN, ChaosAffixType.INTELLECT_SKILL_DAMAGE);
    }
    
    public void addAffix(ChaosRarity rarity, ChaosAffixType type) {
        affixesByRarity.put(rarity, type);
    }
    
    public void registerConflict(ChaosAffixType affix1, ChaosAffixType affix2) {
        conflictingAffixes.add(affix1);
        conflictingAffixes.add(affix2);
    }
    
    public List<ChaosAffixType> getAffixesForRarity(ChaosRarity rarity) {
        return new ArrayList<>(affixesByRarity.get(rarity));
    }
    
    public List<ChaosAffixType> getRandomAffixesForRarity(ChaosRarity rarity, int count, Random random) {
        List<ChaosAffixType> pool = new ArrayList<>(getAffixesForRarity(rarity));
        List<ChaosAffixType> selected = new ArrayList<>();
        
        for (int i = 0; i < count && !pool.isEmpty(); i++) {
            ChaosAffixType chosen = pool.remove(random.nextInt(pool.size()));
            selected.add(chosen);
            
            // 移除冲突词缀
            pool.removeIf(type -> isConflicting(chosen, type));
        }
        
        return selected;
    }
    
    public boolean isConflicting(ChaosAffixType affix1, ChaosAffixType affix2) {
        return conflictingAffixes.contains(affix1) && conflictingAffixes.contains(affix2);
    }
    
    public ChaosAffix generateRandomAffix(ChaosRarity rarity, boolean isPrefix, Random random) {
        List<ChaosAffixType> types = getAffixesForRarity(rarity);
        if (types.isEmpty()) {
            return null;
        }
        ChaosAffixType type = types.get(random.nextInt(types.size()));
        return ChaosAffix.createRandom(random, isPrefix);
    }
    
    public List<ChaosAffix> generateAffixSet(ChaosRarity rarity, int prefixCount, int suffixCount, Random random) {
        List<ChaosAffix> affixes = new ArrayList<>();
        
        // 生成前缀词缀
        List<ChaosAffixType> prefixPool = getAffixesForRarity(rarity);
        for (int i = 0; i < prefixCount && !prefixPool.isEmpty(); i++) {
            ChaosAffixType type = prefixPool.remove(random.nextInt(prefixPool.size()));
            affixes.add(new ChaosAffix(type, type.getMinValue() + random.nextDouble() * (type.getMaxValue() - type.getMinValue()),
                    1 + random.nextInt(5), true));
            // 移除冲突词缀
            prefixPool.removeIf(t -> isConflicting(type, t));
        }
        
        // 生成后缀词缀
        List<ChaosAffixType> suffixPool = getAffixesForRarity(rarity);
        for (int i = 0; i < suffixCount && !suffixPool.isEmpty(); i++) {
            ChaosAffixType type = suffixPool.remove(random.nextInt(suffixPool.size()));
            affixes.add(new ChaosAffix(type, type.getMinValue() + random.nextDouble() * (type.getMaxValue() - type.getMinValue()),
                    1 + random.nextInt(5), false));
            // 移除冲突词缀
            suffixPool.removeIf(t -> isConflicting(type, t));
        }
        
        return affixes;
    }
}
