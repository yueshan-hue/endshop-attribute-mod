package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 快要冷却的熔岩流体方块
 * 进入的生物会受到灼烧伤害并减速
 */
public class CoolingLavaFluidBlock extends LiquidBlock {
    
    public CoolingLavaFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体造成灼烧伤害
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 10 == 0) { // 每0.5秒伤害一次
                livingEntity.hurt(livingEntity.damageSources().onFire(), 2.0F);
                livingEntity.igniteForSeconds(3);
            }
        }
    }
}
