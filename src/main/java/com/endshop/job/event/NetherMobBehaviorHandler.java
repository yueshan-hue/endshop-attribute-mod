package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 下界生物特殊行为事件处理器
 * - 烈焰人和岩浆怪在地狱门附近刷新
 * - 接触水时尝试转换为岩浆
 * - 烈焰人点燃树木
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class NetherMobBehaviorHandler {
    
    // 记录每个生物上次转换岩浆的日期(按天计算)
    private static final Map<UUID, Long> lastLavaConversionDay = new HashMap<>();
    
    /**
     * 实体Tick事件 - 处理水和树木交互
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (event.getEntity() instanceof Mob mob) {
    //         String entityId = mob.getType().getDescriptionId();
    //         
    //         // 只处理烈焰人和岩浆怪
    //         if (!entityId.equals("entity.minecraft.blaze") && 
    //             !entityId.equals("entity.minecraft.magma_cube")) {
    //             return;
    //         }
    //         
    //         Level level = mob.level();
    //         if (level.isClientSide) return;
    //         
    //         BlockPos pos = mob.blockPosition();
    //         
    //         // 检查是否接触水
    //         if (isTouchingWater(level, pos)) {
    //             tryConvertToLava(mob, level, pos);
    //         }
    //         
    //         // 烈焰人点燃树木
    //         if (entityId.equals("entity.minecraft.blaze")) {
    //             tryIgniteNearbyTrees(mob, level, pos);
    //         }
    //     }
    // }
    
    /**
     * 世界Tick事件 - 在地狱门附近生成烈焰人和岩浆怪
     */
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        
        // 只在主世界处理
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        
        // 每100 tick (5秒) 尝试生成一次
        if (level.getGameTime() % 100 != 0) {
            return;
        }
        
        // 随机选择一个玩家附近的地狱门
        var players = level.players();
        if (players.isEmpty()) return;
        
        var randomPlayer = players.get(level.random.nextInt(players.size()));
        BlockPos playerPos = randomPlayer.blockPosition();
        
        // 在玩家周围64格范围内搜索地狱门
        for (int x = -64; x <= 64; x += 16) {
            for (int z = -64; z <= 64; z += 16) {
                BlockPos checkPos = playerPos.offset(x, 0, z);
                
                // 检查是否是地狱门框架
                if (isNearNetherPortal(level, checkPos)) {
                    // 尝试生成烈焰人或岩浆怪
                    spawnNetherMobNearPortal(level, checkPos);
                    return; // 每次只生成一个
                }
            }
        }
    }
    
    /**
     * 检查位置是否接触水
     */
    private static boolean isTouchingWater(Level level, BlockPos pos) {
        // 检查脚下和周围是否有水
        BlockPos[] checkPositions = {
            pos.below(),
            pos.north(),
            pos.south(),
            pos.east(),
            pos.west()
        };
        
        for (BlockPos checkPos : checkPositions) {
            var fluidState = level.getFluidState(checkPos);
            if (!fluidState.isEmpty() && fluidState.is(net.minecraft.tags.FluidTags.WATER)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 尝试将水转换为岩浆
     */
    private static void tryConvertToLava(Mob mob, Level level, BlockPos pos) {
        UUID mobUUID = mob.getUUID();
        long currentDay = level.getDayTime() / 24000; // 获取当前天数
        
        // 检查是否已经今天转换过
        Long lastDay = lastLavaConversionDay.get(mobUUID);
        if (lastDay != null && lastDay == currentDay) {
            return; // 今天已经尝试过了
        }
        
        // 0.2% 成功率
        if (level.random.nextDouble() < 0.002) {
            // 查找周围的水方块并转换为岩浆
            BlockPos[] waterPositions = {
                pos.below(),
                pos.north(),
                pos.south(),
                pos.east(),
                pos.west()
            };
            
            for (BlockPos waterPos : waterPositions) {
                var fluidState = level.getFluidState(waterPos);
                if (!fluidState.isEmpty() && fluidState.is(net.minecraft.tags.FluidTags.WATER)) {
                    
                    // 转换为岩浆
                    level.setBlockAndUpdate(waterPos, Blocks.LAVA.defaultBlockState());
                    
                    EndshopJob.LOGGER.debug("[下界生物] {} 成功将水转换为岩浆!", 
                        mob.getName().getString());
                    
                    // 记录今天已转换
                    lastLavaConversionDay.put(mobUUID, currentDay);
                    
                    // 播放音效
                    level.playSound(null, waterPos, 
                        net.minecraft.sounds.SoundEvents.LAVA_POP,
                        net.minecraft.sounds.SoundSource.BLOCKS,
                        1.0f, 1.0f);
                    
                    return; // 只转换一个方块
                }
            }
        }
    }
    
    /**
     * 烈焰人尝试点燃附近的树木
     */
    private static void tryIgniteNearbyTrees(Mob mob, Level level, BlockPos pos) {
        // 每40 tick (2秒) 尝试一次
        if (mob.tickCount % 40 != 0) {
            return;
        }
        
        // 搜索周围8格内的木头方块
        int searchRadius = 8;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = level.getBlockState(checkPos);
                    
                    // 检查是否是木头或树叶
                    if (isWoodBlock(state) || isLeafBlock(state)) {
                        // 30% 概率点燃
                        if (level.random.nextDouble() < 0.3) {
                            level.setBlockAndUpdate(checkPos, Blocks.FIRE.defaultBlockState());
                            
                            EndshopJob.LOGGER.debug("[烈焰人] {} 点燃了树木 at {}", 
                                mob.getName().getString(),
                                checkPos);
                            
                            // 播放点火音效
                            level.playSound(null, checkPos,
                                net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE,
                                net.minecraft.sounds.SoundSource.BLOCKS,
                                0.5f, 1.0f);
                            
                            return; // 只点燃一个方块
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 检查是否是木头方块
     */
    private static boolean isWoodBlock(BlockState state) {
        return state.getBlock() == Blocks.OAK_LOG ||
               state.getBlock() == Blocks.SPRUCE_LOG ||
               state.getBlock() == Blocks.BIRCH_LOG ||
               state.getBlock() == Blocks.JUNGLE_LOG ||
               state.getBlock() == Blocks.ACACIA_LOG ||
               state.getBlock() == Blocks.DARK_OAK_LOG ||
               state.getBlock() == Blocks.CRIMSON_STEM ||
               state.getBlock() == Blocks.WARPED_STEM ||
               state.getBlock() == Blocks.OAK_WOOD ||
               state.getBlock() == Blocks.SPRUCE_WOOD ||
               state.getBlock() == Blocks.BIRCH_WOOD ||
               state.getBlock() == Blocks.JUNGLE_WOOD ||
               state.getBlock() == Blocks.ACACIA_WOOD ||
               state.getBlock() == Blocks.DARK_OAK_WOOD;
    }
    
    /**
     * 检查是否是树叶方块
     */
    private static boolean isLeafBlock(BlockState state) {
        return state.getBlock() == Blocks.OAK_LEAVES ||
               state.getBlock() == Blocks.SPRUCE_LEAVES ||
               state.getBlock() == Blocks.BIRCH_LEAVES ||
               state.getBlock() == Blocks.JUNGLE_LEAVES ||
               state.getBlock() == Blocks.ACACIA_LEAVES ||
               state.getBlock() == Blocks.DARK_OAK_LEAVES;
    }
    
    /**
     * 检查位置附近是否有地狱门
     */
    private static boolean isNearNetherPortal(Level level, BlockPos pos) {
        // 检查3x3x3范围内的地狱门方块
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = level.getBlockState(checkPos);
                    
                    if (state.getBlock() == Blocks.NETHER_PORTAL) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * 在地狱门附近生成下界生物
     */
    private static void spawnNetherMobNearPortal(Level level, BlockPos portalPos) {
        // 在地狱门上方生成
        BlockPos spawnPos = portalPos.above(2);
        
        // 确保生成位置是空气
        if (!level.getBlockState(spawnPos).isAir()) {
            return;
        }
        
        // 50% 概率生成烈焰人，50% 生成岩浆怪
        Mob mob;
        if (level.random.nextBoolean()) {
            mob = new net.minecraft.world.entity.monster.Blaze(
                net.minecraft.world.entity.EntityType.BLAZE, level);
        } else {
            mob = new net.minecraft.world.entity.monster.MagmaCube(
                net.minecraft.world.entity.EntityType.MAGMA_CUBE, level);
        }
        
        mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        
        // 添加到世界
        if (level.addFreshEntity(mob)) {
            EndshopJob.LOGGER.debug("[下界生物] 在地狱门附近生成了 {}", 
                mob.getType().getDescriptionId());
            
            // 播放生成音效
            level.playSound(null, spawnPos,
                net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN,
                net.minecraft.sounds.SoundSource.HOSTILE,
                0.5f, 1.0f);
        }
    }
}
