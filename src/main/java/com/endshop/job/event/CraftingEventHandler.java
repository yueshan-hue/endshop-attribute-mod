package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.chaos.ChaosItemGenerator;
import com.endshop.job.affix.chaos.ChaosRarity;
import com.endshop.job.item.weapon.WeaponRegistry;
import com.endshop.job.talent.extended.ForgingTalentHandler;
import com.endshop.job.talent.extended.PlayerTalentData;
import com.endshop.job.talent.extended.TalentAttachments;
import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.PotionBrewEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 装备合成事件处理器 - 为玩家合成的装备添加混沌词缀
 * 
 * 简化实现：为所有合成的装备添加混沌词缀，不考虑材料品质
 * 这样可以确保装备至少有更好的属性
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class CraftingEventHandler {
    
    private static final Random RANDOM = new Random();
    
    // 可以添加词缀的物品类型（来自 WeaponRegistry 的可合成工具）
    private static final List<String> CRAFTABLE_ITEM_IDS = WeaponRegistry.getCraftableWeaponIds().stream()
        .map(id -> "item.endshopattribute." + id)
        .toList();
    
    /**
     * 玩家合成物品事件
     */
    @SubscribeEvent
    public static void onPlayerCraft(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        ItemStack craftedItem = event.getCrafting();
        
        if (craftedItem.isEmpty()) {
            return;
        }
        
        // 检查是否为可添加词缀的物品
        if (!isCraftableItem(craftedItem)) {
            return;
        }
        
        // 检查物品是否已经有混沌词缀
        if (hasChaosAffixes(craftedItem)) {
            return;
        }
        
        // 简化：直接为物品添加混沌词缀，不考虑材料品质
        addChaosAffixesToItem(craftedItem, player);
    }
    
    /**
     * 为物品添加混沌词缀
     */
    private static void addChaosAffixesToItem(ItemStack item, Player player) {
        int itemLevel = 10;  // 简化：固定等级
        
        EndshopJob.LOGGER.info("[混沌词缀] 开始为合成物品添加词缀: {}", item.getItem().getDescriptionId());
        
        // 使用混沌生成器添加词缀
        ChaosItemGenerator generator = ChaosItemGenerator.getInstance();
        ItemStack chaosItem = generator.upgradeToChaos(item.copy(), itemLevel, RANDOM);
        
        if (!chaosItem.isEmpty()) {
            // 复制所有组件到原物品
            item.applyComponents(chaosItem.getComponents());
            
            // 更新物品名称颜色（随机稀有度）
            ChaosRarity rarity = getRandomRarity();
            updateItemNameColor(item, rarity);
            
            EndshopJob.LOGGER.info("[混沌词缀] 成功为合成物品添加词缀，稀有度: {}", rarity.name());
            
            // 通知玩家
            String rarityName = switch (rarity) {
                case COMMON -> "§7普通";
                case UNCOMMON -> "§a不凡";
                case RARE -> "§9稀有";
                case LEGENDARY -> "§6传说";
            };
            
            player.displayClientMessage(
                Component.literal("§a✨ 合成成功！获得 " + rarityName + " §a品质的装备！"),
                true
            );
        } else {
            EndshopJob.LOGGER.error("[混沌词缀] 为合成物品添加词缀失败！");
        }
    }
    
    /**
     * 获取随机稀有度
     */
    private static ChaosRarity getRandomRarity() {
        double roll = RANDOM.nextDouble();
        
        if (roll < 0.05) {
            return ChaosRarity.LEGENDARY;  // 5% 传说
        } else if (roll < 0.20) {
            return ChaosRarity.RARE;       // 15% 稀有
        } else if (roll < 0.50) {
            return ChaosRarity.UNCOMMON;   // 30% 不凡
        } else {
            return ChaosRarity.COMMON;     // 50% 普通
        }
    }
    
    /**
     * 检查物品是否为可合成的类型
     */
    private static boolean isCraftableItem(ItemStack item) {
        String itemId = item.getItem().getDescriptionId();
        return CRAFTABLE_ITEM_IDS.contains(itemId);
    }
    
    /**
     * 检查物品是否已有混沌词缀
     */
    private static boolean hasChaosAffixes(ItemStack item) {
        var customData = item.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }
        return customData.copyTag().contains("ChaosAffixData");
    }
    
    /**
     * 更新物品名称颜色
     */
    private static void updateItemNameColor(ItemStack item, ChaosRarity rarity) {
        String colorCode = switch (rarity) {
            case COMMON -> "§7";
            case UNCOMMON -> "§a";
            case RARE -> "§9";
            case LEGENDARY -> "§6";
        };
        
        String currentName = item.getHoverName().getString();
        String cleanName = currentName.replaceAll("§[0-9a-fk-or]", "");
        
        item.set(DataComponents.CUSTOM_NAME, 
            Component.literal(colorCode + cleanName));
    }
}
