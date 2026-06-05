package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.HashMap;
import java.util.Map;

/**
 * 玩家天赋数据 - 用于持久化存储
 */
public class PlayerTalentData implements INBTSerializable<CompoundTag> {
    
    // 可用天赋点
    private int availablePoints = 0;
    
    // 已分配的天赋点总数
    private int totalPointsSpent = 0;
    
    // 已解锁的天赋节点及其等级 <节点ID, 等级>
    private final Map<ResourceLocation, Integer> unlockedTalents = new HashMap<>();

    /** 新玩家初始天赋点 */
    public static final int INITIAL_TALENT_POINTS = 3;

    /** 每升一级获得的天赋点 */
    public static final int TALENT_POINTS_PER_LEVEL = 1;
    
    private Player player;
    
    public PlayerTalentData(Player player) {
        this.player = player;
    }
    
    /**
     * 设置玩家（用于附件初始化时player为null的情况）
     */
    public void setPlayer(Player player) {
        if (this.player == null) {
            this.player = player;
        }
    }
    
    /**
     * 获取可用天赋点
     */
    public int getAvailablePoints() {
        return availablePoints;
    }
    
    /**
     * 增加天赋点
     */
    public void addPoints(int points) {
        this.availablePoints += points;
        syncToClient();
    }
    
    /**
     * 设置可用天赋点（用于从服务器同步）
     */
    public void setAvailablePoints(int points) {
        this.availablePoints = points;
    }
    
    /**
     * 消耗天赋点
     */
    public boolean spendPoints(int points) {
        if (availablePoints >= points) {
            this.availablePoints -= points;
            this.totalPointsSpent += points;
            syncToClient();
            return true;
        }
        return false;
    }
    
    /**
     * 解锁/升级天赋节点
     */
    public boolean unlockTalent(ResourceLocation nodeId, int levels) {
        TalentNode node = ExtendedTalentTree.getInstance().getNode(nodeId);
        if (node == null) {
            EndshopJob.LOGGER.warn("[天赋数据] 未找到天赋节点: {}", nodeId);
            return false;
        }
        
        // 检查是否有足够的天赋点
        if (availablePoints < levels) {
            return false;
        }
        
        // 检查是否满足前置条件
        if (!node.hasPrerequisites(unlockedTalents)) {
            EndshopJob.LOGGER.warn("[天赋数据] 前置条件未满足: {}", nodeId);
            return false;
        }

        // 互斥组检查（借鉴 M&S one_kind）
        if (node.getExclusiveGroup() != null && hasExclusiveConflict(node)) {
            EndshopJob.LOGGER.warn("[天赋数据] 互斥组冲突: {} / {}", nodeId, node.getExclusiveGroup());
            return false;
        }
        
        // 检查是否超过最大等级
        int currentRank = unlockedTalents.getOrDefault(nodeId, 0);
        if (currentRank + levels > node.getMaxRank()) {
            EndshopJob.LOGGER.warn("[天赋数据] 超过最大等级: {} (当前:{}, 最大:{})", 
                nodeId, currentRank, node.getMaxRank());
            return false;
        }
        
        // 解锁/升级
        unlockedTalents.put(nodeId, currentRank + levels);
        spendPoints(levels);
        
        // 应用天赋效果
        refreshTalentEffects();
        
        EndshopJob.LOGGER.info("[天赋数据] 玩家 {} 解锁天赋: {} (等级:{})", 
            player.getName().getString(), nodeId, currentRank + levels);
        
        return true;
    }

    /**
     * 移除一级天赋（借鉴 M&S 节点退还机制）
     */
    public boolean removeTalent(ResourceLocation nodeId) {
        if (!unlockedTalents.containsKey(nodeId) || unlockedTalents.get(nodeId) <= 0) {
            return false;
        }

        if (!canRemoveTalent(nodeId)) {
            return false;
        }

        int currentRank = unlockedTalents.get(nodeId);
        if (currentRank <= 1) {
            unlockedTalents.remove(nodeId);
        } else {
            unlockedTalents.put(nodeId, currentRank - 1);
        }

        availablePoints++;
        totalPointsSpent = Math.max(0, totalPointsSpent - 1);
        refreshTalentEffects();
        syncToClient();
        return true;
    }

    /**
     * 检查是否可安全移除天赋（不会使其他已点天赋失去前置）
     */
    public boolean canRemoveTalent(ResourceLocation nodeId) {
        if (!isNodeUnlocked(nodeId)) {
            return false;
        }

        Map<ResourceLocation, Integer> simulated = new HashMap<>(unlockedTalents);
        int rank = simulated.get(nodeId);
        if (rank <= 1) {
            simulated.remove(nodeId);
        } else {
            simulated.put(nodeId, rank - 1);
        }

        for (Map.Entry<ResourceLocation, Integer> entry : simulated.entrySet()) {
            if (entry.getValue() <= 0) continue;
            TalentNode other = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (other != null && !other.hasPrerequisites(simulated)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasExclusiveConflict(TalentNode node) {
        String group = node.getExclusiveGroup();
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            if (entry.getValue() <= 0) continue;
            if (entry.getKey().equals(node.getId())) continue;
            TalentNode other = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (other != null && group.equals(other.getExclusiveGroup())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 重新计算并应用所有天赋效果
     */
    public void refreshTalentEffects() {
        if (player == null) return;
        TalentEffectManager.applyAllTalents(player, unlockedTalents);
        TalentStatAggregator.applyAggregatedStats(player, unlockedTalents);
        TalentSkillBridge.syncSkillsFromTalents(player, unlockedTalents);
    }
    
    /**
     * 重置所有天赋
     */
    public void resetAllTalents() {
        // 返还所有天赋点
        this.availablePoints += totalPointsSpent;
        this.totalPointsSpent = 0;
        
        // 清空已解锁的天赋
        unlockedTalents.clear();
        
        // 清除天赋效果并撤销天赋技能
        TalentEffectManager.clearTalentEffects(player);
        TalentSkillBridge.syncSkillsFromTalents(player, unlockedTalents);
        
        syncToClient();
        
        EndshopJob.LOGGER.info("[天赋数据] 玩家 {} 重置了所有天赋", player.getName().getString());
    }
    
    /**
     * 获取已解锁的天赋
     */
    public Map<ResourceLocation, Integer> getUnlockedTalents() {
        return new HashMap<>(unlockedTalents);
    }
    
    /**
     * 设置已解锁的天赋（用于从服务器同步）
     */
    public void setUnlockedTalents(Map<ResourceLocation, Integer> talents) {
        this.unlockedTalents.clear();
        this.unlockedTalents.putAll(talents);
    }
    
    /**
     * 获取节点等级
     */
    public int getNodeRank(ResourceLocation nodeId) {
        return unlockedTalents.getOrDefault(nodeId, 0);
    }
    
    /**
     * 检查节点是否已解锁
     */
    public boolean isNodeUnlocked(ResourceLocation nodeId) {
        return unlockedTalents.containsKey(nodeId) && unlockedTalents.get(nodeId) > 0;
    }
    
    /**
     * 同步到客户端
     */
    private void syncToClient() {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            System.out.println("[天赋同步-PlayerTalentData] 开始同步到客户端 - 玩家: " + player.getName().getString() + ", 可用点数: " + availablePoints);
            com.endshop.job.network.TalentSyncPayload.sendToPlayer(serverPlayer, this);
            System.out.println("[天赋同步-PlayerTalentData] 同步包已发送");
        } else {
            System.out.println("[天赋同步-PlayerTalentData] 同步失败 - player不是ServerPlayer或为null: " + (player == null ? "null" : player.getClass().getName()));
        }
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        
        tag.putInt("availablePoints", availablePoints);
        tag.putInt("totalPointsSpent", totalPointsSpent);
        
        // 保存已解锁的天赋
        CompoundTag talentsTag = new CompoundTag();
        for (Map.Entry<ResourceLocation, Integer> entry : unlockedTalents.entrySet()) {
            talentsTag.putInt(entry.getKey().toString(), entry.getValue());
        }
        tag.put("unlockedTalents", talentsTag);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.availablePoints = tag.getInt("availablePoints");
        this.totalPointsSpent = tag.getInt("totalPointsSpent");
        
        // 加载已解锁的天赋
        unlockedTalents.clear();
        CompoundTag talentsTag = tag.getCompound("unlockedTalents");
        for (String key : talentsTag.getAllKeys()) {
            try {
                ResourceLocation nodeId = ResourceLocation.parse(key);
                int rank = talentsTag.getInt(key);
                unlockedTalents.put(nodeId, rank);
            } catch (Exception e) {
                EndshopJob.LOGGER.warn("[天赋数据] 加载天赋节点失败: {}", key);
            }
        }
        
        // 重新应用天赋效果（只在player不为null时执行）
        if (player != null) {
            refreshTalentEffects();
            EndshopJob.LOGGER.debug("[天赋数据] 已加载玩家 {} 的天赋数据", player.getName().getString());
        } else {
            EndshopJob.LOGGER.warn("[天赋数据] 反序列化时player为null，天赋效果将在玩家登录时应用");
        }
    }
}
