package com.endshop.job.item.gem;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 宝石槽数据系统
 *
 * <p>存储结构（CustomData 内部）：
 * <pre>
 *   GemSocket: {
 *     slots: 3,                     // 槽位总数 1~4
 *     gems: ["ruby","", "sapphire"] // 各槽内容（空串 = 空槽）
 *   }
 * </pre>
 *
 * <p>使用流程：
 * <ol>
 *   <li>打开符文镶嵌 GUI（RuneSocketScreen）后，同样可镶嵌宝石</li>
 *   <li>客户端发包 → 服务端调用 {@link #insertGem} / {@link #removeGem}</li>
 *   <li>{@link GemEffectHandler} 在每次玩家受伤/Tick 时读取所有装备槽的宝石并叠加属性</li>
 * </ol>
 */
public class GemSocketSystem {

    // NBT 键名
    public static final String KEY_ROOT = "GemSocket";
    public static final String KEY_SLOTS = "slots";
    public static final String KEY_GEMS  = "gems";

    /** 最大可开槽数量 */
    public static final int MAX_SLOTS = 4;

    // ─────────────────────── 槽位读写 ───────────────────────

    /**
     * 获取物品当前宝石槽数（0 = 未开槽）
     */
    public static int getSlotCount(ItemStack stack) {
        CompoundTag root = readRoot(stack);
        return root != null ? root.getInt(KEY_SLOTS) : 0;
    }

    /**
     * 设置物品的宝石槽数（用于装备生成时随机开槽）
     *
     * @param count 1 ~ MAX_SLOTS
     */
    public static void setSlotCount(ItemStack stack, int count) {
        count = Math.max(0, Math.min(count, MAX_SLOTS));
        CompoundTag root = getOrCreateRoot(stack);
        int old = root.getInt(KEY_SLOTS);

        // 若增加槽位，补空字符串占位
        ListTag gemList = root.contains(KEY_GEMS, Tag.TAG_LIST)
                ? root.getList(KEY_GEMS, Tag.TAG_STRING)
                : new ListTag();
        while (gemList.size() < count) {
            gemList.add(StringTag.valueOf(""));
        }
        // 若减少槽位，截断（移除末尾）
        while (gemList.size() > count) {
            gemList.remove(gemList.size() - 1);
        }

        root.putInt(KEY_SLOTS, count);
        root.put(KEY_GEMS, gemList);
        writeRoot(stack, root);
    }

    /**
     * 读取各槽宝石（空槽返回 null）
     */
    public static List<GemType> getGems(ItemStack stack) {
        CompoundTag root = readRoot(stack);
        if (root == null) return Collections.emptyList();

        int slots = root.getInt(KEY_SLOTS);
        if (slots == 0) return Collections.emptyList();

        ListTag gemList = root.getList(KEY_GEMS, Tag.TAG_STRING);
        List<GemType> result = new ArrayList<>(slots);
        for (int i = 0; i < slots; i++) {
            String id = i < gemList.size() ? gemList.getString(i) : "";
            result.add(id.isEmpty() ? null : GemType.fromId(id));
        }
        return result;
    }

    /**
     * 向指定槽位镶嵌宝石
     *
     * @return true = 成功；false = 槽位已占用 / 越界
     */
    public static boolean insertGem(ItemStack stack, int slotIndex, GemType gemType) {
        CompoundTag root = getOrCreateRoot(stack);
        int slots = root.getInt(KEY_SLOTS);
        if (slotIndex < 0 || slotIndex >= slots) return false;

        ListTag gemList = root.getList(KEY_GEMS, Tag.TAG_STRING);
        // 确保 list 长度足够
        while (gemList.size() <= slotIndex) gemList.add(StringTag.valueOf(""));

        if (!gemList.getString(slotIndex).isEmpty()) return false; // 已有宝石

        gemList.set(slotIndex, StringTag.valueOf(gemType.getId()));
        root.put(KEY_GEMS, gemList);
        writeRoot(stack, root);
        return true;
    }

    /**
     * 取出指定槽位的宝石（返回被取出的 GemType，若槽为空返回 null）
     */
    public static GemType removeGem(ItemStack stack, int slotIndex) {
        CompoundTag root = readRoot(stack);
        if (root == null) return null;
        int slots = root.getInt(KEY_SLOTS);
        if (slotIndex < 0 || slotIndex >= slots) return null;

        ListTag gemList = root.getList(KEY_GEMS, Tag.TAG_STRING);
        if (slotIndex >= gemList.size()) return null;

        String id = gemList.getString(slotIndex);
        if (id.isEmpty()) return null;

        GemType removed = GemType.fromId(id);
        gemList.set(slotIndex, StringTag.valueOf(""));
        root.put(KEY_GEMS, gemList);
        writeRoot(stack, root);
        return removed;
    }

    /**
     * 是否有任何宝石槽（快速判断）
     */
    public static boolean hasAnySocket(ItemStack stack) {
        return getSlotCount(stack) > 0;
    }

    /**
     * 计算所有已镶嵌宝石对指定 StatType 的总加成
     */
    public static double getTotalStatBonus(ItemStack stack, GemStatType statType) {
        double total = 0.0;
        for (GemType gem : getGems(stack)) {
            if (gem != null && gem.getStatType() == statType) {
                total += gem.getMaxValue(); // 简化：以最大值计算（可改为存储随机值）
            }
        }
        return total;
    }

    /**
     * 生成 Tooltip 行，显示每个槽位的内容
     */
    public static List<Component> buildSocketTooltip(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        List<GemType> gems = getGems(stack);
        if (gems.isEmpty()) return lines;

        lines.add(Component.literal("§7── 宝石槽 ──"));
        for (int i = 0; i < gems.size(); i++) {
            GemType gem = gems.get(i);
            if (gem == null) {
                lines.add(Component.literal("§8  [" + (i + 1) + "] §7空槽（可镶嵌宝石）"));
            } else {
                lines.add(Component.literal("§8  [" + (i + 1) + "] " + gem.buildTooltipLine(gem.getMaxValue())));
            }
        }
        return lines;
    }

    // ─────────────────────── NBT 工具 ───────────────────────

    private static CompoundTag readRoot(ItemStack stack) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        return tag.contains(KEY_ROOT, Tag.TAG_COMPOUND) ? tag.getCompound(KEY_ROOT) : null;
    }

    private static CompoundTag getOrCreateRoot(ItemStack stack) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        if (!tag.contains(KEY_ROOT, Tag.TAG_COMPOUND)) {
            tag.put(KEY_ROOT, new CompoundTag());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return tag.getCompound(KEY_ROOT);
    }

    private static void writeRoot(ItemStack stack, CompoundTag root) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        tag.put(KEY_ROOT, root);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
