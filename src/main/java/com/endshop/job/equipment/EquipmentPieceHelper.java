package com.endshop.job.equipment;

import com.endshop.job.affix.chaos.ChaosModifier;
import com.endshop.job.affix.chaos.ChaosRarity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 装备 NBT 辅助：部位标记、精锻进度
 */
public final class EquipmentPieceHelper {

    public static final String SLOT_KEY = "equipment_slot";
    public static final String REFINE_PROGRESS_KEY = "refine_progress";

    private EquipmentPieceHelper() {}

    public static void tagSlot(ItemStack stack, EquipmentSlotType slotType) {
        if (stack.isEmpty() || slotType == null) {
            return;
        }
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        tag.putString(SLOT_KEY, slotType.getId());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static EquipmentSlotType getSlotType(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        EquipmentSlotType fromTag = EquipmentSlotType.fromId(tag.getString(SLOT_KEY));
        if (fromTag != null) {
            return fromTag;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath();
        if (path.contains("armor") || path.contains("gauntlet") || path.contains("glove")) {
            return path.contains("gauntlet") || path.contains("glove")
                ? EquipmentSlotType.GAUNTLET
                : EquipmentSlotType.ARMOR;
        }
        if (path.contains("accessory") || path.contains("beacon") || path.contains("filter")
            || path.contains("stone") && !path.contains("chaos")) {
            return EquipmentSlotType.ACCESSORY;
        }
        if (stack.getItem() instanceof com.endshop.job.item.weapon.WeaponItem) {
            return EquipmentSlotType.WEAPON;
        }
        return null;
    }

    public static boolean isGoldEquipment(ItemStack stack) {
        return ChaosModifier.getRarity(stack) == ChaosRarity.LEGENDARY;
    }

    public static int getRefineProgress(ItemStack stack, int affixIndex) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (!tag.contains(REFINE_PROGRESS_KEY)) {
            return 0;
        }
        CompoundTag progress = tag.getCompound(REFINE_PROGRESS_KEY);
        return progress.getInt(String.valueOf(affixIndex));
    }

    public static void setRefineProgress(ItemStack stack, int affixIndex, int value) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        CompoundTag progress = tag.contains(REFINE_PROGRESS_KEY)
            ? tag.getCompound(REFINE_PROGRESS_KEY)
            : new CompoundTag();
        progress.putInt(String.valueOf(affixIndex), Math.max(0, Math.min(100, value)));
        tag.put(REFINE_PROGRESS_KEY, progress);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
