package com.endshop.job.operators.zhuangfangyi;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.ZhuangFangyiTransformedEntity;
import com.endshop.job.network.CameraSwitchPacket;
import com.endshop.job.network.TianliHezhenSyncPacket;
import com.endshop.job.operator.OperatorControlHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 庄方宜终结技状态：记录被变身的召唤干员与 GeckoLib 外观实体。
 */
public class ZhuangFangyiUltimateData {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);

    public static final Supplier<AttachmentType<ZhuangFangyiUltimateData>> ULTIMATE_DATA =
        ATTACHMENT_TYPES.register("zhuang_fangyi_ultimate_data",
            () -> AttachmentType.builder(ZhuangFangyiUltimateData::new).build());

    /** 天理合真持续约 25 秒（终末地 Wiki） */
    private static final int MAX_ULTIMATE_DURATION = 20 * 25;
    private static final int MAX_CONDUCTION = 10;
    private static final int TRANSFORM_PHASE_TICKS = 40;
    /** 疾电法连段超时（约 2 秒未接下一击则重置） */
    private static final int COMBO_TIMEOUT_TICKS = 40;

    private boolean isUltimateActive = false;
    private int ultimateDuration = 0;
    private int transformPhaseTicks = 0;
    /** 被变身的召唤干员（EndshopEntity） */
    private int operatorEntityId = -1;
    /** 天理合真外观（GeckoLib，跟随 operator 移动） */
    private int transformedVisualId = -1;
    private boolean freeJingtingUsed = false;
    private int conductionResource = 0;
    private int jidianfaSegment = 0;
    private int lastAttackTick = 0;

    public ZhuangFangyiUltimateData() {}

    public static ZhuangFangyiUltimateData get(Player player) {
        return player.getData(ULTIMATE_DATA.get());
    }

    public void activateTianliHezhen(int operatorId, int transformedVisualId) {
        this.operatorEntityId = operatorId;
        this.transformedVisualId = transformedVisualId;
        this.isUltimateActive = true;
        this.ultimateDuration = MAX_ULTIMATE_DURATION;
        this.transformPhaseTicks = TRANSFORM_PHASE_TICKS;
        this.freeJingtingUsed = false;
        this.jidianfaSegment = 0;
        this.lastAttackTick = 0;
        this.conductionResource = 2;
        EndshopJob.LOGGER.debug("[庄方宜终结技] 天理合真：干员 {} 外观 {}", operatorId, transformedVisualId);
    }

    public void tick(Player player) {
        if (!isUltimateActive) {
            return;
        }
        if (transformPhaseTicks > 0) {
            transformPhaseTicks--;
        }
        ultimateDuration--;
        if (ultimateDuration <= 0) {
            deactivateUltimate(player);
        }
    }

    public boolean isTransforming() {
        return transformPhaseTicks > 0;
    }

    public boolean canControlCombat() {
        return isUltimateActive && !isTransforming();
    }

    /**
     * 疾电法五段连击，返回当前段（1-5），第 5 段为重击。
     */
    public int advanceJidianfaSegment(int currentTick) {
        if (currentTick - lastAttackTick > COMBO_TIMEOUT_TICKS) {
            jidianfaSegment = 0;
        }
        jidianfaSegment = (jidianfaSegment % 5) + 1;
        lastAttackTick = currentTick;
        return jidianfaSegment;
    }

    public void syncToClient(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new TianliHezhenSyncPacket(
            true, operatorEntityId, transformedVisualId, isTransforming()));
    }

    public void deactivateUltimate(Player player) {
        if (!isUltimateActive && operatorEntityId < 0 && transformedVisualId < 0) {
            return;
        }

        EndshopEntity operator = getSummonedOperator(player);
        if (operator != null) {
            operator.setTianliHezhenForm(false);
            operator.setInvisible(false);
            operator.setNoAi(false);
        }

        Entity visual = getTransformedVisual(player);
        if (visual != null) {
            visual.discard();
        }

        if (player instanceof ServerPlayer serverPlayer && !player.level().isClientSide) {
            if (OperatorControlHandler.isControllingOperator(serverPlayer)
                && ZhuangFangyiHelper.OPERATOR_ID.equals(OperatorControlHandler.getControlledOperatorId(serverPlayer))) {
                OperatorControlHandler.exitControl(serverPlayer);
            }
            player.setInvisible(false);
            PacketDistributor.sendToPlayer(serverPlayer, new CameraSwitchPacket(false, -1));
            PacketDistributor.sendToPlayer(serverPlayer, new TianliHezhenSyncPacket(false, -1, -1, false));
        }

        isUltimateActive = false;
        ultimateDuration = 0;
        operatorEntityId = -1;
        transformedVisualId = -1;
        freeJingtingUsed = false;

        EndshopJob.LOGGER.debug("[庄方宜终结技] 天理合真已结束");
    }

    public boolean hasUsedFreeJingtingJue() {
        return freeJingtingUsed;
    }

    public void markFreeJingtingUsed() {
        this.freeJingtingUsed = true;
    }

    public int getConductionResource() {
        return conductionResource;
    }

    public void addConduction(int amount) {
        this.conductionResource = Math.min(MAX_CONDUCTION, this.conductionResource + amount);
    }

    public boolean consumeConduction(int amount) {
        if (conductionResource < amount) {
            return false;
        }
        conductionResource -= amount;
        return true;
    }

    @javax.annotation.Nullable
    public EndshopEntity getSummonedOperator(Player player) {
        if (operatorEntityId < 0) {
            return null;
        }
        Entity entity = player.level().getEntity(operatorEntityId);
        return entity instanceof EndshopEntity endshopEntity ? endshopEntity : null;
    }

    @javax.annotation.Nullable
    public ZhuangFangyiTransformedEntity getTransformedVisual(Player player) {
        if (transformedVisualId < 0) {
            return null;
        }
        Entity entity = player.level().getEntity(transformedVisualId);
        return entity instanceof ZhuangFangyiTransformedEntity transformed ? transformed : null;
    }

    public boolean isUltimateActive() {
        return isUltimateActive;
    }

    public int getRemainingDuration() {
        return ultimateDuration;
    }

    public float getRemainingSeconds() {
        return ultimateDuration / 20.0f;
    }

    public int getOperatorEntityId() {
        return operatorEntityId;
    }

    public int getTransformedVisualId() {
        return transformedVisualId;
    }

    public CompoundTag saveNBT(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("isUltimateActive", isUltimateActive);
        tag.putInt("ultimateDuration", ultimateDuration);
        tag.putInt("operatorEntityId", operatorEntityId);
        tag.putInt("transformedVisualId", transformedVisualId);
        tag.putBoolean("freeJingtingUsed", freeJingtingUsed);
        tag.putInt("conductionResource", conductionResource);
        return tag;
    }

    public void loadNBT(CompoundTag tag, HolderLookup.Provider provider) {
        isUltimateActive = tag.getBoolean("isUltimateActive");
        ultimateDuration = tag.getInt("ultimateDuration");
        operatorEntityId = tag.getInt("operatorEntityId");
        transformedVisualId = tag.contains("transformedVisualId") ? tag.getInt("transformedVisualId") : -1;
        freeJingtingUsed = tag.getBoolean("freeJingtingUsed");
        conductionResource = tag.getInt("conductionResource");
    }

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
