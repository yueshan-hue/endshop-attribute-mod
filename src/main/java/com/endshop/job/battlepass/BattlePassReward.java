package com.endshop.job.battlepass;

/**
 * 通行证奖励数据类
 * 用于界面显示和奖励管理
 */
public class BattlePassReward {
    
    private final String id;
    private final String name;
    private final String description;
    private boolean claimed;
    private final RewardType type;
    
    /**
     * 奖励类型
     */
    public enum RewardType {
        BUILDING,   // 建筑/基地相关
        MATERIAL,   // 材料/资源
        EQUIPMENT,  // 装备/武器
        CURRENCY,   // 货币
        SPECIAL     // 特殊奖励
    }
    
    /**
     * 基础构造函数
     */
    public BattlePassReward(String id, String name, String description, boolean claimed) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.claimed = claimed;
        this.type = determineType(id);
    }
    
    /**
     * 完整构造函数
     */
    public BattlePassReward(String id, String name, String description, boolean claimed, RewardType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.claimed = claimed;
        this.type = type;
    }
    
    /**
     * 根据ID判断奖励类型
     */
    private RewardType determineType(String id) {
        if (id.contains("building")) return RewardType.BUILDING;
        if (id.contains("material")) return RewardType.MATERIAL;
        if (id.contains("equipment")) return RewardType.EQUIPMENT;
        if (id.contains("currency")) return RewardType.CURRENCY;
        return RewardType.SPECIAL;
    }
    
    // ==================== Getter 方法 ====================
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isClaimed() {
        return claimed;
    }
    
    public RewardType getType() {
        return type;
    }
    
    // ==================== Setter 方法 ====================
    
    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }
    
    /**
     * 标记为已领取
     */
    public void claim() {
        this.claimed = true;
    }
}