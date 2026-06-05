package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.PitySaveData;
import com.endshop.job.gacha.GachaPoolRegistry;
import com.endshop.job.gacha.GachaSystem;
import com.endshop.job.gacha.GachaSystem.PityData;
import com.endshop.job.operators.OperatorProfileManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抽卡请求包 - 客户端 → 服务端
 * count: 1 或 10
 */
public record GachaPullPayload(String poolId, int count) implements CustomPacketPayload {

    public static final Type<GachaPullPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "gacha_pull"));

    public static final StreamCodec<FriendlyByteBuf, GachaPullPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUtf(payload.poolId, 32);
                        buf.writeInt(payload.count);
                    },
                    buf -> new GachaPullPayload(buf.readUtf(32), buf.readInt())
            );

    public static void handle(GachaPullPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            if (!GachaPoolRegistry.hasPool(payload.poolId)) {
                EndshopJob.LOGGER.warn("[抽卡] 玩家 {} 请求了不存在的卡池: {}",
                        player.getName().getString(), payload.poolId);
                return;
            }

            // 从玩家存档获取保底数据
            var operatorData = OperatorDataAttachment.getOperatorData(player);
            PitySaveData pitySaveData = operatorData.getPityData(payload.poolId);
            
            // 转换为GachaSystem使用的PityData
            PityData pityData = new PityData();
            pityData.totalPulls = pitySaveData.totalPulls;
            pityData.pullsSinceLast6 = pitySaveData.pullsSinceLast6;
            pityData.pullsSinceLast4 = pitySaveData.pullsSinceLast4;

            List<String> results;

            if (payload.count == 1) {
                String result = GachaSystem.performSinglePull(player, payload.poolId, pityData);
                results = result != null ? List.of(result) : List.of();
            } else {
                results = GachaSystem.performTenPull(player, payload.poolId, pityData);
            }

            // 保存更新后的保底数据到玩家存档
            pitySaveData.totalPulls = pityData.totalPulls;
            pitySaveData.pullsSinceLast6 = pityData.pullsSinceLast6;
            pitySaveData.pullsSinceLast4 = pityData.pullsSinceLast4;

            EndshopJob.LOGGER.info("[抽卡] 玩家 {} 从卡池 {} 共抽到 {} 个干员",
                    player.getName().getString(), payload.poolId, results.size());

            // 发送结果反馈给玩家
            if (!results.isEmpty()) {
                // 统计各稀有度数量
                int count6 = 0, count5 = 0, count4 = 0, count3 = 0;
                int newCount = 0, dupCount = 0, itemCount = 0;
                
                for (String result : results) {
                    String[] parts = result.split(":");
                    if (parts.length >= 4) {
                        String type = parts[0];
                        int rarity = Integer.parseInt(parts[2]);
                        
                        switch (rarity) {
                            case 6 -> count6++;
                            case 5 -> count5++;
                            case 4 -> count4++;
                            case 3 -> count3++;
                        }
                        
                        if ("operator".equals(type)) {
                            String status = parts[3];
                            if ("new".equals(status)) newCount++;
                            else if ("duplicate".equals(status)) dupCount++;
                        } else if ("item".equals(type)) {
                            itemCount++;
                        }
                    }
                }
                
                // 构建详细消息
                net.minecraft.network.chat.MutableComponent message = net.minecraft.network.chat.Component.literal("§6[寻访] §f结果：");
                
                if (count6 > 0) message.append(net.minecraft.network.chat.Component.literal(" §e" + count6 + "×6星"));
                if (count5 > 0) message.append(net.minecraft.network.chat.Component.literal(" §6" + count5 + "×5星"));
                if (count4 > 0) message.append(net.minecraft.network.chat.Component.literal(" §b" + count4 + "×4星"));
                if (count3 > 0) message.append(net.minecraft.network.chat.Component.literal(" §7" + count3 + "×3星"));
                if (itemCount > 0) message.append(net.minecraft.network.chat.Component.literal(" §a" + itemCount + "×物品"));
                
                message.append(net.minecraft.network.chat.Component.literal(" (新:" + newCount + " 重复:" + dupCount + ")"));
                
                player.sendSystemMessage(message);
                
                // 显示抽到的结果列表
                for (String result : results) {
                    String[] parts = result.split(":");
                    if (parts.length >= 4) {
                        String type = parts[0];
                        String id = parts[1];
                        int rarity = Integer.parseInt(parts[2]);
                        
                        String stars = "★".repeat(rarity);
                        String rarityColor = switch (rarity) {
                            case 6 -> "§e";
                            case 5 -> "§6";
                            case 4 -> "§b";
                            default -> "§7";
                        };
                        
                        if ("operator".equals(type)) {
                            String status = parts[3];
                            String statusText = "new".equals(status) ? "§a[新]" : "§e[重复]";
                            // 获取干员中文名称
                            String operatorName = OperatorProfileManager.getOperatorName(id);
                            if (operatorName == null || operatorName.isEmpty()) {
                                operatorName = id; // 如果找不到中文名，使用ID
                            }
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    "  " + rarityColor + stars + " 干员: " + operatorName + " " + statusText));
                        } else if ("item".equals(type)) {
                            int count = Integer.parseInt(parts[3]);
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                    "  " + rarityColor + stars + " 物品: " + id + " §f×" + count));
                        }
                    }
                }
            }
        });
    }

    /** 从客户端发送抽卡请求 */
    public static void send(String poolId, int count) {
        PacketDistributor.sendToServer(new GachaPullPayload(poolId, count));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
