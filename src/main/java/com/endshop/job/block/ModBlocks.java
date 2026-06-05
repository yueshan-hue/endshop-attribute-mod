package com.endshop.job.block;

import com.endshop.job.EndshopJob;
import com.endshop.job.fluid.ModFluids;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 方块注册表
 */
public class ModBlocks {
    
    public static final DeferredRegister<Block> BLOCKS = 
            DeferredRegister.create(Registries.BLOCK, EndshopJob.MODID);
    
    // 侵蚀流体方块
    public static final DeferredHolder<Block, LiquidBlock> EROSION_FLUID = 
            registerBlock("erosion_fluid", () -> new ErosionFluidBlock(
                    (FlowingFluid) ModFluids.EROSION_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_PURPLE)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 虚空侵蚀流体方块
    public static final DeferredHolder<Block, LiquidBlock> VOID_EROSION_FLUID = 
            registerBlock("void_erosion_fluid", () -> new VoidErosionFluidBlock(
                    (FlowingFluid) ModFluids.VOID_EROSION_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_PURPLE)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 工业盐酸流体方块
    public static final DeferredHolder<Block, LiquidBlock> HYDROCHLORIC_ACID_FLUID = 
            registerBlock("hydrochloric_acid_fluid", () -> new HydrochloricAcidFluidBlock(
                    (FlowingFluid) ModFluids.HYDROCHLORIC_ACID_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_YELLOW)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 快要冷却的熔岩流体方块
    public static final DeferredHolder<Block, LiquidBlock> COOLING_LAVA_FLUID = 
            registerBlock("cooling_lava_fluid", () -> new CoolingLavaFluidBlock(
                    (FlowingFluid) ModFluids.COOLING_LAVA_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)
                            .mapColor(MapColor.COLOR_ORANGE)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 氯化亚铁流体方块
    public static final DeferredHolder<Block, LiquidBlock> FERROUS_CHLORIDE_FLUID = 
            registerBlock("ferrous_chloride_fluid", () -> new FerrousChlorideFluidBlock(
                    (FlowingFluid) ModFluids.FERROUS_CHLORIDE_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 深水流体方块
    public static final DeferredHolder<Block, LiquidBlock> DEEP_WATER_FLUID = 
            registerBlock("deep_water_fluid", () -> new DeepWaterFluidBlock(
                    (FlowingFluid) ModFluids.DEEP_WATER_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_BLUE)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 灼热的岩浆流体方块
    public static final DeferredHolder<Block, LiquidBlock> HOT_MAGMA_FLUID = 
            registerBlock("hot_magma_fluid", () -> new HotMagmaFluidBlock(
                    (FlowingFluid) ModFluids.HOT_MAGMA_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)
                            .mapColor(MapColor.COLOR_RED)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 烈焰人的食物流体方块
    public static final DeferredHolder<Block, LiquidBlock> BLAZE_FOOD_FLUID = 
            registerBlock("blaze_food_fluid", () -> new BlazeFoodFluidBlock(
                    (FlowingFluid) ModFluids.BLAZE_FOOD_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)
                            .mapColor(MapColor.COLOR_YELLOW)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 硫酸亚铁流体方块
    public static final DeferredHolder<Block, LiquidBlock> FERROUS_SULFATE_FLUID = 
            registerBlock("ferrous_sulfate_fluid", () -> new FerrousSulfateFluidBlock(
                    (FlowingFluid) ModFluids.FERROUS_SULFATE_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_GREEN)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    // 葡萄汁流体方块
    public static final DeferredHolder<Block, LiquidBlock> GRAPE_JUICE_FLUID = 
            registerBlock("grape_juice_fluid", () -> new GrapeJuiceFluidBlock(
                    (FlowingFluid) ModFluids.GRAPE_JUICE_SOURCE.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_MAGENTA)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .pushReaction(PushReaction.DESTROY)
            ));
    
    private static <T extends Block> DeferredHolder<Block, T> registerBlock(String name, Supplier<T> block) {
        DeferredHolder<Block, T> holder = BLOCKS.register(name, block);
        EndshopJob.LOGGER.info("[方块注册] 已注册方块: {}", name);
        return holder;
    }
    
    /**
     * 注册所有方块
     */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
