package com.endshop.job.talent.extended;

import net.minecraft.resources.ResourceLocation;
import java.util.*;

/**
 * 天赋分支 - 六大根基之一
 */
public class TalentBranch {
    
    private final String id;
    private final String name;
    private final BranchType type;
    private final List<TalentNode> nodes;
    
    public TalentBranch(String id, String name, BranchType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.nodes = new ArrayList<>();
    }
    
    public void addNode(TalentNode node) {
        nodes.add(node);
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public BranchType getType() {
        return type;
    }
    
    public List<TalentNode> getNodes() {
        return Collections.unmodifiableList(nodes);
    }
    
    /**
     * 获取指定层级的节点
     */
    public List<TalentNode> getNodesByTier(int tier) {
        List<TalentNode> tierNodes = new ArrayList<>();
        for (TalentNode node : nodes) {
            if (node.getTier() == tier) {
                tierNodes.add(node);
            }
        }
        return tierNodes;
    }
    
    /**
     * 获取节点总数
     */
    public int getNodeCount() {
        return nodes.size();
    }
    
    /**
     * 分支类型枚举（六大根基）
     */
    public enum BranchType {
        COMBAT("战斗", "combat"),
        FORGING("锻造", "forging"),
        AGILITY("敏捷", "agility"),
        PROFESSION("职业", "profession"),
        WISDOM("智慧", "wisdom"),
        MAGIC("魔法", "magic");
        
        private final String chineseName;
        private final String configId;
        
        BranchType(String chineseName, String configId) {
            this.chineseName = chineseName;
            this.configId = configId;
        }
        
        public String getChineseName() {
            return chineseName;
        }
        
        public String getConfigId() {
            return configId;
        }
    }
}
