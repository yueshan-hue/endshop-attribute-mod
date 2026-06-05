package com.endshop.job.block.machine;

import com.endshop.job.EndshopJob;
import com.endshop.job.block.machine.entity.EquipmentForgeBlockEntity;
import com.endshop.job.block.machine.entity.EquipmentRefineBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EndshopJob.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EquipmentForgeBlockEntity>> EQUIPMENT_FORGE =
        BLOCK_ENTITIES.register("equipment_forge",
            () -> BlockEntityType.Builder
                .of(EquipmentForgeBlockEntity::new, ModMachineBlocks.EQUIPMENT_FORGE.get())
                .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EquipmentRefineBlockEntity>> EQUIPMENT_REFINE =
        BLOCK_ENTITIES.register("equipment_refine",
            () -> BlockEntityType.Builder
                .of(EquipmentRefineBlockEntity::new, ModMachineBlocks.EQUIPMENT_REFINE.get())
                .build(null));

    private ModBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
