package com.endshop.job.client.gui.talent;

import com.endshop.job.talent.extended.ExtendedTalentTree;
import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * 天赋树 UI 状态模型 — 客户端展示与乐观更新。
 */
public class TalentTreeViewModel {

    private int availablePoints;
    private final Map<ResourceLocation, Integer> nodeRanks = new HashMap<>();

    public int getAvailablePoints() {
        return availablePoints;
    }

    public int getNodeRank(ResourceLocation id) {
        return nodeRanks.getOrDefault(id, 0);
    }

    public boolean isUnlocked(ResourceLocation id) {
        return getNodeRank(id) > 0;
    }

    public boolean canUnlock(TalentNode node) {
        if (availablePoints <= 0 || node == null) return false;
        if (getNodeRank(node.getId()) >= node.getMaxRank()) return false;
        if (node.getExclusiveGroup() != null) {
            for (Map.Entry<ResourceLocation, Integer> entry : nodeRanks.entrySet()) {
                if (entry.getValue() <= 0) continue;
                if (entry.getKey().equals(node.getId())) continue;
                TalentNode other = ExtendedTalentTree.getInstance().getNode(entry.getKey());
                if (other != null && node.getExclusiveGroup().equals(other.getExclusiveGroup())) {
                    return false;
                }
            }
        }
        return node.hasPrerequisites(nodeRanks);
    }

    public boolean canRemove(ResourceLocation nodeId) {
        if (!isUnlocked(nodeId)) return false;
        Map<ResourceLocation, Integer> simulated = new HashMap<>(nodeRanks);
        int rank = simulated.get(nodeId);
        if (rank <= 1) simulated.remove(nodeId);
        else simulated.put(nodeId, rank - 1);

        for (Map.Entry<ResourceLocation, Integer> entry : simulated.entrySet()) {
            if (entry.getValue() <= 0) continue;
            TalentNode other = ExtendedTalentTree.getInstance().getNode(entry.getKey());
            if (other != null && !other.hasPrerequisites(simulated)) {
                return false;
            }
        }
        return true;
    }

    public void syncFromServer(int points, Map<ResourceLocation, Integer> ranks) {
        this.availablePoints = points;
        this.nodeRanks.clear();
        this.nodeRanks.putAll(ranks);
    }

    public void loadFromPlayer() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) return;
        var data = com.endshop.job.talent.extended.TalentAttachments.getPlayerTalentData(mc.player);
        syncFromServer(data.getAvailablePoints(), data.getUnlockedTalents());
    }

    public void optimisticAllocate(TalentNode node) {
        if (!canUnlock(node)) return;
        ResourceLocation id = node.getId();
        nodeRanks.put(id, getNodeRank(id) + 1);
        availablePoints--;
    }

    public void optimisticRemove(TalentNode node) {
        if (!canRemove(node.getId())) return;
        int rank = getNodeRank(node.getId());
        if (rank <= 1) nodeRanks.remove(node.getId());
        else nodeRanks.put(node.getId(), rank - 1);
        availablePoints++;
    }

    public Map<ResourceLocation, Integer> getNodeRanks() {
        return Map.copyOf(nodeRanks);
    }
}
