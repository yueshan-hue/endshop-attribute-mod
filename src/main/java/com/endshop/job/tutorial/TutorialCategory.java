package com.endshop.job.tutorial;

/**
 * 教程分类枚举 - 对应Wiki的五大分类
 */
public enum TutorialCategory {
    // 基本界面 (Basic Interface)
    INTERFACE("interface", "basic_interface", 0),
    
    // 干员成长 (Operator Growth)
    GROWTH("growth", "operator_growth", 1),
    
    // 探索进程 (Exploration Progress)
    EXPLORATION("exploration", "exploration_progress", 2),
    
    // 地区建设 (Regional Construction)
    CONSTRUCTION("construction", "regional_construction", 3),
    
    // 帝江号 (Dijiang Ship)
    SHIP("ship", "dijiang_ship", 4);
    
    private final String id;
    private final String translationKey;
    private final int index;
    
    TutorialCategory(String id, String translationKey, int index) {
        this.id = id;
        this.translationKey = translationKey;
        this.index = index;
    }
    
    public String getId() {
        return id;
    }
    
    public String getTranslationKey() {
        return translationKey;
    }
    
    public int getIndex() {
        return index;
    }
    
    public static TutorialCategory fromIndex(int index) {
        for (TutorialCategory category : values()) {
            if (category.index == index) {
                return category;
            }
        }
        return INTERFACE;
    }
    
    public static TutorialCategory fromId(String id) {
        for (TutorialCategory category : values()) {
            if (category.id.equals(id)) {
                return category;
            }
        }
        return INTERFACE;
    }
}
