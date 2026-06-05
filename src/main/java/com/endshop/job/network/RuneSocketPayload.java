package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.rune.RuneType;
import com.endshop.job.item.rune.RuneItem;
import com.endshop.job.item.weapon.WeaponItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 符文镶嵌/提取数据包 - 客户端 → 服务端
 * action: 0=镶嵌, 1=提取
 */
public record RuneSocketPayload(int action, int slot) implements CustomPacketPayload {

    public static final Type<RuneSocketPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "rune_socket"));

    public static final StreamCodec<FriendlyByteBuf, RuneSocketPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeByte(payload.action);
                        buf.writeByte(payload.slot);
                    },
                    buf -> new RuneSocketPayload(buf.readByte(), buf.readByte())
            );

    /** 镶嵌符文（将副手符文镶嵌到武器指定槽位）*/
    public static void sendSocket(int slot) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new RuneSocketPayload(0, slot));
    }

    /** 提取符文（从武器指定槽位提取符文到背包）*/
    public static void sendExtract(int slot) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new RuneSocketPayload(1, slot));
    }

    public static void handle(RuneSocketPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;

            ItemStack weaponStack = player.getMainHandItem();
            if (weaponStack.isEmpty() || !(weaponStack.getItem() instanceof WeaponItem)) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c需要手持武器才能操作符文！"));
                return;
            }

            if (payload.action == 0) {
                // 镶嵌：将副手持有的符文镶嵌到武器槽位
                ItemStack runeStack = player.getOffhandItem();
                if (runeStack.isEmpty() || !(runeStack.getItem() instanceof RuneItem)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c需要手持符文（副手）才能镶嵌！"));
                    return;
                }

                RuneType runeType = ((RuneItem) runeStack.getItem()).getRuneType();
                if (runeType == null) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c无效的符文！"));
                    return;
                }

                WeaponItem.SocketResult result = WeaponItem.socketRune(weaponStack, payload.slot, runeType.getCode());
                if (result.success()) {
                    runeStack.shrink(1);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a符文镶嵌成功！"));
                    EndshopJob.LOGGER.info("[符文] 玩家 {} 镶嵌符文 {} 到槽位 {}",
                            player.getName().getString(), runeType.getCode(), payload.slot);
                } else {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c" + result.message()));
                }

            } else if (payload.action == 1) {
                // 提取：从武器槽位提取符文
                WeaponItem.SocketResult result = WeaponItem.extractRune(weaponStack, payload.slot);
                if (result.success()) {
                    if (!player.getInventory().add(result.runeItem())) {
                        player.drop(result.runeItem(), false);
                    }
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a符文提取成功！"));
                    EndshopJob.LOGGER.info("[符文] 玩家 {} 提取符文 {} 从槽位 {}",
                            player.getName().getString(), result.runeCode(), payload.slot);
                } else {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c" + result.message()));
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
