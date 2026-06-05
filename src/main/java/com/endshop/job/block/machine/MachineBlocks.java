package com.endshop.job.block.machine;

import com.endshop.job.block.machine.entity.EquipmentForgeBlockEntity;
import com.endshop.job.block.machine.entity.EquipmentRefineBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

abstract class BaseMachineBlock extends BaseEntityBlock {

    protected BaseMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof net.minecraft.world.MenuProvider provider) {
                player.openMenu(provider);
            }
        }
        return InteractionResult.SUCCESS;
    }

    protected static Properties machineProperties(MapColor color) {
        return Properties.of()
            .mapColor(color)
            .strength(4.0f, 6.0f)
            .requiresCorrectToolForDrops()
            .noOcclusion();
    }
}

final class EquipmentForgeBlock extends BaseMachineBlock {

    public static final MapCodec<EquipmentForgeBlock> CODEC =
        simpleCodec(properties -> new EquipmentForgeBlock(properties));

    EquipmentForgeBlock(Properties properties) {
        super(properties);
    }

    EquipmentForgeBlock() {
        this(machineProperties(MapColor.METAL));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EquipmentForgeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
            : createTickerHelper(type, ModBlockEntities.EQUIPMENT_FORGE.get(), EquipmentForgeBlockEntity::serverTick);
    }
}

final class EquipmentRefineBlock extends BaseMachineBlock {

    public static final MapCodec<EquipmentRefineBlock> CODEC =
        simpleCodec(properties -> new EquipmentRefineBlock(properties));

    EquipmentRefineBlock(Properties properties) {
        super(properties);
    }

    EquipmentRefineBlock() {
        this(machineProperties(MapColor.GOLD));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EquipmentRefineBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
            : createTickerHelper(type, ModBlockEntities.EQUIPMENT_REFINE.get(), EquipmentRefineBlockEntity::serverTick);
    }
}
