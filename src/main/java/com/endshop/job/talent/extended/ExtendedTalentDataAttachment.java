package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.*;
import java.util.function.Supplier;

/**
 * 扩展天赋树数据附件 - 存储玩家解锁的天赋节点和天赋点
 */
public class ExtendedTalentDataAttachment {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);

    public static final Supplier<AttachmentType<ExtendedTalentData>> TALENT_DATA =
            ATTACHMENT_TYPES.register("extended_talent_data", () ->
                    AttachmentType.builder(ExtendedTalentData::new)
                            .serialize(new IAttachmentSerializer<CompoundTag, ExtendedTalentData>() {
                                @Override
                                public ExtendedTalentData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    ExtendedTalentData data = new ExtendedTalentData();
                                    data.deserializeNBT(tag, provider);
                                    return data;
                                }

                                @Override
                                public CompoundTag write(ExtendedTalentData attachment, HolderLookup.Provider provider) {
                                    return attachment.serializeNBT(provider);
                                }
                            })
                            .build());

    /** 注册附件类型 */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    /** 存储扩展天赋数据 */
    public static class ExtendedTalentData {
        private final Set<ResourceLocation> unlockedNodes = new HashSet<>();
        private final Map<ResourceLocation, Integer> nodeRanks = new HashMap<>();
        private int totalPointsSpent = 0;

        /** 获取当前天赋点（初始100点，后续可能通过升级获得） */
        public int getAvailablePoints(int playerLevel) {
            int basePoints = Math.min(100, playerLevel);
            return basePoints - totalPointsSpent;
        }

        /** 获取已解锁节点 */
        public Set<ResourceLocation> getUnlockedNodes() {
            return Collections.unmodifiableSet(unlockedNodes);
        }

        /** 获取节点等级 */
        public int getNodeRank(ResourceLocation nodeId) {
            return nodeRanks.getOrDefault(nodeId, 0);
        }

        /** 检查节点是否已解锁 */
        public boolean isNodeUnlocked(ResourceLocation nodeId) {
            return unlockedNodes.contains(nodeId);
        }

        /** 解锁节点 */
        public boolean unlockNode(ResourceLocation nodeId, int rank) {
            unlockedNodes.add(nodeId);
            nodeRanks.put(nodeId, rank);
            return true;
        }

        /** 增加节点等级 */
        public boolean increaseRank(ResourceLocation nodeId, int cost) {
            if (totalPointsSpent + cost > 100) return false;
            totalPointsSpent += cost;
            nodeRanks.merge(nodeId, 1, Integer::sum);
            return true;
        }

        /** 重置所有天赋 */
        public void resetAll() {
            unlockedNodes.clear();
            nodeRanks.clear();
            totalPointsSpent = 0;
        }

        /** 序列化为 NBT */
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();

            ListTag unlockedList = new ListTag();
            for (ResourceLocation id : unlockedNodes) {
                unlockedList.add(StringTag.valueOf(id.toString()));
            }
            tag.put("UnlockedNodes", unlockedList);

            CompoundTag ranksTag = new CompoundTag();
            for (Map.Entry<ResourceLocation, Integer> entry : nodeRanks.entrySet()) {
                ranksTag.putInt(entry.getKey().toString(), entry.getValue());
            }
            tag.put("NodeRanks", ranksTag);
            tag.putInt("TotalPointsSpent", totalPointsSpent);

            return tag;
        }

        /** 从 NBT 反序列化 */
        public void deserializeNBT(CompoundTag tag, HolderLookup.Provider provider) {
            unlockedNodes.clear();
            nodeRanks.clear();

            ListTag unlockedList = tag.getList("UnlockedNodes", Tag.TAG_STRING);
            for (int i = 0; i < unlockedList.size(); i++) {
                unlockedNodes.add(ResourceLocation.parse(unlockedList.getString(i)));
            }

            CompoundTag ranksTag = tag.getCompound("NodeRanks");
            for (String key : ranksTag.getAllKeys()) {
                nodeRanks.put(ResourceLocation.parse(key), ranksTag.getInt(key));
            }

            totalPointsSpent = tag.getInt("TotalPointsSpent");
        }
    }
}
