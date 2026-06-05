package com.endshop.job.affix.chaos;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.AttributeAffix;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 怪物生成词缀赋予处理器
 * 在怪物生成时为其赋予混沌词缀
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class MonsterSpawnAffixHandler {

    // 词缀生成配置
    private static final int MIN_AFFIXES = 1;
    private static final int MAX_AFFIXES = 3;

    /**
     * 实体加入世界事件 - 为新生成的怪物赋予词缀
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        // 检查是否是生物实体
        if (!(entity instanceof LivingEntity living)) return;

        // 检查是否已经赋予过词缀
        MonsterChaosAffixAttachment.MonsterAffixData affixData =
                MonsterChaosAffixAttachment.getAffixData(entity);

        if (affixData.isGenerated()) return;

        // 只为怪物生成词缀（可选：也可以扩展到其他生物）
        // 如果需要所有生物都有词缀，注释掉下面这行
        if (!(entity instanceof Monster) && !isCustomEndShopEntity(entity)) {
            return;
        }

        // 随机生成词缀
        RandomSource random = entity.getRandom();
        affixData.generateRandomAffixes(random, MIN_AFFIXES, MAX_AFFIXES);

        EndshopJob.LOGGER.debug("[怪物词缀] 为 {} 赋予了 {} 个词缀",
                entity.getName().getString(), affixData.getAffixes().size());

        // 为词缀创建属性修饰符
        applyAffixAttributeModifiers(living, affixData);
    }

    /**
     * 检查是否是终末地自定义实体
     */
    private static boolean isCustomEndShopEntity(Entity entity) {
        String entityId = entity.getType().getDescriptionId();
        return entityId.contains(EndshopJob.MODID);
    }

    /**
     * 为词缀应用属性修饰符
     */
    private static void applyAffixAttributeModifiers(LivingEntity entity,
            MonsterChaosAffixAttachment.MonsterAffixData data) {

        for (ChaosAffix affix : data.getAffixes()) {
            ChaosAffixType type = affix.getType();

            // 只处理有属性关联的词缀
            AttributeAffix attrAffix = type.getAttributeAffix();
            if (attrAffix != null) {
                applyAttributeModifier(entity, attrAffix, affix);
            }
        }
    }

    /**
     * 为实体应用属性修饰符
     */
    private static void applyAttributeModifier(LivingEntity entity, AttributeAffix attrAffix, ChaosAffix affix) {
        var attr = entity.getAttribute(attrAffix.getAttributeHolder());
        if (attr == null) return;

        double value = attrAffix.getMappedValue(affix.getValue());
        ResourceLocation modId = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID,
                "monster_affix_" + affix.getType().name().toLowerCase());

        // 检查是否已经存在该修饰符，避免重复添加
        if (attr.getModifier(modId) != null) {
            return; // 已经存在，跳过
        }

        // 创建并应用修饰符
        AttributeModifier modifier = new AttributeModifier(
                modId,
                value,
                AttributeModifier.Operation.ADD_VALUE
        );
        attr.addTransientModifier(modifier);
    }

    /**
     * 检查实体是否应该有词缀
     */
    public static boolean shouldHaveAffixes(Entity entity) {
        if (!(entity instanceof LivingEntity)) return false;

        // 终末地自定义实体应该有词缀
        if (isCustomEndShopEntity(entity)) return true;

        // 普通怪物
        return entity instanceof Monster;
    }
}
