package com.endshop.job.tutorial;

import com.google.common.collect.Maps;
import net.minecraft.resources.ResourceLocation;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 教程注册表 - 管理所有教程条目
 */
public class TutorialRegistry {
    
    private static TutorialRegistry INSTANCE;
    
    private final Map<String, TutorialEntry> entries = Maps.newHashMap();
    private final Map<TutorialCategory, List<TutorialEntry>> entriesByCategory = Maps.newHashMap();
    private final Map<String, List<TutorialEntry>> entriesByRelated = Maps.newHashMap();
    
    private TutorialRegistry() {
        for (TutorialCategory category : TutorialCategory.values()) {
            entriesByCategory.put(category, new ArrayList<>());
        }
    }
    
    public static TutorialRegistry getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new TutorialRegistry();
        }
        return INSTANCE;
    }
    
    /**
     * 注册一个教程条目
     */
    public void register(TutorialEntry entry) {
        if (entries.containsKey(entry.getId())) {
            throw new IllegalArgumentException("Tutorial entry already exists: " + entry.getId());
        }
        
        entries.put(entry.getId(), entry);
        entriesByCategory.get(entry.getCategory()).add(entry);
        
        for (String relatedId : entry.getRelatedEntries()) {
            entriesByRelated.computeIfAbsent(relatedId, k -> new ArrayList<>()).add(entry);
        }
    }
    
    /**
     * 获取教程条目
     */
    public Optional<TutorialEntry> get(String id) {
        return Optional.ofNullable(entries.get(id));
    }
    
    /**
     * 获取指定分类的所有教程
     */
    public List<TutorialEntry> getByCategory(TutorialCategory category) {
        return entriesByCategory.getOrDefault(category, Collections.emptyList())
            .stream()
            .sorted(Comparator.comparingInt(TutorialEntry::getSortOrder))
            .collect(Collectors.toList());
    }
    
    /**
     * 获取所有已解锁的教程
     */
    public List<TutorialEntry> getUnlockedEntries(Object player) {
        return entries.values().stream()
            .filter(entry -> entry.isUnlocked(player))
            .sorted(Comparator.comparingInt(TutorialEntry::getSortOrder))
            .collect(Collectors.toList());
    }
    
    /**
     * 获取指定分类已解锁的教程
     */
    public List<TutorialEntry> getUnlockedEntries(TutorialCategory category, Object player) {
        return getByCategory(category).stream()
            .filter(entry -> entry.isUnlocked(player))
            .collect(Collectors.toList());
    }
    
    /**
     * 获取相关教程
     */
    public List<TutorialEntry> getRelatedEntries(String entryId) {
        return entriesByRelated.getOrDefault(entryId, Collections.emptyList());
    }
    
    /**
     * 获取所有教程条目
     */
    public Collection<TutorialEntry> getAll() {
        return Collections.unmodifiableCollection(entries.values());
    }
    
    /**
     * 获取教程数量
     */
    public int getTotalCount() {
        return entries.size();
    }
    
    /**
     * 获取分类的教程数量
     */
    public int getCategoryCount(TutorialCategory category) {
        return entriesByCategory.getOrDefault(category, Collections.emptyList()).size();
    }
    
    /**
     * 获取指定玩家的解锁进度
     */
    public float getUnlockProgress(Object player) {
        if (entries.isEmpty()) return 0f;
        
        long unlockedCount = entries.values().stream()
            .filter(entry -> entry.isUnlocked(player))
            .count();
        
        return (float) unlockedCount / entries.size();
    }
    
    /**
     * 验证注册完整性
     */
    public void validate() {
        System.out.println("=== Tutorial Registry Validation ===");
        System.out.println("Total entries: " + entries.size());
        
        for (TutorialCategory category : TutorialCategory.values()) {
            List<TutorialEntry> categoryEntries = getByCategory(category);
            System.out.println(category.name() + ": " + categoryEntries.size() + " entries");
            
            for (TutorialEntry entry : categoryEntries) {
                for (String relatedId : entry.getRelatedEntries()) {
                    if (!entries.containsKey(relatedId)) {
                        System.err.println("Warning: Entry " + entry.getId() + 
                            " references non-existent entry: " + relatedId);
                    }
                }
            }
        }
        
        System.out.println("=== Validation Complete ===");
    }
    
    /**
     * 初始化所有教程内容
     */
    public void initialize() {
        TutorialContent.registerAll();
        validate();
    }
}
