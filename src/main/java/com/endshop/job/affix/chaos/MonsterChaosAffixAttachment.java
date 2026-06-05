package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

import net.minecraft.util.RandomSource;

/**
 * 怪物混沌词缀附件 - 为怪物实体存储词缀数据
 * 怪物不像玩家有装备系统，需要独立的词缀存储
 */
public class MonsterChaosAffixAttachment {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);

    // 注册附件类型
    public static final Supplier<AttachmentType<MonsterAffixData>> MONSTER_AFFIX_DATA =
            ATTACHMENT_TYPES.register("monster_affix_data", () ->
                    AttachmentType.builder(() -> new MonsterAffixData())
                            .serialize(new IAttachmentSerializer<CompoundTag, MonsterAffixData>() {
                                @Override
                                public MonsterAffixData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    MonsterAffixData data = new MonsterAffixData();
                                    data.deserializeNBT(tag, provider);
                                    return data;
                                }

                                @Override
                                public CompoundTag write(MonsterAffixData attachment, HolderLookup.Provider provider) {
                                    return attachment.serializeNBT(provider);
                                }
                            })
                            .build());

    /**
     * 怪物词缀数据类
     */
    public static class MonsterAffixData {
        private List<ChaosAffix> affixes = new ArrayList<>();
        private boolean generated = false;

        public MonsterAffixData() {
        }

        /**
         * 获取所有词缀
         */
        public List<ChaosAffix> getAffixes() {
            return new ArrayList<>(affixes);
        }

        /**
         * 添加词缀
         */
        public void addAffix(ChaosAffix affix) {
            this.affixes.add(affix);
        }

        /**
         * 设置词缀列表
         */
        public void setAffixes(List<ChaosAffix> affixes) {
            this.affixes = new ArrayList<>(affixes);
        }

        /**
         * 检查是否已生成过词缀
         */
        public boolean isGenerated() {
            return generated;
        }

        /**
         * 标记为已生成
         */
        public void markGenerated() {
            this.generated = true;
        }

        /**
         * 获取特定类型的词缀
         */
        public ChaosAffix getAffixByType(ChaosAffixType type) {
            for (ChaosAffix affix : affixes) {
                if (affix.getType() == type) {
                    return affix;
                }
            }
            return null;
        }

        /**
         * 获取特定类型词缀的数值总和
         */
        public double getTotalValueByType(ChaosAffixType type) {
            double total = 0;
            for (ChaosAffix affix : affixes) {
                if (affix.getType() == type) {
                    total += affix.getValue();
                }
            }
            return total;
        }

        /**
         * 检查是否有特定类型的词缀
         */
        public boolean hasAffixType(ChaosAffixType type) {
            return getAffixByType(type) != null;
        }

        /**
         * 为怪物生成随机词缀
         */
        public void generateRandomAffixes(RandomSource random, int minCount, int maxCount) {
            if (generated) return;

            int count = minCount + random.nextInt(maxCount - minCount + 1);
            ChaosAffixType[] types = ChaosAffixType.values();

            for (int i = 0; i < count; i++) {
                ChaosAffixType type = types[random.nextInt(types.length)];
                // 生成随机等级 (0-4)
                int tier = random.nextInt(5);
                // 生成随机数值
                double value = type.getMinValue() + random.nextDouble() * (type.getMaxValue() - type.getMinValue());

                ChaosAffix affix = new ChaosAffix(type, value, tier, random.nextBoolean());
                affixes.add(affix);
            }

            generated = true;
        }

        /**
         * 序列化到NBT
         */
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("generated", generated);
            tag.put("affixes", ChaosAffix.saveAffixList(affixes));
            return tag;
        }

        /**
         * 从NBT反序列化
         */
        public void deserializeNBT(CompoundTag tag, HolderLookup.Provider provider) {
            generated = tag.getBoolean("generated");
            if (tag.contains("affixes")) {
                affixes = ChaosAffix.loadAffixList(tag.getCompound("affixes"));
            }
        }

        /**
         * 复制数据
         */
        public MonsterAffixData copy() {
            MonsterAffixData copy = new MonsterAffixData();
            copy.affixes = new ArrayList<>(this.affixes);
            copy.generated = this.generated;
            return copy;
        }
    }

    /**
     * 获取实体的词缀数据
     */
    public static MonsterAffixData getAffixData(Entity entity) {
        return entity.getData(MONSTER_AFFIX_DATA);
    }

    /**
     * 为实体初始化词缀数据（如果不存在）
     */
    public static MonsterAffixData initAffixData(Entity entity, RandomSource random, int minAffixes, int maxAffixes) {
        MonsterAffixData data = getAffixData(entity);
        if (!data.isGenerated()) {
            data.generateRandomAffixes(random, minAffixes, maxAffixes);
        }
        return data;
    }

    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
