package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.chaos.ChaosRarity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 珍贵物品品质事件处理器 - 为绿宝石、钻石等珍贵物品添加品质系统
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class PreciousItemQualityHandler {
    
    // 定义珍贵物品列表及其基础权重调整
    private static final Map<String, Double> PRECIOUS_ITEMS = new HashMap<>();
    private static final Random RANDOM = new Random();
    
    // NBT键名
    private static final String QUALITY_KEY = "PreciousItemQuality";
    private static final String QUALITY_LEVEL_KEY = "PreciousItemQualityLevel";
    
    static {
        // 注册珍贵物品 (物品描述ID -> 品质权重调整)
        // 权重调整 > 1.0 提高高品质概率, < 1.0 降低
        PRECIOUS_ITEMS.put("item.minecraft.emerald", 1.5);      // 绿宝石 - 更容易出高品质
        PRECIOUS_ITEMS.put("item.minecraft.diamond", 1.3);      // 钻石
        PRECIOUS_ITEMS.put("item.minecraft.netherite_ingot", 1.8); // 下界合金锭 - 极高高品质概率
        PRECIOUS_ITEMS.put("item.minecraft.ender_pearl", 1.2);  // 末影珍珠
        PRECIOUS_ITEMS.put("item.minecraft.blaze_rod", 1.1);    // 烈焰棒
        PRECIOUS_ITEMS.put("item.minecraft.ghast_tear", 1.4);   // 恶魂之泪
        PRECIOUS_ITEMS.put("item.minecraft.prismarine_shard", 1.0); // 海晶碎片
        PRECIOUS_ITEMS.put("item.minecraft.nautilus_shell", 1.6); // 鹦鹉螺壳
        PRECIOUS_ITEMS.put("item.minecraft.heart_of_the_sea", 2.0); // 海洋之心 - 必出高品质
        PRECIOUS_ITEMS.put("item.minecraft.totem_of_undying", 1.7); // 不死图腾
        PRECIOUS_ITEMS.put("item.minecraft.dragon_breath", 1.5); // 龙息
        PRECIOUS_ITEMS.put("item.minecraft.shulker_shell", 1.3); // 潜影壳
        PRECIOUS_ITEMS.put("item.minecraft.wither_skeleton_skull", 1.9); // 凋灵骷髅头颅
    }
    
    /**
     * 物品拾取事件 - 为珍贵物品分配品质
     */
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        ItemStack item = event.getItemEntity().getItem();
        
        // 检查是否为珍贵物品
        if (!isPreciousItem(item)) {
            return;
        }
        
        // 检查是否已经有品质
        if (hasQuality(item)) {
            return;
        }
        
        // 分配品质
        assignQuality(item);
    }
    
    /**
     * 检查是否为珍贵物品
     */
    private static boolean isPreciousItem(ItemStack item) {
        if (item.isEmpty()) {
            return false;
        }
        
        String itemId = item.getItem().getDescriptionId();
        return PRECIOUS_ITEMS.containsKey(itemId);
    }
    
    /**
     * 检查物品是否已有品质
     */
    private static boolean hasQuality(ItemStack item) {
        var customData = item.get(DataComponents.CUSTOM_DATA);
        return customData != null && customData.copyTag().contains(QUALITY_KEY);
    }
    
    /**
     * 为物品分配品质
     */
    private static void assignQuality(ItemStack item) {
        String itemId = item.getItem().getDescriptionId();
        double weightAdjustment = PRECIOUS_ITEMS.getOrDefault(itemId, 1.0);
        
        // 根据权重调整生成品质
        ChaosRarity quality = generateQuality(weightAdjustment);
        
        // 保存品质到NBT
        saveQualityToItem(item, quality);
        
        // 更新物品显示名称
        updateItemName(item, quality);
        
        EndshopJob.LOGGER.debug("[珍贵物品品质] {} 获得了 {} 品质", 
            item.getHoverName().getString(),
            quality.getDisplayName());
    }
    
    /**
     * 生成品质
     */
    private static ChaosRarity generateQuality(double weightAdjustment) {
        double roll = RANDOM.nextDouble();
        
        // 应用权重调整
        // 调整 Legendary 的阈值
        double legendaryThreshold = 0.05 * weightAdjustment;
        double rareThreshold = legendaryThreshold + (0.15 * weightAdjustment);
        double uncommonThreshold = rareThreshold + (0.30 * weightAdjustment);
        
        if (roll < Math.min(legendaryThreshold, 0.30)) {
            return ChaosRarity.LEGENDARY;
        } else if (roll < Math.min(rareThreshold, 0.60)) {
            return ChaosRarity.RARE;
        } else if (roll < Math.min(uncommonThreshold, 0.90)) {
            return ChaosRarity.UNCOMMON;
        } else {
            return ChaosRarity.COMMON;
        }
    }
    
    /**
     * 保存品质到物品NBT
     */
    private static void saveQualityToItem(ItemStack item, ChaosRarity quality) {
        var existingData = item.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = existingData != null ? existingData.copyTag() : new CompoundTag();
        
        tag.putString(QUALITY_KEY, quality.name());
        tag.putInt(QUALITY_LEVEL_KEY, quality.getLevel());
        
        item.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    /**
     * 更新物品显示名称(添加品质颜色)
     */
    private static void updateItemName(ItemStack item, ChaosRarity quality) {
        String baseName = item.getHoverName().getString();
        
        // 移除已有的颜色代码
        String cleanName = baseName.replaceAll("§[0-9a-fk-or]", "");
        
        // 根据品质添加颜色前缀
        String colorCode = switch (quality) {
            case COMMON -> "§7";      // 灰色
            case UNCOMMON -> "§a";    // 绿色
            case RARE -> "§9";        // 蓝色
            case LEGENDARY -> "§6";   // 金色
        };
        
        // 设置新的显示名称
        item.set(DataComponents.CUSTOM_NAME, 
            net.minecraft.network.chat.Component.literal(colorCode + "【" + quality.getDisplayName() + "】" + cleanName));
    }
    
    /**
     * 获取物品的品质
     */
    public static ChaosRarity getQuality(ItemStack item) {
        if (item.isEmpty()) {
            return null;
        }
        
        var customData = item.get(DataComponents.CUSTOM_DATA);
        if (customData == null || !customData.copyTag().contains(QUALITY_KEY)) {
            return null;
        }
        
        String qualityName = customData.copyTag().getString(QUALITY_KEY);
        try {
            return ChaosRarity.valueOf(qualityName);
        } catch (IllegalArgumentException e) {
            return ChaosRarity.COMMON;
        }
    }
    
    /**
     * 获取物品的品质等级
     */
    public static int getQualityLevel(ItemStack item) {
        ChaosRarity quality = getQuality(item);
        return quality != null ? quality.getLevel() : 1;
    }
}
