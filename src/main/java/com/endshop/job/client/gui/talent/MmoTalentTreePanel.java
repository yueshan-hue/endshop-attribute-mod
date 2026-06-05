package com.endshop.job.client.gui.talent;

import com.endshop.job.talent.extended.TalentBranch;
import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 网游风天赋树主画布：纵向层级、圆形节点、状态变色连线。
 */
public class MmoTalentTreePanel extends AbstractWidget {

    private final TalentTreeViewModel viewModel;
    private final Consumer<TalentNode> onSelectionChanged;

    private TalentBranch branch;
    private List<MmoTalentTreeLayout.NodeSlot> slots = List.of();
    private List<TalentConnection> connections = List.of();
    private int maxTier;
    private double scrollY;
    private int contentHeight;
    private boolean dragging;
    private double dragStartY;
    private double dragStartScroll;

    private TalentNode hoveredNode;
    private TalentNode selectedNode;

    public MmoTalentTreePanel(int x, int y, int width, int height,
                              TalentTreeViewModel viewModel,
                              Consumer<TalentNode> onSelectionChanged) {
        super(x, y, width, height, Component.empty());
        this.viewModel = viewModel;
        this.onSelectionChanged = onSelectionChanged;
    }

    public void setBranch(TalentBranch branch) {
        this.branch = branch;
        rebuild();
    }

    public void rebuild() {
        if (branch == null) {
            slots = List.of();
            connections = List.of();
            return;
        }

        MmoTalentTreeLayout.LayoutResult layout = MmoTalentTreeLayout.layout(
            branch, getX(), getY(), width, height
        );
        slots = layout.nodes();
        maxTier = layout.maxTier();
        contentHeight = layout.contentHeight();

        refreshConnections();
        clampScroll();
    }

    public TalentNode getHoveredNode() {
        return hoveredNode;
    }

    public TalentNode getSelectedNode() {
        return selectedNode != null ? selectedNode : hoveredNode;
    }

    private void clampScroll() {
        double max = Math.max(0, contentHeight - height);
        scrollY = Math.max(0, Math.min(max, scrollY));
    }

    /** 自下而上布局：增大 scrollY 将内容下移，露出更高层级（T5~T9） */
    private int scrolledY(int layoutY) {
        return layoutY + (int) scrollY;
    }

    private void refreshConnections() {
        List<TalentConnection> built = new ArrayList<>();
        for (MmoTalentTreeLayout.NodeSlot slot : slots) {
            TalentNode node = slot.node();
            for (ResourceLocation prereqId : node.getPrerequisites()) {
                MmoTalentTreeLayout.NodeSlot from = MmoTalentTreeLayout.findSlot(slots, prereqId);
                if (from == null) continue;
                TalentConnection.State state = TalentConnection.resolveState(viewModel, from.node(), node);
                built.add(new TalentConnection(
                    from.node().getId(),
                    node.getId(),
                    from.centerX(),
                    scrolledY(from.centerY()),
                    slot.centerX(),
                    scrolledY(slot.centerY()),
                    state
                ));
            }
        }
        connections = built;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = net.minecraft.client.Minecraft.getInstance().font;

        g.fill(getX(), getY(), getX() + width, getY() + height, MmoTalentTheme.PANEL_INNER);
        g.enableScissor(getX(), getY(), getX() + width, getY() + height);

        drawTierGuides(g, font);

        for (TalentConnection connection : connections) {
            TalentConnectionRenderer.drawMmoConnection(g, connection);
        }

        hoveredNode = null;
        for (MmoTalentTreeLayout.NodeSlot slot : slots) {
            int cy = scrolledY(slot.centerY());
            if (cy < getY() - MmoTalentTheme.NODE_SIZE || cy > getY() + height + MmoTalentTheme.NODE_SIZE) {
                continue;
            }

            TalentNode node = slot.node();
            MmoTalentTheme.NodeVisual visual = MmoTalentTheme.resolveVisual(viewModel, node);
            boolean hovered = isOverNode(mouseX, mouseY, slot.centerX(), cy);
            if (hovered) hoveredNode = node;

            MmoTalentTheme.drawNode(
                g, font, slot.centerX(), cy, MmoTalentTheme.NODE_SIZE, visual,
                resolveIcon(node), viewModel.getNodeRank(node.getId()), node.getMaxRank(), hovered
            );
        }

        g.disableScissor();

        if (contentHeight > height) {
            g.drawString(font, "↑ 滚轮/拖拽 可查看 T1~T9", getX() + 4, getY() + height - 10, MmoTalentTheme.TEXT_DIM, false);
        }
    }

    private void drawTierGuides(GuiGraphics g, Font font) {
        int displayTiers = MmoTalentTheme.DISPLAY_TIER_COUNT;
        for (int tier = 0; tier < displayTiers; tier++) {
            int rowY = scrolledY(MmoTalentTreeLayout.tierLabelY(getY(), height, tier));
            if (rowY < getY() - 20 || rowY > getY() + height + 20) continue;

            g.drawString(font, "T" + (tier + 1), getX() + 6, rowY, MmoTalentTheme.TIER_LABEL, false);
            g.fill(getX() + MmoTalentTheme.TIER_LABEL_WIDTH, rowY + 4,
                getX() + width - 4, rowY + 5, 0xFF2A2830);
        }
    }

    private boolean isOverNode(int mouseX, int mouseY, int cx, int cy) {
        int r = MmoTalentTheme.NODE_SIZE / 2 + 2;
        int dx = mouseX - cx;
        int dy = mouseY - cy;
        return dx * dx + dy * dy <= r * r;
    }

    private MmoTalentTreeLayout.NodeSlot hitTest(double mouseX, double mouseY) {
        for (int i = slots.size() - 1; i >= 0; i--) {
            MmoTalentTreeLayout.NodeSlot slot = slots.get(i);
            int cy = scrolledY(slot.centerY());
            if (isOverNode((int) mouseX, (int) mouseY, slot.centerX(), cy)) {
                return slot;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) return false;

        MmoTalentTreeLayout.NodeSlot hit = hitTest(mouseX, mouseY);
        if (hit != null) {
            selectedNode = hit.node();
            onSelectionChanged.accept(selectedNode);
            if (button == 0) {
                TalentTreeActions.allocate(hit.node(), viewModel, this::rebuild);
            } else if (button == 1) {
                TalentTreeActions.remove(hit.node(), viewModel, this::rebuild);
            }
            return true;
        }

        if (button == 0 || button == 2) {
            dragging = true;
            dragStartY = mouseY;
            dragStartScroll = scrollY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            scrollY = dragStartScroll - (mouseY - dragStartY);
            clampScroll();
            refreshConnections();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        this.scrollY += scrollY * 24;
        clampScroll();
        refreshConnections();
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private static String resolveIcon(TalentNode node) {
        String text = (node.getDisplayName().getString() + " " + node.getDescription()).toLowerCase();
        if (node.getTier() == 0) return "★";
        if (text.contains("攻击") || text.contains("战斗")) return "⚔";
        if (text.contains("防御") || text.contains("护甲")) return "⛨";
        if (text.contains("敏捷") || text.contains("速度")) return "»";
        if (text.contains("魔法") || text.contains("魔力")) return "✦";
        if (text.contains("治疗") || text.contains("恢复")) return "♥";
        if (text.contains("技能") || text.contains("冷却")) return "⚡";
        return "●";
    }
}
