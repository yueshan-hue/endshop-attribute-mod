package com.endshop.job.affix.chaos;

import com.endshop.job.affix.AffixType;
import com.endshop.job.config.AffixConfig;
import com.endshop.job.affix.AttributeAffix;
import com.endshop.job.EndshopJob;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.*;

public class ChaosModifier {
    public static final String CHAOS_TAG = "ChaosAffixData";
    public static final String RARITY_KEY = "rarity";
    public static final String LEVEL_KEY = "level";
    public static final String AFFIXES_KEY = "affixes";
    
    /**
     * 为物品添加混沌词缀（使用配置文件中的设置）
     */
    public static ItemStack applyChaosAffixes(ItemStack stack, int itemLevel, Random random) {
        if (stack.isEmpty()) {
            return stack;
        }
        
        // 根据物品等级决定稀有度
        ChaosRarity rarity = determineRarity(random, itemLevel);
        
        // 生成前缀和后缀词缀
        int maxPrefixes = getMaxAffixes(rarity, true);
        int maxSuffixes = getMaxAffixes(rarity, false);
        
        int prefixCount = 1 + random.nextInt(maxPrefixes);
        int suffixCount = 1 + random.nextInt(maxSuffixes);
        
        List<ChaosAffix> affixes = new ArrayList<>();
        
        // 生成前缀（使用配置值）
        for (int i = 0; i < prefixCount; i++) {
            ChaosAffix affix = createRandomAffixWithConfig(random, true);
            if (affix != null) {
                affixes.add(affix);
            }
        }
        
        // 生成后缀（使用配置值）
        for (int i = 0; i < suffixCount; i++) {
            ChaosAffix affix = createRandomAffixWithConfig(random, false);
            if (affix != null) {
                affixes.add(affix);
            }
        }
        
        // 添加自定义词缀
        List<AffixConfig.CustomAffixEntry> customAffixes = AffixConfig.getCustomAffixes();
        for (AffixConfig.CustomAffixEntry entry : customAffixes) {
            double value = entry.minValue + (entry.maxValue - entry.minValue) * random.nextDouble();
            affixes.add(new ChaosAffix(entry.name, value, true));
        }
        
        // 保存到物品
        saveToCustomData(stack, rarity, affixes, itemLevel);
        
        // 更新物品名称颜色
        updateItemName(stack, rarity);
        
        return stack;
    }
    
    /**
     * 创建随机词缀（使用配置值）
     */
    private static ChaosAffix createRandomAffixWithConfig(Random random, boolean isPrefix) {
        // 获取所有启用的词缀类型
        List<ChaosAffixType> enabledTypes = new ArrayList<>();
        
        for (ChaosAffixType type : ChaosAffixType.values()) {
            if (AffixConfig.isAffixEnabled(type.getName())) {
                // 根据词缀类型调整权重
                double weight = getAffixTypeWeight(type);
                for (int i = 0; i < weight; i++) {
                    enabledTypes.add(type);
                }
            }
        }
        
        if (enabledTypes.isEmpty()) {
            return null;
        }
        
        // 随机选择一个词缀类型
        ChaosAffixType type = enabledTypes.get(random.nextInt(enabledTypes.size()));
        
        // 使用配置中的数值范围
        double minValue = AffixConfig.getAffixMinValue(type.getName());
        double maxValue = AffixConfig.getAffixMaxValue(type.getName());
        double value = minValue + (maxValue - minValue) * random.nextDouble();
        
        return new ChaosAffix(type.getName(), value, isPrefix);
    }
    
    /**
     * 获取词缀类型的权重
     */
    private static double getAffixTypeWeight(ChaosAffixType type) {
        return switch (type) {
            case STRENGTH_DAMAGE, STRENGTH_CRIT, STRENGTH_ARMOR_PEN ->
                AffixConfig.getStrengthAffixWeight();
            case AGILITY_SPEED, AGILITY_CRIT_RATE, AGILITY_DODGE ->
                AffixConfig.getAgilityAffixWeight();
            case INTELLECT_COOLDOWN, INTELLECT_SKILL_DAMAGE, INTELLECT_MAX_MANA ->
                AffixConfig.getIntellectAffixWeight();
            case WILL_RESISTANCE, WILL_REGEN, WILL_LIFE_STEAL ->
                AffixConfig.getWillAffixWeight();
            case CHAOS_CURSED, CHAOS_VOID, CHAOS_BLOOD ->
                AffixConfig.getChaosAffixWeight();
        };
    }
    
    /**
     * 获取最大词缀数量（使用配置权重）
     */
    private static int getMaxAffixes(ChaosRarity rarity, boolean isPrefix) {
        int baseCount = switch (rarity) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 3;
            case LEGENDARY -> 4;
        };
        
        // 根据词缀类型调整权重
        double weight = isPrefix ? 
            (AffixConfig.getStrengthAffixWeight() + AffixConfig.getAgilityAffixWeight()) / 2 :
            (AffixConfig.getIntellectAffixWeight() + AffixConfig.getWillAffixWeight()) / 2;
        
        return (int) Math.ceil(baseCount * weight);
    }
    
    /**
     * 根据随机数和物品等级决定稀有度（使用配置值）
     */
    private static ChaosRarity determineRarity(Random random, int itemLevel) {
        double baseLegendaryChance = 0.05; // 可以从config读取
        double baseRareChance = 0.20; // 可以从config读取
        
        double roll = random.nextDouble();
        double adjustedRoll = roll - (itemLevel * 0.02); // 物品等级越高，稀有度越高
        
        if (adjustedRoll < baseLegendaryChance) return ChaosRarity.LEGENDARY;
        if (adjustedRoll < baseRareChance) return ChaosRarity.RARE;
        if (adjustedRoll < 0.50) return ChaosRarity.UNCOMMON;
        return ChaosRarity.COMMON;
    }
    
    /**
     * 保存混沌数据到 CustomData
     */
    public static void saveToCustomData(ItemStack stack, ChaosRarity rarity, List<ChaosAffix> affixes, int itemLevel) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        
        // 保存稀有度
        tag.putString(RARITY_KEY, rarity.name());
        
        // 保存物品等级
        tag.putInt(LEVEL_KEY, itemLevel);
        
        // 保存词缀列表
        CompoundTag affixTag = ChaosAffix.saveAffixList(affixes);
        tag.put(AFFIXES_KEY, affixTag.getList("affixes", Tag.TAG_COMPOUND));
        
        // 写回物品
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    /**
     * 检查是否有混沌数据
     */
    public static boolean hasChaosData(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.isEmpty()) return false;
        return tag.contains(RARITY_KEY);
    }
    
    /**
     * 获取稀有度
     */
    public static ChaosRarity getRarity(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.isEmpty() || !tag.contains(RARITY_KEY)) return null;
        
        try {
            return ChaosRarity.valueOf(tag.getString(RARITY_KEY));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 获取物品等级
     */
    public static int getItemLevel(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.isEmpty()) return 1;
        return tag.getInt(LEVEL_KEY);
    }
    
    /**
     * 获取混沌词缀列表
     */
    public static List<ChaosAffix> getAffixes(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.isEmpty() || !tag.contains(AFFIXES_KEY)) return Collections.emptyList();
        
        CompoundTag affixTag = new CompoundTag();
        affixTag.put("affixes", tag.getList(AFFIXES_KEY, Tag.TAG_COMPOUND));
        
        return ChaosAffix.loadAffixList(affixTag);
    }
    
    /**
     * 获取所有应用于属性的修改器
     */
    public static Map<Attribute, List<AttributeModifier>> getAttributeModifiers(ItemStack stack) {
        Map<Attribute, List<AttributeModifier>> modifiers = new HashMap<>();
        
        if (!hasChaosData(stack)) {
            return modifiers;
        }
        
        for (ChaosAffix affix : getAffixes(stack)) {
            ChaosAffixType affixType = affix.getType();
            AttributeAffix attrAffix = affixType.getAttributeAffix();
            
            // 如果词缀类型有关联的属性
            if (attrAffix != null && attrAffix.getAttributeHolder() != null) {
                Attribute attribute = attrAffix.getAttributeHolder().value();
                
                // 创建属性修改器 - 使用ResourceLocation
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                    EndshopJob.MODID, "chaos_affix_" + affixType.getName()
                );
                AttributeModifier modifier = new AttributeModifier(
                    modifierId,
                    affix.getValue(),
                    AttributeModifier.Operation.ADD_VALUE
                );
                
                modifiers.computeIfAbsent(attribute, k -> new ArrayList<>()).add(modifier);
            }
        }
        
        return modifiers;
    }
    
    /**
     * 检查并获取混沌词缀属性描述
     */
    public static List<String> getAffixDescriptions(ItemStack stack) {
        List<String> descriptions = new ArrayList<>();
        
        if (!hasChaosData(stack)) {
            return descriptions;
        }
        
        ChaosRarity rarity = getRarity(stack);
        descriptions.add(rarity.getStyledName().getString());
        
        for (ChaosAffix affix : getAffixes(stack)) {
            String prefix = affix.isPrefix() ? "§a[前缀]§r " : "§9[后缀]§r ";
            descriptions.add(prefix + affix.getDisplayName());
        }
        
        return descriptions;
    }
    
    /**
     * 更新物品名称颜色（根据稀有度）
     */
    public static void updateItemName(ItemStack stack, ChaosRarity rarity) {
        Component currentName = stack.getHoverName();
        String currentText = currentName.getString();
        
        // 移除已有的颜色代码
        String cleanName = currentText.replaceAll("§[0-9a-fk-or]", "");
        
        // 根据稀有度添加颜色
        String colorCode = switch (rarity) {
            case COMMON -> "§7";    // 灰色
            case UNCOMMON -> "§a";  // 绿色
            case RARE -> "§9";      // 蓝色
            case LEGENDARY -> "§6"; // 金色
        };
        
        // 使用 DataComponents.CUSTOM_NAME 设置物品名称
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(colorCode + cleanName));
    }
    
    /**
     * 提取混沌精华（用于高阶合成）
     */
    public static ItemStack extractChaosEssence(ItemStack stack, Random random) {
        if (!hasChaosData(stack) || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        
        List<ChaosAffix> affixes = getAffixes(stack);
        ChaosRarity rarity = getRarity(stack);
        
        // 根据稀有度产生不同数量的精华
        int essenceCount = switch (rarity) {
            case COMMON -> 1 + random.nextInt(2);
            case UNCOMMON -> 2 + random.nextInt(3);
            case RARE -> 3 + random.nextInt(4);
            case LEGENDARY -> 5 + random.nextInt(6);
        };
        
        // 创建精华物品（需要后续注册）
        // return new ItemStack(EndshopJob.ITEMS.get(), essenceCount);
        
        // 临时返回空
        return ItemStack.EMPTY;
    }
    
    /**
     * 清除物品的混沌词缀数据
     */
    public static void clearChaosData(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.isEmpty()) return;
        
        tag.remove(RARITY_KEY);
        tag.remove(LEVEL_KEY);
        tag.remove(AFFIXES_KEY);
        
        // 如果tag空了，就清空custom data
        if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }
}
