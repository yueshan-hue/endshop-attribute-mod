package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.entity.OperatorManager;
import com.endshop.job.item.JobBookItem;
import com.endshop.job.network.SyncOperatorListPacket;
import com.endshop.job.network.SyncSkillDataPacket;
import com.endshop.job.network.SyncJobPacket;
import com.endshop.job.network.TalentSyncPayload;
import com.endshop.job.profession.Profession;
import com.endshop.job.skill.PassiveSkillManager;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.talent.extended.PlayerTalentData;
import com.endshop.job.talent.extended.TalentAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * 玩家登录事件处理 - 同步职业数据到客户端
 */
@EventBusSubscriber
public class PlayerLoginHandler {
    
    /**
     * 玩家登录时同步职业数据
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            // 获取玩家的职业（这会触发数据加载）
            Profession playerJob = JobDataAttachment.getJob(serverPlayer);
            
            // 如果玩家还没有选择职业，给予职业书
            if (playerJob == Profession.NONE) {
                giveJobBook(serverPlayer);
            }
            
            // 获取玩家的技能数据
            SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(serverPlayer);
            
            // 输出调试信息
            System.out.println("===========================================");
            System.out.println("玩家 " + serverPlayer.getName().getString() + " 登录");
            System.out.println("职业：" + playerJob.name() + " (" + playerJob.getDisplayName() + ")");
            System.out.println("已解锁技能：" + skillData.getUnlockedSkills().size() + " 个");
            for (String skillId : skillData.getUnlockedSkills()) {
                System.out.println("  - " + skillId);
            }
            System.out.println("===========================================");
            
            // 同步技能数据到客户端
            sendSkillDataToClient(serverPlayer, skillData);
            
            // 同步职业数据到客户端
            sendJobDataToClient(serverPlayer, playerJob);
            
            // 同步天赋数据到客户端
            sendTalentDataToClient(serverPlayer);

            // 新玩家赠送初始天赋点
            grantInitialTalentPoints(serverPlayer);

            // 应用被动技能效果
            PassiveSkillManager.applyAllPassiveSkills(serverPlayer);
            
            // 加载并同步干员列表
            loadAndSyncOperators(serverPlayer);
        }
    }
    
    /**
     * 玩家复制时（从存档加载）同步数据
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            // 确保数据被正确复制
            JobDataAttachment.getJob(serverPlayer);
            SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(serverPlayer);
            
            // 同步技能数据到客户端
            sendSkillDataToClient(serverPlayer, skillData);
            
            // 同步职业数据到客户端
            sendJobDataToClient(serverPlayer, JobDataAttachment.getJob(serverPlayer));
            
            // 同步天赋数据到客户端
            sendTalentDataToClient(serverPlayer);

            PassiveSkillManager.applyAllPassiveSkills(serverPlayer);
            
            System.out.println("玩家 " + serverPlayer.getName().getString() + " 数据已克隆");
        }
    }
    
    /**
     * 加载并同步干员列表到客户端
     */
    private static void loadAndSyncOperators(ServerPlayer player) {
        var level = player.serverLevel();
        var saveData = OperatorManager.getSaveData(level);
        
        // 清理无效数据
        OperatorManager.cleanupInvalidData(player.getServer());
        
        // 获取所有干员ID
        List<String> operatorList = new ArrayList<>(saveData.getAllOperatorIds());
        
        // 发送同步包
        SyncOperatorListPacket packet = new SyncOperatorListPacket(operatorList);
        PacketDistributor.sendToPlayer(player, packet);
        
        System.out.println("[干员管理] 玩家 " + player.getName().getString() + " 登录，加载了 " + operatorList.size() + " 个干员");
        
        // 输出干员详细信息
        for (String operatorId : operatorList) {
            UUID entityUUID = saveData.getOperatorUUID(operatorId);
            if (entityUUID != null) {
                Entity entity = level.getEntity(entityUUID);
                if (entity != null && entity.isAlive()) {
                    System.out.println("  - 干员: " + operatorId + " | UUID: " + entityUUID + 
                                     " | 位置: " + String.format("%.1f, %.1f, %.1f", 
                                         entity.getX(), entity.getY(), entity.getZ()));
                } else {
                    System.out.println("  - 干员: " + operatorId + " | UUID: " + entityUUID + " | 状态: 实体不存在");
                }
            }
        }
    }
    
    /**
     * 发送技能数据到客户端
     */
    private static void sendSkillDataToClient(ServerPlayer player, SkillDataAttachment.SkillData skillData) {
        SyncSkillDataPacket packet = new SyncSkillDataPacket(
            new ArrayList<>(skillData.getUnlockedSkillsSet()),
            skillData.getSkillLevelsMap(),
            skillData.getEquippedSkillsMap(),
            new HashMap<>()  // 空的冷却时间映射
        );
        
        PacketDistributor.sendToPlayer(player, packet);
        System.out.println("[Network] 已发送技能同步包到客户端");
    }
    
    /**
     * 发送职业数据到客户端
     */
    private static void sendJobDataToClient(ServerPlayer player, Profession profession) {
        int jobLevel = JobDataAttachment.getJobLevel(player);
        SyncJobPacket packet = new SyncJobPacket(profession.name(), jobLevel);
        
        PacketDistributor.sendToPlayer(player, packet);
        System.out.println("[Network] 已发送职业同步包到客户端: " + profession.getDisplayName());
    }
    
    /**
     * 发送天赋数据到客户端
     */
    private static void sendTalentDataToClient(ServerPlayer player) {
        System.out.println("===========================================");
        System.out.println("[天赋同步] 开始发送天赋数据到客户端");
        
        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
        // 确保player字段被正确设置（用于后续同步）
        talentData.setPlayer(player);
        
        System.out.println("[天赋同步] 玩家: " + player.getName().getString());
        System.out.println("[天赋同步] 可用点数: " + talentData.getAvailablePoints());
        System.out.println("[天赋同步] 已解锁天赋数: " + talentData.getUnlockedTalents().size());
        
        TalentSyncPayload.sendToPlayer(player, talentData);
        
        System.out.println("[天赋] 已发送天赋数据同步包到客户端 - 可用点数: " + talentData.getAvailablePoints());
        System.out.println("===========================================");
    }
    
    /**
     * 首次登录赠送初始天赋点
     */
    private static void grantInitialTalentPoints(ServerPlayer player) {
        if (player.getPersistentData().getBoolean("talent_initial_grant")) {
            return;
        }
        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(player);
        talentData.setPlayer(player);
        if (talentData.getAvailablePoints() <= 0 && talentData.getUnlockedTalents().isEmpty()) {
            talentData.addPoints(PlayerTalentData.INITIAL_TALENT_POINTS);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§b欢迎来到终末地属性系统！获得 " + PlayerTalentData.INITIAL_TALENT_POINTS + " 点初始天赋点。使用 §e/talent §b打开天赋树。"));
        }
        player.getPersistentData().putBoolean("talent_initial_grant", true);
    }
    
    /**
     * 给予玩家职业书
     */
    private static void giveJobBook(ServerPlayer player) {
        // 检查玩家背包中是否已有职业书
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.getItem() instanceof JobBookItem) {
                return; // 已有职业书，不重复给予
            }
        }
        
        // 给予职业书
        ItemStack jobBook = new ItemStack(EndshopJob.JOB_BOOK.get());
        boolean added = player.getInventory().add(jobBook);
        
        if (added) {
            System.out.println("已给新玩家 " + player.getName().getString() + " 职业书");
        }
    }
}
