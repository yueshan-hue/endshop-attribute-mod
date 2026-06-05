package com.endshop.job.combat.stamina;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 玩家体力数据附件
 */
public class StaminaDataAttachment implements INBTSerializable<CompoundTag> {
    
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<StaminaDataAttachment>> STAMINA_DATA = 
        ATTACHMENT_TYPES.register("stamina_data", () -> 
            AttachmentType.serializable(() -> new StaminaDataAttachment())
                .build()
        );
    
    private StaminaSystem staminaSystem;
    
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取玩家的体力数据
     */
    public static StaminaDataAttachment get(Player player) {
        return player.getData(STAMINA_DATA.get());
    }
    
    public StaminaDataAttachment() {
        this.staminaSystem = new StaminaSystem();
    }
    
    public StaminaSystem getStaminaSystem() {
        return staminaSystem;
    }
    
    /**
     * 每tick更新体力恢复
     */
    public void tick() {
        if (staminaSystem != null) {
            staminaSystem.tick();
        }
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (staminaSystem != null) {
            tag.put("staminaSystem", staminaSystem.saveToNBT());
        }
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("staminaSystem")) {
            this.staminaSystem = new StaminaSystem();
            this.staminaSystem.loadFromNBT(tag.getCompound("staminaSystem"));
        }
    }
}
