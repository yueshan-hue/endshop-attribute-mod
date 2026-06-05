package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 虚空侵蚀流体方块
 * 进入的生物会受到魔法伤害
 */
public class VoidErosionFluidBlock extends LiquidBlock {
    
    public VoidErosionFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体造成魔法伤害
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 10 == 0) { // 每0.5秒伤害一次
                livingEntity.hurt(livingEntity.damageSources().magic(), 2.0F);
            }
        }
    }
}
