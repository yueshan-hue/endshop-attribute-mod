package com.endshop.job.villager;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.VillagerProfessionTradeConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.*;

/**
 * 村民职业交易系统 - 根据村民的职业和等级提供不同的交易物品
 */
public class VillagerProfessionTradeSystem {
    
    private static final Random RANDOM = new Random();
    
    /**
     * 根据村民职业添加专属交易
     */
    public static void addProfessionTrades(Villager villager, MerchantOffers offers, int level) {
        VillagerProfession profession = villager.getVillagerData().getProfession();
        String professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).toString();
        
        EndshopJob.LOGGER.debug("[村民职业交易] 职业: {}, 等级: {}", professionId, level);
        
        // 尝试从配置文件加载交易
        VillagerProfessionTradeConfig config = VillagerProfessionTradeConfig.getInstance();
        if (config.isLoaded()) {
            String shortProfessionId = professionId.replace("minecraft:", "");
            VillagerProfessionTradeConfig.ProfessionTradeData tradeData = config.getProfessionTradeData(shortProfessionId);
            
            if (tradeData != null && !tradeData.levelRanges.isEmpty()) {
                EndshopJob.LOGGER.info("[村民职业交易] 使用配置文件中的交易表: {}", shortProfessionId);
                addTradesFromConfig(offers, level, tradeData);
                return;
            }
        }
        
        // 如果配置文件没有该职业的数据，使用硬编码的交易
        EndshopJob.LOGGER.debug("[村民职业交易] 使用默认硬编码交易表");
        
        // 根据职业类型添加交易
        switch (professionId) {
            case "minecraft:armorer" -> addArmorerTrades(offers, level);
            case "minecraft:butcher" -> addButcherTrades(offers, level);
            case "minecraft:cartographer" -> addCartographerTrades(offers, level);
            case "minecraft:cleric" -> addClericTrades(offers, level);
            case "minecraft:farmer" -> addFarmerTrades(offers, level);
            case "minecraft:fisherman" -> addFishermanTrades(offers, level);
            case "minecraft:fletcher" -> addFletcherTrades(offers, level);
            case "minecraft:leatherworker" -> addLeatherworkerTrades(offers, level);
            case "minecraft:librarian" -> addLibrarianTrades(offers, level);
            case "minecraft:mason" -> addMasonTrades(offers, level);
            case "minecraft:shepherd" -> addShepherdTrades(offers, level);
            case "minecraft:toolsmith" -> addToolsmithTrades(offers, level);
            case "minecraft:weaponsmith" -> addWeaponsmithTrades(offers, level);
            default -> addGenericTrades(offers, level);
        }
    }
    
    /**
     * 从配置文件添加交易
     */
    private static void addTradesFromConfig(MerchantOffers offers, int level, 
                                           VillagerProfessionTradeConfig.ProfessionTradeData tradeData) {
        for (VillagerProfessionTradeConfig.LevelRangeConfig rangeConfig : tradeData.levelRanges.values()) {
            // 检查村民等级是否在该范围内
            if (level >= rangeConfig.minLevel && level <= rangeConfig.maxLevel) {
                // 添加该等级范围的所有交易
                for (VillagerProfessionTradeConfig.TradeEntry trade : rangeConfig.trades) {
                    VillagerTradeManager.addTrade(
                        offers,
                        trade.priceItem,
                        trade.priceCount,
                        trade.resultItem,
                        trade.resultCount,
                        trade.maxUses,
                        trade.discount
                    );
                }
            }
        }
    }
    
    /**
     * 盔甲匠交易（基于Bilibili配置表）
     */
    private static void addArmorerTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2 (新手)
        if (level >= 1 && level <= 2) {
            // 煤炭 15个 → 绿宝石 1个 (价格乘数0.05)
            VillagerTradeManager.addTrade(offers, Items.COAL, 15, 
                currency, 1, 16, 0.05f);
            // 绿宝石 5个 → 铁头盔 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 5, 
                Items.IRON_HELMET, 1, 12, 0.2f);
            // 绿宝石 9个 → 铁胸甲 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 9, 
                Items.IRON_CHESTPLATE, 1, 12, 0.2f);
            // 绿宝石 7个 → 铁护腿 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 7, 
                Items.IRON_LEGGINGS, 1, 12, 0.2f);
            // 绿宝石 4个 → 铁靴子 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 4, 
                Items.IRON_BOOTS, 1, 12, 0.2f);
        }
        
        // 等级3-4 (学徒)
        if (level >= 3 && level <= 4) {
            // 铁锭 4个 → 绿宝石 1个 (价格乘数0.05)
            VillagerTradeManager.addTrade(offers, Items.IRON_INGOT, 4, 
                currency, 1, 12, 0.05f);
            // 绿宝石 36个 → 钟 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 36, 
                Items.BELL, 1, 12, 0.2f);
            // 绿宝石 3个 → 铁护胫甲 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 3, 
                Items.IRON_LEGGINGS, 1, 12, 0.2f);
        }
        
        // 等级5 (老手)
        if (level >= 5 && level <= 5) {
            // 绿宝石 1个 → 锁链护腿 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 1, 
                Items.CHAINMAIL_LEGGINGS, 1, 12, 0.2f);
            // 熔岩桶 1个 → 绿宝石 1个 (价格乘数0.05)
            VillagerTradeManager.addTrade(offers, Items.LAVA_BUCKET, 1, 
                currency, 1, 12, 0.05f);
        }
        
        // 等级6 (专家)
        if (level >= 6 && level <= 6) {
            // 绿宝石 1个 → 锁链头盔 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 1, 
                Items.CHAINMAIL_HELMET, 1, 12, 0.2f);
            // 绿宝石 4个 → 锁链胸甲 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 4, 
                Items.CHAINMAIL_CHESTPLATE, 1, 12, 0.2f);
            // 绿宝石 5个 → 盾牌 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 5, 
                Items.SHIELD, 1, 12, 0.2f);
        }
        
        // 等级7+ (大师)
        if (level >= 7) {
            // 钻石 1个 → 绿宝石 1个 (价格乘数0.05)
            VillagerTradeManager.addTrade(offers, Items.DIAMOND, 1, 
                currency, 1, 12, 0.05f);
            // 绿宝石 14-33个 → 附魔钻石护腿 1个 (价格乘数0.2)
            int diamondLeggingsCost = 14 + (level - 7) * 3;
            VillagerTradeManager.addTrade(offers, currency, diamondLeggingsCost, 
                Items.DIAMOND_LEGGINGS, 1, 3, 0.2f);
            // 绿宝石 13-27个 → 附魔钻石靴子 1个 (价格乘数0.2)
            int diamondBootsCost = 13 + (level - 7) * 2;
            VillagerTradeManager.addTrade(offers, currency, diamondBootsCost, 
                Items.DIAMOND_BOOTS, 1, 3, 0.2f);
            // 绿宝石 18个 → 钻石头盔 1个 (价格乘数0.2)
            VillagerTradeManager.addTrade(offers, currency, 18, 
                Items.DIAMOND_HELMET, 1, 3, 0.2f);
            // 绿宝石 21-35个 → 附魔钻石胸甲 1个 (价格乘数0.2)
            int diamondChestplateCost = 21 + (level - 7) * 2;
            VillagerTradeManager.addTrade(offers, currency, diamondChestplateCost, 
                Items.DIAMOND_CHESTPLATE, 1, 3, 0.2f);
        }
    }
    
    /**
     * 屠夫交易（基于B站配置表）
     */
    private static void addButcherTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 生鸡肉14 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.CHICKEN, 14, currency, 1, 16, 0.05f);
            // 生兔肉4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.RABBIT, 4, currency, 1, 16, 0.05f);
            // 生猪排7 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PORKCHOP, 7, currency, 1, 16, 0.05f);
        }
        
        // 等级2
        if (level >= 2 && level <= 2) {
            // 绿宝石1 → 兔肉煲1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.RABBIT_STEW, 1, 12, 0.2f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 煤炭15 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COAL, 15, currency, 1, 16, 0.05f);
            // 绿宝石1 → 熟鸡肉8
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COOKED_CHICKEN, 8, 16, 0.2f);
            // 绿宝石1 → 熟猪排5
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COOKED_PORKCHOP, 5, 16, 0.2f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 生猪排10 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PORKCHOP, 10, currency, 1, 16, 0.05f);
            // 生羊肉7 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.MUTTON, 7, currency, 1, 16, 0.05f);
            // 干海带1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.DRIED_KELP, 1, currency, 1, 12, 0.05f);
        }
        
        // 等级6-7（专家/大师）
        if (level >= 6) {
            // 绿宝石 → 熟牛肉/熟羊肉等高级肉类
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COOKED_BEEF, 6 + level / 4, 12, 0.2f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COOKED_MUTTON, 6 + level / 4, 12, 0.2f);
            
            // 等级7+：金胡萝卜、附魔金苹果
            if (level >= 7) {
                VillagerTradeManager.addTrade(offers, currency, 8 + level / 4, Items.GOLDEN_CARROT, 4 + level / 5, 12, 0.2f);
                VillagerTradeManager.addTrade(offers, currency, 30 + level, Items.ENCHANTED_GOLDEN_APPLE, 1, 3, 0.2f);
            }
        }
    }
    
    /**
     * 制图师交易（基于Minecraft原版配置表）
     */
    private static void addCartographerTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 纸24 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PAPER, 24, currency, 1, 16, 0.05f);
            // 绿宝石7 → 空地图1
            VillagerTradeManager.addTrade(offers, currency, 7, Items.MAP, 1, 12, 0.05f);
        }
        
        // 等级2
        if (level >= 2 && level <= 2) {
            // 玻璃板11 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GLASS_PANE, 11, currency, 1, 12, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石13 → 海洋探险家地图1
            VillagerTradeManager.addTrade(offers, currency, 13, Items.FILLED_MAP, 1, 12, 0.2f);
            // 指南针1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COMPASS, 1, currency, 1, 12, 0.05f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 绿宝石14 → 林地探险家地图1
            VillagerTradeManager.addTrade(offers, currency, 14, Items.FILLED_MAP, 1, 12, 0.2f);
        }
        
        // 等级6（专家）
        if (level >= 6 && level <= 6) {
            // 绿宝石7 → 物品展示框1
            VillagerTradeManager.addTrade(offers, currency, 7, Items.ITEM_FRAME, 1, 12, 0.05f);
        }
        
        // 等级7（大师）
        if (level >= 7) {
            // 绿宝石8 → 旗帜图案（地球）1
            VillagerTradeManager.addTrade(offers, currency, 8, Items.GLOBE_BANNER_PATTERN, 1, 12, 0.05f);
        }
    }
    
    /**
     * 牧师交易（基于Minecraft原版配置表）
     */
    private static void addClericTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 腐肉32 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.ROTTEN_FLESH, 32, currency, 1, 16, 0.05f);
            // 绿宝石1 → 红石粉2
            VillagerTradeManager.addTrade(offers, currency, 1, Items.REDSTONE, 2, 12, 0.05f);
        }
        
        // 等级2
        if (level >= 2 && level <= 2) {
            // 金锭3 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GOLD_INGOT, 3, currency, 1, 12, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石1 → 青金石1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.LAPIS_LAZULI, 1, 12, 0.05f);
            // 兔子脚2 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.RABBIT_FOOT, 2, currency, 1, 12, 0.05f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 绿宝石4 → 荧石1
            VillagerTradeManager.addTrade(offers, currency, 4, Items.GLOWSTONE, 1, 12, 0.05f);
        }
        
        // 等级6（专家）
        if (level >= 6 && level <= 6) {
            // 鳞甲4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.TURTLE_SCUTE, 4, currency, 1, 12, 0.05f);
            // 玻璃瓶9 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GLASS_BOTTLE, 9, currency, 1, 12, 0.05f);
        }
        
        // 等级7-8（大师）
        if (level >= 7 && level <= 8) {
            // 绿宝石5 → 末影珍珠1
            VillagerTradeManager.addTrade(offers, currency, 5, Items.ENDER_PEARL, 1, 12, 0.05f);
            // 下界疣22 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.NETHER_WART, 22, currency, 1, 12, 0.05f);
        }
        
        // 等级9+（大师）
        if (level >= 9) {
            // 绿宝石3 → 附魔之瓶1
            VillagerTradeManager.addTrade(offers, currency, 3, Items.EXPERIENCE_BOTTLE, 1, 12, 0.05f);
        }
    }
    
    /**
     * 农民交易（基于截图配置）
     */
    private static void addFarmerTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2（新手）
        if (level >= 1 && level <= 2) {
            // 小麦20 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.WHEAT, 20, currency, 1, 16, 0.05f);
            // 马铃薯26 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.POTATO, 26, currency, 1, 16, 0.05f);
            // 胡萝卜22 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.CARROT, 22, currency, 1, 16, 0.05f);
            // 甜菜根15 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BEETROOT, 15, currency, 1, 16, 0.05f);
            // 绿宝石1 → 面包6
            VillagerTradeManager.addTrade(offers, currency, 1, Items.BREAD, 6, 16, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 南瓜6 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PUMPKIN, 6, currency, 1, 12, 0.05f);
            // 绿宝石1 → 南瓜派4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.PUMPKIN_PIE, 4, 12, 0.05f);
            // 绿宝石1 → 苹果4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.APPLE, 4, 16, 0.05f);
        }
        
        // 等级5-6（老手）
        if (level >= 5 && level <= 6) {
            // 绿宝石3 → 曲奇18
            VillagerTradeManager.addTrade(offers, currency, 3, Items.COOKIE, 18, 12, 0.05f);
            // 绿宝石4 → 西瓜1
            VillagerTradeManager.addTrade(offers, currency, 4, Items.MELON, 1, 12, 0.05f);
            // 绿宝石1 → 蛋糕1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.CAKE, 1, 12, 0.05f);
        }
        
        // 等级7（专家）- 药水交易
        if (level >= 7 && level <= 7) {
            // 绿宝石1 → 夜视药水(5秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
            // 绿宝石1 → 跳跃提升药水(8秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
            // 绿宝石1 → 虚弱药水(7秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
            // 绿宝石1 → 失明药水(6秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
            // 绿宝石1 → 中毒药水(14秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
            // 绿宝石1 → 饱和药水(0.35秒)
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POTION, 1, 12, 0.05f);
        }
        
        // 等级8-9+（大师）
        if (level >= 8) {
            // 绿宝石3 → 金胡萝卜3
            VillagerTradeManager.addTrade(offers, currency, 3, Items.GOLDEN_CARROT, 3, 12, 0.05f);
            // 绿宝石4 → 闪烁的西瓜片3
            VillagerTradeManager.addTrade(offers, currency, 4, Items.GLISTERING_MELON_SLICE, 3, 12, 0.05f);
        }
    }
    
    /**
     * 渔夫交易（基于Bilibili配置表）
     */
    private static void addFishermanTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 线20 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.STRING, 20, currency, 1, 16, 0.05f);
            // 煤炭10 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COAL, 10, currency, 1, 16, 0.05f);
        }
        
        // 等级2
        if (level >= 2 && level <= 2) {
            // 绿宝石1 → 生鳕鱼6
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COD, 6, 16, 0.05f);
            // 绿宝石1 → 生鲑鱼6
            VillagerTradeManager.addTrade(offers, currency, 1, Items.SALMON, 6, 16, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石3 → 鳕鱼桶1
            VillagerTradeManager.addTrade(offers, currency, 3, Items.COD_BUCKET, 1, 16, 0.05f);
            // 绿宝石1 → 生鱼15
            VillagerTradeManager.addTrade(offers, currency, 1, Items.COD, 15, 16, 0.05f);
            // 绿宝石1 → 生鲑鱼6
            VillagerTradeManager.addTrade(offers, currency, 1, Items.SALMON, 6, 16, 0.05f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 绿宝石2 → 营火1
            VillagerTradeManager.addTrade(offers, currency, 2, Items.CAMPFIRE, 1, 12, 0.05f);
            // 绿宝石1 → 生鲑鱼13
            VillagerTradeManager.addTrade(offers, currency, 1, Items.SALMON, 13, 16, 0.05f);
        }
        
        // 等级6（专家）
        if (level >= 6 && level <= 6) {
            // 绿宝石7-22 → 附魔钓鱼竿1
            int rodCost = 7 + (level - 6) * 3;
            VillagerTradeManager.addTrade(offers, currency, rodCost, getEnchantedFishingRod(1), 3, 0.2f);
            // 热带鱼6 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.TROPICAL_FISH, 6, currency, 1, 12, 0.05f);
        }
        
        // 等级7（大师）
        if (level >= 7) {
            // 河豚4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PUFFERFISH, 4, currency, 1, 12, 0.05f);
            // 5种鱼类任意1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COD, 1, currency, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, Items.SALMON, 1, currency, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, Items.TROPICAL_FISH, 1, currency, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, Items.PUFFERFISH, 1, currency, 1, 12, 0.05f);
        }
    }
    
    /**
     * 获取附魔钓鱼竿（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedFishingRod(int enchantLevel) {
        net.minecraft.world.item.ItemStack rod = new net.minecraft.world.item.ItemStack(Items.FISHING_ROD);
        // 1.21+ Enchantments API已变更，暂时返回普通钓鱼竿
        return rod;
    }
    
    /**
     * 制箭师交易（基于Bilibili配置表）
     */
    private static void addFletcherTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2（新手）
        if (level >= 1 && level <= 2) {
            // 木棍32 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.STICK, 32, currency, 1, 16, 0.05f);
            // 绿宝石1 → 箭16
            VillagerTradeManager.addTrade(offers, currency, 1, Items.ARROW, 16, 12, 0.05f);
            // 绿宝石1 → 燧石10
            VillagerTradeManager.addTrade(offers, currency, 1, Items.FLINT, 10, 12, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石2 → 弓1
            VillagerTradeManager.addTrade(offers, currency, 2, Items.BOW, 1, 12, 0.05f);
            // 绿宝石1 → 箭5
            VillagerTradeManager.addTrade(offers, currency, 1, Items.ARROW, 5, 12, 0.05f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 线14 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.STRING, 14, currency, 1, 16, 0.05f);
            // 绿宝石3 → 弓1
            VillagerTradeManager.addTrade(offers, currency, 3, Items.BOW, 1, 12, 0.05f);
        }
        
        // 等级6（专家）
        if (level >= 6 && level <= 6) {
            // 羽毛24 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.FEATHER, 24, currency, 1, 16, 0.05f);
            // 绿宝石7-21 → 附魔弓1
            int bowCost = 7 + (level - 6) * 2;
            VillagerTradeManager.addTrade(offers, currency, bowCost, getEnchantedBow(1), 3, 0.2f);
            // 绊线钩8 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.TRIPWIRE_HOOK, 8, currency, 1, 12, 0.05f);
            // 绿宝石8-22 → 附魔弩1
            int crossbowCost = 8 + (level - 6) * 2;
            VillagerTradeManager.addTrade(offers, currency, crossbowCost, getEnchantedCrossbow(1), 3, 0.2f);
        }
        
        // 等级7（大师）
        if (level >= 7) {
            // 绿宝石1 → 箭5
            VillagerTradeManager.addTrade(offers, currency, 1, Items.ARROW, 5, 12, 0.05f);
        }
    }
    
    /**
     * 获取附魔弓（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedBow(int enchantLevel) {
        net.minecraft.world.item.ItemStack bow = new net.minecraft.world.item.ItemStack(Items.BOW);
        // 1.21+ Enchantments API已变更，暂时返回普通弓
        return bow;
    }
    
    /**
     * 获取附魔弩（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedCrossbow(int enchantLevel) {
        net.minecraft.world.item.ItemStack crossbow = new net.minecraft.world.item.ItemStack(Items.CROSSBOW);
        // 1.21+ Enchantments API已变更，暂时返回普通弩
        return crossbow;
    }
    
    /**
     * 皮匠交易（基于Bilibili配置表）
     */
    private static void addLeatherworkerTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 皮革6 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.LEATHER, 6, currency, 1, 16, 0.05f);
            // 绿宝石3 → 皮革裤子1
            VillagerTradeManager.addTrade(offers, currency, 3, Items.LEATHER_LEGGINGS, 1, 12, 0.2f);
            // 绿宝石7 → 皮革外套1
            VillagerTradeManager.addTrade(offers, currency, 7, Items.LEATHER_CHESTPLATE, 1, 12, 0.2f);
        }
        
        // 等级2（学徒）
        if (level >= 2 && level <= 2) {
            // 燧石26 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.FLINT, 26, currency, 1, 16, 0.05f);
            // 绿宝石5 → 皮革靴子1
            VillagerTradeManager.addTrade(offers, currency, 5, Items.LEATHER_BOOTS, 1, 12, 0.2f);
            // 绿宝石4 → 皮革裤子1
            VillagerTradeManager.addTrade(offers, currency, 4, Items.LEATHER_LEGGINGS, 1, 12, 0.2f);
            // 兔子皮9 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.RABBIT_HIDE, 9, currency, 1, 12, 0.05f);
        }
        
        // 等级5（老手）
        if (level >= 5 && level <= 5) {
            // 绿宝石7 → 皮革外套1
            VillagerTradeManager.addTrade(offers, currency, 7, Items.LEATHER_CHESTPLATE, 1, 12, 0.2f);
            // 鳞甲4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.TURTLE_SCUTE, 4, currency, 1, 12, 0.05f);
        }
        
        // 等级6（专家）
        if (level >= 6 && level <= 6) {
            // 绿宝石6 → 皮革马铠1
            VillagerTradeManager.addTrade(offers, currency, 6, Items.LEATHER_HORSE_ARMOR, 1, 12, 0.2f);
            // 绿宝石6 → 鞍1
            VillagerTradeManager.addTrade(offers, currency, 6, Items.SADDLE, 1, 12, 0.2f);
        }
        
        // 等级7（大师）
        if (level >= 7) {
            // 绿宝石5 → 皮革帽子1
            VillagerTradeManager.addTrade(offers, currency, 5, Items.LEATHER_HELMET, 1, 12, 0.2f);
        }
    }
    
    /**
     * 图书管理员交易（基于Bilibili配置表）
     */
    private static void addLibrarianTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2（新手）
        if (level >= 1 && level <= 2) {
            // 纸24 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PAPER, 24, currency, 1, 16, 0.05f);
            // 绿宝石5-64 → 附魔书1
            int bookCost = 5 + level * 2;
            VillagerTradeManager.addTrade(offers, currency, bookCost, Items.ENCHANTED_BOOK, 1, 12, 0.2f);
            // 书1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BOOK, 1, currency, 1, 16, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石9 → 书架1
            VillagerTradeManager.addTrade(offers, currency, 9, Items.BOOKSHELF, 1, 12, 0.05f);
            // 书4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BOOK, 4, currency, 1, 16, 0.05f);
            // 绿宝石5-64 → 附魔书1
            int bookCost = 5 + level * 2;
            VillagerTradeManager.addTrade(offers, currency, bookCost, Items.ENCHANTED_BOOK, 1, 12, 0.2f);
        }
        
        // 等级5-6（老手）
        if (level >= 5 && level <= 6) {
            // 绿宝石1 → 灯笼1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.LANTERN, 1, 12, 0.05f);
            // 墨囊5 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.INK_SAC, 5, currency, 1, 12, 0.05f);
            // 绿宝石5-64 → 附魔书1
            int bookCost = 5 + level * 2;
            VillagerTradeManager.addTrade(offers, currency, bookCost, Items.ENCHANTED_BOOK, 1, 12, 0.2f);
        }
        
        // 等级7-8（专家）
        if (level >= 7 && level <= 8) {
            // 书1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BOOK, 1, currency, 1, 16, 0.05f);
            // 绿宝石1 → 玻璃4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.GLASS, 4, 12, 0.05f);
            // 书与笔1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.WRITABLE_BOOK, 1, currency, 1, 12, 0.05f);
            // 绿宝石5-64 → 附魔书1
            int bookCost = 5 + level * 2;
            VillagerTradeManager.addTrade(offers, currency, bookCost, Items.ENCHANTED_BOOK, 1, 12, 0.2f);
        }
        
        // 等级9（大师）
        if (level >= 9) {
            // 绿宝石5 → 时钟1
            VillagerTradeManager.addTrade(offers, currency, 5, Items.CLOCK, 1, 12, 0.05f);
            // 绿宝石4 → 指南针1
            VillagerTradeManager.addTrade(offers, currency, 4, Items.COMPASS, 1, 12, 0.05f);
        }
        
        // 等级10+（大师）
        if (level >= 10) {
            // 绿宝石20 → 命名牌1
            VillagerTradeManager.addTrade(offers, currency, 20, Items.NAME_TAG, 1, 2, 0.05f);
        }
    }
    
    /**
     * 石匠交易（基于Bilibili配置表）
     */
    private static void addMasonTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2（新手）
        if (level >= 1 && level <= 2) {
            // 黏土球10 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.CLAY_BALL, 10, currency, 1, 16, 0.05f);
            // 绿宝石1 → 红砖10
            VillagerTradeManager.addTrade(offers, currency, 1, Items.BRICK, 10, 16, 0.05f);
            // 石头20 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.STONE, 20, currency, 1, 16, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 绿宝石1 → 雕纹石砖4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.CHISELED_STONE_BRICKS, 4, 16, 0.05f);
            // 花岗岩16 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GRANITE, 16, currency, 1, 16, 0.05f);
            // 闪长岩16 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.DIORITE, 16, currency, 1, 16, 0.05f);
            // 安山岩16 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.ANDESITE, 16, currency, 1, 16, 0.05f);
        }
        
        // 等级5-6（老手）
        if (level >= 5 && level <= 6) {
            // 绿宝石1 → 苔纹石砖4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.MOSSY_STONE_BRICKS, 4, 16, 0.05f);
            // 绿宝石1 → 裂纹石砖4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.CRACKED_STONE_BRICKS, 4, 16, 0.05f);
            // 绿宝石1 → 磨制花岗岩4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POLISHED_GRANITE, 4, 16, 0.05f);
            // 绿宝石1 → 磨制闪长岩4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POLISHED_DIORITE, 4, 16, 0.05f);
            // 绿宝石1 → 磨制安山岩4
            VillagerTradeManager.addTrade(offers, currency, 1, Items.POLISHED_ANDESITE, 4, 16, 0.05f);
            // 下界石英12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.QUARTZ, 12, currency, 1, 12, 0.05f);
        }
        
        // 等级7+（专家/大师）
        if (level >= 7) {
            // 绿宝石1 → 各种陶瓦/陶砖
            VillagerTradeManager.addTrade(offers, currency, 1, Items.WHITE_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.ORANGE_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.MAGENTA_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.LIGHT_BLUE_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.YELLOW_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.LIME_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.PINK_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.GRAY_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.LIGHT_GRAY_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.CYAN_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.PURPLE_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.BLUE_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.BROWN_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.GREEN_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.RED_TERRACOTTA, 1, 12, 0.05f);
            VillagerTradeManager.addTrade(offers, currency, 1, Items.BLACK_TERRACOTTA, 1, 12, 0.05f);
            // 大师级：石英块、石英砖等
            if (level >= 10) {
                VillagerTradeManager.addTrade(offers, currency, 1, Items.QUARTZ_BLOCK, 1, 12, 0.05f);
                VillagerTradeManager.addTrade(offers, currency, 1, Items.QUARTZ_BRICKS, 1, 12, 0.05f);
            }
        }
    }
    
    /**
     * 牧羊人交易（基于Bilibili配置表）
     */
    private static void addShepherdTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1-2（新手）
        if (level >= 1 && level <= 2) {
            // 白色羊毛18 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.WHITE_WOOL, 18, currency, 1, 16, 0.05f);
            // 棕色羊毛18 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BROWN_WOOL, 18, currency, 1, 16, 0.05f);
            // 黑色羊毛18 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BLACK_WOOL, 18, currency, 1, 16, 0.05f);
            // 灰色羊毛18 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GRAY_WOOL, 18, currency, 1, 16, 0.05f);
            // 绿宝石2 → 剪刀1
            VillagerTradeManager.addTrade(offers, currency, 2, Items.SHEARS, 1, 12, 0.05f);
        }
        
        // 等级3-4（学徒）
        if (level >= 3 && level <= 4) {
            // 黑色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BLACK_DYE, 12, currency, 1, 16, 0.05f);
            // 灰色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GRAY_DYE, 12, currency, 1, 16, 0.05f);
            // 黄色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.YELLOW_DYE, 12, currency, 1, 16, 0.05f);
            // 淡蓝色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.LIGHT_BLUE_DYE, 12, currency, 1, 16, 0.05f);
            // 白色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.WHITE_DYE, 12, currency, 1, 16, 0.05f);
            // 绿宝石1 → 16种羊毛之一
            VillagerTradeManager.addTrade(offers, currency, 1, Items.WHITE_WOOL, 1, 16, 0.05f);
        }
        
        // 等级5-6（老手）
        if (level >= 5 && level <= 6) {
            // 红色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.RED_DYE, 12, currency, 1, 16, 0.05f);
            // 淡灰色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.LIGHT_GRAY_DYE, 12, currency, 1, 16, 0.05f);
            // 粉红色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PINK_DYE, 12, currency, 1, 16, 0.05f);
            // 黄色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.YELLOW_DYE, 12, currency, 1, 16, 0.05f);
            // 橙色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.ORANGE_DYE, 12, currency, 1, 16, 0.05f);
            // 绿宝石3 → 16种床之一
            VillagerTradeManager.addTrade(offers, currency, 3, Items.WHITE_BED, 1, 12, 0.05f);
        }
        
        // 等级7-8（专家）
        if (level >= 7 && level <= 8) {
            // 绿色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.GREEN_DYE, 12, currency, 1, 16, 0.05f);
            // 棕色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BROWN_DYE, 12, currency, 1, 16, 0.05f);
            // 蓝色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.BLUE_DYE, 12, currency, 1, 16, 0.05f);
            // 紫色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.PURPLE_DYE, 12, currency, 1, 16, 0.05f);
            // 青色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.CYAN_DYE, 12, currency, 1, 16, 0.05f);
            // 品红色染料12 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.MAGENTA_DYE, 12, currency, 1, 16, 0.05f);
            // 绿宝石3 → 16种旗帜之一
            VillagerTradeManager.addTrade(offers, currency, 3, Items.WHITE_BANNER, 1, 12, 0.05f);
        }
        
        // 等级9（大师）
        if (level >= 9) {
            // 绿宝石2 → 画3
            VillagerTradeManager.addTrade(offers, currency, 2, Items.PAINTING, 3, 12, 0.05f);
        }
    }
    
    /**
     * 工具匠交易（基于Bilibili配置表）
     */
    private static void addToolsmithTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 煤炭15 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COAL, 15, currency, 1, 16, 0.05f);
            // 绿宝石1 → 石斧1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.STONE_AXE, 1, 12, 0.2f);
            // 绿宝石1 → 石锹1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.STONE_SHOVEL, 1, 12, 0.2f);
            // 绿宝石1 → 石镐1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.STONE_PICKAXE, 1, 12, 0.2f);
            // 绿宝石1 → 石锄1
            VillagerTradeManager.addTrade(offers, currency, 1, Items.STONE_HOE, 1, 12, 0.2f);
        }
        
        // 等级2（学徒）
        if (level >= 2 && level <= 2) {
            // 铁锭4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.IRON_INGOT, 4, currency, 1, 12, 0.05f);
            // 绿宝石36 → 钟1
            VillagerTradeManager.addTrade(offers, currency, 36, Items.BELL, 1, 12, 0.05f);
            // 熔岩桶30 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.LAVA_BUCKET, 30, currency, 1, 12, 0.05f);
        }
        
        // 等级3-4（老手）
        if (level >= 3 && level <= 4) {
            // 绿宝石6-20 → 附魔铁斧1
            int axeCost = 6 + (level - 3) * 2;
            VillagerTradeManager.addTrade(offers, currency, axeCost, getEnchantedIronAxe(1), 3, 0.2f);
            // 绿宝石7-21 → 附魔铁锹1
            int shovelCost = 7 + (level - 3) * 2;
            VillagerTradeManager.addTrade(offers, currency, shovelCost, getEnchantedIronShovel(1), 3, 0.2f);
            // 绿宝石8-22 → 附魔铁镐1
            int pickaxeCost = 8 + (level - 3) * 2;
            VillagerTradeManager.addTrade(offers, currency, pickaxeCost, getEnchantedIronPickaxe(1), 3, 0.2f);
            // 绿宝石4 → 钻石锄1
            VillagerTradeManager.addTrade(offers, currency, 4, Items.DIAMOND_HOE, 1, 3, 0.2f);
            // 钻石1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.DIAMOND, 1, currency, 1, 12, 0.05f);
        }
        
        // 等级5-6（专家）
        if (level >= 5 && level <= 6) {
            // 绿宝石17-31 → 附魔钻石斧1
            int dAxeCost = 17 + (level - 5) * 3;
            VillagerTradeManager.addTrade(offers, currency, dAxeCost, getEnchantedDiamondAxe(1), 3, 0.2f);
            // 绿宝石10-24 → 附魔钻石锹1
            int dShovelCost = 10 + (level - 5) * 3;
            VillagerTradeManager.addTrade(offers, currency, dShovelCost, getEnchantedDiamondShovel(1), 3, 0.2f);
        }
        
        // 等级7（大师）
        if (level >= 7) {
            // 绿宝石18-32 → 附魔钻石镐1
            int dPickaxeCost = 18 + (level - 7) * 2;
            VillagerTradeManager.addTrade(offers, currency, dPickaxeCost, getEnchantedDiamondPickaxe(1), 2, 0.2f);
        }
    }
    
    /**
     * 武器匠交易（基于Bilibili配置表）
     */
    private static void addWeaponsmithTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 等级1（新手）
        if (level >= 1 && level <= 1) {
            // 煤炭15 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.COAL, 15, currency, 1, 16, 0.05f);
            // 绿宝石3 → 铁斧1
            VillagerTradeManager.addTrade(offers, currency, 3, Items.IRON_AXE, 1, 12, 0.2f);
            // 绿宝石7-21 → 附魔铁剑1
            int swordCost = 7 + (level - 1) * 2;
            VillagerTradeManager.addTrade(offers, currency, swordCost, getEnchantedIronSword(1), 3, 0.2f);
        }
        
        // 等级2（学徒）
        if (level >= 2 && level <= 2) {
            // 铁锭4 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.IRON_INGOT, 4, currency, 1, 12, 0.05f);
            // 绿宝石36 → 钟1
            VillagerTradeManager.addTrade(offers, currency, 36, Items.BELL, 1, 12, 0.05f);
            // 熔岩桶24 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.LAVA_BUCKET, 24, currency, 1, 12, 0.05f);
        }
        
        // 等级3（老手）
        if (level >= 3 && level <= 3) {
            // 钻石1 → 绿宝石1
            VillagerTradeManager.addTrade(offers, Items.DIAMOND, 1, currency, 1, 12, 0.05f);
        }
        
        // 等级4-5（专家）
        if (level >= 4 && level <= 5) {
            // 绿宝石17-31 → 附魔钻石斧1
            int dAxeCost = 17 + (level - 4) * 3;
            VillagerTradeManager.addTrade(offers, currency, dAxeCost, getEnchantedDiamondAxe(1), 3, 0.2f);
        }
        
        // 等级6（大师）
        if (level >= 6) {
            // 绿宝石13-27 → 附魔钻石剑1
            int dSwordCost = 13 + (level - 6) * 2;
            VillagerTradeManager.addTrade(offers, currency, dSwordCost, getEnchantedDiamondSword(1), 3, 0.2f);
        }
    }
    
    /**
     * 通用交易（无职业或未知职业）
     */
    private static void addGenericTrades(MerchantOffers offers, int level) {
        Item currency = VillagerTradeManager.getCurrencyItem();
        
        // 基础材料
        if (level >= 1) {
            VillagerTradeManager.addTrade(offers, currency, 
                VillagerTradeManager.calculatePrice(3 + level / 6, level), 
                Items.IRON_INGOT, 2 + level / 10, 0.05f);
        }
        
        // 等级10+：钻石
        if (level >= 10) {
            VillagerTradeManager.addTrade(offers, currency, 
                VillagerTradeManager.calculatePrice(10 + level / 3, level), 
                Items.DIAMOND, 1, 0.05f);
        }
    }
    
    // ==================== 辅助方法已在前文定义 ====================
    
    /**
     * 获取附魔铁斧（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedIronAxe(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.IRON_AXE);
    }
    
    /**
     * 获取附魔铁锹（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedIronShovel(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.IRON_SHOVEL);
    }
    
    /**
     * 获取附魔铁镐（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedIronPickaxe(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.IRON_PICKAXE);
    }
    
    /**
     * 获取附魔铁剑（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedIronSword(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.IRON_SWORD);
    }
    
    /**
     * 获取附魔钻石斧（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedDiamondAxe(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.DIAMOND_AXE);
    }
    
    /**
     * 获取附魔钻石锹（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedDiamondShovel(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.DIAMOND_SHOVEL);
    }
    
    /**
     * 获取附魔钻石镐（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedDiamondPickaxe(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.DIAMOND_PICKAXE);
    }
    
    /**
     * 获取附魔钻石剑（简化版本）
     */
    private static net.minecraft.world.item.ItemStack getEnchantedDiamondSword(int enchantLevel) {
        return new net.minecraft.world.item.ItemStack(Items.DIAMOND_SWORD);
    }
}
