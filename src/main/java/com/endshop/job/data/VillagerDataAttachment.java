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
 * 村民数据附件 - 管理村民等级和交易能力
 */
public class VillagerDataAttachment implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<VillagerDataAttachment>> VILLAGER_DATA = 
        ATTACHMENT_TYPES.register("villager_data", () -> 
            AttachmentType.serializable(() -> new VillagerDataAttachment())
                .build()
        );
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    // 村民等级 (1-50)
    private int level = 1;
    
    // 是否已初始化交易
    private boolean tradesInitialized = false;
    
    // 村民好感度 (0-100)
    private int favorability = 50;
    
    // 村民交易次数
    private int tradeCount = 0;
    
    /**
     * 获取或创建村民的等级数据
     */
    public static VillagerDataAttachment get(net.minecraft.world.entity.npc.Villager villager) {
        return villager.getData(VILLAGER_DATA.get());
    }
    
    public VillagerDataAttachment() {
    }
    
    /**
     * 升级村民
     */
    public void levelUp() {
        if (this.level < 50) {
            this.level++;
            this.tradesInitialized = false; // 升级后需要重新初始化交易
        }
    }
    
    /**
     * 设置等级
     */
    public void setLevel(int level) {
        this.level = Math.max(1, Math.min(50, level));
        this.tradesInitialized = false;
    }
    
    /**
     * 根据等级获得经验值范围
     */
    public int getExpRange() {
        return level * 100;
    }
    
    // Getters and Setters
    
    public int getLevel() {
        return level;
    }
    
    public boolean isTradesInitialized() {
        return tradesInitialized;
    }
    
    public void setTradesInitialized(boolean initialized) {
        this.tradesInitialized = initialized;
    }
    
    /**
     * 获取等级对应的稀有度标签
     */
    public String getRarityLabel() {
        if (level <= 10) return "§7普通";
        if (level <= 20) return "§a优秀";
        if (level <= 30) return "§b稀有";
        if (level <= 40) return "§d史诗";
        return "§c传说";
    }
    
    /**
     * 获取等级对应的稀有度数值 (0-4)
     * 0=普通, 1=优秀, 2=稀有, 3=史诗, 4=传说
     */
    public int getRarity() {
        if (level <= 10) return 0;
        if (level <= 20) return 1;
        if (level <= 30) return 2;
        if (level <= 40) return 3;
        return 4;
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("level", level);
        tag.putBoolean("tradesInitialized", tradesInitialized);
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.level = tag.getInt("level");
        this.tradesInitialized = tag.getBoolean("tradesInitialized");
    }
}
