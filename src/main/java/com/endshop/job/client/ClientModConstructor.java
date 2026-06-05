package com.endshop.job.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.fluid.ModFluidTypes;
import com.endshop.job.fluid.ModFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 客户端专用类 - 处理流体渲染等客户端功能
 */
@Mod(value = EndshopJob.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class ClientModConstructor {
    
    /**
     * 注册客户端流体扩展（用于渲染）
     */
    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        EndshopJob.LOGGER.info("[终末地职业] 注册客户端流体渲染扩展");
        
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/erosion_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/erosion_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF8B00FF; // 紫色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE; // 使用相同的纹理作为覆盖层
            }
        }, ModFluidTypes.EROSION_FLUID_TYPE.get());
        
        // 虚空侵蚀流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/void_erosion_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/void_erosion_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF8B00FF; // 紫色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.VOID_EROSION_FLUID_TYPE.get());
        
        // 工业盐酸流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/hydrochloric_acid_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/hydrochloric_acid_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFFDDDD00; // 淡黄色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.HYDROCHLORIC_ACID_FLUID_TYPE.get());
        
        // 快要冷却的熔岩流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/cooling_lava_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/cooling_lava_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFFFF8800; // 橙色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.COOLING_LAVA_FLUID_TYPE.get());
        
        // 氯化亚铁流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/ferrous_chloride_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/ferrous_chloride_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF66BBFF; // 浅蓝色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.FERROUS_CHLORIDE_FLUID_TYPE.get());
        
        // 深水流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/deep_water_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/deep_water_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF0066CC; // 深蓝色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.DEEP_WATER_FLUID_TYPE.get());
        
        // 灼热的岩浆流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/hot_magma_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/hot_magma_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFFFF2200; // 红黄色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.HOT_MAGMA_FLUID_TYPE.get());
        
        // 烈焰人的食物流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/blaze_food_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/blaze_food_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFFFFAA00; // 橙黄色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.BLAZE_FOOD_FLUID_TYPE.get());
        
        // 硫酸亚铁流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/ferrous_sulfate_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/ferrous_sulfate_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF33CC66; // 绿色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.FERROUS_SULFATE_FLUID_TYPE.get());
        
        // 葡萄汁流体渲染
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private static final ResourceLocation STILL_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/grape_juice_still");
            private static final ResourceLocation FLOWING_TEXTURE = 
                ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "block/grape_juice_flow");
            
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }
            
            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }
            
            @Override
            public int getTintColor() {
                return 0xFF880066; // 紫红色 (ARGB格式)
            }
            
            @Override
            public ResourceLocation getOverlayTexture() {
                return STILL_TEXTURE;
            }
        }, ModFluidTypes.GRAPE_JUICE_FLUID_TYPE.get());
        
        EndshopJob.LOGGER.info("[终末地职业] 侵蚀流体渲染扩展注册完成");
    }
}
