package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

/**
 * 扩展天赋树 - 六大根基320个天赋
 */
public class ExtendedTalentTree {
    
    private static final ExtendedTalentTree INSTANCE = new ExtendedTalentTree();
    
    private final Map<String, TalentBranch> branches = new HashMap<>();
    private final Map<ResourceLocation, TalentNode> allNodes = new HashMap<>();
    
    // 六大根基分支ID
    public static final String BRANCH_COMBAT = "combat";
    public static final String BRANCH_FORGING = "forging";
    public static final String BRANCH_AGILITY = "agility";
    public static final String BRANCH_PROFESSION = "profession";
    public static final String BRANCH_WISDOM = "wisdom";
    public static final String BRANCH_MAGIC = "magic";
    
    private ExtendedTalentTree() {
        initializeBranches();
        
        // 尝试从 JSON文件加载天赋数据
        boolean loaded = TalentDataLoader.loadTalentsFromJson(this);
        
        // 如果 JSON 加载失败或没有数据，尝试使用新的JSON加载器
        if (!loaded || allNodes.isEmpty()) {
            EndshopJob.LOGGER.warn("[天赋树] 旧版JSON加载失败，尝试新版加载器");
            TalentTreeJsonLoader.loadTalentTreeFromJson(this);
        }
        
        // 如果仍然没有数据，加载默认示例数据
        if (allNodes.isEmpty()) {
            EndshopJob.LOGGER.warn("[天赋树] 所有JSON加载均失败，加载默认示例数据");
            loadDefaultTalents();
        } else {
            EndshopJob.LOGGER.info("[天赋树] 成功加载 {} 个天赋节点", allNodes.size());
        }

        // 补全至 T1~T9（tier 0~8）
        TalentTreeTierExpander.expandToNineTiers(this);
        EndshopJob.LOGGER.info("[天赋树] 九层树就绪，共 {} 个节点", allNodes.size());
    }
    
    public static ExtendedTalentTree getInstance() {
        return INSTANCE;
    }
    
    /**
     * 初始化六大分支
     */
    private void initializeBranches() {
        branches.put(BRANCH_COMBAT, new TalentBranch(BRANCH_COMBAT, "战斗", TalentBranch.BranchType.COMBAT));
        branches.put(BRANCH_FORGING, new TalentBranch(BRANCH_FORGING, "锻造", TalentBranch.BranchType.FORGING));
        branches.put(BRANCH_AGILITY, new TalentBranch(BRANCH_AGILITY, "敏捷", TalentBranch.BranchType.AGILITY));
        branches.put(BRANCH_PROFESSION, new TalentBranch(BRANCH_PROFESSION, "职业", TalentBranch.BranchType.PROFESSION));
        branches.put(BRANCH_WISDOM, new TalentBranch(BRANCH_WISDOM, "智慧", TalentBranch.BranchType.WISDOM));
        branches.put(BRANCH_MAGIC, new TalentBranch(BRANCH_MAGIC, "魔法", TalentBranch.BranchType.MAGIC));
        
        EndshopJob.LOGGER.info("[天赋树] 已初始化6大分支");
    }
    
    /**
     * 加载默认天赋（示例：仅加载部分关键节点）
     * 注：完整的天赋数据通过 TalentTreeJsonLoader 从 JSON 配置文件加载
     */
    private void loadDefaultTalents() {
        // === 战斗系示例 ===
        // 0层 - 根基
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_tier0"),
            BRANCH_COMBAT, 0,
            Component.literal("战斗"),
            "基础战力，提升1点基础攻击力与1点基础防御力",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER, 1.0, "attack_damage")
        ));
        
        // 1层
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_tier1_resilience"),
            BRANCH_COMBAT, 1,
            Component.literal("战斗韧性"),
            "基础防御力额外+1，受到的物理伤害降低1%",
            1, null,
            new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_tier0")},
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.DEFENSE_BONUS, 1.0, "armor")
        ));
        
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_tier1_melee"),
            BRANCH_COMBAT, 1,
            Component.literal("近战精通"),
            "基础攻击力额外+1，近战攻击时有3%概率造成小额额外伤害",
            1, null,
            new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "combat_tier0")},
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.DAMAGE_BONUS, 1.0, "melee_damage")
        ));
        
        // === 锻造系示例 ===
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "forging_tier0"),
            BRANCH_FORGING, 0,
            Component.literal("锻造"),
            "基础锻造，可锻造普通品质装备",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.SPECIAL_ABILITY, 1.0, "crafting_unlock")
        ));
        
        // === 敏捷系示例 ===
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "agility_tier0"),
            BRANCH_AGILITY, 0,
            Component.literal("敏捷"),
            "基础敏捷，提升0.1点基础速度与1%闪避率",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.SPEED_BONUS, 0.1, "movement_speed")
        ));
        
        // === 职业系示例 ===
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "profession_tier0"),
            BRANCH_PROFESSION, 0,
            Component.literal("职业"),
            "基础职业加持，根据自身职业获得专属基础被动",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.SPECIAL_ABILITY, 1.0, "class_passive")
        ));
        
        // === 智慧系示例 ===
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "wisdom_tier0"),
            BRANCH_WISDOM, 0,
            Component.literal("智慧"),
            "基础智慧，提升1点基础精神力与1%暴击率",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER, 1.0, "crit_chance")
        ));
        
        // === 魔法系示例 ===
        addTalentNode(new TalentNode(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "magic_tier0"),
            BRANCH_MAGIC, 0,
            Component.literal("魔法"),
            "基础魔力，提升2点基础魔力值与1点魔法伤害",
            1, null,
            new ResourceLocation[0],
            new TalentNode.TalentEffect(TalentNode.TalentEffect.EffectType.MANA_REGEN, 2.0, "mana_max")
        ));
        
        EndshopJob.LOGGER.info("[天赋树] 已加载示例天赋节点");
    }
    
    /**
     * 添加天赋节点
     */
    private void addTalentNode(TalentNode node) {
        allNodes.put(node.getId(), node);
        
        TalentBranch branch = branches.get(node.getBranchId());
        if (branch != null) {
            branch.addNode(node);
        } else {
            EndshopJob.LOGGER.warn("[天赋树] 未找到分支: {}", node.getBranchId());
        }
    }
    
    /**
     * 直接添加天赋节点（供JSON加载器调用）
     */
    public void addNodeDirectly(TalentNode node) {
        addTalentNode(node);
    }
    
    /**
     * 获取所有分支
     */
    public Collection<TalentBranch> getAllBranches() {
        return Collections.unmodifiableCollection(branches.values());
    }
    
    /**
     * 获取指定分支
     */
    public TalentBranch getBranch(String branchId) {
        return branches.get(branchId);
    }
    
    /**
     * 获取指定节点
     */
    public TalentNode getNode(ResourceLocation nodeId) {
        return allNodes.get(nodeId);
    }
    
    /**
     * 获取所有节点
     */
    public Collection<TalentNode> getAllNodes() {
        return Collections.unmodifiableCollection(allNodes.values());
    }
    
    /**
     * 获取分支数量
     */
    public int getBranchCount() {
        return branches.size();
    }
    
    /**
     * 获取节点总数
     */
    public int getTotalNodeCount() {
        return allNodes.size();
    }
    
    /**
     * 重置所有天赋点（供网络包调用）
     */
    public static boolean resetAllNodes(net.minecraft.server.level.ServerPlayer player) {
        try {
            PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
            talentData.resetAllTalents();
            return true;
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 重置天赋失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 退还天赋点（右键/Shift 点击节点，借鉴 M&S PerkChangePacket REMOVE）
     */
    public static Result removeNode(net.minecraft.server.level.ServerPlayer player, int buttonId) {
        try {
            ResourceLocation nodeId = resolveNodeId(buttonId);
            if (nodeId == null) {
                return new Result(false, "无效的天赋节点");
            }

            PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
            if (!talentData.canRemoveTalent(nodeId)) {
                return new Result(false, "无法移除：其他天赋依赖此节点");
            }

            if (talentData.removeTalent(nodeId)) {
                TalentNode node = getInstance().getNode(nodeId);
                String name = node != null ? node.getDisplayName().getString() : nodeId.toString();
                return new Result(true, "已退还天赋点: " + name);
            }
            return new Result(false, "移除天赋失败");
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 移除天赋点失败: {}", e.getMessage());
            return new Result(false, "移除天赋时发生错误");
        }
    }

    private static ResourceLocation resolveNodeId(int buttonId) {
        if (buttonId < 100) return null;

        int remaining = buttonId - 100;
        int branchIndex = remaining / 100;
        remaining = remaining % 100;
        int tier = remaining / 10;
        int nodeIndex = remaining % 10;

        var branchesList = getInstance().getAllBranches().toArray(new TalentBranch[0]);
        if (branchIndex >= branchesList.length) return null;

        TalentBranch branch = branchesList[branchIndex];
        List<TalentNode> tierNodes = branch.getNodesByTier(tier);
        if (nodeIndex >= tierNodes.size()) return null;

        return tierNodes.get(nodeIndex).getId();
    }
    
    /**
     * 分配天赋点（供网络包调用）
     */
    public static Result allocateNode(net.minecraft.server.level.ServerPlayer player, int buttonId) {
        try {
            ResourceLocation nodeId = resolveNodeId(buttonId);
            if (nodeId == null) {
                return new Result(false, "无效的天赋节点ID");
            }

            PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
            if (talentData.unlockTalent(nodeId, 1)) {
                TalentNode node = getInstance().getNode(nodeId);
                return new Result(true, "成功解锁天赋: " + node.getDisplayName().getString());
            }
            return new Result(false, "无法解锁天赋（天赋点不足、前置未满足或互斥冲突）");
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 分配天赋点失败: {}", e.getMessage());
            e.printStackTrace();
            return new Result(false, "分配天赋点时发生错误");
        }
    }
    
    /**
     * 操作结果
     */
    public static class Result {
        private final boolean success;
        private final String message;
        
        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean success() {
            return success;
        }
        
        public String message() {
            return message;
        }
    }
}
