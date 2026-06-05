package com.endshop.job.block;

import com.endshop.job.EndshopJob;
import com.endshop.job.effect.ModEffects;
import com.endshop.job.fluid.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 侵蚀流体方块
 * 进入的生物会获得侵蚀效果，每分钟累积一层
 */
public class ErosionFluidBlock extends LiquidBlock {
    
    public ErosionFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        
        // 检查配置是否启用侵蚀流体效果
        if (!com.endshop.job.config.ModConfig.ENABLE_EROSION.get() || 
            !com.endshop.job.config.ModConfig.ENABLE_EROSION_FLUID.get()) {
            return;
        }
        
        // 只对活体实体生效
        if (entity instanceof LivingEntity livingEntity) {
            // 检查是否已有侵蚀效果
            if (livingEntity.getEffect(ModEffects.EROSION) == null) {
                // 添加无限持续时间的侵蚀效果
                livingEntity.addEffect(new MobEffectInstance(
                    ModEffects.EROSION,
                    Integer.MAX_VALUE,
                    0,
                    false,
                    false
                ));
                
                EndshopJob.LOGGER.debug("[侵蚀流体] {} 获得了侵蚀效果", livingEntity.getName().getString());
            }
        }
    }
}
