package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 氯化亚铁流体方块
 * 进入的生物会受到轻微腐蚀伤害
 */
public class FerrousChlorideFluidBlock extends LiquidBlock {
    
    public FerrousChlorideFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体造成轻微腐蚀伤害
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 40 == 0) { // 每2秒伤害一次
                livingEntity.hurt(livingEntity.damageSources().magic(), 0.5F);
            }
        }
    }
}
