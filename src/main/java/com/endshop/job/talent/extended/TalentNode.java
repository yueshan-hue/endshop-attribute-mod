package com.endshop.job.talent.extended;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

/**
 * 天赋节点定义 - 支持多层级树状结构
 */
public class TalentNode {
    
    private final ResourceLocation id;
    private final String branchId;      // 所属分支ID
    private final int tier;             // 层级（0-8，对应 UI 的 T1~T9）
    private final Component displayName;
    private final String description;
    private final int maxRank;          // 最大等级
    private final ResourceLocation icon;
    
    // 前置节点（可能有多个）
    private final ResourceLocation[] prerequisites;
    
    // 天赋效果数据
    private final TalentEffect effect;

    /** 互斥组（同组只能选一个，借鉴 M&S one_kind） */
    private final String exclusiveGroup;

    /** 是否为分支入口节点（tier0 根基） */
    private final boolean entryNode;
    
    public TalentNode(ResourceLocation id, String branchId, int tier, 
                     Component displayName, String description, 
                     int maxRank, ResourceLocation icon,
                     ResourceLocation[] prerequisites, TalentEffect effect) {
        this(id, branchId, tier, displayName, description, maxRank, icon, prerequisites, effect, null, false);
    }

    public TalentNode(ResourceLocation id, String branchId, int tier,
                     Component displayName, String description,
                     int maxRank, ResourceLocation icon,
                     ResourceLocation[] prerequisites, TalentEffect effect,
                     String exclusiveGroup, boolean entryNode) {
        this.id = id;
        this.branchId = branchId;
        this.tier = tier;
        this.displayName = displayName;
        this.description = description;
        this.maxRank = maxRank;
        this.icon = icon;
        this.prerequisites = prerequisites != null ? prerequisites : new ResourceLocation[0];
        this.effect = effect;
        this.exclusiveGroup = exclusiveGroup;
        this.entryNode = entryNode || (tier == 0 && this.prerequisites.length == 0);
    }
    
    public ResourceLocation getId() {
        return id;
    }
    
    public String getBranchId() {
        return branchId;
    }
    
    public int getTier() {
        return tier;
    }
    
    public Component getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getMaxRank() {
        return maxRank;
    }
    
    public ResourceLocation getIcon() {
        return icon;
    }
    
    public ResourceLocation[] getPrerequisites() {
        return prerequisites;
    }
    
    public TalentEffect getEffect() {
        return effect;
    }

    public String getExclusiveGroup() {
        return exclusiveGroup;
    }

    public boolean isEntryNode() {
        return entryNode;
    }
    
    /**
     * 检查是否满足前置条件
     */
    public boolean hasPrerequisites(java.util.Map<ResourceLocation, Integer> unlockedNodes) {
        for (ResourceLocation prereq : prerequisites) {
            if (!unlockedNodes.containsKey(prereq) || unlockedNodes.get(prereq) <= 0) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 天赋效果基类
     */
    public static class TalentEffect {
        private final EffectType type;
        private final double value;
        private final String attribute;
        
        public TalentEffect(EffectType type, double value, String attribute) {
            this.type = type;
            this.value = value;
            this.attribute = attribute;
        }
        
        public EffectType getType() {
            return type;
        }
        
        public double getValue() {
            return value;
        }
        
        public String getAttribute() {
            return attribute;
        }
        
        public enum EffectType {
            ATTRIBUTE_MODIFIER,     // 属性修改器
            DAMAGE_BONUS,           // 伤害加成
            DEFENSE_BONUS,          // 防御加成
            SPEED_BONUS,            // 速度加成
            COOLDOWN_REDUCTION,     // 冷却缩减
            MANA_REGEN,             // 魔力恢复
            SPECIAL_ABILITY,        // 特殊能力
            LEARN_SKILL             // 解锁技能（attribute 字段为 skill_id，借鉴 M&S LearnSpellStat）
        }
    }
}
