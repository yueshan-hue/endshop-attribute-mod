package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 饥饿数据附件 - 管理敌对生物的饱食度
 */
public class HungerDataAttachment implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<HungerDataAttachment>> HUNGER_DATA = 
        ATTACHMENT_TYPES.register("hunger_data", () -> 
            AttachmentType.serializable(() -> new HungerDataAttachment())
                .build()
        );
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    // 当前饱食度 (0-20, 类似玩家)
    private int saturation = 20;
    
    // 最大饱食度
    private int maxSaturation = 20;
    
    // 是否处于饥饿状态
    private boolean isStarving = false;
    
    /**
     * 获取或创建实体的饥饿数据
     */
    public static HungerDataAttachment get(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(HUNGER_DATA.get());
    }
    
    public HungerDataAttachment() {
    }
    
    /**
     * 减少饱食度
     */
    public void decreaseSaturation(int amount) {
        this.saturation = Math.max(0, this.saturation - amount);
        updateStarvingState();
    }
    
    /**
     * 增加饱食度
     */
    public void increaseSaturation(int amount) {
        this.saturation = Math.min(this.maxSaturation, this.saturation + amount);
        updateStarvingState();
    }
    
    /**
     * 更新饥饿状态
     */
    private void updateStarvingState() {
        this.isStarving = this.saturation <= 0;
    }
    
    /**
     * 每tick调用,自然消耗饱食度
     */
    public void tick() {
        // 每100 tick (5秒) 减少1点饱食度
        if (saturation > 0 && Math.random() < 0.01) {
            decreaseSaturation(1);
        }
    }
    
    // Getters and Setters
    
    public int getSaturation() {
        return saturation;
    }
    
    public int getMaxSaturation() {
        return maxSaturation;
    }
    
    public boolean isStarving() {
        return isStarving;
    }
    
    public float getSaturationPercent() {
        return (float) saturation / maxSaturation;
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("saturation", saturation);
        tag.putInt("maxSaturation", maxSaturation);
        tag.putBoolean("isStarving", isStarving);
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.saturation = tag.getInt("saturation");
        this.maxSaturation = tag.getInt("maxSaturation");
        this.isStarving = tag.getBoolean("isStarving");
    }
}
