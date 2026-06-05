package com.endshop.job.equipment;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.chaos.ChaosAffix;
import com.endshop.job.affix.chaos.ChaosModifier;
import com.endshop.job.affix.chaos.ChaosRarity;
import com.endshop.job.item.equipment.EquipmentMachineItems;
import com.endshop.job.item.equipment.EquipmentTemplateItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * 装备制造机逻辑
 */
public final class EquipmentForgeLogic {

    public static final int SLOT_TEMPLATE = 0;
    public static final int SLOT_TICKET = 1;
    public static final int SLOT_COMPONENT_START = 2;
    public static final int SLOT_COMPONENT_COUNT = 3;
    public static final int SLOT_OUTPUT = 5;
    public static final int SLOT_COUNT = 6;

    private EquipmentForgeLogic() {}

    public static boolean canForge(ItemStack[] slots) {
        return buildPreview(slots).isPresent();
    }

    public static Optional<ItemStack> buildPreview(ItemStack[] slots) {
        if (slots == null || slots.length < SLOT_COUNT) {
            return Optional.empty();
        }
        if (!slots[SLOT_OUTPUT].isEmpty()) {
            return Optional.empty();
        }

        ItemStack template = slots[SLOT_TEMPLATE];
        if (!(template.getItem() instanceof EquipmentTemplateItem)) {
            return Optional.empty();
        }

        Optional<EquipmentTemplateRegistry.ForgeRecipe> recipe =
            EquipmentTemplateRegistry.find(template.getItem());
        if (recipe.isEmpty()) {
            return Optional.empty();
        }

        EquipmentTemplateRegistry.ForgeRecipe forgeRecipe = recipe.get();
        if (countTicket(slots) < forgeRecipe.ticketCost()) {
            return Optional.empty();
        }
        if (countComponent(slots) < forgeRecipe.componentCost()) {
            return Optional.empty();
        }

        Item resultItem = BuiltInRegistries.ITEM.get(forgeRecipe.resultItem());
        if (resultItem == null || resultItem == Items.AIR) {
            return Optional.empty();
        }

        ItemStack preview = new ItemStack(resultItem);
        Random random = new Random(template.hashCode() ^ forgeRecipe.resultItem().hashCode());
        ChaosModifier.applyChaosAffixes(preview, forgeRecipe.resultLevel(), random);
        forceRarity(preview, forgeRecipe.resultRarity());
        EquipmentPieceHelper.tagSlot(preview, forgeRecipe.slotType());
        return Optional.of(preview);
    }

    public static void consumeInputsAndForge(ItemStack[] slots, Level level) {
        Optional<ItemStack> preview = buildPreview(slots);
        if (preview.isEmpty()) {
            return;
        }

        EquipmentTemplateRegistry.ForgeRecipe recipe =
            EquipmentTemplateRegistry.find(slots[SLOT_TEMPLATE].getItem()).orElseThrow();

        slots[SLOT_TEMPLATE].shrink(1);
        consumeTicket(slots, recipe.ticketCost());
        consumeComponent(slots, recipe.componentCost());
        slots[SLOT_OUTPUT] = preview.get();

        if (level != null) {
            EndshopJob.LOGGER.debug("[装备制造] 产出 {}", BuiltInRegistries.ITEM.getKey(slots[SLOT_OUTPUT].getItem()));
        }
    }

    private static void forceRarity(ItemStack stack, ChaosRarity rarity) {
        List<ChaosAffix> affixes = ChaosModifier.getAffixes(stack);
        ChaosModifier.saveToCustomData(stack, rarity, affixes, ChaosModifier.getItemLevel(stack));
        ChaosModifier.updateItemName(stack, rarity);
    }

    private static int countTicket(ItemStack[] slots) {
        ItemStack ticket = slots[SLOT_TICKET];
        if (ticket.isEmpty() || !ticket.is(EquipmentMachineItems.DISPATCH_TICKET.get())) {
            return 0;
        }
        return ticket.getCount();
    }

    private static int countComponent(ItemStack[] slots) {
        int count = 0;
        for (int i = SLOT_COMPONENT_START; i < SLOT_COMPONENT_START + SLOT_COMPONENT_COUNT; i++) {
            ItemStack stack = slots[i];
            if (!stack.isEmpty() && stack.is(EquipmentMachineItems.EQUIPMENT_COMPONENT.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeTicket(ItemStack[] slots, int amount) {
        ItemStack ticket = slots[SLOT_TICKET];
        if (!ticket.isEmpty() && ticket.is(EquipmentMachineItems.DISPATCH_TICKET.get())) {
            ticket.shrink(Math.min(amount, ticket.getCount()));
        }
    }

    private static void consumeComponent(ItemStack[] slots, int amount) {
        int remaining = amount;
        for (int i = SLOT_COMPONENT_START; i < SLOT_COMPONENT_START + SLOT_COMPONENT_COUNT; i++) {
            if (remaining <= 0) {
                break;
            }
            ItemStack stack = slots[i];
            if (stack.isEmpty() || !stack.is(EquipmentMachineItems.EQUIPMENT_COMPONENT.get())) {
                continue;
            }
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
    }
}
