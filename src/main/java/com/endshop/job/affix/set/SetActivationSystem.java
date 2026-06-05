package com.endshop.job.affix.set;

import com.endshop.job.EndshopJob;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/**
 * 套装激活系统 - 运行时检测并激活套装效果
 */
public class SetActivationSystem {
    
    private static final SetActivationSystem INSTANCE = new SetActivationSystem();
    
    // UUID前缀用于套装修改器（避免冲突）
    private static final String SET_MODIFIER_UUID_PREFIX = "set-bonus-";
    
    private SetActivationSystem() {}
    
    public static SetActivationSystem getInstance() {
        return INSTANCE;
    }
    
    /**
     * 更新玩家的套装效果
     * 在装备变化时调用
     */
    public void updateSetBonuses(Player player) {
        if (player.level().isClientSide) return;
        
        // 获取玩家当前装备的所有物品
        Set<ItemStack> equippedItems = getEquippedItems(player);
        
        // 提取物品类型
        Set<net.minecraft.world.item.Item> itemTypes = new HashSet<>();
        for (ItemStack stack : equippedItems) {
            if (!stack.isEmpty()) {
                itemTypes.add(stack.getItem());
            }
        }
        
        // 计算激活的套装奖励
        EquipmentSetRegistry registry = EquipmentSetRegistry.getInstance();
        Map<EquipmentSet, SetBonus> activeBonuses = registry.calculateSetBonuses(itemTypes);
        
        // 清除旧的套装修改器
        clearAllSetModifiers(player);
        
        // 应用新的套装效果
        for (Map.Entry<EquipmentSet, SetBonus> entry : activeBonuses.entrySet()) {
            EquipmentSet set = entry.getKey();
            SetBonus bonus = entry.getValue();
            
            applySetBonus(player, set, bonus);
            
            EndshopJob.LOGGER.debug("[套装系统] 玩家 {} 激活动态套装: {} ({}件)",
                player.getName().getString(),
                set.getName(),
                bonus.getRequiredPieces()
            );
        }
        
        // 发送通知消息
        if (!activeBonuses.isEmpty()) {
            notifyPlayer(player, activeBonuses);
        }
    }
    
    /**
     * 获取玩家装备的所有物品
     */
    private Set<ItemStack> getEquippedItems(Player player) {
        Set<ItemStack> items = new HashSet<>();
        
        // 遍历所有装备槽位
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                items.add(stack);
            }
        }
        
        // 包括副手
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty()) {
            items.add(offhand);
        }
        
        return items;
    }
    
    /**
     * 应用套装奖励到玩家
     */
    private void applySetBonus(Player player, EquipmentSet set, SetBonus bonus) {
        ResourceLocation setId = set.getId();
        
        // 应用每个效果
        for (SetBonus.BonusEffect effect : bonus.getEffects()) {
            applyBonusEffect(player, setId, effect);
        }
    }
    
    /**
     * 应用单个奖励效果
     */
    private void applyBonusEffect(Player player, ResourceLocation setId, SetBonus.BonusEffect effect) {
        Holder<Attribute> attribute = getAttributeForEffect(effect);
        if (attribute == null) return;
        
        // 使用非弃用 API 获取属性实例
        AttributeInstance attributeInstance = player.getAttributes().getInstance(attribute);
        if (attributeInstance == null) return;
        
        // 生成属性类型名称
        String attrType = getAttributeTypeName(effect);
        
        // 移除旧的修改器（如果存在）
        Collection<AttributeModifier> existingModifiers = attributeInstance.getModifiers();
        for (AttributeModifier mod : existingModifiers) {
            if (mod.id().toString().contains(SET_MODIFIER_UUID_PREFIX)) {
                attributeInstance.removeModifier(mod.id());
                break;
            }
        }
        
        // 创建新的修改器（3参数构造函数：name, amount, operation）
        AttributeModifier modifier = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, 
                "set_bonus_" + setId.getPath() + "_" + attrType.toLowerCase()),
            effect.getValue(),
            getOperationForType(attrType)
        );
        
        // 添加修改器
        attributeInstance.addTransientModifier(modifier);
    }
    
    /**
     * 根据效果获取对应的属性
     */
    private Holder<Attribute> getAttributeForEffect(SetBonus.BonusEffect effect) {
        Holder<Attribute> attr = effect.getAttribute();
        if (attr != null) {
            return attr;
        }
        return null;
    }
    
    /**
     * 获取效果的属性类型名称
     */
    private String getAttributeTypeName(SetBonus.BonusEffect effect) {
        Holder<Attribute> attr = effect.getAttribute();
        if (attr != null) {
            // 使用 unwrapKey() 替代已弃用的 is() 方法
            if (attr.unwrapKey().equals(Attributes.ATTACK_DAMAGE.unwrapKey())) return "damage";
            if (attr.unwrapKey().equals(Attributes.ARMOR.unwrapKey())) return "defense";
            if (attr.unwrapKey().equals(Attributes.MAX_HEALTH.unwrapKey())) return "health";
            if (attr.unwrapKey().equals(Attributes.MOVEMENT_SPEED.unwrapKey())) return "speed";
            if (attr.unwrapKey().equals(Attributes.ATTACK_SPEED.unwrapKey())) return "attack_speed";
        }
        return "unknown";
    }
    
    /**
     * 根据属性类型获取操作类型
     */
    private AttributeModifier.Operation getOperationForType(String type) {
        return switch (type.toLowerCase()) {
            case "damage", "attack_damage" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "defense", "armor" -> AttributeModifier.Operation.ADD_VALUE;
            case "health", "max_health" -> AttributeModifier.Operation.ADD_VALUE;
            case "speed", "movement_speed" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "attack_speed" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
    }
    
    /**
     * 生成套装修改器的UUID
     */
    private UUID generateSetModifierUUID(ResourceLocation setId, String attributeType) {
        String uuidString = SET_MODIFIER_UUID_PREFIX + setId.toString() + "-" + attributeType;
        // 使用确定性UUID生成
        return UUID.nameUUIDFromBytes(uuidString.getBytes());
    }
    
    /**
     * 清除所有套装相关的属性修改器
     */
    private void clearAllSetModifiers(Player player) {
        // 遍历所有可能的属性
        List<Holder<Attribute>> attributes = Arrays.asList(
            Attributes.ATTACK_DAMAGE,
            Attributes.ARMOR,
            Attributes.MAX_HEALTH,
            Attributes.MOVEMENT_SPEED,
            Attributes.ATTACK_SPEED
        );
        
        for (Holder<Attribute> attr : attributes) {
            var instance = player.getAttribute(attr);
            if (instance != null) {
                // 移除所有套装相关的修改器
                instance.getModifiers().stream()
                    .filter(mod -> mod.id().toString().contains(SET_MODIFIER_UUID_PREFIX))
                    .forEach(mod -> instance.removeModifier(mod.id()));
            }
        }
    }
    
    /**
     * 通知玩家套装激活状态
     */
    private void notifyPlayer(Player player, Map<EquipmentSet, SetBonus> activeBonuses) {
        if (activeBonuses.isEmpty()) return;
        
        StringBuilder message = new StringBuilder();
        message.append("§6§l✦ 套装效果激活:\n");
        
        for (Map.Entry<EquipmentSet, SetBonus> entry : activeBonuses.entrySet()) {
            EquipmentSet set = entry.getKey();
            SetBonus bonus = entry.getValue();
            
            message.append("  ")
                   .append(set.getColor().toString())
                   .append(set.getIcon())
                   .append(" ")
                   .append(set.getName())
                   .append(" §r(")
                   .append(bonus.getRequiredPieces())
                   .append("件)\n");
        }
        
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(message.toString()));
    }
    
    /**
     * 检查实体是否激活了特定套装
     */
    public boolean hasSetActivated(LivingEntity entity, ResourceLocation setId) {
        if (!(entity instanceof Player player)) return false;
        
        Set<ItemStack> equippedItems = getEquippedItems(player);
        Set<net.minecraft.world.item.Item> itemTypes = new HashSet<>();
        for (ItemStack stack : equippedItems) {
            if (!stack.isEmpty()) {
                itemTypes.add(stack.getItem());
            }
        }
        
        EquipmentSetRegistry registry = EquipmentSetRegistry.getInstance();
        Map<EquipmentSet, SetBonus> activeBonuses = registry.calculateSetBonuses(itemTypes);
        
        return activeBonuses.keySet().stream()
            .anyMatch(set -> set.getId().equals(setId));
    }
    
    /**
     * 获取实体激活的套装数量
     */
    public int getActiveSetCount(LivingEntity entity) {
        if (!(entity instanceof Player player)) return 0;
        
        Set<ItemStack> equippedItems = getEquippedItems(player);
        Set<net.minecraft.world.item.Item> itemTypes = new HashSet<>();
        for (ItemStack stack : equippedItems) {
            if (!stack.isEmpty()) {
                itemTypes.add(stack.getItem());
            }
        }
        
        EquipmentSetRegistry registry = EquipmentSetRegistry.getInstance();
        return registry.calculateSetBonuses(itemTypes).size();
    }
}
