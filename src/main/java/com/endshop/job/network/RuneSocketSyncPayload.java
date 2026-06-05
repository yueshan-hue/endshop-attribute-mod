package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.rune.RuneSocketScreen;
import com.endshop.job.item.weapon.WeaponItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 符文槽同步包 - 服务端→客户端
 * 用于同步武器的符文槽数据到客户端界面
 */
public record RuneSocketSyncPayload(
    int windowId,
    int socketCount,
    List<String> socketedRunes
) implements CustomPacketPayload {

    public static final Type<RuneSocketSyncPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "rune_socket_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, RuneSocketSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public void encode(FriendlyByteBuf buf, RuneSocketSyncPayload payload) {
            buf.writeVarInt(payload.windowId);
            buf.writeByte(payload.socketCount);
            buf.writeVarInt(payload.socketedRunes.size());
            for (String rune : payload.socketedRunes) {
                buf.writeUtf(rune);
            }
        }

        @Override
        public RuneSocketSyncPayload decode(FriendlyByteBuf buf) {
            int windowId = buf.readVarInt();
            int socketCount = buf.readByte();
            int size = buf.readVarInt();
            List<String> runes = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                runes.add(buf.readUtf());
            }
            return new RuneSocketSyncPayload(windowId, socketCount, runes);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * 从服务端发送同步包到客户端
     */
    public static void sendToClient(ServerPlayer player, int windowId, ItemStack weaponStack) {
        int socketCount = 0;
        List<String> socketedRunes = new ArrayList<>();

        if (!weaponStack.isEmpty() && weaponStack.getItem() instanceof WeaponItem weapon) {
            socketCount = weapon.getSocketCount();
            socketedRunes = WeaponItem.getSocketedRunes(weaponStack);
        }

        RuneSocketSyncPayload payload = new RuneSocketSyncPayload(windowId, socketCount, socketedRunes);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, payload);
    }

    /**
     * 处理接收到的同步包（客户端）
     */
    public static void handle(RuneSocketSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null && context.player().level().isClientSide) {
                updateRuneSocketUI(payload);
            }
        });
    }

    private static void updateRuneSocketUI(RuneSocketSyncPayload payload) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft != null && minecraft.screen instanceof RuneSocketScreen screen) {
            screen.syncFromServer(payload.socketCount(), payload.socketedRunes());
        }
    }
}
