package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 经验值数据附件 - 管理玩家的经验值和等级
 */
public class ExperienceDataAttachment {
    
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    /**
     * 经验值数据附件类型
     * 存储格式: {currentXP: 当前经验值, level: 当前等级}
     */
    public static final Supplier<AttachmentType<ExperienceData>> PLAYER_EXPERIENCE = 
            ATTACHMENT_TYPES.register("player_experience", () ->
                    AttachmentType.builder(() -> new ExperienceData())
                            .serialize(new IAttachmentSerializer<CompoundTag, ExperienceData>() {
                                @Override
                                public ExperienceData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    ExperienceData data = new ExperienceData();
                                    data.currentXP = tag.getInt("currentXP");
                                    data.level = tag.getInt("level");
                                    return data;
                                }
                                
                                @Override
                                public CompoundTag write(ExperienceData attachment, HolderLookup.Provider provider) {
                                    CompoundTag tag = new CompoundTag();
                                    tag.putInt("currentXP", attachment.currentXP);
                                    tag.putInt("level", attachment.level);
                                    return tag;
                                }
                            })
                            .build());
    
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 经验值数据类
     */
    public static class ExperienceData {
        public int currentXP = 0;  // 当前经验值
        public int level = 1;      // 当前等级
        
        /**
         * 计算升级所需的经验值
         * 公式: 基础值100 + 等级 * 50
         */
        public int getXPForNextLevel() {
            return 100 + (level - 1) * 50;
        }
        
        /**
         * 添加经验值
         * @return 是否升级
         */
        public boolean addXP(int amount) {
            currentXP += amount;
            int requiredXP = getXPForNextLevel();
            
            // 检查是否升级
            if (currentXP >= requiredXP) {
                currentXP -= requiredXP;
                level++;
                return true; // 升级了
            }
            return false;
        }
        
        /**
         * 获取升级进度（0.0 - 1.0）
         */
        public float getProgress() {
            int requiredXP = getXPForNextLevel();
            if (requiredXP <= 0) return 1.0F;
            return Math.min(1.0F, (float) currentXP / requiredXP);
        }
        
        /**
         * 重置经验值
         */
        public void reset() {
            currentXP = 0;
            level = 1;
        }
    }
    
    /**
     * 获取玩家的经验值数据
     */
    public static ExperienceData getExperienceData(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return new ExperienceData();
        }
        return player.getData(PLAYER_EXPERIENCE.get());
    }
    
    /**
     * 添加经验值
     * @return 是否升级
     */
    public static boolean addExperience(net.minecraft.world.entity.player.Player player, int amount) {
        if (player == null) return false;
        ExperienceData data = getExperienceData(player);
        boolean leveledUp = data.addXP(amount);
        
        if (leveledUp) {
            EndshopJob.LOGGER.info("玩家 {} 升级到等级 {}", player.getName().getString(), data.level);
        }
        
        return leveledUp;
    }
    
    /**
     * 获取当前等级
     */
    public static int getLevel(net.minecraft.world.entity.player.Player player) {
        if (player == null) return 1;
        return getExperienceData(player).level;
    }
    
    /**
     * 获取当前经验值
     */
    public static int getCurrentXP(net.minecraft.world.entity.player.Player player) {
        if (player == null) return 0;
        return getExperienceData(player).currentXP;
    }
    
    /**
     * 获取升级所需经验值
     */
    public static int getRequiredXP(net.minecraft.world.entity.player.Player player) {
        if (player == null) return 100;
        return getExperienceData(player).getXPForNextLevel();
    }
    
    /**
     * 获取升级进度
     */
    public static float getProgress(net.minecraft.world.entity.player.Player player) {
        if (player == null) return 0.0F;
        return getExperienceData(player).getProgress();
    }
}
