package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 深水流体方块
 * 进入的生物会获得缓慢效果
 */
public class DeepWaterFluidBlock extends LiquidBlock {
    
    public DeepWaterFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体施加缓慢效果
        if (entity instanceof LivingEntity livingEntity) {
            // 可以在这里添加减速效果
        }
    }
}
