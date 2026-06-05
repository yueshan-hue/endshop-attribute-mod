package com.endshop.job.client.gui.talent;

import com.endshop.job.config.TalentTreeConfig;
import com.endshop.job.network.TalentTreeClickPayload;
import com.endshop.job.talent.extended.ExtendedTalentTree;
import com.endshop.job.talent.extended.TalentBranch;
import com.endshop.job.talent.extended.TalentBranch.BranchType;
import com.endshop.job.talent.extended.TalentNode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 网游常见天赋树界面：居中金框面板、顶部分页、纵向层级树、右侧详情栏。
 */
public class TalentTreeScreen extends AbstractContainerScreen<TalentTreeMenu> {

    private static final int PANEL_W = 420;
    private static final int PANEL_H = 280;
    private static final int HEADER_H = 52;
    private static final int FOOTER_H = 28;
    private static final int DETAIL_W = 118;
    private static final int TAB_H = 24;

    private final TalentTreeViewModel viewModel = new TalentTreeViewModel();
    private final List<TalentBranch> branchList = new ArrayList<>();

    private TalentBranch selectedBranch;
    private MmoTalentTreePanel treePanel;
    private int panelLeft;
    private int panelTop;

    public TalentTreeScreen(TalentTreeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = PANEL_W;
        this.imageHeight = PANEL_H;
    }

    @Override
    protected void init() {
        super.init();
        viewModel.loadFromPlayer();

        branchList.clear();
        branchList.addAll(ExtendedTalentTree.getInstance().getAllBranches());
        if (selectedBranch == null && !branchList.isEmpty()) {
            selectedBranch = branchList.getFirst();
        }

        panelLeft = (width - PANEL_W) / 2;
        panelTop = (height - PANEL_H) / 2;

        int treeX = panelLeft + 8;
        int treeY = panelTop + HEADER_H + 4;
        int treeW = PANEL_W - DETAIL_W - 20;
        int treeH = PANEL_H - HEADER_H - FOOTER_H - 8;

        treePanel = new MmoTalentTreePanel(treeX, treeY, treeW, treeH, viewModel, node -> {});
        treePanel.setBranch(selectedBranch);
        addRenderableWidget(treePanel);

        addRenderableWidget(Button.builder(Component.literal("重置天赋"), btn -> {
            TalentTreeClickPayload.sendReset();
            viewModel.loadFromPlayer();
            treePanel.rebuild();
        }).bounds(panelLeft + PANEL_W / 2 - 40, panelTop + PANEL_H - FOOTER_H + 2, 80, 20).build());
    }

    private void selectBranch(TalentBranch branch) {
        selectedBranch = branch;
        if (treePanel != null) {
            treePanel.setBranch(branch);
        }
    }

    private String branchLabel(TalentBranch branch) {
        for (TalentTreeConfig.BranchConfig cfg : TalentTreeConfig.getInstance().branches) {
            if (cfg.id.equals(branch.getId())) return cfg.name;
        }
        return branch.getType() == BranchType.COMBAT ? "战斗" : branch.getName();
    }

    private int spentPoints() {
        return viewModel.getNodeRanks().values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(0, 0, width, height, MmoTalentTheme.OVERLAY);
        MmoTalentTheme.drawPanelFrame(g, panelLeft, panelTop, PANEL_W, PANEL_H);

        Component title = Component.translatable("gui.endshopattribute.talent_tree.title");
        g.drawCenteredString(font, title, panelLeft + PANEL_W / 2, panelTop + 8, MmoTalentTheme.GOLD_BRIGHT);

        MmoTalentTheme.drawPointsBar(g, font,
            panelLeft + 12, panelTop + 24, PANEL_W - 24,
            viewModel.getAvailablePoints(), spentPoints());

        renderTabs(g, mouseX, mouseY);
        renderDetailPanel(g);
    }

    private void renderTabs(GuiGraphics g, int mouseX, int mouseY) {
        int tabY = panelTop + HEADER_H - TAB_H;
        int tabW = Math.min(62, (PANEL_W - 16) / Math.max(1, branchList.size()));
        int startX = panelLeft + 8;

        for (int i = 0; i < branchList.size(); i++) {
            TalentBranch branch = branchList.get(i);
            int tx = startX + i * (tabW + 2);
            boolean selected = selectedBranch != null && selectedBranch.getId().equals(branch.getId());
            MmoTalentTheme.drawTab(g, font, branchLabel(branch), tx, tabY, tabW, TAB_H, selected);
        }
    }

    private void renderDetailPanel(GuiGraphics g) {
        int dx = panelLeft + PANEL_W - DETAIL_W - 8;
        int dy = panelTop + HEADER_H + 4;
        int dh = PANEL_H - HEADER_H - FOOTER_H - 8;

        TalentNode node = treePanel != null ? treePanel.getSelectedNode() : null;
        if (node == null) {
            MmoTalentTheme.drawEmptyDetail(g, font, dx, dy, DETAIL_W, dh);
            return;
        }

        int rank = viewModel.getNodeRank(node.getId());
        boolean unlocked = rank > 0;
        boolean canUnlock = viewModel.canUnlock(node);

        Component status;
        if (rank >= node.getMaxRank()) {
            status = Component.literal("已满级");
        } else if (unlocked) {
            status = Component.literal("已学习 " + rank + "/" + node.getMaxRank());
        } else if (canUnlock) {
            status = Component.literal("可学习");
        } else {
            status = Component.literal("条件未满足");
        }

        MmoTalentTheme.drawDetailPanel(g, font, dx, dy, DETAIL_W, dh,
            node.getDisplayName(),
            Component.literal(node.getDescription()),
            status,
            canUnlock || viewModel.canRemove(node.getId()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int tabY = panelTop + HEADER_H - TAB_H;
            int tabW = Math.min(62, (PANEL_W - 16) / Math.max(1, branchList.size()));
            int startX = panelLeft + 8;

            for (int i = 0; i < branchList.size(); i++) {
                int tx = startX + i * (tabW + 2);
                if (mouseX >= tx && mouseX < tx + tabW && mouseY >= tabY && mouseY < tabY + TAB_H) {
                    selectBranch(branchList.get(i));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (treePanel != null && treePanel.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public void syncTalentDataFromServer(int availablePoints, Map<ResourceLocation, Integer> ranks) {
        viewModel.syncFromServer(availablePoints, ranks);
        if (treePanel != null) {
            treePanel.rebuild();
        }
    }
}
