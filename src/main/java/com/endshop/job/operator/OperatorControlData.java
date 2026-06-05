package com.endshop.job.operator;

import com.endshop.job.EndshopJob;
import com.endshop.job.task.TaskType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 干员接管状态 - 玩家控制干员时，原干员任务由玩家角色在工位继续执行
 */
public class OperatorControlData implements INBTSerializable<CompoundTag> {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);

    public static final Supplier<AttachmentType<OperatorControlData>> CONTROL_DATA =
        ATTACHMENT_TYPES.register("operator_control_data",
            () -> AttachmentType.serializable(OperatorControlData::new).build());

    private boolean controllingOperator;
    private int controlledEntityId = -1;
    private String controlledOperatorId = "";
    private TaskType delegatedTask = TaskType.NONE;
    private BlockPos workAnchor = BlockPos.ZERO;

    public static OperatorControlData get(Player player) {
        return player.getData(CONTROL_DATA.get());
    }

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public OperatorControlData() {}

    public boolean isControllingOperator() {
        return controllingOperator;
    }

    public int getControlledEntityId() {
        return controlledEntityId;
    }

    public String getControlledOperatorId() {
        return controlledOperatorId;
    }

    public TaskType getDelegatedTask() {
        return delegatedTask;
    }

    public BlockPos getWorkAnchor() {
        return workAnchor;
    }

    public void beginControl(int entityId, String operatorId, TaskType task, BlockPos anchor) {
        this.controllingOperator = true;
        this.controlledEntityId = entityId;
        this.controlledOperatorId = operatorId;
        this.delegatedTask = task == null ? TaskType.NONE : task;
        this.workAnchor = anchor == null ? BlockPos.ZERO : anchor.immutable();
    }

    public void endControl() {
        this.controllingOperator = false;
        this.controlledEntityId = -1;
        this.controlledOperatorId = "";
        this.delegatedTask = TaskType.NONE;
        this.workAnchor = BlockPos.ZERO;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("controlling", controllingOperator);
        tag.putInt("entityId", controlledEntityId);
        tag.putString("operatorId", controlledOperatorId);
        tag.putString("delegatedTask", delegatedTask.name());
        tag.putLong("workAnchor", workAnchor.asLong());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        controllingOperator = tag.getBoolean("controlling");
        controlledEntityId = tag.getInt("entityId");
        controlledOperatorId = tag.getString("operatorId");
        try {
            delegatedTask = TaskType.valueOf(tag.getString("delegatedTask"));
        } catch (IllegalArgumentException e) {
            delegatedTask = TaskType.NONE;
        }
        workAnchor = tag.contains("workAnchor") ? BlockPos.of(tag.getLong("workAnchor")) : BlockPos.ZERO;
    }
}
