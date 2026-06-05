package com.endshop.job.event;

import com.endshop.job.combat.element.ElementAttachmentHelper;
import com.endshop.job.combat.element.ElementType;
import com.endshop.job.combat.enemy.PlayerAffixData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;

/**
 * 元素附着事件处理
 * 根据玩家装备的词缀，在攻击时为目标添加元素附着
 */
@EventBusSubscriber(modid = "endshopattribute")
public class ElementAttachmentEventHandler {
    
    /**
     * 实体受伤事件 - 应用元素附着
     */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        
        // 获取攻击者
        if (event.getSource().getEntity() instanceof Player player) {
            applyElementAffixes(player, target);
        }
    }
    
    /**
     * 根据玩家装备的词缀应用元素附着
     */
    private static void applyElementAffixes(Player player, LivingEntity target) {
        Map<String, Integer> equippedAffixes = PlayerAffixData.getEquippedAffixes(player);
        
        for (Map.Entry<String, Integer> entry : equippedAffixes.entrySet()) {
            String affixName = entry.getKey().toUpperCase();
            int level = entry.getValue();
            
            // 根据词缀类型应用不同的元素附着
            switch (affixName) {
                case "INFERNO" -> {
                    // 地狱火：应用火元素附着
                    float duration = 60 + (level * 20); // 3-7秒
                    float intensity = 5.0f + (level * 2.0f);
                    ElementAttachmentHelper.applyBurning(target, duration, intensity);
                    
                    // 播放音效和粒子
                    spawnElementParticles(target, ParticleTypes.FLAME, 10);
                    playElementSound(target, SoundEvents.FIRE_AMBIENT, 0.5f, 1.0f);
                }
                
                case "STORM" -> {
                    // 风暴：应用雷元素附着
                    float duration = 60 + (level * 20); // 3-7秒
                    float intensity = 5.0f + (level * 2.0f);
                    ElementAttachmentHelper.applyElectromagnetic(target, duration, intensity);
                    
                    // 播放音效和粒子
                    spawnElementParticles(target, ParticleTypes.ELECTRIC_SPARK, 8);
                    playElementSound(target, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4f, 1.2f);
                }
                
                case "VOID" -> {
                    // 虚空：应用草元素附着（代表自然/虚空）
                    float duration = 40 + (level * 15); // 2-5.5秒
                    float intensity = 6.0f + (level * 2.5f);
                    ElementAttachmentHelper.applyNature(target, duration, intensity);
                    
                    // 播放音效和粒子
                    spawnElementParticles(target, ParticleTypes.HAPPY_VILLAGER, 6);
                    playElementSound(target, SoundEvents.GRASS_BREAK, 0.3f, 0.8f);
                }
                
                case "CURSED" -> {
                    // 诅咒：应用冰元素附着（代表寒冷/诅咒）
                    float duration = 50 + (level * 15); // 2.5-6秒
                    float intensity = 4.0f + (level * 1.5f);
                    ElementAttachmentHelper.applyCold(target, duration, intensity);
                    
                    // 播放音效和粒子
                    spawnElementParticles(target, ParticleTypes.SNOWFLAKE, 8);
                    playElementSound(target, SoundEvents.GLASS_BREAK, 0.3f, 1.5f);
                }
                
                default -> {
                    // 其他词缀不应用元素附着
                }
            }
        }
    }
    
    /**
     * 生成元素粒子效果
     */
    private static void spawnElementParticles(LivingEntity entity, net.minecraft.core.particles.ParticleOptions particle, int count) {
        var level = entity.level();
        if (!level.isClientSide) return; // 只在客户端显示
        
        for (int i = 0; i < count; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
            double offsetY = level.random.nextDouble() * entity.getBbHeight();
            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
            
            level.addParticle(
                particle,
                entity.getX() + offsetX,
                entity.getY() + offsetY,
                entity.getZ() + offsetZ,
                0.0, 0.1, 0.0
            );
        }
    }
    
    /**
     * 播放元素音效
     */
    private static void playElementSound(LivingEntity entity, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        var level = entity.level();
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            sound, SoundSource.PLAYERS, volume, pitch);
    }
}
