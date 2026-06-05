package com.endshop.job.fluid;

import com.endshop.job.EndshopJob;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 流体注册表
 */
public class ModFluids {
    
    public static final DeferredRegister<Fluid> FLUIDS = 
            DeferredRegister.create(Registries.FLUID, EndshopJob.MODID);
    
    // 侵蚀流体源
    public static final DeferredHolder<Fluid, FlowingFluid> EROSION_SOURCE = 
            FLUIDS.register("erosion", () -> new ErosionFluid.Source(
                    createProperties()
            ));
    
    // 侵蚀流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> EROSION_FLOWING = 
            FLUIDS.register("flowing_erosion", () -> new ErosionFluid.Flowing(
                    createProperties()
            ));
    
    // 虚空侵蚀流体源
    public static final DeferredHolder<Fluid, FlowingFluid> VOID_EROSION_SOURCE = 
            FLUIDS.register("void_erosion", () -> new VoidErosionFluid.Source(
                    createVoidErosionProperties()
            ));
    
    // 虚空侵蚀流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> VOID_EROSION_FLOWING = 
            FLUIDS.register("flowing_void_erosion", () -> new VoidErosionFluid.Flowing(
                    createVoidErosionProperties()
            ));
    
    // 工业盐酸流体源
    public static final DeferredHolder<Fluid, FlowingFluid> HYDROCHLORIC_ACID_SOURCE = 
            FLUIDS.register("hydrochloric_acid", () -> new HydrochloricAcidFluid.Source(
                    createHydrochloricAcidProperties()
            ));
    
    // 工业盐酸流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> HYDROCHLORIC_ACID_FLOWING = 
            FLUIDS.register("flowing_hydrochloric_acid", () -> new HydrochloricAcidFluid.Flowing(
                    createHydrochloricAcidProperties()
            ));
    
    // 快要冷却的熔岩流体源
    public static final DeferredHolder<Fluid, FlowingFluid> COOLING_LAVA_SOURCE = 
            FLUIDS.register("cooling_lava", () -> new CoolingLavaFluid.Source(
                    createCoolingLavaProperties()
            ));
    
    // 快要冷却的熔岩流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> COOLING_LAVA_FLOWING = 
            FLUIDS.register("flowing_cooling_lava", () -> new CoolingLavaFluid.Flowing(
                    createCoolingLavaProperties()
            ));
    
    // 氯化亚铁流体源
    public static final DeferredHolder<Fluid, FlowingFluid> FERROUS_CHLORIDE_SOURCE = 
            FLUIDS.register("ferrous_chloride", () -> new FerrousChlorideFluid.Source(
                    createFerrousChlorideProperties()
            ));
    
    // 氯化亚铁流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> FERROUS_CHLORIDE_FLOWING = 
            FLUIDS.register("flowing_ferrous_chloride", () -> new FerrousChlorideFluid.Flowing(
                    createFerrousChlorideProperties()
            ));
    
    // 深水流体源
    public static final DeferredHolder<Fluid, FlowingFluid> DEEP_WATER_SOURCE = 
            FLUIDS.register("deep_water", () -> new DeepWaterFluid.Source(
                    createDeepWaterProperties()
            ));
    
    // 深水流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> DEEP_WATER_FLOWING = 
            FLUIDS.register("flowing_deep_water", () -> new DeepWaterFluid.Flowing(
                    createDeepWaterProperties()
            ));
    
    // 灼热的岩浆流体源
    public static final DeferredHolder<Fluid, FlowingFluid> HOT_MAGMA_SOURCE = 
            FLUIDS.register("hot_magma", () -> new HotMagmaFluid.Source(
                    createHotMagmaProperties()
            ));
    
    // 灼热的岩浆流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> HOT_MAGMA_FLOWING = 
            FLUIDS.register("flowing_hot_magma", () -> new HotMagmaFluid.Flowing(
                    createHotMagmaProperties()
            ));
    
    // 烈焰人的食物流体源
    public static final DeferredHolder<Fluid, FlowingFluid> BLAZE_FOOD_SOURCE = 
            FLUIDS.register("blaze_food", () -> new BlazeFoodFluid.Source(
                    createBlazeFoodProperties()
            ));
    
    // 烈焰人的食物流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> BLAZE_FOOD_FLOWING = 
            FLUIDS.register("flowing_blaze_food", () -> new BlazeFoodFluid.Flowing(
                    createBlazeFoodProperties()
            ));
    
    // 硫酸亚铁流体源
    public static final DeferredHolder<Fluid, FlowingFluid> FERROUS_SULFATE_SOURCE = 
            FLUIDS.register("ferrous_sulfate", () -> new FerrousSulfateFluid.Source(
                    createFerrousSulfateProperties()
            ));
    
    // 硫酸亚铁流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> FERROUS_SULFATE_FLOWING = 
            FLUIDS.register("flowing_ferrous_sulfate", () -> new FerrousSulfateFluid.Flowing(
                    createFerrousSulfateProperties()
            ));
    
    // 葡萄汁流体源
    public static final DeferredHolder<Fluid, FlowingFluid> GRAPE_JUICE_SOURCE = 
            FLUIDS.register("grape_juice", () -> new GrapeJuiceFluid.Source(
                    createGrapeJuiceProperties()
            ));
    
    // 葡萄汁流体流动
    public static final DeferredHolder<Fluid, FlowingFluid> GRAPE_JUICE_FLOWING = 
            FLUIDS.register("flowing_grape_juice", () -> new GrapeJuiceFluid.Flowing(
                    createGrapeJuiceProperties()
            ));
    
    private static BaseFlowingFluid.Properties createProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.EROSION_FLUID_TYPE::get,
                EROSION_SOURCE::get,
                EROSION_FLOWING::get
        ).bucket(EndshopJob.EROSION_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.EROSION_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createVoidErosionProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.VOID_EROSION_FLUID_TYPE::get,
                VOID_EROSION_SOURCE::get,
                VOID_EROSION_FLOWING::get
        ).bucket(EndshopJob.VOID_EROSION_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.VOID_EROSION_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createHydrochloricAcidProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.HYDROCHLORIC_ACID_FLUID_TYPE::get,
                HYDROCHLORIC_ACID_SOURCE::get,
                HYDROCHLORIC_ACID_FLOWING::get
        ).bucket(EndshopJob.HYDROCHLORIC_ACID_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.HYDROCHLORIC_ACID_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createCoolingLavaProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.COOLING_LAVA_FLUID_TYPE::get,
                COOLING_LAVA_SOURCE::get,
                COOLING_LAVA_FLOWING::get
        ).bucket(EndshopJob.COOLING_LAVA_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.COOLING_LAVA_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createFerrousChlorideProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.FERROUS_CHLORIDE_FLUID_TYPE::get,
                FERROUS_CHLORIDE_SOURCE::get,
                FERROUS_CHLORIDE_FLOWING::get
        ).bucket(EndshopJob.FERROUS_CHLORIDE_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.FERROUS_CHLORIDE_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createDeepWaterProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.DEEP_WATER_FLUID_TYPE::get,
                DEEP_WATER_SOURCE::get,
                DEEP_WATER_FLOWING::get
        ).bucket(EndshopJob.DEEP_WATER_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.DEEP_WATER_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createHotMagmaProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.HOT_MAGMA_FLUID_TYPE::get,
                HOT_MAGMA_SOURCE::get,
                HOT_MAGMA_FLOWING::get
        ).bucket(EndshopJob.HOT_MAGMA_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.HOT_MAGMA_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createBlazeFoodProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.BLAZE_FOOD_FLUID_TYPE::get,
                BLAZE_FOOD_SOURCE::get,
                BLAZE_FOOD_FLOWING::get
        ).bucket(EndshopJob.BLAZE_FOOD_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.BLAZE_FOOD_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createFerrousSulfateProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.FERROUS_SULFATE_FLUID_TYPE::get,
                FERROUS_SULFATE_SOURCE::get,
                FERROUS_SULFATE_FLOWING::get
        ).bucket(EndshopJob.FERROUS_SULFATE_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.FERROUS_SULFATE_FLUID.get());
    }
    
    private static BaseFlowingFluid.Properties createGrapeJuiceProperties() {
        return new BaseFlowingFluid.Properties(
                ModFluidTypes.GRAPE_JUICE_FLUID_TYPE::get,
                GRAPE_JUICE_SOURCE::get,
                GRAPE_JUICE_FLOWING::get
        ).bucket(EndshopJob.GRAPE_JUICE_BUCKET::get)
         .block(() -> com.endshop.job.block.ModBlocks.GRAPE_JUICE_FLUID.get());
    }
    
    public static void register(IEventBus modEventBus) {
        FLUIDS.register(modEventBus);
        EndshopJob.LOGGER.info("[侵蚀流体] 流体已注册");
        EndshopJob.LOGGER.info("[虚空侵蚀流体] 虚空流体已注册");
        EndshopJob.LOGGER.info("[工业盐酸] 流体已注册");
        EndshopJob.LOGGER.info("[快要冷却的熔岩] 流体已注册");
        EndshopJob.LOGGER.info("[氯化亚铁] 流体已注册");
        EndshopJob.LOGGER.info("[深水] 流体已注册");
        EndshopJob.LOGGER.info("[灼热的岩浆] 流体已注册");
        EndshopJob.LOGGER.info("[烈焰人的食物] 流体已注册");
        EndshopJob.LOGGER.info("[硫酸亚铁] 流体已注册");
        EndshopJob.LOGGER.info("[葡萄汁] 流体已注册");
    }
}
