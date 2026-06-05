package com.endshop.job.equipment;

import com.endshop.job.affix.chaos.ChaosAffix;
import com.endshop.job.affix.chaos.ChaosModifier;
import com.endshop.job.item.equipment.EquipmentMachineItems;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.RandomSource;

/**
 * 装备精锻机逻辑（金色品质装备属性强化）
 */
public final class EquipmentRefineLogic {

    public static final int SLOT_TARGET = 0;
    public static final int SLOT_SACRIFICE = 1;
    public static final int SLOT_REAGENT = 2;
    public static final int SLOT_COUNT = 3;

    private static final int MAX_REFINE_PROGRESS = 100;
    private static final double SUCCESS_BASE = 0.35;

    private EquipmentRefineLogic() {}

    public static boolean canRefine(ItemStack[] slots) {
        return findRefinePlan(slots).isPresent();
    }

    public static Optional<RefinePlan> findRefinePlan(ItemStack[] slots) {
        if (slots == null || slots.length < SLOT_COUNT) {
            return Optional.empty();
        }

        ItemStack target = slots[SLOT_TARGET];
        ItemStack sacrifice = slots[SLOT_SACRIFICE];
        ItemStack reagent = slots[SLOT_REAGENT];

        if (target.isEmpty() || sacrifice.isEmpty() || reagent.isEmpty()) {
            return Optional.empty();
        }
        if (!EquipmentPieceHelper.isGoldEquipment(target)) {
            return Optional.empty();
        }
        if (!EquipmentPieceHelper.isGoldEquipment(sacrifice)) {
            return Optional.empty();
        }
        if (!reagent.is(EquipmentMachineItems.REFINEMENT_REAGENT.get())) {
            return Optional.empty();
        }

        EquipmentSlotType targetSlot = EquipmentPieceHelper.getSlotType(target);
        EquipmentSlotType sacrificeSlot = EquipmentPieceHelper.getSlotType(sacrifice);
        if (targetSlot == null || sacrificeSlot == null || targetSlot != sacrificeSlot) {
            return Optional.empty();
        }

        List<ChaosAffix> targetAffixes = ChaosModifier.getAffixes(target);
        List<ChaosAffix> sacrificeAffixes = ChaosModifier.getAffixes(sacrifice);
        if (targetAffixes.isEmpty()) {
            return Optional.empty();
        }

        for (int i = 0; i < targetAffixes.size(); i++) {
            ChaosAffix targetAffix = targetAffixes.get(i);
            for (ChaosAffix sacrificeAffix : sacrificeAffixes) {
                if (sameAffixType(targetAffix, sacrificeAffix)
                    && sacrificeAffix.getValue() >= targetAffix.getValue()) {
                    return Optional.of(new RefinePlan(i, targetAffix, sacrificeAffix));
                }
            }
        }
        return Optional.empty();
    }

    public static boolean performRefine(ItemStack[] slots, RandomSource random) {
        Optional<RefinePlan> planOpt = findRefinePlan(slots);
        if (planOpt.isEmpty()) {
            return false;
        }

        RefinePlan plan = planOpt.get();
        ItemStack target = slots[SLOT_TARGET];
        int progress = EquipmentPieceHelper.getRefineProgress(target, plan.affixIndex());
        boolean guaranteed = progress >= MAX_REFINE_PROGRESS;
        boolean success = guaranteed || random.nextDouble() < SUCCESS_BASE + progress * 0.005;

        slots[SLOT_SACRIFICE].shrink(1);
        slots[SLOT_REAGENT].shrink(1);

        if (success) {
            List<ChaosAffix> affixes = ChaosModifier.getAffixes(target);
            ChaosAffix affix = affixes.get(plan.affixIndex());
            affix.setValue(affix.getValue() * 1.06);
            ChaosModifier.saveToCustomData(
                target,
                ChaosModifier.getRarity(target),
                affixes,
                ChaosModifier.getItemLevel(target)
            );
            EquipmentPieceHelper.setRefineProgress(target, plan.affixIndex(), 0);
        } else {
            EquipmentPieceHelper.setRefineProgress(
                target,
                plan.affixIndex(),
                Math.min(MAX_REFINE_PROGRESS, progress + 20)
            );
        }
        return success;
    }

    private static boolean sameAffixType(ChaosAffix a, ChaosAffix b) {
        if (a.getType() != null && b.getType() != null) {
            return a.getType() == b.getType();
        }
        if (a.getType() == null && b.getType() == null) {
            return a.getCustomName() != null && a.getCustomName().equals(b.getCustomName());
        }
        return false;
    }

    public record RefinePlan(int affixIndex, ChaosAffix targetAffix, ChaosAffix sacrificeAffix) {}
}
