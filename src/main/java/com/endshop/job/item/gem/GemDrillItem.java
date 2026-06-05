package com.endshop.job.item.gem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 宝石槽开凿工具
 *
 * <p>右键主手装备时，随机为其开凿 1~2 个宝石槽（上限 {@link GemSocketSystem#MAX_SLOTS}）。
 * 开凿后自身消耗1个。
 *
 * <p>分三个等级：
 * <ul>
 *   <li>BASIC   - 开凿 1 槽，成功率 100%</li>
 *   <li>ADVANCED- 开凿 1~2 槽，成功率 100%</li>
 *   <li>SUPREME - 开凿 2~3 槽，成功率 100%，且保留原有槽位</li>
 * </ul>
 */
public class GemDrillItem extends Item {

    public enum DrillTier { BASIC, ADVANCED, SUPREME }

    private final DrillTier tier;

    public GemDrillItem(Properties properties, DrillTier tier) {
        super(properties.stacksTo(16));
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(Component.translatable(switch (tier) {
            case BASIC    -> "item.endshopattribute.gem_drill.tooltip.basic";
            case ADVANCED -> "item.endshopattribute.gem_drill.tooltip.advanced";
            case SUPREME  -> "item.endshopattribute.gem_drill.tooltip.supreme";
        }));
        tooltipComponents.add(Component.translatable("item.endshopattribute.gem_drill.tooltip.usage").withStyle(s -> s.withColor(0xAAAAAA)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 只响应副手使用（左键），主手持本工具右键对主手装备操作
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }

        // 实际操作在服务端：对副手装备开凿（或使用 /gem drill 指令）
        // 此处示范：对副手持有的装备开凿
        ItemStack target = player.getOffhandItem();
        if (target.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c副手需要持有一件装备！"));
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        net.minecraft.util.RandomSource rng = player.getRandom();
        int addSlots = switch (tier) {
            case BASIC    -> 1;
            case ADVANCED -> 1 + rng.nextInt(2); // 1~2
            case SUPREME  -> 2 + rng.nextInt(2); // 2~3
        };

        int current = GemSocketSystem.getSlotCount(target);
        int newTotal = Math.min(current + addSlots, GemSocketSystem.MAX_SLOTS);

        if (newTotal <= current) {
            player.sendSystemMessage(Component.literal("§c该装备已达到最大宝石槽数量（" + GemSocketSystem.MAX_SLOTS + "）！"));
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        GemSocketSystem.setSlotCount(target, newTotal);

        ItemStack drill = player.getItemInHand(hand);
        drill.shrink(1);

        player.sendSystemMessage(Component.literal(
                "§a宝石槽开凿成功！§7装备现有 §f" + newTotal + " §7个宝石槽（新增 " + (newTotal - current) + " 个）"));

        return InteractionResultHolder.success(drill);
    }
}
