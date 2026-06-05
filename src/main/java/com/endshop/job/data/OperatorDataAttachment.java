package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.*;
import java.util.function.Supplier;

/**
 * 干员列表数据附件 - 存储玩家拥有的所有干员及养成数据
 * 精英化规则：每满20级需精英化一次，初始等级上限20，精英1上限40，精英2上限60，精英3上限80
 */
public class OperatorDataAttachment {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EndshopJob.MODID);

    /** 精英阶段对应等级上限：精英0→20, 精英1→40, 精英2→60, 精英3→80 */
    public static final int[] ELITE_LEVEL_CAPS = {20, 40, 60, 80};

    /** 干员列表附件类型 */
    public static final Supplier<AttachmentType<OperatorListData>> OPERATOR_LIST =
            ATTACHMENT_TYPES.register("operator_list", () ->
                    AttachmentType.builder(OperatorListData::new)
                            .serialize(new IAttachmentSerializer<CompoundTag, OperatorListData>() {
                                @Override
                                public OperatorListData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    try {
                                        OperatorListData data = new OperatorListData();
                                        data.deserializeNBT(tag, provider);
                                        return data;
                                    } catch (Exception e) {
                                        EndshopJob.LOGGER.error("[干员数据] 反序列化失败，使用空白数据: {}", e.getMessage());
                                        return new OperatorListData();
                                    }
                                }

                                @Override
                                public CompoundTag write(OperatorListData attachment, HolderLookup.Provider provider) {
                                    try {
                                        return attachment.serializeNBT(provider);
                                    } catch (Exception e) {
                                        EndshopJob.LOGGER.error("[干员数据] 序列化失败: {}", e.getMessage());
                                        return new CompoundTag();
                                    }
                                }
                            })
                            .build());

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    /** 获取玩家干员数据 */
    public static OperatorListData getOperatorData(net.minecraft.world.entity.player.Player player) {
        if (player == null) return new OperatorListData();
        try {
            return player.getData(OPERATOR_LIST.get());
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[干员数据] 获取干员数据失败: {}", e.getMessage());
            return new OperatorListData();
        }
    }

    // ===================== 便捷静态方法 =====================

    /** 玩家是否拥有指定干员 */
    public static boolean hasOperator(net.minecraft.world.entity.player.Player player, String operatorId) {
        return getOperatorData(player).hasOperator(operatorId);
    }

    /** 添加干员（若已有则转化为潜能碎片）*/
    public static void addOperator(net.minecraft.world.entity.player.Player player, String operatorId) {
        OperatorListData data = getOperatorData(player);
        if (data.hasOperator(operatorId)) {
            // 已有同名干员，转为潜能碎片
            OperatorSaveData opData = data.getOperator(operatorId);
            if (opData != null && opData.potential < 5) {
                opData.potential++;
                EndshopJob.LOGGER.info("[干员系统] {} 重复获得干员 {}，潜能提升至 {}",
                        player.getName().getString(), operatorId, opData.potential);
            }
        } else {
            data.addOperator(operatorId);
            EndshopJob.LOGGER.info("[干员系统] {} 获得新干员 {}",
                    player.getName().getString(), operatorId);
        }
    }

    /**
     * 主存储类 - 所有干员数据
     */
    public static class OperatorListData {
        /** 已拥有干员映射 operatorId -> 数据 */
        private final Map<String, OperatorSaveData> ownedOperators = new LinkedHashMap<>();
        /** 出战编队（最多4人）*/
        private final List<String> activeTeam = new ArrayList<>();
        /** 抽卡保底数据 - Map<poolId, PitySaveData> */
        private final Map<String, PitySaveData> gachaPityData = new HashMap<>();

        public OperatorListData() {}

        public boolean hasOperator(String id) {
            return ownedOperators.containsKey(id);
        }

        public void addOperator(String id) {
            if (!ownedOperators.containsKey(id)) {
                ownedOperators.put(id, new OperatorSaveData(id));
            }
        }

        public OperatorSaveData getOperator(String id) {
            return ownedOperators.get(id);
        }

        public Map<String, OperatorSaveData> getAllOperators() {
            return Collections.unmodifiableMap(ownedOperators);
        }

        /** 出战编队 */
        public List<String> getActiveTeam() {
            return Collections.unmodifiableList(activeTeam);
        }

        public boolean setTeamSlot(int slot, String operatorId) {
            if (slot < 0 || slot >= 4) return false;
            if (!ownedOperators.containsKey(operatorId)) return false;
            // 扩充列表到4格
            while (activeTeam.size() < 4) activeTeam.add(null);
            activeTeam.set(slot, operatorId);
            return true;
        }

        public void clearTeamSlot(int slot) {
            if (slot >= 0 && slot < activeTeam.size()) {
                activeTeam.set(slot, null);
            }
        }

        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag root = new CompoundTag();
            // 保存干员列表
            ListTag operatorList = new ListTag();
            for (OperatorSaveData opData : ownedOperators.values()) {
                operatorList.add(opData.toNBT());
            }
            root.put("operators", operatorList);
            // 保存编队
            ListTag teamList = new ListTag();
            for (String id : activeTeam) {
                teamList.add(net.minecraft.nbt.StringTag.valueOf(id != null ? id : ""));
            }
            root.put("active_team", teamList);
            // 保存抽卡保底数据
            CompoundTag pityTag = new CompoundTag();
            gachaPityData.forEach((poolId, pityData) -> {
                CompoundTag poolPity = new CompoundTag();
                poolPity.putInt("total", pityData.totalPulls);
                poolPity.putInt("since6", pityData.pullsSinceLast6);
                poolPity.putInt("since4", pityData.pullsSinceLast4);
                pityTag.put(poolId, poolPity);
            });
            root.put("gacha_pity", pityTag);
            return root;
        }

        public void deserializeNBT(CompoundTag tag, HolderLookup.Provider provider) {
            ownedOperators.clear();
            activeTeam.clear();
            gachaPityData.clear();
            if (tag.contains("operators")) {
                ListTag operatorList = tag.getList("operators", net.minecraft.nbt.Tag.TAG_COMPOUND);
                for (int i = 0; i < operatorList.size(); i++) {
                    OperatorSaveData opData = OperatorSaveData.fromNBT(operatorList.getCompound(i));
                    if (opData != null && !opData.operatorId.isEmpty()) {
                        ownedOperators.put(opData.operatorId, opData);
                    }
                }
            }
            if (tag.contains("active_team")) {
                ListTag teamList = tag.getList("active_team", net.minecraft.nbt.Tag.TAG_STRING);
                for (int i = 0; i < teamList.size(); i++) {
                    String id = teamList.getString(i);
                    activeTeam.add(id.isEmpty() ? null : id);
                }
            }
            // 加载抽卡保底数据
            if (tag.contains("gacha_pity")) {
                CompoundTag pityTag = tag.getCompound("gacha_pity");
                pityTag.getAllKeys().forEach(poolId -> {
                    CompoundTag poolPity = pityTag.getCompound(poolId);
                    PitySaveData pityData = new PitySaveData();
                    pityData.totalPulls = poolPity.getInt("total");
                    pityData.pullsSinceLast6 = poolPity.getInt("since6");
                    pityData.pullsSinceLast4 = poolPity.getInt("since4");
                    gachaPityData.put(poolId, pityData);
                });
            }
        }
        
        /** 获取或创建卡池保底数据 */
        public PitySaveData getPityData(String poolId) {
            return gachaPityData.computeIfAbsent(poolId, k -> new PitySaveData());
        }
    }
    
    /**
     * 抽卡保底存档数据
     */
    public static class PitySaveData {
        public int totalPulls = 0;
        public int pullsSinceLast6 = 0;
        public int pullsSinceLast4 = 0;
    }

    /**
     * 单个干员存档数据
     */
    public static class OperatorSaveData {
        public String operatorId;
        /** 等级 1~80（受精英阶段限制）*/
        public int level = 1;
        /** 精英阶段 0/1/2/3，每20级需精英化一次 */
        public int eliteStage = 0;
        /** 潜能 0~5 */
        public int potential = 0;
        /** 信赖值 0~200 */
        public int trust = 0;
        /** 战斗经验（接管击杀获得） */
        public int combatExp = 0;
        /** 稀有度 3-6（抽卡获得）*/
        public int rarity = 3;
        /** 技能等级 Map<skillId, level> */
        public final Map<String, Integer> skillLevels = new HashMap<>();
        /** 技能专精等级 Map<skillId, masterLevel 0~3> */
        public final Map<String, Integer> skillMastery = new HashMap<>();
        /** 已装备基质列表 */
        public final List<String> equippedModules = new ArrayList<>();

        public OperatorSaveData(String operatorId) {
            this.operatorId = operatorId;
        }

        /** 获取当前精英阶段的等级上限 */
        public int getLevelCap() {
            if (eliteStage < 0 || eliteStage >= ELITE_LEVEL_CAPS.length) return 20;
            return ELITE_LEVEL_CAPS[eliteStage];
        }

        /** 是否可以升级（未达等级上限）*/
        public boolean canLevelUp() {
            return level < getLevelCap();
        }

        /** 是否满足精英化条件（已达当前精英阶段等级上限，且未到最高精英阶段）*/
        public boolean canElite() {
            return eliteStage < 3 && level >= getLevelCap();
        }

        /** 执行精英化（外部负责检查材料）*/
        public boolean performElite() {
            if (!canElite()) return false;
            eliteStage++;
            return true;
        }

        /** 增加信赖值 */
        public void addTrust(int amount) {
            trust = Math.min(200, trust + amount);
        }

        public void addCombatExp(int amount) {
            if (amount <= 0) {
                return;
            }
            combatExp += amount;
            while (combatExp >= expRequiredForNextLevel()) {
                combatExp -= expRequiredForNextLevel();
                if (canLevelUp()) {
                    level++;
                } else {
                    break;
                }
            }
        }

        public int expRequiredForNextLevel() {
            return 50 + level * 25;
        }

        public CompoundTag toNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", operatorId);
            tag.putInt("level", level);
            tag.putInt("elite", eliteStage);
            tag.putInt("potential", potential);
            tag.putInt("trust", trust);
            tag.putInt("combat_exp", combatExp);
            tag.putInt("rarity", rarity);
            // 技能等级
            CompoundTag skillTag = new CompoundTag();
            skillLevels.forEach(skillTag::putInt);
            tag.put("skill_levels", skillTag);
            // 技能专精
            CompoundTag masteryTag = new CompoundTag();
            skillMastery.forEach(masteryTag::putInt);
            tag.put("skill_mastery", masteryTag);
            // 基质
            ListTag moduleList = new ListTag();
            equippedModules.forEach(m -> moduleList.add(net.minecraft.nbt.StringTag.valueOf(m)));
            tag.put("modules", moduleList);
            return tag;
        }

        public static OperatorSaveData fromNBT(CompoundTag tag) {
            try {
                String id = tag.getString("id");
                if (id.isEmpty()) return null;
                OperatorSaveData data = new OperatorSaveData(id);
                data.level = Math.max(1, tag.getInt("level"));
                data.eliteStage = Math.max(0, Math.min(3, tag.getInt("elite")));
                data.potential = Math.max(0, Math.min(5, tag.getInt("potential")));
                data.trust = Math.max(0, Math.min(200, tag.getInt("trust")));
                data.combatExp = Math.max(0, tag.getInt("combat_exp"));
                data.rarity = Math.max(3, Math.min(6, tag.getInt("rarity")));
                if (tag.contains("skill_levels")) {
                    CompoundTag skillTag = tag.getCompound("skill_levels");
                    skillTag.getAllKeys().forEach(k -> data.skillLevels.put(k, skillTag.getInt(k)));
                }
                if (tag.contains("skill_mastery")) {
                    CompoundTag masteryTag = tag.getCompound("skill_mastery");
                    masteryTag.getAllKeys().forEach(k -> data.skillMastery.put(k, masteryTag.getInt(k)));
                }
                if (tag.contains("modules")) {
                    ListTag moduleList = tag.getList("modules", net.minecraft.nbt.Tag.TAG_STRING);
                    for (int i = 0; i < moduleList.size(); i++) {
                        String mod = moduleList.getString(i);
                        if (!mod.isEmpty()) data.equippedModules.add(mod);
                    }
                }
                return data;
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[干员数据] fromNBT 解析失败: {}", e.getMessage());
                return null;
            }
        }
    }
}
