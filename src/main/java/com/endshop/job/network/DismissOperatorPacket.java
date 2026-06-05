package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.OperatorManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.UUID;

/**
 * 客户端→服务端：干员退场（移除干员）
 */
public record DismissOperatorPacket(String operatorId) implements CustomPacketPayload {

    public static final Type<DismissOperatorPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "dismiss_operator")
    );

    public static final StreamCodec<FriendlyByteBuf, DismissOperatorPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            DismissOperatorPacket::operatorId,
            DismissOperatorPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * 处理退场请求（在服务端线程执行）
     */
    public static void handle(DismissOperatorPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                handleDismiss(player, packet.operatorId());
            }
        });
    }

    private static void handleDismiss(ServerPlayer player, String operatorId) {
        try {
            var level = player.serverLevel();
            
            // 检查该干员是否存在
            if (!OperatorManager.isOperatorSpawned(level, operatorId)) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c干员【" + getOperatorName(operatorId) + "】不存在！"));
                return;
            }

            // 获取干员实体UUID
            UUID entityUUID = OperatorManager.getOperatorUUID(level, operatorId);
            if (entityUUID != null) {
                Entity entity = level.getEntity(entityUUID);
                if (entity != null && entity.isAlive()) {
                    // 移除实体
                    entity.discard();
                    
                    // 从持久化系统中注销
                    OperatorManager.unregisterOperator(level, operatorId);
                    
                    // 同步更新所有客户端的干员列表
                    syncOperatorListToAll(player);
                    
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a干员【" + getOperatorName(operatorId) + "】已退场！"));
                    EndshopJob.LOGGER.info("[干员管理] 玩家 {} 移除了干员 {}", player.getName().getString(), operatorId);
                } else {
                    // 实体已不存在，清理数据
                    OperatorManager.unregisterOperator(level, operatorId);
                    syncOperatorListToAll(player);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e干员【" + getOperatorName(operatorId) + "】数据已清理！"));
                }
            } else {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c无法找到干员【" + getOperatorName(operatorId) + "】的数据！"));
            }

        } catch (Exception e) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c干员退场失败：" + e.getMessage()));
            EndshopJob.LOGGER.error("干员退场失败", e);
        }
    }

    /**
     * 获取干员中文名
     */
    private static String getOperatorName(String operatorId) {
        return switch (operatorId) {
            case "yvon" -> "伊冯";
            case "perica" -> "佩丽卡";
            case "surtr" -> "史尔特尔";
            case "gerpeita" -> "洁尔佩塔";
            case "rosie" -> "洛茜";
            case "admin_b" -> "管理员B";
            case "chen_qianyu" -> "陈千语";
            case "bieli" -> "别礼";
            case "etera" -> "埃特拉";
            case "zhuang_fangyi" -> "庄方宜";
            case "tangtang" -> "汤汤";
            case "qiuli" -> "秋栗";
            case "admin_a" -> "管理员A";
            case "yingshi" -> "萤石";
            case "saixi" -> "赛希";
            case "junwei" -> "骏卫";
            case "aidera" -> "艾尔黛拉";
            default -> operatorId;
        };
    }

    /**
     * 同步干员列表到所有玩家（从持久化数据读取）
     */
    private static void syncOperatorListToAll(ServerPlayer player) {
        var level = player.serverLevel();
        var saveData = OperatorManager.getSaveData(level);
        List<String> operatorList = new java.util.ArrayList<>(saveData.getAllOperatorIds());
        SyncOperatorListPacket packet = new SyncOperatorListPacket(operatorList);
        PacketDistributor.sendToAllPlayers(packet);
    }
}
