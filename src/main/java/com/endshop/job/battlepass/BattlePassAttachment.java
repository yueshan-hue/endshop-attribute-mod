package com.endshop.job.battlepass;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 通行证数据附件
 * 将通行证数据附加到玩家实体上
 */
public class BattlePassAttachment {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = 
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<BattlePassData>> BATTLE_PASS_DATA = 
        ATTACHMENTS.register("battle_pass_data", () -> 
            AttachmentType.serializable(() -> new BattlePassData(java.util.UUID.randomUUID(), "season_1_awakening"))
                .copyOnDeath()
                .build()
        );
    
    /**
     * 创建默认的通行证数据
     */
    private static BattlePassData createDefault(Entity entity) {
        return new BattlePassData(entity.getUUID(), BattlePassManager.getCurrentSeason().seasonId);
    }
    
    /**
     * 获取玩家的通行证数据
     */
    public static BattlePassData get(Entity entity) {
        return entity.getData(BATTLE_PASS_DATA);
    }
    
    /**
     * 注册附件类型
     */
    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
        EndshopJob.LOGGER.info("[通行证] 已注册通行证数据附件");
    }
}
