package com.endshop.job.equipment;

import com.endshop.job.affix.chaos.ChaosRarity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 装备制造模板配方
 */
public final class EquipmentTemplateRegistry {

    public record ForgeRecipe(
        ResourceLocation resultItem,
        EquipmentSlotType slotType,
        int componentCost,
        int ticketCost,
        int resultLevel,
        ChaosRarity resultRarity
    ) {}

    private static final Map<ResourceLocation, ForgeRecipe> RECIPES = new HashMap<>();

    static {
        register("basic_armor_template",
            "endshopattribute:basic_armor", EquipmentSlotType.ARMOR, 3, 1, 20, ChaosRarity.RARE);
        register("light_armor_template",
            "endshopattribute:light_armor", EquipmentSlotType.ARMOR, 4, 1, 30, ChaosRarity.RARE);
        register("heavy_armor_template",
            "endshopattribute:heavy_armor", EquipmentSlotType.ARMOR, 5, 2, 40, ChaosRarity.LEGENDARY);
        register("tactical_gauntlets_template",
            "endshopattribute:tactical_gauntlets", EquipmentSlotType.GAUNTLET, 3, 1, 25, ChaosRarity.RARE);
        register("locator_beacon_template",
            "endshopattribute:locator_beacon", EquipmentSlotType.ACCESSORY, 2, 1, 15, ChaosRarity.UNCOMMON);
        register("steel_blade_template",
            "endshopattribute:steel_blade", EquipmentSlotType.WEAPON, 4, 1, 35, ChaosRarity.RARE);
        register("arcane_staff_template",
            "endshopattribute:arcane_staff", EquipmentSlotType.WEAPON, 4, 1, 35, ChaosRarity.RARE);
    }

    private static void register(
        String templateId,
        String resultItem,
        EquipmentSlotType slotType,
        int componentCost,
        int ticketCost,
        int resultLevel,
        ChaosRarity resultRarity
    ) {
        RECIPES.put(
            ResourceLocation.fromNamespaceAndPath("endshopattribute", templateId),
            new ForgeRecipe(
                ResourceLocation.parse(resultItem),
                slotType,
                componentCost,
                ticketCost,
                resultLevel,
                resultRarity
            )
        );
    }

    public static Optional<ForgeRecipe> find(ResourceLocation templateId) {
        return Optional.ofNullable(RECIPES.get(templateId));
    }

    public static Optional<ForgeRecipe> find(Item templateItem) {
        return find(BuiltInRegistries.ITEM.getKey(templateItem));
    }

    private EquipmentTemplateRegistry() {}
}
