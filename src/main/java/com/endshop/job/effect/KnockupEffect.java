package com.endshop.job.effect;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 击飞效果
 * 将目标向上击飞并施加短暂控制（无法移动）
 * 每等级增加击飞高度和滞空时间
 * 
 * 使用方式：
 * 1. 自动模式：通过事件监听器自动处理（推荐）
 * 2. 手动模式：调用 applyKnockup()
 */
public class KnockupEffect extends MobEffect {
    
    public KnockupEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFA500); // 橙色
    }
    
    /**
     * 应用击飞效果（由外部调用）
     */
    public static void applyKnockup(LivingEntity entity, int amplifier) {
        // 只在服务端执行击飞逻辑
        if (entity.level().isClientSide) {
            return;
        }
        
        // 播放击飞音效
        entity.level().playSound(
            null,
            entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.PLAYER_ATTACK_KNOCKBACK,
            SoundSource.PLAYERS,
            1.0F,
            1.2F + amplifier * 0.1F
        );
        
        // 计算击飞力度（等级越高，击飞越高）
        double upwardVelocity = 1.0 + amplifier * 0.4;
        double horizontalReduction = 0.2; // 水平速度减少到20%
        
        // 设置向上的速度
        Vec3 currentMotion = entity.getDeltaMovement();
        entity.setDeltaMovement(
            currentMotion.x * horizontalReduction,  // 减少水平速度
            upwardVelocity,                          // 向上的速度
            currentMotion.z * horizontalReduction   // 减少水平速度
        );
        
        // 添加缓慢下落效果（延长滞空时间）
        int slowFallDuration = 40 + amplifier * 20; // 2秒 + 每等级1秒
        entity.addEffect(new MobEffectInstance(
            MobEffects.SLOW_FALLING,
            slowFallDuration,
            0,
            false,  // 不显示粒子
            false   // 不显示图标
        ));
        
        // 添加移动减速效果
        entity.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            slowFallDuration,
            5 + amplifier * 2, // 高等级减速
            false,
            false
        ));
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        // 击飞效果只在开始时执行一次，不需要每tick处理
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 不需要每tick执行
        return false;
    }
}
