package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.talent.extended.ExtendedTalentTree;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 天赋树点击数据包 - 客户端 → 服务端
 * action: 0=分配天赋点, 1=重置所有天赋, 2=退还单节点天赋点
 */
public record TalentTreeClickPayload(int action, int buttonId) implements CustomPacketPayload {

    public static final Type<TalentTreeClickPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "talent_tree_click"));

    public static final StreamCodec<FriendlyByteBuf, TalentTreeClickPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeByte(payload.action);
                        buf.writeInt(payload.buttonId);
                    },
                    buf -> new TalentTreeClickPayload(buf.readByte(), buf.readInt())
            );

    /** 分配天赋点 */
    public static void sendNodeClick(int nodeButtonId) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TalentTreeClickPayload(0, nodeButtonId));
    }

    /** 重置所有天赋点 */
    public static void sendReset() {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TalentTreeClickPayload(1, 0));
    }

    /** 退还单节点天赋点（Shift+点击） */
    public static void sendNodeRemove(int nodeButtonId) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TalentTreeClickPayload(2, nodeButtonId));
    }

    public static void handle(TalentTreeClickPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;

            if (payload.action == 0) {
                // 分配天赋点
                ExtendedTalentTree.Result result = ExtendedTalentTree.allocateNode(player, payload.buttonId);
                if (!result.success()) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c" + result.message()));
                }
            } else if (payload.action == 1) {
                // 重置所有天赋点
                if (!ExtendedTalentTree.resetAllNodes(player)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c重置天赋失败！"));
                }
            } else if (payload.action == 2) {
                ExtendedTalentTree.Result result = ExtendedTalentTree.removeNode(player, payload.buttonId);
                if (!result.success()) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c" + result.message()));
                } else {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a" + result.message()));
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
