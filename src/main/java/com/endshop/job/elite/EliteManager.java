package com.endshop.job.elite;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.OperatorListData;
import com.endshop.job.data.OperatorDataAttachment.OperatorSaveData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * 精英化管理器
 *
 * 精英化规则（不改变外貌，只提升等级上限）：
 *   精英0 → 精英1：需要等级达到20（精英0上限）
 *   精英1 → 精英2：需要等级达到40（精英1上限）
 *   精英2 → 精英3：需要等级达到60（精英2上限）
 *   精英3 为最终阶段，等级上限80
 *
 * 每个精英化阶段需要消耗材料（从背包消耗）。
 */
public class EliteManager {

    /**
     * 精英化材料需求表
     * Map< eliteStage（目标阶段）, Map< itemId, count > >
     */
    private static final Map<Integer, Map<String, Integer>> ELITE_REQUIREMENTS = new HashMap<>();

    static {
        // 精英0 → 精英1
        Map<String, Integer> elite1 = new HashMap<>();
        elite1.put("endshopattribute:chip_basic", 4);
        elite1.put("endshopattribute:orirock_cube", 5);
        ELITE_REQUIREMENTS.put(1, elite1);

        // 精英1 → 精英2
        Map<String, Integer> elite2 = new HashMap<>();
        elite2.put("endshopattribute:chip_advanced", 3);
        elite2.put("endshopattribute:elite_material_1", 4);
        ELITE_REQUIREMENTS.put(2, elite2);

        // 精英2 → 精英3
        Map<String, Integer> elite3 = new HashMap<>();
        elite3.put("endshopattribute:chip_supreme", 2);
        elite3.put("endshopattribute:elite_material_2", 3);
        elite3.put("endshopattribute:elite_material_3", 2);
        ELITE_REQUIREMENTS.put(3, elite3);
    }

    /**
     * 尝试对指定干员进行精英化
     *
     * @param player     操作的玩家
     * @param operatorId 干员ID
     * @return 精英化结果
     */
    public static EliteResult tryElite(Player player, String operatorId) {
        OperatorListData listData = OperatorDataAttachment.getOperatorData(player);
        OperatorSaveData opData = listData.getOperator(operatorId);

        if (opData == null) {
            return EliteResult.fail("干员未解锁");
        }

        if (!opData.canElite()) {
            if (opData.eliteStage >= 3) {
                return EliteResult.fail("已达到最高精英阶段");
            }
            int levelCap = opData.getLevelCap();
            return EliteResult.fail("需要等级达到 " + levelCap + " 才能精英化（当前等级: " + opData.level + "）");
        }

        int targetElite = opData.eliteStage + 1;
        Map<String, Integer> requirements = ELITE_REQUIREMENTS.get(targetElite);

        if (requirements != null && !player.isCreative()) {
            // 检查材料是否足够
            if (!hasEnoughMaterials(player, requirements)) {
                String needed = buildRequirementText(requirements);
                return EliteResult.fail("材料不足，需要：" + needed);
            }
            // 消耗材料
            consumeMaterials(player, requirements);
        }

        // 执行精英化
        boolean success = opData.performElite();
        if (success) {
            EndshopJob.LOGGER.info("[精英化] 玩家 {} 的干员 {} 精英化至精英{}",
                    player.getName().getString(), operatorId, opData.eliteStage);
            player.sendSystemMessage(Component.literal(
                    "§6[精英化] §f干员 §e" + operatorId + " §f精英化成功！等级上限提升至 §a" +
                    opData.getLevelCap()));
            return EliteResult.success(opData.eliteStage);
        } else {
            return EliteResult.fail("精英化失败（内部错误）");
        }
    }

    /**
     * 获取指定精英阶段的材料需求
     */
    public static Map<String, Integer> getRequirements(int targetElite) {
        return ELITE_REQUIREMENTS.getOrDefault(targetElite, new HashMap<>());
    }

    /**
     * 检查玩家背包是否有足够材料
     */
    private static boolean hasEnoughMaterials(Player player, Map<String, Integer> requirements) {
        for (Map.Entry<String, Integer> entry : requirements.entrySet()) {
            String itemId = entry.getKey();
            int needed = entry.getValue();
            int found = countItem(player, itemId);
            if (found < needed) return false;
        }
        return true;
    }

    /**
     * 从玩家背包消耗材料
     */
    private static void consumeMaterials(Player player, Map<String, Integer> requirements) {
        for (Map.Entry<String, Integer> entry : requirements.entrySet()) {
            String itemId = entry.getKey();
            int toConsume = entry.getValue();
            // 遍历背包消耗
            for (int i = 0; i < player.getInventory().getContainerSize() && toConsume > 0; i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && getItemId(stack).equals(itemId)) {
                    int take = Math.min(stack.getCount(), toConsume);
                    stack.shrink(take);
                    toConsume -= take;
                }
            }
        }
    }

    /**
     * 统计背包中指定物品数量
     */
    private static int countItem(Player player, String itemId) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && getItemId(stack).equals(itemId)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /**
     * 获取ItemStack对应的注册ID字符串
     */
    private static String getItemId(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(stack.getItem()).toString();
    }

    private static String buildRequirementText(Map<String, Integer> req) {
        StringBuilder sb = new StringBuilder();
        req.forEach((id, count) -> {
            if (sb.length() > 0) sb.append(", ");
            String shortId = id.contains(":") ? id.split(":")[1] : id;
            sb.append(shortId).append("×").append(count);
        });
        return sb.toString();
    }

    /**
     * 精英化结果
     */
    public static class EliteResult {
        public final boolean success;
        public final String message;
        public final int newEliteStage;

        private EliteResult(boolean success, String message, int newEliteStage) {
            this.success = success;
            this.message = message;
            this.newEliteStage = newEliteStage;
        }

        public static EliteResult success(int stage) {
            return new EliteResult(true, "精英化成功！", stage);
        }

        public static EliteResult fail(String reason) {
            return new EliteResult(false, reason, -1);
        }
    }
}
