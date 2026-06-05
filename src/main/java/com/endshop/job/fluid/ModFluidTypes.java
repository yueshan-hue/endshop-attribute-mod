package com.endshop.job.fluid;

import com.endshop.job.EndshopJob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 流体类型注册表
 */
public class ModFluidTypes {
    
    public static final DeferredRegister<FluidType> FLUID_TYPES = 
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, EndshopJob.MODID);
    
    // 侵蚀流体类型
    public static final DeferredHolder<FluidType, FluidType> EROSION_FLUID_TYPE = 
            FLUID_TYPES.register("erosion", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1500)
                            .viscosity(5000)
                            .temperature(300)
                            .lightLevel(8)
            ));
    
    // 虚空侵蚀流体类型
    public static final DeferredHolder<FluidType, FluidType> VOID_EROSION_FLUID_TYPE = 
            FLUID_TYPES.register("void_erosion", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1500)
                            .viscosity(5000)
                            .temperature(300)
                            .lightLevel(10)
            ));
    
    // 工业盐酸流体类型
    public static final DeferredHolder<FluidType, FluidType> HYDROCHLORIC_ACID_FLUID_TYPE = 
            FLUID_TYPES.register("hydrochloric_acid", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1200)
                            .viscosity(1000)
                            .temperature(300)
                            .lightLevel(0)
            ));
    
    // 快要冷却的熔岩流体类型
    public static final DeferredHolder<FluidType, FluidType> COOLING_LAVA_FLUID_TYPE = 
            FLUID_TYPES.register("cooling_lava", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(2000)
                            .viscosity(10000)
                            .temperature(800)
                            .lightLevel(12)
            ));
    
    // 氯化亚铁流体类型
    public static final DeferredHolder<FluidType, FluidType> FERROUS_CHLORIDE_FLUID_TYPE = 
            FLUID_TYPES.register("ferrous_chloride", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1300)
                            .viscosity(1200)
                            .temperature(300)
                            .lightLevel(0)
            ));
    
    // 深水流体类型
    public static final DeferredHolder<FluidType, FluidType> DEEP_WATER_FLUID_TYPE = 
            FLUID_TYPES.register("deep_water", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1000)
                            .viscosity(1000)
                            .temperature(280)
                            .lightLevel(0)
            ));
    
    // 灼热的岩浆流体类型
    public static final DeferredHolder<FluidType, FluidType> HOT_MAGMA_FLUID_TYPE = 
            FLUID_TYPES.register("hot_magma", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(2500)
                            .viscosity(15000)
                            .temperature(1200)
                            .lightLevel(15)
            ));
    
    // 烈焰人的食物流体类型
    public static final DeferredHolder<FluidType, FluidType> BLAZE_FOOD_FLUID_TYPE = 
            FLUID_TYPES.register("blaze_food", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1000)
                            .viscosity(1000)
                            .temperature(600)
                            .lightLevel(10)
            ));
    
    // 硫酸亚铁流体类型
    public static final DeferredHolder<FluidType, FluidType> FERROUS_SULFATE_FLUID_TYPE = 
            FLUID_TYPES.register("ferrous_sulfate", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1300)
                            .viscosity(1200)
                            .temperature(300)
                            .lightLevel(0)
            ));
    
    // 葡萄汁流体类型
    public static final DeferredHolder<FluidType, FluidType> GRAPE_JUICE_FLUID_TYPE = 
            FLUID_TYPES.register("grape_juice", () -> new FluidType(
                    FluidType.Properties.create()
                            .density(1100)
                            .viscosity(1100)
                            .temperature(300)
                            .lightLevel(0)
            ));
    
    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        EndshopJob.LOGGER.info("[侵蚀流体] 流体类型已注册");
        EndshopJob.LOGGER.info("[虚空侵蚀流体] 虚空流体类型已注册");
        EndshopJob.LOGGER.info("[工业盐酸] 流体类型已注册");
        EndshopJob.LOGGER.info("[快要冷却的熔岩] 流体类型已注册");
        EndshopJob.LOGGER.info("[氯化亚铁] 流体类型已注册");
        EndshopJob.LOGGER.info("[深水] 流体类型已注册");
        EndshopJob.LOGGER.info("[灼热的岩浆] 流体类型已注册");
        EndshopJob.LOGGER.info("[烈焰人的食物] 流体类型已注册");
        EndshopJob.LOGGER.info("[硫酸亚铁] 流体类型已注册");
        EndshopJob.LOGGER.info("[葡萄汁] 流体类型已注册");
    }
}
