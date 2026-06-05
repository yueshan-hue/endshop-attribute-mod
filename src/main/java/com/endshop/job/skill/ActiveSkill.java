package com.endshop.job.skill;

import net.minecraft.world.entity.player.Player;

/**
 * 主动技能 - 需要玩家主动触发的技能
 */
public abstract class ActiveSkill extends Skill {
    
    /** 技能类型（战技/连携技/终结技） */
    protected final SkillType skillType;
    
    /** 技能冷却时间（秒） */
    protected final int cooldown;
    
    /** 当前冷却进度 */
    protected int currentCooldown;
    
    /** 终结技能量消耗 */
    protected final int ultimateEnergyCost;
    
    /** 长按计时器（用于终结技） */
    protected int chargeTimer = 0;
    
    /** 长按阈值（tick），默认1秒 */
    protected static final int CHARGE_THRESHOLD = 20;
    
    /**
     * 主动技能构造器
     * @param id 技能 ID
     * @param name 技能名称
     * @param description 技能描述
     * @param maxLevel 最大等级
     * @param cooldown 冷却时间（秒）
     */
    public ActiveSkill(String id, String name, String description, int maxLevel, int cooldown) {
        this(id, name, description, maxLevel, cooldown, SkillType.TACTICAL, 0);
    }
    
    /**
     * 主动技能构造器（带图标）
     * @param id 技能 ID
     * @param name 技能名称
     * @param description 技能描述
     * @param maxLevel 最大等级
     * @param cooldown 冷却时间（秒）
     * @param iconPath 技能图标路径
     */
    public ActiveSkill(String id, String name, String description, int maxLevel, int cooldown, String iconPath) {
        this(id, name, description, maxLevel, cooldown, SkillType.TACTICAL, 0, iconPath);
    }
    
    /**
     * 主动技能构造器（完整参数）
     * @param id 技能 ID
     * @param name 技能名称
     * @param description 技能描述
     * @param maxLevel 最大等级
     * @param cooldown 冷却时间（秒）
     * @param skillType 技能类型
     * @param ultimateEnergyCost 终结技能量消耗
     */
    public ActiveSkill(String id, String name, String description, int maxLevel, int cooldown, 
                       SkillType skillType, int ultimateEnergyCost) {
        super(id, name, description, maxLevel, null);
        this.skillType = skillType;
        this.cooldown = cooldown;
        this.currentCooldown = 0;
        this.ultimateEnergyCost = ultimateEnergyCost;
    }
    
    /**
     * 主动技能构造器（完整参数，带图标）
     * @param id 技能 ID
     * @param name 技能名称
     * @param description 技能描述
     * @param maxLevel 最大等级
     * @param cooldown 冷却时间（秒）
     * @param skillType 技能类型
     * @param ultimateEnergyCost 终结技能量消耗
     * @param iconPath 技能图标路径
     */
    public ActiveSkill(String id, String name, String description, int maxLevel, int cooldown,
                       SkillType skillType, int ultimateEnergyCost, String iconPath) {
        super(id, name, description, maxLevel, iconPath);
        this.skillType = skillType;
        this.cooldown = cooldown;
        this.currentCooldown = 0;
        this.ultimateEnergyCost = ultimateEnergyCost;
    }
    
    /**
     * 获取冷却时间
     */
    public int getCooldown() {
        return cooldown;
    }
    
    /**
     * 获取当前冷却进度
     */
    public int getCurrentCooldown() {
        return currentCooldown;
    }
    
    /**
     * 检查技能是否可用（不在冷却中）
     */
    public boolean isAvailable() {
        return currentCooldown <= 0;
    }
    
    /**
     * 激活技能
     * @param player 使用技能的玩家
     * @return 是否激活成功
     */
    public boolean activate(Player player) {
        if (!isUnlocked() || !isAvailable()) {
            return false;
        }
        
        // 执行技能效果
        execute(player);
        
        // 开始冷却
        startCooldown();
        
        return true;
    }
    
    /**
     * 开始冷却
     */
    public void startCooldown() {
        this.currentCooldown = cooldown;
    }
    
    /**
     * 更新冷却（每 tick 调用）
     */
    public void tick() {
        if (currentCooldown > 0) {
            currentCooldown--;
        }
    }
    
    /**
     * 执行技能效果（子类实现）
     * @param player 使用技能的玩家
     */
    public abstract void execute(Player player);
    
    /**
     * 开始长按充电（用于终结技）
     */
    public void startCharging() {
        if (skillType == SkillType.ULTIMATE) {
            chargeTimer = 0;
        }
    }
    
    /**
     * 更新长按充电（每tick调用）
     * @return 是否完成充电
     */
    public boolean updateCharging() {
        if (skillType == SkillType.ULTIMATE && chargeTimer >= 0) {
            chargeTimer++;
            return chargeTimer >= CHARGE_THRESHOLD;
        }
        return false;
    }
    
    /**
     * 取消长按充电
     */
    public void cancelCharging() {
        chargeTimer = -1;
    }
    
    /**
     * 检查是否正在充电
     */
    public boolean isCharging() {
        return chargeTimer >= 0 && chargeTimer < CHARGE_THRESHOLD;
    }
    
    /**
     * 获取充电进度（0-1）
     */
    public float getChargeProgress() {
        if (skillType != SkillType.ULTIMATE || chargeTimer < 0) {
            return 0.0F;
        }
        return Math.min(1.0F, (float) chargeTimer / CHARGE_THRESHOLD);
    }
    
    /**
     * 获取技能类型
     */
    public SkillType getSkillType() {
        return skillType;
    }
    
    /**
     * 获取终结技能量消耗
     */
    public int getUltimateEnergyCost() {
        return ultimateEnergyCost;
    }
    
    /**
     * 复制技能实例
     */
    @Override
    public abstract ActiveSkill copy();
}
