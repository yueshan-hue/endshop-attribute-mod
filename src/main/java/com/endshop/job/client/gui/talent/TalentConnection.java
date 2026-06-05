package com.endshop.job.client.gui.talent;

import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.resources.ResourceLocation;

/**
 * 天赋节点之间的连线及其解锁状态。
 */
public record TalentConnection(
    ResourceLocation fromId,
    ResourceLocation toId,
    int x1, int y1,
    int x2, int y2,
    State state
) {
    public enum State {
        /** 两端均已解锁 — 高亮路径 */
        ACTIVE,
        /** 前置已解锁，目标未解锁 — 可延伸路径 */
        AVAILABLE,
        /** 前置未解锁 — 暗淡路径 */
        LOCKED
    }

    public static State resolveState(TalentTreeViewModel model, TalentNode from, TalentNode to) {
        boolean fromUnlocked = model.isUnlocked(from.getId());
        boolean toUnlocked = model.isUnlocked(to.getId());
        if (fromUnlocked && toUnlocked) return State.ACTIVE;
        if (fromUnlocked) return State.AVAILABLE;
        return State.LOCKED;
    }
}
