package com.endshop.job.item.chaos;

import com.endshop.job.affix.chaos.ChaosAffix;
import com.endshop.job.affix.chaos.ChaosItemGenerator;
import com.endshop.job.affix.chaos.ChaosModifier;
import com.endshop.job.affix.chaos.ChaosRarity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Random;

/**
 * 混沌强化器 - 用于提升装备品质和词缀等级
 */
public class ChaosEnhancerItem extends Item {
    
    private static final Random RANDOM = new Random();
    
    public enum EnhanceType {
        RARITY_UPGRADE("品质升级", "§6提升装备稀有度"),
        AFFIX_UPGRADE("词缀强化", "§a提升词缀等级"),
        REFORGE("装备重铸", "§9随机更换词缀");
        
        public final String name;
        public final String description;
        
        EnhanceType(String name, String description) {
            this.name = name;
            this.description = description;
        }
    }
    
    private final EnhanceType type;
    
    public ChaosEnhancerItem(Properties properties, EnhanceType type) {
        super(properties.stacksTo(1));
        this.type = type;
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack enhancer = player.getItemInHand(hand);
        ItemStack targetItem = player.getMainHandItem() == enhancer ? 
            player.getOffhandItem() : player.getMainHandItem();
        
        if (targetItem.isEmpty()) {
            player.displayClientMessage(Component.literal("§c请在副手持有要强化的装备！"), true);
            return InteractionResultHolder.pass(enhancer);
        }
        
        // 检查是否为混沌物品
        if (!ChaosModifier.hasChaosData(targetItem)) {
            player.displayClientMessage(Component.literal("§c该装备没有混沌词缀！"), true);
            return InteractionResultHolder.pass(enhancer);
        }
        
        boolean success = false;
        
        switch (type) {
            case RARITY_UPGRADE -> success = upgradeRarity(targetItem, player);
            case AFFIX_UPGRADE -> success = upgradeAffixes(targetItem, player);
            case REFORGE -> success = reforgeAffixes(targetItem, player);
        }
        
        if (success) {
            // 消耗强化器
            enhancer.shrink(1);
            return InteractionResultHolder.success(enhancer);
        } else {
            return InteractionResultHolder.fail(enhancer);
        }
    }
    
    /**
     * 提升装备稀有度
     */
    private boolean upgradeRarity(ItemStack item, Player player) {
        ChaosRarity currentRarity = ChaosModifier.getRarity(item);
        
        if (currentRarity == ChaosRarity.LEGENDARY) {
            player.displayClientMessage(Component.literal("§c装备已达到最高稀有度！"), true);
            return false;
        }
        
        ChaosRarity nextRarity = getNextRarity(currentRarity);
        
        // 成功率：普通→不凡 80%，不凡→稀有 60%，稀有→传说 40%
        double successRate = switch (currentRarity) {
            case COMMON -> 0.8;
            case UNCOMMON -> 0.6;
            case RARE -> 0.4;
            default -> 0.0;
        };
        
        if (RANDOM.nextDouble() < successRate) {
            // 成功升级
            int itemLevel = ChaosModifier.getItemLevel(item) + 5;
            List<ChaosAffix> oldAffixes = ChaosModifier.getAffixes(item);
            
            // 生成新的词缀（数量增加）
            ChaosItemGenerator generator = ChaosItemGenerator.getInstance();
            ItemStack newItem = generator.generateChaosItem(nextRarity, itemLevel, RANDOM);
            
            if (!newItem.isEmpty()) {
                item.applyComponents(newItem.getComponents());
                
                String rarityName = nextRarity.getDisplayName();
                player.displayClientMessage(
                    Component.literal("§a✨ 强化成功！装备升级为 §f" + rarityName + " §a品质！"),
                    true
                );
                return true;
            }
        } else {
            player.displayClientMessage(
                Component.literal("§c强化失败！装备稀有度未改变"),
                true
            );
        }
        
        return false;
    }
    
    /**
     * 提升词缀等级
     */
    private boolean upgradeAffixes(ItemStack item, Player player) {
        List<ChaosAffix> affixes = ChaosModifier.getAffixes(item);
        
        if (affixes.isEmpty()) {
            player.displayClientMessage(Component.literal("§c该装备没有可强化的词缀！"), true);
            return false;
        }
        
        // 随机选择一个词缀进行升级
        ChaosAffix selectedAffix = affixes.get(RANDOM.nextInt(affixes.size()));
        
        if (selectedAffix.getTier() >= 5) {
            player.displayClientMessage(Component.literal("§c该词缀已达到最高等级！"), true);
            return false;
        }
        
        // 成功率：70%
        if (RANDOM.nextDouble() < 0.7) {
            // 提升等级
            selectedAffix.upgradeTier();
            
            // 重新保存数据
            ChaosRarity rarity = ChaosModifier.getRarity(item);
            int itemLevel = ChaosModifier.getItemLevel(item);
            ChaosModifier.saveToCustomData(item, rarity, affixes, itemLevel);
            
            player.displayClientMessage(
                Component.literal("§a✨ 词缀强化成功！" + selectedAffix.getDisplayName()),
                true
            );
            return true;
        } else {
            player.displayClientMessage(
                Component.literal("§c词缀强化失败！"),
                true
            );
        }
        
        return false;
    }
    
    /**
     * 重铸词缀
     */
    private boolean reforgeAffixes(ItemStack item, Player player) {
        ChaosRarity rarity = ChaosModifier.getRarity(item);
        int itemLevel = ChaosModifier.getItemLevel(item);
        
        // 生成新的词缀
        ChaosItemGenerator generator = ChaosItemGenerator.getInstance();
        ItemStack newItem = generator.generateChaosItem(rarity, itemLevel, RANDOM);
        
        if (!newItem.isEmpty()) {
            item.applyComponents(newItem.getComponents());
            
            player.displayClientMessage(
                Component.literal("§a✨ 重铸成功！获得新的词缀组合"),
                true
            );
            return true;
        }
        
        return false;
    }
    
    /**
     * 获取下一个稀有度
     */
    private ChaosRarity getNextRarity(ChaosRarity current) {
        return switch (current) {
            case COMMON -> ChaosRarity.UNCOMMON;
            case UNCOMMON -> ChaosRarity.RARE;
            case RARE -> ChaosRarity.LEGENDARY;
            case LEGENDARY -> ChaosRarity.LEGENDARY;
        };
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(type.description));
        
        switch (type) {
            case RARITY_UPGRADE -> {
                tooltip.add(Component.literal("§7成功率:"));
                tooltip.add(Component.literal("  §8普通→不凡: §a80%"));
                tooltip.add(Component.literal("  §8不凡→稀有: §e60%"));
                tooltip.add(Component.literal("  §8稀有→传说: §c40%"));
            }
            case AFFIX_UPGRADE -> {
                tooltip.add(Component.literal("§7成功率: §a70%"));
                tooltip.add(Component.literal("§8随机提升一个词缀的等级"));
            }
            case REFORGE -> {
                tooltip.add(Component.literal("§7成功率: §a100%"));
                tooltip.add(Component.literal("§8保留稀有度，随机更换词缀"));
            }
        }
        
        tooltip.add(Component.literal("§8使用方法:"));
        tooltip.add(Component.literal("§8主手持强化器，副手持装备"));
        tooltip.add(Component.literal("§8右键使用"));
    }
}
