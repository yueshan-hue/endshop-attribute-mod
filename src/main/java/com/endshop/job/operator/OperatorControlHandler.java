package com.endshop.job.operator;

import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.network.CameraSwitchPacket;
import com.endshop.job.network.OperatorControlSyncPacket;
import com.endshop.job.network.SyncSkillDataPacket;
import com.endshop.job.operator.UnifiedMovementLogic;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import com.endshop.job.task.TaskDataAttachment;
import com.endshop.job.task.TaskType;
import com.endshop.job.trust.TrustEventHandler;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.OperatorSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.network.PacketDistributor;

public final class OperatorControlHandler {

    private static final java.util.Map<Integer, PlayerInputState> CLIENT_INPUT = new java.util.concurrent.ConcurrentHashMap<>();

    private OperatorControlHandler() {}

    public static void applyClientInput(
        ServerPlayer player,
        float forward,
        float strafe,
        boolean jump,
        float yRot,
        float xRot
    ) {
        if (com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player).isUltimateActive()
            && !com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player).canControlCombat()) {
            return;
        }
        PlayerInputState state = CLIENT_INPUT.computeIfAbsent(player.getId(), id -> new PlayerInputState());
        state.set(forward, strafe, jump, yRot, xRot, player.getDeltaMovement());

        player.zza = forward;
        player.xxa = strafe;
        if (jump && player.onGround()) {
            player.jumpFromGround();
        }
        player.setYRot(yRot);
        player.setXRot(xRot);
        player.setYHeadRot(yRot);
        player.yBodyRot = yRot;
    }

    private static void clearClientInput(ServerPlayer player) {
        CLIENT_INPUT.remove(player.getId());
    }

    static PlayerInputState getClientInput(int playerId) {
        return CLIENT_INPUT.get(playerId);
    }

    @Nullable
    public static PlayerInputState resolveInputForOperator(EndshopEntity operator) {
        if (!(operator.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        for (ServerPlayer player : serverLevel.getServer().getPlayerList().getPlayers()) {
            OperatorControlData data = OperatorControlData.get(player);
            if (!data.isControllingOperator() || data.getControlledEntityId() != operator.getId()) {
                continue;
            }
            PlayerInputState input = CLIENT_INPUT.get(player.getId());
            if (input != null) {
                return input;
            }
            return new PlayerInputState(
                player.zza,
                player.xxa,
                false,
                player.getYRot(),
                player.getXRot(),
                operator.getDeltaMovement()
            );
        }
        return null;
    }

    private static boolean shouldProcessControl(ServerPlayer player) {
        if (com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player).isUltimateActive()
            && !com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player).canControlCombat()) {
            return false;
        }
        OperatorControlData data = OperatorControlData.get(player);
        return data.isControllingOperator();
    }

    public static void toggleControl(ServerPlayer player) {
        OperatorControlData data = OperatorControlData.get(player);
        if (data.isControllingOperator()) {
            exitControl(player);
            return;
        }
        EndshopEntity operator = findNearestOperator(player);
        if (operator == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§c附近未找到干员，请先召唤庄方宜"));
            return;
        }
        enterControl(player, operator, true);
    }

    public static void enterControl(ServerPlayer player, EndshopEntity operator) {
        enterControl(player, operator, true);
    }

    public static void enterControl(ServerPlayer player, EndshopEntity operator, boolean attachCamera) {
        PlayerInputState previousState = OperatorSwitchEvents.captureCurrentInputState(player);

        PlayerSwitchOperatorEvent switchEvent = OperatorSwitchEvents.postSwitchToOperatorEvent(player, operator, previousState);
        if (switchEvent == null) {
            return;
        }
        boolean attachOperatorCamera = attachCamera && switchEvent.shouldSwitchCamera();

        OperatorControlData data = OperatorControlData.get(player);
        TaskType operatorTask = TaskDataAttachment.getTaskData(operator).getTaskType();
        BlockPos workAnchor = operator.blockPosition();

        TaskDataAttachment.setTask(operator, TaskType.NONE);
        operator.setNoAi(true);
        operator.clearFollowTarget();
        operator.setOwner(player);

        String operatorId = BuiltInRegistries.ENTITY_TYPE.getKey(operator.getType()).getPath();
        if (!OperatorDataAttachment.hasOperator(player, operatorId)) {
            OperatorDataAttachment.addOperator(player, operatorId);
        }
        data.beginControl(operator.getId(), operatorId, operatorTask, workAnchor);

        player.teleportTo(operator.getX(), operator.getY(), operator.getZ());
        syncOperatorToPlayer(player, operator, null);
        applyOperatorStats(player, operator, operatorId);
        ensureDefaultSkillsEquipped(player, operatorId);

        player.setInvisible(true);

        syncToClient(player);
        PacketDistributor.sendToPlayer(player, new CameraSwitchPacket(true, operator.getId(), attachOperatorCamera));

        if (operatorTask != TaskType.NONE) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§a已接管 §e" + operatorId + "§a，你的角色将在工位继续：§b" + operatorTask.getDisplayName()
                    + " §7| §fWASD移动 §7左键近战 §7右键远程 §7潜行挖/放 §7E干员背包"));
        } else {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§a已接管 §e" + operatorId + "§a §7| §fWASD移动 §7左键近战 §7右键远程 §7潜行挖/放 §7E干员背包 §7| §eG§7切回"));
        }
    }

    public static boolean isControllingOperator(ServerPlayer player) {
        return OperatorControlData.get(player).isControllingOperator();
    }

    public static String getControlledOperatorId(ServerPlayer player) {
        return OperatorControlData.get(player).getControlledOperatorId();
    }

    @javax.annotation.Nullable
    public static EndshopEntity getControlledOperator(ServerPlayer player) {
        OperatorControlData data = OperatorControlData.get(player);
        if (!data.isControllingOperator()) {
            return null;
        }
        return getControlledEntity(player, data);
    }

    public static void openOperatorInventory(ServerPlayer player) {
        if (!shouldProcessControl(player)) {
            return;
        }
        EndshopEntity operator = getControlledOperator(player);
        if (operator == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c无法打开干员背包"));
            return;
        }
        player.openMenu(new net.minecraft.world.MenuProvider() {
            @Override
            public net.minecraft.network.chat.Component getDisplayName() {
                return net.minecraft.network.chat.Component.literal("干员背包");
            }

            @Override
            public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
                int containerId,
                net.minecraft.world.entity.player.Inventory playerInventory,
                net.minecraft.world.entity.player.Player ignored
            ) {
                return com.endshop.job.client.gui.operator.OperatorInventoryMenu.createServerMenu(
                    containerId, playerInventory, operator);
            }
        });
    }

    public static void applyOperatorStats(ServerPlayer player, EndshopEntity operator, String operatorId) {
        OperatorSaveData opData = OperatorDataAttachment.getOperatorData(player).getOperator(operatorId);
        if (opData == null) {
            return;
        }
        float[] trustBonus = TrustEventHandler.getTrustBonuses(opData.trust);
        float maxHealth = 20f + opData.level * 4f + trustBonus[2];
        var healthAttr = operator.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(maxHealth);
        }
        operator.setHealth(Math.min(operator.getHealth(), maxHealth));
    }

    private static void ensureDefaultSkillsEquipped(ServerPlayer player, String operatorId) {
        if (!"zhuang_fangyi".equals(operatorId)) {
            return;
        }
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        String[][] defaults = {
            {"jingting_jue", "0"},
            {"yixi_wanbian", "1"},
            {"zhuang_fangyi_ultimate", "3"}
        };
        boolean changed = false;
        for (String[] entry : defaults) {
            String skillId = entry[0];
            int slot = Integer.parseInt(entry[1]);
            if (SkillRegistry.getSkill(skillId) == null) {
                continue;
            }
            skillData.unlockSkill(skillId);
            if (skillData.getEquippedSkill(slot) == null) {
                skillData.equipSkill(skillId, slot);
                changed = true;
            }
        }
        if (changed) {
            PacketDistributor.sendToPlayer(player, new SyncSkillDataPacket(
                new java.util.ArrayList<>(skillData.getUnlockedSkillsSet()),
                skillData.getSkillLevelsMap(),
                skillData.getEquippedSkillsMap(),
                new java.util.HashMap<>()
            ));
        }
    }

    public static void exitControl(ServerPlayer player) {
        OperatorControlData data = OperatorControlData.get(player);
        if (!data.isControllingOperator()) {
            PacketDistributor.sendToPlayer(player, new CameraSwitchPacket(false, -1));
            return;
        }

        PlayerInputState previousOperatorState = captureCurrentOperatorInput(player);

        OperatorSwitchEvents.fireSwitchBackToSelfEvent(player, previousOperatorState);

        EndshopEntity operator = getControlledEntity(player, data);
        if (operator != null) {
            if (data.getDelegatedTask() != TaskType.NONE) {
                TaskDataAttachment.setTask(operator, data.getDelegatedTask());
            }
            operator.setNoAi(false);
            operator.setInvisible(false);
        }

        TaskType restored = data.getDelegatedTask();
        data.endControl();
        clearClientInput(player);

        if (!com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player).isUltimateActive()) {
            player.setInvisible(false);
        }

        syncToClient(player);
        PacketDistributor.sendToPlayer(player, new CameraSwitchPacket(false, -1));

        if (restored != TaskType.NONE) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§a已切回玩家，干员恢复任务：§b" + restored.getDisplayName()));
        } else {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a已切回玩家视角"));
        }
    }

    private static PlayerInputState captureCurrentOperatorInput(ServerPlayer player) {
        PlayerInputState input = CLIENT_INPUT.get(player.getId());
        if (input != null) {
            return new PlayerInputState(
                input.forward,
                input.strafe,
                input.jump,
                input.yRot,
                input.xRot,
                player.getDeltaMovement()
            );
        }
        return OperatorSwitchEvents.captureCurrentInputState(player);
    }

    /** 接管前：玩家对齐到干员，随后由原版 Player.tick 处理 WASD/跳跃 */
    public static void tickPre(ServerPlayer player) {
        if (!shouldProcessControl(player)) {
            return;
        }
        EndshopEntity operator = getControlledEntity(player, OperatorControlData.get(player));
        if (operator == null || !operator.isAlive()) {
            return;
        }
        syncPlayerToOperator(player, operator);
        PlayerInputState input = CLIENT_INPUT.get(player.getId());
        if (input != null) {
            player.zza = input.forward;
            player.xxa = input.strafe;
            if (input.jump && player.onGround()) {
                player.jumpFromGround();
            }
            player.setYRot(input.yRot);
            player.setXRot(input.xRot);
            player.setYHeadRot(input.yRot);
            player.yBodyRot = input.yRot;
        }
    }

    /** 接管后：干员跟随玩家位移（与 Steve 完全相同的物理） */
    public static void tickPost(ServerPlayer player) {
        OperatorControlData data = OperatorControlData.get(player);
        if (!shouldProcessControl(player)) {
            return;
        }

        EndshopEntity operator = getControlledEntity(player, data);
        if (operator == null || !operator.isAlive()) {
            data.endControl();
            PacketDistributor.sendToPlayer(player, new CameraSwitchPacket(false, -1));
            syncToClient(player);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c干员已失效，已自动切回玩家"));
            return;
        }

        if (operator.isKnockedDown() && player.level().getGameTime() % 20 == 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c干员已倒地，无法攻击，但仍可移动"));
        }

        syncOperatorToPlayer(player, operator, CLIENT_INPUT.get(player.getId()));
        DelegatedTaskRunner.tick(player, data.getWorkAnchor(), data.getDelegatedTask());
    }

    private static void syncPlayerToOperator(ServerPlayer player, EndshopEntity operator) {
        player.setPos(operator.getX(), operator.getY(), operator.getZ());
        player.setDeltaMovement(operator.getDeltaMovement());
    }

    private static void syncOperatorToPlayer(ServerPlayer player, EndshopEntity operator, @Nullable PlayerInputState input) {
        operator.setPos(player.getX(), player.getY(), player.getZ());
        operator.setYRot(player.getYRot());
        operator.setXRot(player.getXRot());
        operator.setYHeadRot(player.getYHeadRot());
        operator.yBodyRot = player.yBodyRot;
        if (input != null && UnifiedMovementLogic.isIdle(input)) {
            player.zza = 0;
            player.xxa = 0;
            UnifiedMovementLogic.applyIdleMovementState(player);
            UnifiedMovementLogic.applyIdleMovementState(operator);
        } else {
            operator.setDeltaMovement(player.getDeltaMovement());
        }
    }

    private static EndshopEntity getControlledEntity(ServerPlayer player, OperatorControlData data) {
        Entity entity = player.level().getEntity(data.getControlledEntityId());
        return entity instanceof EndshopEntity endshopEntity ? endshopEntity : null;
    }

    public static EndshopEntity findNearestOperator(ServerPlayer player) {
        com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData ultimateData =
            com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.get(player);
        if (ultimateData.isUltimateActive()) {
            EndshopEntity bound = ultimateData.getSummonedOperator(player);
            if (bound != null && bound.isAlive()) {
                return bound;
            }
        }

        EndshopEntity summoned = com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateHelper
            .findSummonedZhuangFangyi(player);
        if (summoned != null) {
            return summoned;
        }

        return player.level().getEntitiesOfClass(EndshopEntity.class,
                player.getBoundingBox().inflate(64), Entity::isAlive)
            .stream()
            .min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)))
            .orElse(null);
    }

    private static void syncToClient(ServerPlayer player) {
        OperatorControlData data = OperatorControlData.get(player);
        PacketDistributor.sendToPlayer(player, new OperatorControlSyncPacket(
            data.isControllingOperator(),
            data.getControlledEntityId(),
            data.getControlledOperatorId(),
            data.getDelegatedTask().name(),
            data.getWorkAnchor()
        ));
    }
}