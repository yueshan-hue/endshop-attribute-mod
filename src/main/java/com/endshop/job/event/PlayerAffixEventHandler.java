package com.endshop.job.event;

import com.endshop.job.combat.enemy.PlayerAffixData;
import com.endshop.job.item.AffixEssenceItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家词缀装备事件处理
 */
@EventBusSubscriber(modid = "endshopattribute")
public class PlayerAffixEventHandler {
    
    // 存储当前应用的属性修改器，用于后续移除
    private static final Map<String, Map<String, UUID>> PLAYER_ATTRIBUTE_MODIFIERS = new HashMap<>();
    
    /**
     * 右键点击物品时装备词缀
     */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack itemStack = player.getMainHandItem();
        
        // 调试日志：记录所有右键物品事件
        com.endshop.job.EndshopJob.LOGGER.debug("[右键物品] 玩家 {} 右键了物品: {}", 
            player.getName().getString(), itemStack.getItem().toString());
        
        if (itemStack.getItem() instanceof AffixEssenceItem affixEssence) {
            String affixName = affixEssence.getAffixName();
            int tierLevel = affixEssence.getTier().getLevel();
            
            com.endshop.job.EndshopJob.LOGGER.debug("[右键物品] 检测到词缀精华: {}, 取消事件", affixName);
            
            // 检查是否按下Shift键（卸下词缀）
            if (player.isShiftKeyDown()) {
                // 卸下当前装备的词缀
                PlayerAffixData.unequipAffix(player, affixName);
                
                Component message = Component.literal("§6§l已卸下词缀: §e" + 
                    getAffixDisplayName(affixName));
                player.sendSystemMessage(message);
                
                // 播放音效
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 0.8f);
                
                event.setCanceled(true);
                return;
            }
            
            // 装备词缀
            PlayerAffixData.equipAffix(player, affixName, tierLevel);
            
            // 发送成功消息
            Component message = Component.literal("§6§l已装备词缀精华: §e" + 
                getAffixDisplayName(affixName) + " §7(等级: " + tierLevel + ")");
            player.sendSystemMessage(message);
            
            // 播放音效
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.2f);
            
            // 消耗物品（如果不是创造模式）
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            
            event.setCanceled(true);
        }
    }
    
    /**
     * 玩家Tick事件 - 应用词缀效果
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务器端处理
        if (player.level().isClientSide) return;
        
        Map<String, Integer> equippedAffixes = PlayerAffixData.getEquippedAffixes(player);
        
        // 清除旧的属性修改器
        clearOldModifiers(player);
        
        // 应用所有装备的词缀效果
        for (Map.Entry<String, Integer> entry : equippedAffixes.entrySet()) {
            applyAffixEffect(player, entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * 应用词缀效果
     */
    private static void applyAffixEffect(Player player, String affixName, int level) {
        float multiplier = 1.0f + (level * 0.1f); // 每级增加10%效果
        
        switch (affixName.toUpperCase()) {
            case "BERSERKER":
                // 狂暴：+30%攻击力（基础），每级额外+10%
                addAttributeModifier(player, Attributes.ATTACK_DAMAGE, 
                    "berserker_" + level, 0.3f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "SWIFT":
                // 迅捷：+35%移动速度（基础），每级额外+10%
                addAttributeModifier(player, Attributes.MOVEMENT_SPEED, 
                    "swift_" + level, 0.35f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "TANK":
                // 坦克：+40%最大生命值（基础），每级额外+10%
                addAttributeModifier(player, Attributes.MAX_HEALTH, 
                    "tank_" + level, 0.4f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
            
            case "PRECISION":
                // 精准：+20%攻击速度（基础），每级额外+10%
                addAttributeModifier(player, Attributes.ATTACK_SPEED, 
                    "precision_" + level, 0.2f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "VAMPIRE":
                // 吸血：在攻击事件中处理（需要监听AttackEntityEvent）
                // 暂时用生命恢复代替
                addAttributeModifier(player, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS,
                    "vampire_" + level, 0.15f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "DEVASTATOR":
                // 毁灭者：+50%攻击力，-20%攻击速度
                addAttributeModifier(player, Attributes.ATTACK_DAMAGE, 
                    "devastator_damage_" + level, 0.5f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                addAttributeModifier(player, Attributes.ATTACK_SPEED, 
                    "devastator_speed_" + level, -0.2f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "REGENERATION":
                // 再生：+25%生命恢复（通过效果实现）
                if (player.tickCount % 40 == 0) { // 每2秒恢复一次
                    float healAmount = 1.0f + (level * 0.5f);
                    player.heal(healAmount);
                }
                break;
                
            case "PHANTOM":
                // 幻影：+30%闪避率（通过降低被击中概率实现）
                // 这里简化为增加移动速度和护甲
                addAttributeModifier(player, Attributes.MOVEMENT_SPEED, 
                    "phantom_speed_" + level, 0.15f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                addAttributeModifier(player, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,
                    "phantom_armor_" + level, 2.0f * multiplier, AttributeModifier.Operation.ADD_VALUE);
                break;
                
            case "UNDEAD":
                // 不死：+50%最大生命值，死亡时复活（需要在DeathEvent中处理）
                addAttributeModifier(player, Attributes.MAX_HEALTH, 
                    "undead_" + level, 0.5f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "AGILE":
                // 敏捷：+20%移动速度，+15%闪避
                addAttributeModifier(player, Attributes.MOVEMENT_SPEED, 
                    "agile_" + level, 0.2f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "INFERNO":
                // 地狱火：攻击附带火焰伤害（需要在AttackEvent中处理）
                // 暂时用增加攻击力代替
                addAttributeModifier(player, Attributes.ATTACK_DAMAGE, 
                    "inferno_" + level, 0.25f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "STORM":
                // 风暴：攻击附带闪电链（需要在AttackEvent中处理）
                // 暂时用增加攻击速度代替
                addAttributeModifier(player, Attributes.ATTACK_SPEED, 
                    "storm_" + level, 0.3f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "VOID":
                // 虚空：攻击无视护甲（需要在DamageEvent中处理）
                // 暂时用增加穿透效果代替
                addAttributeModifier(player, Attributes.ATTACK_DAMAGE, 
                    "void_" + level, 0.35f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            case "CURSED":
                // 诅咒：降低周围敌人属性（需要在Tick中处理附近实体）
                // 暂时用增加自身抗性代替
                addAttributeModifier(player, net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE,
                    "cursed_" + level, 0.3f * multiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                break;
                
            default:
                // 其他词缀可以在这里扩展
                break;
        }
    }
    
    /**
     * 添加属性修改器
     */
    private static void addAttributeModifier(Player player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attributeHolder, 
                                              String name, double amount, AttributeModifier.Operation operation) {
        var instance = player.getAttributes().getInstance(attributeHolder);
        if (instance != null) {
            // 生成唯一的ResourceLocation（Minecraft 1.21+使用ResourceLocation而非UUID）
            ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                "endshopattribute", "player_affix_" + name);
            
            // 先移除旧的修改器
            instance.removeModifier(modifierId);
            
            // 添加新的修改器
            var modifier = new AttributeModifier(modifierId, amount, operation);
            instance.addTransientModifier(modifier);
        }
    }
    
    /**
     * 清除旧的属性修改器
     */
    private static void clearOldModifiers(Player player) {
        // Minecraft 1.21+每次tick都会重新应用，所以不需要手动清除
        // 因为addAttributeModifier中已经调用了removeModifier
    }
    

    /**
     * 获取词缀显示名称
     */
    private static String getAffixDisplayName(String affixName) {
        return switch (affixName.toUpperCase()) {
            case "BERSERKER" -> "狂暴";
            case "SWIFT" -> "迅捷";
            case "TANK" -> "坦克";
            case "PRECISION" -> "精准";
            case "VAMPIRE" -> "吸血";
            case "DEVASTATOR" -> "毁灭者";
            case "REGENERATION" -> "再生";
            case "PHANTOM" -> "幻影";
            case "UNDEAD" -> "不死";
            case "AGILE" -> "敏捷";
            case "INFERNO" -> "地狱火";
            case "STORM" -> "风暴";
            case "VOID" -> "虚空";
            case "CURSED" -> "诅咒";
            default -> affixName;
        };
    }
}
