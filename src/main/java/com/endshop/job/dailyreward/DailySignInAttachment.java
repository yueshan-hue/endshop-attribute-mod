package com.endshop.job.dailyreward;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 每日签到数据附件
 */
public class DailySignInAttachment {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = 
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<DailySignInData>> DAILY_SIGN_IN_DATA = 
        ATTACHMENTS.register("daily_sign_in_data", () -> 
            AttachmentType.serializable(() -> new DailySignInData(UUID.randomUUID()))
                .build()
        );
    
    /**
     * 获取玩家的签到数据
     */
    public static DailySignInData get(Entity entity) {
        return entity.getData(DAILY_SIGN_IN_DATA);
    }
    
    /**
     * 注册附件类型
     */
    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
        EndshopJob.LOGGER.info("[每日签到] 已注册签到数据附件");
    }
}
