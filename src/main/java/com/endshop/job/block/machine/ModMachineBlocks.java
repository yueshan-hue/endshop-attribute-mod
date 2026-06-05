package com.endshop.job.block.machine;

import com.endshop.job.EndshopJob;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 装备制造机、装备精锻机方块注册
 */
public final class ModMachineBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
        DeferredRegister.createBlocks(EndshopJob.MODID);

    public static final DeferredBlock<Block> EQUIPMENT_FORGE =
        BLOCKS.register("equipment_forge", () -> new EquipmentForgeBlock());

    public static final DeferredBlock<Block> EQUIPMENT_REFINE =
        BLOCKS.register("equipment_refine", () -> new EquipmentRefineBlock());

    private ModMachineBlocks() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
