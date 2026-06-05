package com.endshop.job.tutorial;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 教程条目数据类 - 表示一个单独的教程
 */
public class TutorialEntry {
    
    private final String id;
    private final TutorialCategory category;
    private final String titleKey;          // 标题翻译键
    private final List<Supplier<String>> contentSuppliers; // 内容片段提供者
    private final List<String> relatedEntries; // 相关教程ID列表
    private final TutorialUnlockCondition unlockCondition; // 解锁条件
    private final int sortOrder;            // 排序顺序
    
    private TutorialEntry(Builder builder) {
        this.id = builder.id;
        this.category = builder.category;
        this.titleKey = builder.titleKey;
        this.contentSuppliers = List.copyOf(builder.contentSuppliers);
        this.relatedEntries = List.copyOf(builder.relatedEntries);
        this.unlockCondition = builder.unlockCondition;
        this.sortOrder = builder.sortOrder;
    }
    
    public String getId() {
        return id;
    }
    
    public TutorialCategory getCategory() {
        return category;
    }
    
    public String getTitleKey() {
        return titleKey;
    }
    
    /**
     * 获取完整的内容文本
     */
    public String getContent() {
        StringBuilder sb = new StringBuilder();
        for (Supplier<String> supplier : contentSuppliers) {
            sb.append(supplier.get());
            sb.append("\n\n");
        }
        return sb.toString().trim();
    }
    
    /**
     * 获取按段落分割的内容
     */
    public List<String> getContentParagraphs() {
        List<String> paragraphs = new ArrayList<>();
        for (Supplier<String> supplier : contentSuppliers) {
            String content = supplier.get();
            if (content != null && !content.isEmpty()) {
                paragraphs.add(content);
            }
        }
        return paragraphs;
    }
    
    public List<String> getRelatedEntries() {
        return relatedEntries;
    }
    
    public TutorialUnlockCondition getUnlockCondition() {
        return unlockCondition;
    }
    
    public int getSortOrder() {
        return sortOrder;
    }
    
    /**
     * 检查是否已解锁
     */
    public boolean isUnlocked(Object player) {
        return unlockCondition.isUnlocked(player);
    }
    
    /**
     * 获取解锁条件的翻译键
     */
    public String getUnlockConditionKey() {
        return unlockCondition.getTranslationKey();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String id;
        private TutorialCategory category;
        private String titleKey;
        private List<Supplier<String>> contentSuppliers = new ArrayList<>();
        private List<String> relatedEntries = new ArrayList<>();
        private TutorialUnlockCondition unlockCondition = TutorialUnlockCondition.ALWAYS_UNLOCKED;
        private int sortOrder = 0;
        
        public Builder id(String id) {
            this.id = id;
            return this;
        }
        
        public Builder category(TutorialCategory category) {
            this.category = category;
            return this;
        }
        
        public Builder titleKey(String titleKey) {
            this.titleKey = titleKey;
            return this;
        }
        
        public Builder addContent(String content) {
            this.contentSuppliers.add(() -> content);
            return this;
        }
        
        public Builder addContent(Supplier<String> contentSupplier) {
            this.contentSuppliers.add(contentSupplier);
            return this;
        }
        
        public Builder addRelatedEntry(String entryId) {
            this.relatedEntries.add(entryId);
            return this;
        }
        
        public Builder unlockCondition(TutorialUnlockCondition condition) {
            this.unlockCondition = condition;
            return this;
        }
        
        public Builder sortOrder(int order) {
            this.sortOrder = order;
            return this;
        }
        
        public TutorialEntry build() {
            if (id == null || category == null || titleKey == null) {
                throw new IllegalStateException("id, category and titleKey are required");
            }
            return new TutorialEntry(this);
        }
    }
}
