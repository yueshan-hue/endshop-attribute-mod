package com.endshop.job.talent.extended;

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
 * 玩家魔力数据附件
 */
public class ManaDataAttachment implements INBTSerializable<CompoundTag> {
    
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<ManaDataAttachment>> MANA_DATA = 
        ATTACHMENT_TYPES.register("mana_data", () -> 
            AttachmentType.serializable(() -> new ManaDataAttachment())
                .build()
        );
    
    // 当前魔力值
    private float currentMana = 0.0f;
    
    // 最大魔力值
    private float maxMana = 100.0f;
    
    // 魔力恢复速率（每tick）
    private float manaRegenRate = 0.0f;
    
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取玩家的魔力数据
     */
    public static ManaDataAttachment get(Player player) {
        return player.getData(MANA_DATA.get());
    }
    
    public ManaDataAttachment() {
    }
    
    /**
     * 获取当前魔力值
     */
    public float getCurrentMana() {
        return currentMana;
    }
    
    /**
     * 设置当前魔力值
     */
    public void setCurrentMana(float mana) {
        this.currentMana = Math.max(0, Math.min(mana, maxMana));
    }
    
    /**
     * 消耗魔力
     */
    public boolean consumeMana(float amount) {
        if (currentMana >= amount) {
            currentMana -= amount;
            return true;
        }
        return false;
    }
    
    /**
     * 恢复魔力
     */
    public void restoreMana(float amount) {
        currentMana = Math.min(currentMana + amount, maxMana);
    }
    
    /**
     * 获取最大魔力值
     */
    public float getMaxMana() {
        return maxMana;
    }
    
    /**
     * 设置最大魔力值
     */
    public void setMaxMana(float maxMana) {
        this.maxMana = maxMana;
        if (currentMana > maxMana) {
            currentMana = maxMana;
        }
    }
    
    /**
     * 获取魔力恢复速率
     */
    public float getManaRegenRate() {
        return manaRegenRate;
    }
    
    /**
     * 设置魔力恢复速率
     */
    public void setManaRegenRate(float rate) {
        this.manaRegenRate = rate;
    }
    
    /**
     * 获取魔力百分比
     */
    public float getManaPercent() {
        return maxMana > 0 ? currentMana / maxMana : 0;
    }
    
    /**
     * 每tick恢复魔力
     */
    public void tickRegen() {
        if (manaRegenRate > 0 && currentMana < maxMana) {
            restoreMana(manaRegenRate);
        }
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("currentMana", currentMana);
        tag.putFloat("maxMana", maxMana);
        tag.putFloat("manaRegenRate", manaRegenRate);
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.currentMana = tag.getFloat("currentMana");
        this.maxMana = tag.getFloat("maxMana");
        this.manaRegenRate = tag.getFloat("manaRegenRate");
    }
}
