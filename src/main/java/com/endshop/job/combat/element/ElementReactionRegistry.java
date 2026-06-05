package com.endshop.job.combat.element;

import com.endshop.job.EndshopJob;
import com.endshop.job.effect.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;

import java.util.*;

/**
 * 元素反应注册表 - 管理元素附着和反应
 */
public class ElementReactionRegistry {
    private static final ElementReactionRegistry INSTANCE = new ElementReactionRegistry();
    
    // 元素附着数据
    private final Map<UUID, ElementAttachment> elementAttachments = new HashMap<>();
    
    // 反应冷却（防止反应过快触发）
    private final Map<UUID, Long> reactionCooldowns = new HashMap<>();
    private static final long REACTION_COOLDOWN_TICKS = 5; // 约0.25秒
    
    private ElementReactionRegistry() {}
    
    public static ElementReactionRegistry getInstance() {
        return INSTANCE;
    }
    
    /**
     * 应用元素附着
     */
    public void applyElement(LivingEntity entity, ElementType element, float duration, float intensity) {
        UUID uuid = entity.getUUID();
        
        ElementAttachment attachment = elementAttachments.computeIfAbsent(uuid, 
                k -> new ElementAttachment());
        
        attachment.setElement(element, duration, intensity);
        
        // 检查是否触发反应
        checkAndTriggerReaction(entity, attachment);
    }
    
    /**
     * 获取实体当前附着的元素
     */
    public ElementAttachment getAttachment(LivingEntity entity) {
        return elementAttachments.get(entity.getUUID());
    }
    
    /**
     * 检查并触发元素反应
     */
    private void checkAndTriggerReaction(LivingEntity entity, ElementAttachment attachment) {
        UUID uuid = entity.getUUID();
        long currentTick = entity.level().getGameTime();
        
        // 检查冷却
        Long lastReaction = reactionCooldowns.get(uuid);
        if (lastReaction != null && currentTick - lastReaction < REACTION_COOLDOWN_TICKS) {
            return;
        }
        
        ElementType currentElement = attachment.getElement();
        ElementType reactionElement = attachment.getReactionElement();
        
        if (currentElement != null && reactionElement != null) {
            ElementReactionType reactionType = ElementReactionType.fromElements(currentElement, reactionElement);
            
            if (reactionType != null) {
                // 触发反应
                triggerReaction(entity, reactionType, attachment);
                reactionCooldowns.put(uuid, currentTick);
            }
        }
    }
    
    /**
     * 触发元素反应效果
     */
    private void triggerReaction(LivingEntity entity, ElementReactionType reaction, ElementAttachment attachment) {
        float baseDamage = calculateReactionDamage(attachment);
        float reactionDamage = baseDamage * reaction.getDamageMultiplier();
        
        // 根据反应类型应用不同的效果
        if (reaction.isBurst()) {
            // 爆发效果：瞬间高额伤害（延迟5tick应用）
            applyBurstReaction(entity, reaction, reactionDamage);
        } else {
            // 异常效果：持续伤害+特殊效果（延迟5tick应用初始伤害）
            applyAbnormalReaction(entity, reaction, reactionDamage);
        }
        
        // 清除反应元素（反应已触发）
        attachment.reactionElement = null;
        
        EndshopJob.LOGGER.debug("[元素反应] {} 触发了 {} 反应，将在5tick后造成 {} 点法术伤害",
                entity.getName().getString(), reaction.getName(), reactionDamage);
    }
    
    /**
     * 应用爆发反应（同元素叠加）
     */
    private void applyBurstReaction(LivingEntity entity, ElementReactionType reaction, float damage) {
        // 添加待处理的法术伤害（5tick后应用）
        SpellDamageManager.getInstance().addPendingDamage(entity, damage, reaction.getName());
        
        // 添加爆发效果（用于显示和粒子）
        entity.addEffect(new MobEffectInstance(
            getBurstEffectForReaction(reaction),
            20,  // 持续时间1秒
            0    // 等级0
        ));
        
        // 清除附着
        clearAttachment(entity);
    }
    
    /**
     * 应用异常反应（跨元素）
     */
    private void applyAbnormalReaction(LivingEntity entity, ElementReactionType reaction, float damage) {
        // 添加待处理的法术伤害（5tick后应用初始伤害）
        SpellDamageManager.getInstance().addPendingDamage(entity, damage, reaction.getName() + "初始");
        
        // 添加异常效果（持续伤害）
        entity.addEffect(new MobEffectInstance(
            getAbnormalEffectForReaction(reaction),
            100,  // 持续时间5秒
            0     // 等级0
        ));
        
        // 清除附着
        clearAttachment(entity);
    }
    
    /**
     * 根据反应类型获取对应的爆发效果
     */
    private net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> getBurstEffectForReaction(ElementReactionType reaction) {
        return switch (reaction) {
            case BURNING_BURST -> ModEffects.BURNING_BURST;
            case ELECTROMAGNETIC_BURST -> ModEffects.ELECTROMAGNETIC_BURST;
            case COLD_BURST -> ModEffects.COLD_BURST;
            case NATURE_BURST -> ModEffects.NATURE_BURST;
            default -> ModEffects.BURNING_BURST;
        };
    }
    
    /**
     * 根据反应类型获取对应的异常效果
     */
    private net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> getAbnormalEffectForReaction(ElementReactionType reaction) {
        return switch (reaction) {
            case COMBUSTION -> ModEffects.COMBUSTION;
            case CONDUCTION -> ModEffects.CONDUCTION;
            case FREEZE -> ModEffects.FREEZE;
            case CORROSION -> ModEffects.CORROSION;
            default -> ModEffects.COMBUSTION;
        };
    }
    
    private float calculateReactionDamage(ElementAttachment attachment) {
        return attachment.getIntensity() * 5.0f;
    }
    
    /**
     * 每tick更新元素附着状态
     */
    public void tick(LivingEntity entity) {
        UUID uuid = entity.getUUID();
        ElementAttachment attachment = elementAttachments.get(uuid);
        
        if (attachment == null) return;
        
        attachment.tick();
        
        // 清除过期的附着
        if (attachment.isExpired()) {
            elementAttachments.remove(uuid);
        }
    }
    
    /**
     * 清除实体的元素附着
     */
    public void clearAttachment(LivingEntity entity) {
        elementAttachments.remove(entity.getUUID());
    }
    
    /**
     * 保存元素附着数据到NBT
     */
    public void saveToNBT(CompoundTag tag) {
        CompoundTag attachmentsTag = new CompoundTag();
        for (Map.Entry<UUID, ElementAttachment> entry : elementAttachments.entrySet()) {
            attachmentsTag.put(entry.getKey().toString(), entry.getValue().toNBT());
        }
        tag.put("ElementAttachments", attachmentsTag);
    }
    
    /**
     * 从NBT加载元素附着数据
     */
    public void loadFromNBT(CompoundTag tag) {
        if (!tag.contains("ElementAttachments")) return;
        
        CompoundTag attachmentsTag = tag.getCompound("ElementAttachments");
        for (String key : attachmentsTag.getAllKeys()) {
            UUID uuid = UUID.fromString(key);
            ElementAttachment attachment = ElementAttachment.fromNBT(attachmentsTag.getCompound(key));
            if (attachment != null) {
                elementAttachments.put(uuid, attachment);
            }
        }
    }
    
    /**
     * 元素附着数据类
     */
    public static class ElementAttachment {
        ElementType element;  // 改为包内可见
        ElementType reactionElement;  // 改为包内可见
        private float duration;
        private float maxDuration;
        private float intensity;
        
        public ElementAttachment() {
            this.duration = 0;
            this.intensity = 0;
        }
        
        public void setElement(ElementType element, float duration, float intensity) {
            // 如果已经有元素，检查是否触发反应
            if (this.element != null && element != this.element) {
                this.reactionElement = element;
            } else {
                this.element = element;
                this.maxDuration = duration;
                this.duration = duration;
                this.intensity = intensity;
            }
        }
        
        public void tick() {
            if (duration > 0) {
                duration--;
            }
            // 注意：不在这里清除reactionElement，让它保持到反应触发
        }
        
        public boolean isExpired() {
            return duration <= 0 && reactionElement == null;
        }
        
        public ElementType getElement() {
            return element;
        }
        
        public ElementType getReactionElement() {
            return reactionElement;
        }
        
        public float getIntensity() {
            return intensity;
        }
        
        public CompoundTag toNBT() {
            CompoundTag tag = new CompoundTag();
            if (element != null) {
                tag.putString("element", element.name());
            }
            if (reactionElement != null) {
                tag.putString("reactionElement", reactionElement.name());
            }
            tag.putFloat("duration", duration);
            tag.putFloat("maxDuration", maxDuration);
            tag.putFloat("intensity", intensity);
            return tag;
        }
        
        public static ElementAttachment fromNBT(CompoundTag tag) {
            ElementAttachment attachment = new ElementAttachment();
            if (tag.contains("element")) {
                attachment.element = ElementType.valueOf(tag.getString("element"));
            }
            if (tag.contains("reactionElement")) {
                attachment.reactionElement = ElementType.valueOf(tag.getString("reactionElement"));
            }
            attachment.duration = tag.getFloat("duration");
            attachment.maxDuration = tag.getFloat("maxDuration");
            attachment.intensity = tag.getFloat("intensity");
            return attachment;
        }
    }
}
