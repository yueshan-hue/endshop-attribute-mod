package com.endshop.job.client.gui.talent;

import com.endshop.job.talent.extended.ExtendedTalentTree;
import com.endshop.job.talent.extended.TalentBranch;
import com.endshop.job.talent.extended.TalentNode;

/**
 * 天赋树网络操作与 buttonId 编码。
 */
public final class TalentTreeActions {

    private TalentTreeActions() {}

    public static int computeButtonId(TalentNode node) {
        TalentBranch branch = ExtendedTalentTree.getInstance().getBranch(node.getBranchId());
        if (branch == null) return -1;

        int branchIndex = 0;
        for (TalentBranch b : ExtendedTalentTree.getInstance().getAllBranches()) {
            if (b.getId().equals(branch.getId())) break;
            branchIndex++;
        }

        var tierNodes = branch.getNodesByTier(node.getTier());
        int nodeIndex = -1;
        for (int i = 0; i < tierNodes.size(); i++) {
            if (tierNodes.get(i).getId().equals(node.getId())) {
                nodeIndex = i;
                break;
            }
        }
        if (nodeIndex < 0) return -1;
        return 100 + branchIndex * 100 + node.getTier() * 10 + nodeIndex;
    }

    public static void allocate(TalentNode node, TalentTreeViewModel viewModel, Runnable onChanged) {
        if (!viewModel.canUnlock(node)) return;
        viewModel.optimisticAllocate(node);
        com.endshop.job.network.TalentTreeClickPayload.sendNodeClick(computeButtonId(node));
        onChanged.run();
    }

    public static void remove(TalentNode node, TalentTreeViewModel viewModel, Runnable onChanged) {
        if (!viewModel.canRemove(node.getId())) return;
        viewModel.optimisticRemove(node);
        com.endshop.job.network.TalentTreeClickPayload.sendNodeRemove(computeButtonId(node));
        onChanged.run();
    }
}
