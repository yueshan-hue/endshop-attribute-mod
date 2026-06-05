package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 烈焰人的食物流体方块
 * 进入的生物会受到火焰伤害
 */
public class BlazeFoodFluidBlock extends LiquidBlock {
    
    public BlazeFoodFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 10 == 0) {
                livingEntity.hurt(livingEntity.damageSources().onFire(), 3.0F);
                livingEntity.igniteForSeconds(4);
            }
        }
    }
}
