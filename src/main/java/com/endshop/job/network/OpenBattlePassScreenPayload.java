package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.battlepass.BattlePassMainScreen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端→客户端：通知客户端打开通行证界面
 */
public record OpenBattlePassScreenPayload() implements CustomPacketPayload {

    public static final Type<OpenBattlePassScreenPayload> TYPE = 
            new Type<>(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "open_battlepass_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBattlePassScreenPayload> CODEC = 
            StreamCodec.unit(new OpenBattlePassScreenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** 客户端处理逻辑 */
    public static void handle(OpenBattlePassScreenPayload packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // 在客户端线程中打开通行证界面
            BattlePassMainScreen.open();
        });
    }
}