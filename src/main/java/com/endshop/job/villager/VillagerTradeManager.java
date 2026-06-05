package com.endshop.job.villager;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.VillagerTradeConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.*;

/**
 * 村民交易管理器 - 根据村民等级生成不同的交易物品
 */
public class VillagerTradeManager {
    
    private static final Random RANDOM = new Random();
    private static Item cachedCurrencyItem = null; // 缓存货币物品
    
    /**
     * 为村民初始化交易列表
     */
    public static void initializeTrades(Villager villager) {
        var villagerData = com.endshop.job.data.VillagerDataAttachment.get(villager);
        int level = villagerData.getLevel();
        
        if (villagerData.isTradesInitialized()) {
            return; // 已经初始化过
        }
        
        MerchantOffers offers = villager.getOffers();
        offers.clear();
        
        // 检查是否启用等级系统
        boolean enableLevelSystem = com.endshop.job.config.VillagerTradeConfig.INSTANCE.isVillagerLevelSystemEnabled();
        
        if (!enableLevelSystem) {
            // 如果禁用等级系统，所有村民都使用基础等级1的交易
            EndshopJob.LOGGER.debug("[村民交易] 等级系统已禁用，使用基础交易表");
            level = 1;
        }
        
        // 根据职业添加专属交易
        VillagerProfessionTradeSystem.addProfessionTrades(villager, offers, level);
        
        // 添加通用交易（所有村民都有）
        addBasicTrades(offers, level);
        addWeaponTrades(offers, level);
        addArmorTrades(offers, level);
        addSpecialTrades(offers, level);
        
        villagerData.setTradesInitialized(true);
        
        EndshopJob.LOGGER.debug("[村民交易] {} (等级 {}) 生成了 {} 个交易", 
            villager.getName().getString(),
            level,
            offers.size());
    }
    
    /**
     * 添加基础交易(所有等级都有)
     */
    private static void addBasicTrades(MerchantOffers offers, int level) {
        Item currency = getCurrencyItem();
        
        // 食物交易
        addTrade(offers, currency, calculatePrice(1 + level / 10, level), Items.BREAD, 4 + level / 5, 0.05f);
        addTrade(offers, currency, calculatePrice(2 + level / 8, level), Items.COOKED_BEEF, 6 + level / 4, 0.05f);
        
        // 基础材料
        addTrade(offers, currency, calculatePrice(3 + level / 6, level), Items.IRON_INGOT, 2 + level / 10, 0.05f);
        
        if (level >= 10) {
            addTrade(offers, currency, calculatePrice(5 + level / 5, level), Items.DIAMOND, 1, 0.05f);
        }
    }
    
    /**
     * 添加武器交易(根据等级解锁)
     */
    private static void addWeaponTrades(MerchantOffers offers, int level) {
        Item currency = getCurrencyItem();
        
        // 等级 5+: 铁制武器
        if (level >= 5) {
            addTrade(offers, currency, calculatePrice(8 + level / 4, level), Items.IRON_SWORD, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(6 + level / 5, level), Items.IRON_AXE, 1, 0.05f);
        }
        
        // 等级 15+: 钻石武器
        if (level >= 15) {
            addTrade(offers, currency, calculatePrice(12 + level / 3, level), Items.DIAMOND_SWORD, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(10 + level / 4, level), Items.DIAMOND_AXE, 1, 0.05f);
        }
        
        // 等级 25+: 自定义终末地武器(单手剑)
        if (level >= 25) {
            addCustomWeaponTrade(offers, level, "single_sword");
        }
        
        // 等级 35+: 自定义终末地武器(双手剑)
        if (level >= 35) {
            addCustomWeaponTrade(offers, level, "two_handed_sword");
        }
        
        // 等级 40+: 自定义终末地武器(手铳)
        if (level >= 40) {
            addCustomWeaponTrade(offers, level, "pistol");
        }
        
        // 等级 45+: 自定义终末地武器(长柄武器)
        if (level >= 45) {
            addCustomWeaponTrade(offers, level, "polearm");
        }
    }
    
    /**
     * 添加护甲交易(根据等级解锁)
     */
    private static void addArmorTrades(MerchantOffers offers, int level) {
        Item currency = getCurrencyItem();
        
        // 等级 8+: 铁甲
        if (level >= 8) {
            addTrade(offers, currency, calculatePrice(10 + level / 4, level), Items.IRON_HELMET, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(12 + level / 4, level), Items.IRON_CHESTPLATE, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(11 + level / 4, level), Items.IRON_LEGGINGS, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(9 + level / 4, level), Items.IRON_BOOTS, 1, 0.05f);
        }
        
        // 等级 18+: 钻石甲
        if (level >= 18) {
            addTrade(offers, currency, calculatePrice(15 + level / 3, level), Items.DIAMOND_HELMET, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(18 + level / 3, level), Items.DIAMOND_CHESTPLATE, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(17 + level / 3, level), Items.DIAMOND_LEGGINGS, 1, 0.05f);
            addTrade(offers, currency, calculatePrice(14 + level / 3, level), Items.DIAMOND_BOOTS, 1, 0.05f);
        }
        
        // 等级 30+: 附魔钻石甲
        if (level >= 30) {
            addEnchantedArmorTrade(offers, level, Items.DIAMOND_HELMET, 20 + level / 2);
            addEnchantedArmorTrade(offers, level, Items.DIAMOND_CHESTPLATE, 25 + level / 2);
            addEnchantedArmorTrade(offers, level, Items.DIAMOND_LEGGINGS, 23 + level / 2);
            addEnchantedArmorTrade(offers, level, Items.DIAMOND_BOOTS, 18 + level / 2);
        }
    }
    
    /**
     * 添加特殊交易(高等级独有)
     */
    private static void addSpecialTrades(MerchantOffers offers, int level) {
        Item currency = getCurrencyItem();
        
        // 等级 20+: 经验书
        if (level >= 20) {
            addTrade(offers, currency, calculatePrice(15 + level / 3, level), getExpBookItem(level), 1, 0.05f);
        }
        
        // 等级 30+: 稀有材料
        if (level >= 30) {
            addTrade(offers, currency, calculatePrice(20 + level / 2, level), Items.NETHERITE_SCRAP, 1, 0.05f);
        }
        
        // 等级 40+: 传说装备
        if (level >= 40) {
            addTrade(offers, currency, calculatePrice(30 + level, level), Items.NETHERITE_INGOT, 1, 0.05f);
        }
    }
    
    /**
     * 添加自定义武器交易
     */
    private static void addCustomWeaponTrade(MerchantOffers offers, int level, String weaponType) {
        Item currency = getCurrencyItem();
        List<String> weapons = getWeaponsByType(weaponType);
        if (weapons.isEmpty()) return;
        
        // 随机选择一个武器
        String weaponId = weapons.get(RANDOM.nextInt(weapons.size()));
        
        try {
            ResourceLocation location = ResourceLocation.parse("endshopattribute:" + weaponId);
            Optional<Item> itemOptional = BuiltInRegistries.ITEM.getOptional(location);
            
            if (itemOptional.isPresent()) {
                Item weapon = itemOptional.get();
                int baseCost = 25 + level; // 高等级武器更贵
                int finalCost = calculatePrice(baseCost, level);
                
                // 创建武器物品堆栈
                ItemStack weaponStack = new ItemStack(weapon);
                
                // 根据村民等级生成装备词条
                weaponStack = VillagerEquipmentAffixGenerator.generateAffixesForTrade(weaponStack, level);
                
                addTrade(offers, currency, finalCost, weaponStack, 1, 0.05f);
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[村民交易] 无法加载武器: {}", weaponId);
        }
    }
    
    /**
     * 添加附魔护甲交易
     */
    public static void addEnchantedArmorTrade(MerchantOffers offers, int level, Item armor, int baseCost) {
        Item currency = getCurrencyItem();
        
        try {
            ItemStack stack = new ItemStack(armor);
            
            // 根据等级添加随机附魔
            int enchantLevel = Math.min(5, level / 10);
            
            if (enchantLevel > 0) {
                applyRandomEnchantment(stack, enchantLevel);
            }
            
            EndshopJob.LOGGER.debug("[村民交易] 准备出售附魔护甲: {} (等级 {})", 
                armor.getDescriptionId(), level);
            
            int finalCost = calculatePrice(baseCost, level);
            addTrade(offers, currency, finalCost, stack, 1, 0.05f);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[村民交易] 附魔护甲创建失败: {}", e.getMessage());
        }
    }
    
    /**
     * 为物品应用随机附魔（简化版本）
     */
    private static void applyRandomEnchantment(ItemStack stack, int maxLevel) {
        // 1.21+ Enchantments API已变更，暂时跳过附魔
        // TODO: 后续需要使用registryAccess获取附魔
        EndshopJob.LOGGER.debug("[村民交易] 附魔功能暂未实现");
    }
    
    /**
     * 获取经验书物品
     */
    private static Item getExpBookItem(int level) {
        // 根据等级返回不同等级的经验书
        if (level >= 40) {
            return Items.EXPERIENCE_BOTTLE; // 使用附魔之瓶作为高级经验书
        } else if (level >= 30) {
            return Items.EXPERIENCE_BOTTLE;
        } else {
            return Items.EXPERIENCE_BOTTLE;
        }
    }
    
    /**
     * 根据武器类型获取武器列表
     */
    private static List<String> getWeaponsByType(String type) {
        return switch (type) {
            case "single_sword" -> Arrays.asList(
                "o_b_j_swift_extreme",
                "work_all_beings",
                "peko5",
                "cannibalism",
                "howling_guard",
                "homesick",
                "wedge",
                "rational_farewell",
                "scale_chaser3_0",
                "steel_echo",
                "dark_torch"
            );
            case "two_handed_sword" -> Arrays.asList(
                "o_b_j_heavy_load",
                "paragon",
                "ancient_channel",
                "thunder_spot",
                "industry_zero_one",
                "dragon_seeker",
                "past_masterpiece",
                "quencher",
                "broken_king",
                "mountain_bearer",
                "valiant"
            );
            case "pistol" -> Arrays.asList(
                "o_b_j_swift_extreme",
                "work_all_beings",
                "peko5",
                "cannibalism",
                "howling_guard",
                "homesick",
                "wedge",
                "rational_farewell",
                "art_tyrant",
                "fall_grass",
                "long_road",
                "navigator"
            );
            case "polearm" -> Arrays.asList(
                "j_e_t",
                "o_b_j_peak",
                "centripetal_pull",
                "angel_slayer",
                "pathfinder_beacon",
                "chimera_justice",
                "mountain_bearer",
                "valiant"
            );
            default -> Collections.emptyList();
        };
    }
    
    /**
     * 添加交易到列表
     */
    public static void addTrade(MerchantOffers offers, Item priceItem, int priceCount, 
                                  Item resultItem, int resultCount, float discount) {
        var price = new net.minecraft.world.item.trading.ItemCost(priceItem, priceCount);
        ItemStack result = new ItemStack(resultItem, resultCount);
        
        MerchantOffer offer = new MerchantOffer(price, result, 999999, 1, discount);
        offers.add(offer);
    }
    
    /**
     * 添加交易到列表（带maxUses）
     */
    public static void addTrade(MerchantOffers offers, Item priceItem, int priceCount, 
                                  Item resultItem, int resultCount, int maxUses, float discount) {
        var price = new net.minecraft.world.item.trading.ItemCost(priceItem, priceCount);
        ItemStack result = new ItemStack(resultItem, resultCount);
        
        MerchantOffer offer = new MerchantOffer(price, result, maxUses, 1, discount);
        offers.add(offer);
    }
    
    /**
     * 添加交易(使用ItemStack)
     */
    public static void addTrade(MerchantOffers offers, Item priceItem, int priceCount, 
                                  ItemStack result, int maxUses, float discount) {
        var price = new net.minecraft.world.item.trading.ItemCost(priceItem, priceCount);
        
        MerchantOffer offer = new MerchantOffer(price, result, maxUses, 1, discount);
        offers.add(offer);
    }
    
    /**
     * 获取货币物品
     */
    public static Item getCurrencyItem() {
        if (cachedCurrencyItem != null) {
            return cachedCurrencyItem;
        }
        
        try {
            // 检查是否启用自定义货币
            if (!VillagerTradeConfig.INSTANCE.isCustomCurrencyEnabled()) {
                cachedCurrencyItem = Items.EMERALD;
                return cachedCurrencyItem;
            }
            
            // 从配置读取货币ID
            String currencyId = VillagerTradeConfig.INSTANCE.getCurrencyItemId();
            ResourceLocation location = ResourceLocation.parse(currencyId);
            Optional<Item> itemOptional = BuiltInRegistries.ITEM.getOptional(location);
            
            if (itemOptional.isPresent()) {
                cachedCurrencyItem = itemOptional.get();
                EndshopJob.LOGGER.info("[村民交易] 使用自定义货币: {}", currencyId);
            } else {
                EndshopJob.LOGGER.warn("[村民交易] 无法找到货币物品: {}, 使用绿宝石代替", currencyId);
                cachedCurrencyItem = Items.EMERALD;
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[村民交易] 加载货币配置失败: {}", e.getMessage());
            cachedCurrencyItem = Items.EMERALD;
        }
        
        return cachedCurrencyItem;
    }
    
    /**
     * 计算最终价格(应用配置倍率和好感度折扣)
     */
    public static int calculatePrice(int basePrice, int villagerLevel) {
        double multiplier = VillagerTradeConfig.INSTANCE.getPriceMultiplier();
        
        // 如果启用动态定价,根据等级调整
        if (VillagerTradeConfig.INSTANCE.isDynamicPricingEnabled()) {
            // 等级越高,价格越优惠(最多减少30%)
            double levelDiscount = Math.min(0.3, villagerLevel / 100.0);
            multiplier *= (1.0 - levelDiscount);
        }
        
        // 应用倍率并确保至少为1
        int finalPrice = Math.max(1, (int)(basePrice * multiplier));
        
        return finalPrice;
    }
    
    /**
     * 计算最终价格(应用好感度折扣)
     */
    public static int calculatePriceWithDiscount(int basePrice, int villagerLevel, double discount) {
        int price = calculatePrice(basePrice, villagerLevel);
        // 应用折扣
        return Math.max(1, (int)(price * (1.0 - discount)));
    }
    
    /**
     * 清除货币缓存(用于配置重载)
     */
    public static void clearCurrencyCache() {
        cachedCurrencyItem = null;
        EndshopJob.LOGGER.info("[村民交易] 已清除货币缓存");
    }
}
