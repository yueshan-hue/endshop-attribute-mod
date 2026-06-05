package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.item.gem.GemItem;
import com.endshop.job.item.gem.GemRegistry;
import com.endshop.job.item.gem.GemSocketSystem;
import com.endshop.job.item.gem.GemType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 宝石镶嵌/提取数据包（客户端 → 服务端）
 *
 * <p>字段：
 * <ul>
 *   <li>action  0=镶嵌, 1=取出</li>
 *   <li>equipSlot  对应 EquipmentSlot ordinal（主手=5, 副手=6, 头=2, 胸=3, 腿=4, 脚=1）</li>
 *   <li>gemSlot  宝石槽索引 0~3</li>
 * </ul>
 *
 * <p>镶嵌时：玩家副手持有宝石，服务端将其镶嵌到指定装备的指定槽。<br>
 * 取出时：从指定装备指定槽取出宝石，放入背包。
 */
public record GemSocketPayload(int action, int equipSlot, int gemSlot)
        implements CustomPacketPayload {

    public static final Type<GemSocketPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "gem_socket"));

    public static final StreamCodec<FriendlyByteBuf, GemSocketPayload> CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        buf.writeByte(p.action);
                        buf.writeByte(p.equipSlot);
                        buf.writeByte(p.gemSlot);
                    },
                    buf -> new GemSocketPayload(buf.readByte(), buf.readByte(), buf.readByte())
            );

    // ─────────────────────── 客户端快捷发包 ───────────────────────

    public static void sendSocket(int equipSlotOrdinal, int gemSlot) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new GemSocketPayload(0, equipSlotOrdinal, gemSlot));
    }

    public static void sendExtract(int equipSlotOrdinal, int gemSlot) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new GemSocketPayload(1, equipSlotOrdinal, gemSlot));
    }

    // ─────────────────────── 服务端处理 ───────────────────────

    public static void handle(GemSocketPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;

            EquipmentSlot[] slots = EquipmentSlot.values();
            if (payload.equipSlot < 0 || payload.equipSlot >= slots.length) {
                player.sendSystemMessage(Component.literal("§c无效的装备槽位！"));
                return;
            }
            EquipmentSlot equipSlot = slots[payload.equipSlot];
            ItemStack targetStack = player.getItemBySlot(equipSlot);

            if (targetStack.isEmpty()) {
                player.sendSystemMessage(Component.literal("§c该槽位没有装备！"));
                return;
            }

            if (payload.action == 0) {
                // ── 镶嵌：副手持有宝石 ──
                ItemStack offhand = player.getOffhandItem();
                if (offhand.isEmpty() || !(offhand.getItem() instanceof GemItem gemItem)) {
                    player.sendSystemMessage(Component.literal("§c需要手持宝石（副手）才能镶嵌！"));
                    return;
                }

                // 确保装备有宝石槽
                int slotCount = GemSocketSystem.getSlotCount(targetStack);
                if (slotCount == 0) {
                    player.sendSystemMessage(Component.literal("§c该装备没有宝石槽，需先使用宝石槽开凿工具开凿！"));
                    return;
                }

                GemType gemType = gemItem.getGemType();
                boolean success = GemSocketSystem.insertGem(targetStack, payload.gemSlot, gemType);

                if (success) {
                    offhand.shrink(1);
                    player.sendSystemMessage(Component.literal(
                            "§a宝石镶嵌成功！§7[" + gemType.getDisplayName() + "§7] → 槽位 " + (payload.gemSlot + 1)));
                    EndshopJob.LOGGER.info("[宝石] {} 将 {} 镶嵌到 {} 槽位 {}",
                            player.getName().getString(), gemType.getId(),
                            equipSlot.getName(), payload.gemSlot);
                } else {
                    player.sendSystemMessage(Component.literal("§c该槽位已有宝石或槽位无效！"));
                }

            } else if (payload.action == 1) {
                // ── 取出 ──
                GemType removed = GemSocketSystem.removeGem(targetStack, payload.gemSlot);
                if (removed == null) {
                    player.sendSystemMessage(Component.literal("§c该槽位没有宝石！"));
                    return;
                }

                GemItem gemItem = GemRegistry.getInstance().getItem(removed);
                if (gemItem != null) {
                    ItemStack gemStack = new ItemStack(gemItem);
                    if (!player.getInventory().add(gemStack)) {
                        player.drop(gemStack, false);
                    }
                }

                player.sendSystemMessage(Component.literal(
                        "§a宝石取出成功！§7[" + removed.getDisplayName() + "§7]"));
                EndshopJob.LOGGER.info("[宝石] {} 从 {} 槽位 {} 取出 {}",
                        player.getName().getString(), equipSlot.getName(),
                        payload.gemSlot, removed.getId());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
