package com.endshop.job.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * 氯化亚铁流体
 */
public abstract class FerrousChlorideFluid extends BaseFlowingFluid {
    
    public FerrousChlorideFluid(Properties properties) {
        super(properties);
    }
    
    @Override
    public Fluid getFlowing() {
        return ModFluids.FERROUS_CHLORIDE_FLOWING.get();
    }
    
    @Override
    public Fluid getSource() {
        return ModFluids.FERROUS_CHLORIDE_SOURCE.get();
    }
    
    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
    }
    
    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 4;
    }
    
    @Override
    protected int getDropOff(LevelReader level) {
        return 1;
    }
    
    @Override
    public boolean isSame(Fluid fluid) {
        return fluid == ModFluids.FERROUS_CHLORIDE_SOURCE.get() || fluid == ModFluids.FERROUS_CHLORIDE_FLOWING.get();
    }
    
    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
        return false;
    }
    
    @Override
    public int getTickDelay(LevelReader level) {
        return 5;
    }
    
    @Override
    protected float getExplosionResistance() {
        return 100.0F;
    }

    public static class Source extends FerrousChlorideFluid {
        public Source(Properties properties) {
            super(properties);
        }
        
        @Override
        public int getAmount(FluidState state) {
            return 8;
        }
        
        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
    
    public static class Flowing extends FerrousChlorideFluid {
        public Flowing(Properties properties) {
            super(properties);
        }
        
        @Override
        protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        
        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }
        
        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
