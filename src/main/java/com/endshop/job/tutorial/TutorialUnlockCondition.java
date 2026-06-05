package com.endshop.job.tutorial;

/**
 * 教程解锁条件接口
 */
@FunctionalInterface
public interface TutorialUnlockCondition {
    
    // 预设条件
    TutorialUnlockCondition ALWAYS_UNLOCKED = player -> true;
    
    // 需要至少1个干员
    TutorialUnlockCondition HAS_OPERATOR = player -> {
        if (player instanceof net.minecraft.world.entity.player.Player mp) {
            var operatorData = com.endshop.job.data.OperatorDataAttachment.getOperatorData(mp);
            return operatorData != null && !operatorData.getAllOperators().isEmpty();
        }
        return false;
    };
    
    // 需要至少1个精英化干员
    TutorialUnlockCondition HAS_ELITE_OPERATOR = player -> {
        if (player instanceof net.minecraft.world.entity.player.Player mp) {
            var operatorData = com.endshop.job.data.OperatorDataAttachment.getOperatorData(mp);
            if (operatorData == null) return false;
            
            // 检查是否有精英化干员（等级>=50）
            for (var opData : operatorData.getAllOperators().values()) {
                if (opData != null && opData.level >= 50) {
                    return true;
                }
            }
            return false;
        }
        return false;
    };
    
    // 需要解锁装备系统
    TutorialUnlockCondition HAS_EQUIPMENT_SYSTEM = player -> {
        // 装备系统默认解锁
        return true;
    };
    
    // 需要解锁武器系统
    TutorialUnlockCondition HAS_WEAPON_SYSTEM = player -> {
        // 武器系统默认解锁
        return true;
    };
    
    /**
     * 检查玩家是否满足解锁条件
     */
    boolean isUnlocked(Object player);
    
    /**
     * 获取解锁条件的翻译键
     */
    default String getTranslationKey() {
        return "tutorial.unlock.always";
    }
    
    /**
     * 创建一个基于等级的条件
     */
    static TutorialUnlockCondition requirePlayerLevel(int level) {
        return player -> {
            if (player instanceof net.minecraft.world.entity.player.Player mp) {
                return mp.experienceLevel >= level;
            }
            return false;
        };
    }
    
    /**
     * 创建一个基于物品持有数量的条件
     */
    static TutorialUnlockCondition requireItemCount(String itemId, int count) {
        return player -> {
            if (player instanceof net.minecraft.world.entity.player.Player mp) {
                var itemLoc = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", itemId);
                var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(itemLoc);
                // 检查玩家背包中是否有该物品
                for (var stack : mp.getInventory().items) {
                    if (stack.getItem() == item && stack.getCount() >= count) {
                        return true;
                    }
                }
            }
            return false;
        };
    }
    
    /**
     * AND条件组合
     */
    static TutorialUnlockCondition and(TutorialUnlockCondition... conditions) {
        return player -> {
            for (TutorialUnlockCondition condition : conditions) {
                if (!condition.isUnlocked(player)) {
                    return false;
                }
            }
            return true;
        };
    }
    
    /**
     * OR条件组合
     */
    static TutorialUnlockCondition or(TutorialUnlockCondition... conditions) {
        return player -> {
            for (TutorialUnlockCondition condition : conditions) {
                if (condition.isUnlocked(player)) {
                    return true;
                }
            }
            return false;
        };
    }
}
