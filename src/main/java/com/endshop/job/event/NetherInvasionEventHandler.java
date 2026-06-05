package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.nether.NetherInvasionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 地狱入侵事件处理器 - 检测地狱门搭建和触发入侵
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class NetherInvasionEventHandler {
    
    // 记录玩家上次检查的位置
    private static final Map<UUID, LastCheckData> lastCheckMap = new HashMap<>();
    
    /**
     * 玩家放置方块事件 - 检测地狱门搭建
     */
    @SubscribeEvent
    public static void onPlayerPlaceBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;
        
        BlockPos pos = event.getPos();
        Level level = event.getLevel();
        
        // 检查是否放置了黑曜石
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() == Blocks.OBSIDIAN) {
            // 延迟检查是否形成地狱门(因为需要等待框架完成)
            level.scheduleTick(pos, Blocks.OBSIDIAN, 10);
            
            // 检查周围是否形成地狱门
            checkForPortalFormation(level, pos, event.getEntity());
        }
    }
    
    /**
     * 玩家Tick事件 - 定期检查地狱入侵
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        UUID playerId = player.getUUID();
        LastCheckData lastCheck = lastCheckMap.get(playerId);
        
        // 每60秒检查一次
        if (lastCheck != null && player.tickCount - lastCheck.lastCheckTick < 1200) {
            return;
        }
        
        // 更新最后检查数据
        lastCheckMap.put(playerId, new LastCheckData(player.tickCount));
        
        // 检查地狱入侵
        try {
            NetherInvasionManager.checkInvasion(player.level(), player);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[地狱入侵] 检查入侵时发生错误: {}", e.getMessage());
        }
    }
    
    /**
     * 检查是否形成地狱门
     */
    private static void checkForPortalFormation(Level level, BlockPos pos, net.minecraft.world.entity.player.Player player) {
        // 搜索周围10格内的地狱门
        for (int x = -10; x <= 10; x++) {
            for (int y = -10; y <= 10; y++) {
                for (int z = -10; z <= 10; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = level.getBlockState(checkPos);
                    
                    if (state.getBlock() == Blocks.NETHER_PORTAL) {
                        // 检测到新地狱门!
                        handlePortalActivation(level, checkPos, player);
                        return;
                    }
                }
            }
        }
    }
    
    /**
     * 处理地狱门激活
     */
    private static void handlePortalActivation(Level level, BlockPos portalPos, net.minecraft.world.entity.player.Player player) {
        EndshopJob.LOGGER.warn("[地狱入侵] 玩家 {} 在 {} 激活了地狱门,地狱生物开始入侵!", 
            player.getName().getString(), portalPos);
        
        // 发送警告消息
        player.sendSystemMessage(
            net.minecraft.network.chat.Component.literal(
                "§c§l⚠ 警告! §f地狱门已激活! 地狱生物正在通过传送门入侵!"
            )
        );
        
        // 在地狱门周围生成入侵生物
        spawnPortalGuardians(level, portalPos);
    }
    
    /**
     * 在地狱门周围生成守卫生物
     */
    private static void spawnPortalGuardians(Level level, BlockPos portalPos) {
        java.util.Random random = new java.util.Random();
        
        // 生成5-10个生物
        int mobCount = 5 + random.nextInt(6);
        
        for (int i = 0; i < mobCount; i++) {
            // 在地狱门周围随机位置生成
            int offsetX = random.nextInt(20) - 10;
            int offsetZ = random.nextInt(20) - 10;
            BlockPos spawnPos = portalPos.offset(offsetX, random.nextInt(3), offsetZ);
            
            // 确保在地面上
            spawnPos = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                spawnPos
            );
            
            // 生成下界生物
            net.minecraft.world.entity.Mob mob = createNetherMob(level, random);
            if (mob != null) {
                mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                level.addFreshEntity(mob);
                
                // 播放生成音效
                level.playSound(null, spawnPos,
                    net.minecraft.sounds.SoundEvents.PORTAL_TRAVEL,
                    net.minecraft.sounds.SoundSource.HOSTILE,
                    0.5f, 1.0f);
            }
        }
    }
    
    /**
     * 创建下界生物
     */
    private static net.minecraft.world.entity.Mob createNetherMob(Level level, java.util.Random random) {
        double roll = random.nextDouble();
        
        if (roll < 0.25) {
            return new net.minecraft.world.entity.monster.ZombifiedPiglin(
                net.minecraft.world.entity.EntityType.ZOMBIFIED_PIGLIN, level);
        } else if (roll < 0.45) {
            return new net.minecraft.world.entity.monster.Blaze(
                net.minecraft.world.entity.EntityType.BLAZE, level);
        } else if (roll < 0.60) {
            return new net.minecraft.world.entity.monster.MagmaCube(
                net.minecraft.world.entity.EntityType.MAGMA_CUBE, level);
        } else if (roll < 0.75) {
            return new net.minecraft.world.entity.monster.Skeleton(
                net.minecraft.world.entity.EntityType.SKELETON, level);
        } else {
            return new net.minecraft.world.entity.monster.Zombie(
                net.minecraft.world.entity.EntityType.ZOMBIE, level);
        }
    }
    
    /**
     * 最后检查数据结构
     */
    private static class LastCheckData {
        public final int lastCheckTick;
        
        public LastCheckData(int lastCheckTick) {
            this.lastCheckTick = lastCheckTick;
        }
    }
}
