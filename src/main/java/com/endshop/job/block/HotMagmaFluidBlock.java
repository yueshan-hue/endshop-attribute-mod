package com.endshop.job.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 灼热的岩浆流体方块
 * 进入的生物会受到严重灼烧伤害
 */
public class HotMagmaFluidBlock extends LiquidBlock {
    
    public HotMagmaFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 对活体实体造成严重灼烧伤害
        if (entity instanceof LivingEntity livingEntity) {
            if (level.getGameTime() % 5 == 0) { // 每0.25秒伤害一次
                livingEntity.hurt(livingEntity.damageSources().onFire(), 4.0F);
                livingEntity.igniteForSeconds(5);
            }
        }
    }
}
