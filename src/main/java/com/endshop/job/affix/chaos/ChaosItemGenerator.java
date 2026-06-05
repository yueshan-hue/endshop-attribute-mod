package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 混沌词缀物品生成器 - 随机生成带有混沌词缀的物品
 * 使用 CustomData API (Minecraft 1.21)
 */
public class ChaosItemGenerator {
    
    private static final ChaosItemGenerator INSTANCE = new ChaosItemGenerator();
    
    // 基础武器物品列表（可以生成混沌词缀的物品）
    private static final List<Item> BASE_WEAPONS = new ArrayList<>();
    
    private ChaosItemGenerator() {}
    
    public static ChaosItemGenerator getInstance() {
        return INSTANCE;
    }
    
    /**
     * 初始化基础物品列表（需要在游戏加载后调用）
     */
    public void initBaseItems() {
        BASE_WEAPONS.clear();
        String[] weaponIds = {
            "endshopattribute:basic_sword",
            "endshopattribute:steel_blade",
            "endshopattribute:basic_staff",
            "endshopattribute:arcane_staff"
        };
        
        for (String id : weaponIds) {
            Item item = resolveItem(id);
            if (item != null) {
                BASE_WEAPONS.add(item);
            }
        }
    }
    
    /**
     * 生成随机混沌物品
     * @param level 物品等级（影响词缀数量和稀有度）
     * @param random 随机数生成器
     * @return 生成的混沌物品
     */
    public ItemStack generateRandomChaosItem(int level, Random random) {
        if (BASE_WEAPONS.isEmpty()) {
            initBaseItems();
        }
        
        if (BASE_WEAPONS.isEmpty()) {
            return ItemStack.EMPTY;
        }
        
        // 随机选择一个基础武器
        Item baseItem = BASE_WEAPONS.get(random.nextInt(BASE_WEAPONS.size()));
        ItemStack stack = new ItemStack(baseItem);
        
        // 应用混沌词缀
        return ChaosModifier.applyChaosAffixes(stack, level, random);
    }
    
    /**
     * 生成指定稀有度的混沌物品
     */
    public ItemStack generateChaosItem(ChaosRarity rarity, int level, Random random) {
        ItemStack stack = generateRandomChaosItem(level, random);
        
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        
        // 如果生成的稀有度不匹配，重新生成词缀
        if (ChaosModifier.getRarity(stack) != rarity) {
            // 清除已有词缀
            ChaosModifier.clearChaosData(stack);
            
            // 手动生成指定稀有度的词缀
            int maxPrefixes = getMaxAffixes(rarity, true);
            int maxSuffixes = getMaxAffixes(rarity, false);
            
            int prefixCount = 1 + random.nextInt(maxPrefixes);
            int suffixCount = 1 + random.nextInt(maxSuffixes);
            
            List<ChaosAffix> affixes = new ArrayList<>();
            for (int i = 0; i < prefixCount; i++) {
                affixes.add(ChaosAffix.createRandom(random, true));
            }
            for (int i = 0; i < suffixCount; i++) {
                affixes.add(ChaosAffix.createRandom(random, false));
            }
            
            // 保存数据
            ChaosModifier.saveToCustomData(stack, rarity, affixes, level);
            
            // 更新物品名称颜色
            updateItemNameByRarity(stack, rarity);
        }
        
        return stack;
    }
    
    /**
     * 从现有物品生成混沌物品（保留原物品特性）
     */
    public ItemStack upgradeToChaos(ItemStack baseItem, int level, Random random) {
        if (baseItem.isEmpty()) {
            return ItemStack.EMPTY;
        }
        
        // 应用混沌词缀
        ItemStack chaosItem = ChaosModifier.applyChaosAffixes(baseItem, level, random);
        
        // 保留原物品的附魔（可选）
        // 如果需要保留附魔，可以在这里处理
        
        return chaosItem;
    }
    
    /**
     * 从混沌物品提取精华
     */
    public ItemStack extractEssence(ItemStack chaosItem, Random random) {
        if (!ChaosModifier.hasChaosData(chaosItem) || chaosItem.isEmpty()) {
            return ItemStack.EMPTY;
        }
        
        // 清除混沌词缀
        ChaosModifier.clearChaosData(chaosItem);
        
        // 返回精华物品（需要根据稀有度决定数量）
        return createEssenceItem(chaosItem, random);
    }
    
    private ItemStack createEssenceItem(ItemStack chaosItem, Random random) {
        ChaosRarity rarity = ChaosModifier.getRarity(chaosItem);
        if (rarity == null) {
            return ItemStack.EMPTY;
        }
        
        // 根据稀有度决定精华数量
        int essenceCount = switch (rarity) {
            case COMMON -> 1 + random.nextInt(2);
            case UNCOMMON -> 2 + random.nextInt(3);
            case RARE -> 3 + random.nextInt(4);
            case LEGENDARY -> 5 + random.nextInt(6);
        };
        
        // 创建混沌精华物品
        com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity essenceRarity = 
            convertToEssenceRarity(rarity);
        
        com.endshop.job.item.chaos.ChaosEssenceItem essenceItem = 
            new com.endshop.job.item.chaos.ChaosEssenceItem(
                new net.minecraft.world.item.Item.Properties(),
                essenceCount,
                essenceRarity
            );
        
        return new ItemStack(essenceItem, 1);
    }
    
    /**
     * 转换混沌稀有度为精华稀有度
     */
    private com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity convertToEssenceRarity(ChaosRarity chaosRarity) {
        return switch (chaosRarity) {
            case COMMON -> com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.COMMON;
            case UNCOMMON -> com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.UNCOMMON;
            case RARE -> com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.RARE;
            case LEGENDARY -> com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.LEGENDARY;
        };
    }
    
    /**
     * 检查物品是否为混沌物品
     */
    public boolean isChaosItem(ItemStack item) {
        return !item.isEmpty() && ChaosModifier.hasChaosData(item);
    }
    
    /**
     * 获取物品等级
     */
    public int getItemLevel(ItemStack item) {
        if (item.isEmpty()) {
            return 0;
        }
        return ChaosModifier.getItemLevel(item);
    }
    
    /**
     * 获取物品的混沌词缀
     */
    public List<ChaosAffix> getChaosAffixes(ItemStack item) {
        if (item.isEmpty()) {
            return new ArrayList<>();
        }
        return ChaosModifier.getAffixes(item);
    }
    
    /**
     * 获取指定稀有度的最大词缀数量
     */
    private int getMaxAffixes(ChaosRarity rarity, boolean isPrefix) {
        return switch (rarity) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 3;
            case LEGENDARY -> 4;
        };
    }
    
    /**
     * 根据稀有度更新物品名称颜色
     */
    private void updateItemNameByRarity(ItemStack stack, ChaosRarity rarity) {
        String colorCode = switch (rarity) {
            case COMMON -> "§7";
            case UNCOMMON -> "§a";
            case RARE -> "§9";
            case LEGENDARY -> "§6";
        };
        
        String currentName = stack.getHoverName().getString();
        String cleanName = currentName.replaceAll("§[0-9a-fk-or]", "");
        
        // 使用 DataComponents.CUSTOM_NAME 设置物品名称
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(colorCode + cleanName));
    }
    
    /**
     * 解析物品ID
     */
    private Item resolveItem(String itemId) {
        try {
            String[] parts = itemId.split(":");
            if (parts.length == 2) {
                ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(parts[0], parts[1]);
                var registries = ServerLifecycleHooks.getCurrentServer()
                        .registryAccess()
                        .registryOrThrow(Registries.ITEM);
                return registries.get(loc);
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[混沌生成器] 解析物品失败 {}: {}", itemId, e.getMessage());
        }
        return null;
    }
}
