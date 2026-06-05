package com.endshop.job.effect.buff;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 返还技力效果 - 消耗技力后返还部分
 * 实际返还逻辑在事件处理器中实现
 */
public class EnergyRefundEffect extends MobEffect {
    
    private static final float REFUND_PERCENT = 0.3f; // 基础返还30%
    
    public EnergyRefundEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x800080); // 紫色
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) {
            return true;
        }
        
        // 返还技力效果：在使用技能后触发
        // 实际逻辑在事件处理器中实现
        // 这里只负责效果显示和状态管理
        
        return true;
    }
    
    /**
     * 获取返还百分比
     */
    public static float getRefundRate(int amplifier) {
        return REFUND_PERCENT * (amplifier + 1);
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 不需要每tick更新，由事件处理器触发
        return duration % 20 == 0;
    }
}
