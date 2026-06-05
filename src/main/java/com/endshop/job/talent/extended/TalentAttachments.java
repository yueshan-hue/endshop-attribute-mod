package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 天赋附件注册器
 */
public class TalentAttachments {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    /**
     * 玩家天赋数据附件
     */
    public static final Supplier<AttachmentType<PlayerTalentData>> PLAYER_TALENT_DATA = 
        ATTACHMENTS.register("player_talent_data", () -> 
            AttachmentType.serializable(() -> new PlayerTalentData(null))
                .build()
        );
    
    /**
     * 获取玩家的天赋数据
     */
    public static PlayerTalentData getPlayerTalentData(Player player) {
        return player.getData(PLAYER_TALENT_DATA.get());
    }
}
