package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.VillagerDataAttachment;
import com.endshop.job.villager.VillagerTradeManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 村民系统事件处理器 - 管理村民等级和交易
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class VillagerEventHandler {
    
    /**
     * 实体加入世界事件 - 为村民分配等级
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Villager villager) {
            var villagerData = VillagerDataAttachment.get(villager);
            
            // 只在首次生成时分配等级
            if (villagerData.getLevel() == 1 && !villagerData.isTradesInitialized()) {
                // 根据随机数分配等级 (1-50)
                int level = generateVillagerLevel();
                villagerData.setLevel(level);
                
                EndshopJob.LOGGER.debug("[村民等级] {} 生成为等级 {} ({})", 
                    villager.getName().getString(),
                    level,
                    villagerData.getRarityLabel());
            }
        }
    }
    
    /**
     * 玩家与村民交互事件 - 初始化交易
     */
    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Villager villager) {
            var villagerData = VillagerDataAttachment.get(villager);
            
            // 【重要修复】只在服务端初始化交易
            // 客户端调用 villager.getOffers() 会抛出 IllegalStateException: Cannot load Villager offers on the client
            if (villager.level().isClientSide) {
                return;
            }
            
            // 如果交易未初始化,立即初始化
            if (!villagerData.isTradesInitialized()) {
                VillagerTradeManager.initializeTrades(villager);
                
                // 显示村民等级信息（已经在服务端）
                event.getEntity().sendSystemMessage(
                    Component.literal("§6[村民] §f" + villager.getName().getString() + 
                    " §7- 等级 §e" + villagerData.getLevel() + 
                    " §r(" + villagerData.getRarityLabel() + "§r)")
                );
            }
        }
    }
    
    /**
     * 村民死亡事件 - 掉落物品
     */
    @SubscribeEvent
    public static void onVillagerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Villager villager) {
            // 只在服务端处理
            if (villager.level().isClientSide) return;
            
            var villagerData = VillagerDataAttachment.get(villager);
            int level = villagerData.getLevel();
            int rarity = villagerData.getRarity();
            
            // 根据等级和稀有度决定掉落
            if (level >= 10) {
                // 等级10+ 村民掉落经验瓶
                int expCount = level / 5;
                var expBottle = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EXPERIENCE_BOTTLE, expCount);
                villager.spawnAtLocation(expBottle);
            }
            
            if (rarity >= 1) {
                // 精英及以上村民额外掉落绿宝石
                int emeraldCount = rarity * 2 + (level / 10);
                var emerald = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, emeraldCount);
                villager.spawnAtLocation(emerald);
            }
            
            if (rarity >= 2 && level >= 30) {
                // 首领级且等级30+ 村民有几率掉落钻石
                if (Math.random() < 0.3) {
                    var diamond = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 1);
                    villager.spawnAtLocation(diamond);
                }
            }
            
            EndshopJob.LOGGER.debug("[村民死亡] {} (等级{}, {}) 掉落了战利品", 
                villager.getName().getString(),
                level,
                villagerData.getRarityLabel());
        }
    }
    
    /**
     * 村民Tick事件 - 定期升级
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (event.getEntity() instanceof Villager villager) {
    //         var villagerData = VillagerDataAttachment.get(villager);
    //         
    //         // 只在服务端处理
    //         if (villager.level().isClientSide) return;
    //         
    //         // 每24000 tick (游戏内1天) 有1%概率升级
    //         if (villager.tickCount % 24000 == 0 && Math.random() < 0.01) {
    //             int oldLevel = villagerData.getLevel();
    //             villagerData.levelUp();
    //             int newLevel = villagerData.getLevel();
    //             
    //             if (newLevel > oldLevel) {
    //                 EndshopJob.LOGGER.debug("[村民升级] {} 从等级 {} 升级到 {}", 
    //                     villager.getName().getString(),
    //                     oldLevel,
    //                     newLevel);
    //                 
    //                 // 重新初始化交易
    //                 villagerData.setTradesInitialized(false);
    //                 VillagerTradeManager.initializeTrades(villager);
    //             }
    //         }
    //     }
    // }
    
    /**
     * 生成村民等级
     * 等级分布: 大部分低级,少量高级
     */
    private static int generateVillagerLevel() {
        double roll = Math.random();
        
        if (roll < 0.40) {
            // 40% 几率: 1-10级 (普通)
            return 1 + (int)(Math.random() * 10);
        } else if (roll < 0.70) {
            // 30% 几率: 11-20级 (优秀)
            return 11 + (int)(Math.random() * 10);
        } else if (roll < 0.90) {
            // 20% 几率: 21-30级 (稀有)
            return 21 + (int)(Math.random() * 10);
        } else if (roll < 0.98) {
            // 8% 几率: 31-40级 (史诗)
            return 31 + (int)(Math.random() * 10);
        } else {
            // 2% 几率: 41-50级 (传说)
            return 41 + (int)(Math.random() * 10);
        }
    }
}
