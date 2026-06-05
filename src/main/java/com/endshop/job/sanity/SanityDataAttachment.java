package com.endshop.job.sanity;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 理智值数据附件
 */
public class SanityDataAttachment {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = 
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<SanitySystem>> SANITY_DATA = 
        ATTACHMENTS.register("sanity_data", () -> 
            AttachmentType.serializable(() -> new SanitySystem())
                .build()
        );
    
    /**
     * 获取实体的理智值系统
     */
    public static SanitySystem get(Entity entity) {
        return entity.getData(SANITY_DATA);
    }
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
        EndshopJob.LOGGER.info("[理智值] 已注册理智值数据附件");
    }
}
