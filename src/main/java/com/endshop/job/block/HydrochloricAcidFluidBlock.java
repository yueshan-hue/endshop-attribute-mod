package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 工业盐酸流体方块
 * 进入的生物会受到酸性伤害
 */
public class HydrochloricAcidFluidBlock extends LiquidBlock {
    
    public HydrochloricAcidFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体造成酸性伤害
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 20 == 0) { // 每秒伤害一次
                livingEntity.hurt(livingEntity.damageSources().magic(), 1.0F);
            }
        }
    }
}
