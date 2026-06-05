package com.endshop.job.item.equipment;

import com.endshop.job.EndshopJob;
import com.endshop.job.block.machine.ModMachineBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 装备制造/精锻相关物品
 */
public final class EquipmentMachineItems {

    public static final DeferredRegister.Items ITEMS =
        DeferredRegister.createItems(EndshopJob.MODID);

    public static final DeferredItem<Item> DISPATCH_TICKET =
        ITEMS.register("dispatch_ticket", () -> new Item(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> EQUIPMENT_COMPONENT =
        ITEMS.register("equipment_component", () -> new Item(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> REFINEMENT_REAGENT =
        ITEMS.register("refinement_reagent", () -> new Item(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> BASIC_ARMOR_TEMPLATE =
        ITEMS.register("basic_armor_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> LIGHT_ARMOR_TEMPLATE =
        ITEMS.register("light_armor_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> HEAVY_ARMOR_TEMPLATE =
        ITEMS.register("heavy_armor_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> TACTICAL_GAUNTLETS_TEMPLATE =
        ITEMS.register("tactical_gauntlets_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> LOCATOR_BEACON_TEMPLATE =
        ITEMS.register("locator_beacon_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> STEEL_BLADE_TEMPLATE =
        ITEMS.register("steel_blade_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> ARCANE_STAFF_TEMPLATE =
        ITEMS.register("arcane_staff_template", () -> new EquipmentTemplateItem(new Item.Properties()));

    public static final DeferredItem<Item> EQUIPMENT_FORGE =
        ITEMS.register("equipment_forge",
            () -> new BlockItem(ModMachineBlocks.EQUIPMENT_FORGE.get(), new Item.Properties()));

    public static final DeferredItem<Item> EQUIPMENT_REFINE =
        ITEMS.register("equipment_refine",
            () -> new BlockItem(ModMachineBlocks.EQUIPMENT_REFINE.get(), new Item.Properties()));

    private EquipmentMachineItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
