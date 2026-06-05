package com.endshop.job.client.gui.talent;

import com.endshop.job.talent.extended.TalentBranch;
import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 网游常见「自下而上、按层展开」的天赋树布局（T1~T9 固定九层）。
 */
public final class MmoTalentTreeLayout {

    public record NodeSlot(TalentNode node, int centerX, int centerY, int tier) {}

    public record LayoutResult(List<NodeSlot> nodes, int maxTier, int contentHeight) {}

    private MmoTalentTreeLayout() {}

    public static LayoutResult layout(TalentBranch branch, int treeX, int treeY, int treeWidth, int treeHeight) {
        Map<Integer, List<TalentNode>> byTier = new HashMap<>();
        for (TalentNode node : branch.getNodes()) {
            byTier.computeIfAbsent(node.getTier(), t -> new ArrayList<>()).add(node);
        }

        int displayMaxTier = MmoTalentTheme.DISPLAY_TIER_COUNT - 1;

        int usableW = treeWidth - MmoTalentTheme.TIER_LABEL_WIDTH - 8;
        int baseX = treeX + MmoTalentTheme.TIER_LABEL_WIDTH;
        int baseY = treeY + treeHeight - MmoTalentTheme.NODE_SIZE / 2 - 12;

        List<NodeSlot> slots = new ArrayList<>();
        for (int tier = 0; tier <= displayMaxTier; tier++) {
            List<TalentNode> tierNodes = byTier.getOrDefault(tier, List.of());
            tierNodes = new ArrayList<>(tierNodes);
            tierNodes.sort(Comparator.comparing(n -> n.getId().getPath()));

            int count = tierNodes.size();
            if (count == 0) continue;

            int cy = baseY - tier * MmoTalentTheme.TIER_ROW_HEIGHT;
            int spacing = count > 1
                ? Math.min(64, (usableW - MmoTalentTheme.NODE_SIZE) / (count - 1))
                : 0;
            int rowWidth = count > 1 ? spacing * (count - 1) + MmoTalentTheme.NODE_SIZE : MmoTalentTheme.NODE_SIZE;
            int startX = baseX + (usableW - rowWidth) / 2 + MmoTalentTheme.NODE_SIZE / 2;

            for (int i = 0; i < count; i++) {
                int cx = count == 1 ? baseX + usableW / 2 : startX + i * spacing;
                slots.add(new NodeSlot(tierNodes.get(i), cx, cy, tier));
            }
        }

        int contentHeight = displayMaxTier * MmoTalentTheme.TIER_ROW_HEIGHT + MmoTalentTheme.NODE_SIZE + 32;
        return new LayoutResult(slots, displayMaxTier, contentHeight);
    }

    public static NodeSlot findSlot(List<NodeSlot> slots, ResourceLocation id) {
        for (NodeSlot slot : slots) {
            if (slot.node().getId().equals(id)) return slot;
        }
        return null;
    }

    public static int tierLabelY(int treeY, int treeHeight, int tier) {
        int baseY = treeY + treeHeight - MmoTalentTheme.NODE_SIZE / 2 - 12;
        return baseY - tier * MmoTalentTheme.TIER_ROW_HEIGHT - 4;
    }
}
