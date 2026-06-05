package com.endshop.job.villager;

import com.endshop.job.affix.chaos.ChaosAffix;
import com.endshop.job.affix.chaos.ChaosAffixRegistry;
import com.endshop.job.affix.chaos.ChaosRarity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 村民交易装备词条生成器
 * 根据村民个人等级决定装备词条的稀有度
 */
public class VillagerEquipmentAffixGenerator {
    
    private static final Random RANDOM = new Random();
    
    /**
     * 为村民出售的装备生成词条
     * @param itemStack 装备物品
     * @param villagerLevel 村民个人等级（1-50）
     * @return 添加了词条的物品
     */
    public static ItemStack generateAffixesForTrade(ItemStack itemStack, int villagerLevel) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        
        // 根据村民等级计算词条稀有度概率
        ChaosRarity rarity = calculateRarityBasedOnLevel(villagerLevel);
        
        // 计算词条数量（等级越高，词条越多）
        int prefixCount = calculatePrefixCount(villagerLevel, rarity);
        int suffixCount = calculateSuffixCount(villagerLevel, rarity);
        
        // 生成词条
        List<ChaosAffix> affixes = ChaosAffixRegistry.getInstance()
            .generateAffixSet(rarity, prefixCount, suffixCount, RANDOM);
        
        if (affixes.isEmpty()) {
            return itemStack;
        }
        
        // 将词条保存到物品NBT
        saveAffixesToItem(itemStack, affixes, rarity);
        
        // 更新物品名称颜色
        updateItemNameColor(itemStack, rarity);
        
        return itemStack;
    }
    
    /**
     * 根据村民等级计算词条稀有度
     * 等级越高，获得稀有词条的概率越大
     */
    private static ChaosRarity calculateRarityBasedOnLevel(int villagerLevel) {
        double roll = RANDOM.nextDouble();
        
        // 基础概率
        double legendaryChance = 0.05;  // 传说 5%
        double rareChance = 0.15;       // 稀有 15%
        double uncommonChance = 0.30;   // 不凡 30%
        // 普通 50%
        
        // 根据村民等级调整概率
        // 等级1-10：基础概率
        // 等级11-20：传说+5%，稀有+10%
        // 等级21-30：传说+10%，稀有+15%
        // 等级31-40：传说+15%，稀有+20%
        // 等级41-50：传说+20%，稀有+25%
        
        if (villagerLevel >= 41) {
            legendaryChance += 0.20;
            rareChance += 0.25;
        } else if (villagerLevel >= 31) {
            legendaryChance += 0.15;
            rareChance += 0.20;
        } else if (villagerLevel >= 21) {
            legendaryChance += 0.10;
            rareChance += 0.15;
        } else if (villagerLevel >= 11) {
            legendaryChance += 0.05;
            rareChance += 0.10;
        }
        
        // 归一化概率
        double total = legendaryChance + rareChance + uncommonChance;
        legendaryChance /= total;
        rareChance /= total;
        uncommonChance /= total;
        
        // 根据概率决定稀有度
        if (roll < legendaryChance) {
            return ChaosRarity.LEGENDARY;
        } else if (roll < legendaryChance + rareChance) {
            return ChaosRarity.RARE;
        } else if (roll < legendaryChance + rareChance + uncommonChance) {
            return ChaosRarity.UNCOMMON;
        } else {
            return ChaosRarity.COMMON;
        }
    }
    
    /**
     * 计算前缀词条数量
     */
    private static int calculatePrefixCount(int villagerLevel, ChaosRarity rarity) {
        int baseCount = 1;
        
        // 稀有度越高，基础词条越多
        if (rarity == ChaosRarity.LEGENDARY) {
            baseCount = 2;
        } else if (rarity == ChaosRarity.RARE) {
            baseCount = 1;
        }
        
        // 村民等级加成
        int bonus = 0;
        if (villagerLevel >= 40) {
            bonus = 2;
        } else if (villagerLevel >= 30) {
            bonus = 1;
        }
        
        return Math.min(3, baseCount + bonus); // 最多3个前缀
    }
    
    /**
     * 计算后缀词条数量
     */
    private static int calculateSuffixCount(int villagerLevel, ChaosRarity rarity) {
        int baseCount = 1;
        
        // 稀有度越高，基础词条越多
        if (rarity == ChaosRarity.LEGENDARY) {
            baseCount = 2;
        } else if (rarity == ChaosRarity.RARE) {
            baseCount = 1;
        }
        
        // 村民等级加成
        int bonus = 0;
        if (villagerLevel >= 40) {
            bonus = 1;
        }
        
        return Math.min(2, baseCount + bonus); // 最多2个后缀
    }
    
    /**
     * 将词条保存到物品NBT
     */
    private static void saveAffixesToItem(ItemStack itemStack, List<ChaosAffix> affixes, ChaosRarity rarity) {
        // 创建词条数据标签
        CompoundTag affixData = new CompoundTag();
        affixData.putString("rarity", rarity.name());
        
        ListTag affixList = new ListTag();
        for (ChaosAffix affix : affixes) {
            affixList.add(affix.save());
        }
        affixData.put("affixes", affixList);
        
        // 使用1.21+的DataComponents保存
        CustomData customData = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        tag.put("ChaosAffixData", affixData);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    /**
     * 更新物品名称颜色（根据稀有度）
     */
    private static void updateItemNameColor(ItemStack itemStack, ChaosRarity rarity) {
        // 这里可以根据稀有度修改物品显示名称的颜色
        // 由于Minecraft 1.21+的命名方式有所改变，这里暂时不实现
        // 可以在物品渲染时通过Tooltip显示稀有度颜色
    }
}
