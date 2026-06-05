package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义 DataComponent 注册表
 */
public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, EndshopJob.MODID);

    // 符文槽数据组件 - 存储已镶嵌的符文列表
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<String>>> SOCKETED_RUNES =
            DATA_COMPONENTS.register(
                    "socketed_runes",
                    () -> DataComponentType.<List<String>>builder()
                            .persistent(CompoundTag.CODEC.xmap(
                                    tag -> {
                                        List<String> runes = new ArrayList<>();
                                        if (tag.contains("runes")) {
                                            var list = tag.getList("runes", 8); // TAG_STRING
                                            for (int i = 0; i < list.size(); i++) {
                                                runes.add(list.getString(i));
                                            }
                                        }
                                        return runes;
                                    },
                                    runes -> {
                                        CompoundTag tag = new CompoundTag();
                                        var list = new net.minecraft.nbt.ListTag();
                                        for (String rune : runes) {
                                            list.add(net.minecraft.nbt.StringTag.valueOf(rune));
                                        }
                                        tag.put("runes", list);
                                        return tag;
                                    }
                            ))
                            .networkSynchronized(ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.STRING_UTF8))
                            .build()
            );

    // 物品等级数据组件（暂时未使用）
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ITEM_LEVEL =
            DATA_COMPONENTS.register(
                    "item_level",
                    () -> DataComponentType.<Integer>builder()
                            .persistent(CompoundTag.CODEC.xmap(
                                    tag -> tag.getInt("level"),
                                    level -> {
                                        CompoundTag tag = new CompoundTag();
                                        tag.putInt("level", level);
                                        return tag;
                                    }
                            ))
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .build()
            );

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
