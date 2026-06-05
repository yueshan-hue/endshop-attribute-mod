package com.endshop.job.skill;

/**
 * 技能类型枚举
 */
public enum SkillType {
    /**
     * 战技 - 普通主动技能，有冷却时间
     * 例如：斩击突进、劈砍突进
     */
    TACTICAL("战技"),
    
    /**
     * 连携技 - 需要特定条件触发的技能
     * 例如：与队友配合、特定状态下的技能
     */
    CHAIN("连携技"),
    
    /**
     * 终结技 - 需要能量充满，长按释放的强力技能
     * 例如：轰击序列、序列冲击
     */
    ULTIMATE("终结技");
    
    private final String displayName;
    
    SkillType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
