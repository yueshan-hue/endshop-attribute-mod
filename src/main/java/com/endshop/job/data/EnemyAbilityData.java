package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.enemy.EnemySpecialAbility;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 敌人特殊能力数据附件 - 存储敌人的特殊能力列表
 */
public class EnemyAbilityData implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<EnemyAbilityData>> ABILITY_DATA = 
        ATTACHMENT_TYPES.register("enemy_ability_data", () -> 
            AttachmentType.serializable(() -> new EnemyAbilityData())
                .build()
        );
    
    // 敌人的特殊能力列表
    private List<String> abilities = new ArrayList<>();
    
    // 计时器（用于瞬移、召唤等周期性能力）
    private int teleportTimer = 0;
    private int summonTimer = 0;
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取敌人的能力数据
     */
    public static EnemyAbilityData get(LivingEntity entity) {
        return entity.getData(ABILITY_DATA.get());
    }
    
    public EnemyAbilityData() {
    }
    
    /**
     * 添加能力
     */
    public void addAbility(EnemySpecialAbility.AbilityType ability) {
        String abilityName = ability.name();
        if (!abilities.contains(abilityName)) {
            abilities.add(abilityName);
        }
    }
    
    /**
     * 检查是否拥有某个能力
     */
    public boolean hasAbility(EnemySpecialAbility.AbilityType ability) {
        return abilities.contains(ability.name());
    }
    
    /**
     * 获取所有能力
     */
    public List<EnemySpecialAbility.AbilityType> getAbilities() {
        List<EnemySpecialAbility.AbilityType> result = new ArrayList<>();
        for (String name : abilities) {
            try {
                result.add(EnemySpecialAbility.AbilityType.valueOf(name));
            } catch (IllegalArgumentException e) {
                // 忽略无效的能力名称
            }
        }
        return result;
    }
    
    /**
     * Tick更新 - 处理需要持续检测的能力
     */
    public void tick(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return; // 只在服务端执行
        }
        
        for (String abilityName : abilities) {
            try {
                EnemySpecialAbility.AbilityType ability = EnemySpecialAbility.AbilityType.valueOf(abilityName);
                processAbility(entity, ability);
            } catch (IllegalArgumentException e) {
                // 忽略无效的能力
            }
        }
    }
    
    /**
     * 处理单个能力
     */
    private void processAbility(LivingEntity entity, EnemySpecialAbility.AbilityType ability) {
        switch (ability) {
            case ENRAGE -> handleEnrage(entity);
            case FROST_AURA -> handleFrostAura(entity);
            case FIRE_AURA -> handleFireAura(entity);
            case TELEPORT -> handleTeleport(entity);
            case SUMMON -> handleSummon(entity);
            default -> {} // 其他能力不需要tick处理
        }
    }
    
    /**
     * 暴怒能力 - 低血量时提升攻击
     */
    private void handleEnrage(LivingEntity entity) {
        float healthPercent = entity.getHealth() / entity.getMaxHealth();
        
        if (healthPercent < 0.5f) {
            // 生命值低于50%时，增加攻击力
            var attackAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            if (attackAttr != null && !attackAttr.hasModifier(getEnrageModifierId())) {
                attackAttr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    getEnrageModifierId(),
                    0.5, // +50% 攻击力
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                ));
            }
        } else {
            // 移除加成
            var attackAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            if (attackAttr != null) {
                attackAttr.removeModifier(getEnrageModifierId());
            }
        }
    }
    
    /**
     * 冰霜光环 - 减速周围玩家
     */
    private void handleFrostAura(LivingEntity entity) {
        if (entity.tickCount % 20 != 0) {
            return; // 每秒执行一次
        }
        
        var level = entity.level();
        var nearbyPlayers = level.getEntitiesOfClass(
            net.minecraft.world.entity.player.Player.class,
            entity.getBoundingBox().inflate(5.0)
        );
        
        for (var player : nearbyPlayers) {
            if (!player.isCreative() && !player.isSpectator()) {
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                    40, // 2秒
                    1,  // 等级2
                    false,
                    false
                ));
            }
        }
    }
    
    /**
     * 火焰光环 - 灼烧周围玩家
     */
    private void handleFireAura(LivingEntity entity) {
        if (entity.tickCount % 20 != 0) {
            return; // 每秒执行一次
        }
        
        var level = entity.level();
        var nearbyPlayers = level.getEntitiesOfClass(
            net.minecraft.world.entity.player.Player.class,
            entity.getBoundingBox().inflate(4.0)
        );
        
        for (var player : nearbyPlayers) {
            if (!player.isCreative() && !player.isSpectator()) {
                // 造成火焰伤害并点燃
                player.hurt(player.damageSources().inFire(), 1.0f);
                player.setRemainingFireTicks(40); // 2秒 = 40 tick
            }
        }
    }
    
    /**
     * 瞬移能力 - 定期瞬移
     */
    private void handleTeleport(LivingEntity entity) {
        teleportTimer++;
        
        if (teleportTimer >= 100) { // 每5秒瞬移一次
            teleportTimer = 0;
            
            // 随机选择一个方向瞬移
            double dx = (entity.getRandom().nextDouble() - 0.5) * 10;
            double dz = (entity.getRandom().nextDouble() - 0.5) * 10;
            
            double newX = entity.getX() + dx;
            double newZ = entity.getZ() + dz;
            double newY = entity.getY();
            
            // 确保新位置在地面上
            var pos = entity.level().getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                new net.minecraft.core.BlockPos((int)newX, (int)newY, (int)newZ)
            );
            
            entity.teleportTo(pos.getX(), pos.getY(), pos.getZ());
            
            // 播放瞬移粒子效果
            spawnTeleportParticles(entity);
        }
    }
    
    /**
     * 召唤能力 - 召唤小怪
     */
    private void handleSummon(LivingEntity entity) {
        summonTimer++;
        
        if (summonTimer >= 200) { // 每10秒召唤一次
            summonTimer = 0;
            
            // 只在服务端生成
            if (entity.level().isClientSide) {
                return;
            }
            
            // 根据敌人类型决定召唤的小怪
            List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> summonTypes = getSummonTypes(entity);
            
            if (summonTypes.isEmpty()) {
                return;
            }
            
            // 召唤1-3个小怪
            int summonCount = 1 + entity.getRandom().nextInt(3);
            
            for (int i = 0; i < summonCount; i++) {
                spawnMinion(entity, summonTypes);
            }
            
            EndshopJob.LOGGER.debug("[敌人召唤] {} 召唤了 {} 个小怪", 
                entity.getName().getString(), summonCount);
        }
    }
    
    /**
     * 获取可召唤的小怪类型列表
     */
    private List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> getSummonTypes(LivingEntity summoner) {
        List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> types = new ArrayList<>();
        
        String entityId = summoner.getType().getDescriptionId();
        
        // 根据不同敌人类型设置不同的召唤物
        if (entityId.contains("zombie") || entityId.contains("husk")) {
            types.add(net.minecraft.world.entity.EntityType.ZOMBIE);
        } else if (entityId.contains("skeleton") || entityId.contains("stray")) {
            types.add(net.minecraft.world.entity.EntityType.SKELETON);
        } else if (entityId.contains("spider")) {
            types.add(net.minecraft.world.entity.EntityType.SPIDER);
            types.add(net.minecraft.world.entity.EntityType.CAVE_SPIDER);
        } else if (entityId.contains("blaze")) {
            types.add(net.minecraft.world.entity.EntityType.BLAZE);
        } else if (entityId.contains("magma")) {
            types.add(net.minecraft.world.entity.EntityType.MAGMA_CUBE);
        } else if (entityId.contains("witch")) {
            types.add(net.minecraft.world.entity.EntityType.WITCH);
        } else {
            // 默认召唤僵尸和骷髅
            types.add(net.minecraft.world.entity.EntityType.ZOMBIE);
            types.add(net.minecraft.world.entity.EntityType.SKELETON);
        }
        
        return types;
    }
    
    /**
     * 生成一个小怪
     */
    private void spawnMinion(LivingEntity summoner, List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> types) {
        var level = summoner.level();
        
        // 随机选择一个类型
        var entityType = types.get(summoner.getRandom().nextInt(types.size()));
        
        try {
            // 在召唤者周围随机位置生成
            double angle = summoner.getRandom().nextDouble() * Math.PI * 2;
            double distance = 2.0 + summoner.getRandom().nextDouble() * 2.0;
            
            double x = summoner.getX() + Math.cos(angle) * distance;
            double z = summoner.getZ() + Math.sin(angle) * distance;
            double y = summoner.getY();
            
            // 创建小怪实体
            net.minecraft.world.entity.Mob minion = entityType.create(level);
            if (minion != null) {
                minion.setPos(x, y, z);
                
                // 设置为敌对状态
                if (minion instanceof net.minecraft.world.entity.monster.Monster monster) {
                    monster.setTarget(getNearestPlayer(summoner));
                }
                
                // 添加到世界
                level.addFreshEntity(minion);
                
                // 播放召唤音效
                level.playSound(null, x, y, z,
                    net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL,
                    net.minecraft.sounds.SoundSource.HOSTILE,
                    0.8f, 1.0f);
                
                // 生成粒子效果
                for (int i = 0; i < 10; i++) {
                    level.addParticle(
                        net.minecraft.core.particles.ParticleTypes.PORTAL,
                        x + (level.random.nextDouble() - 0.5),
                        y + level.random.nextDouble() * 2,
                        z + (level.random.nextDouble() - 0.5),
                        0, 0, 0
                    );
                }
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[敌人召唤] 生成小怪失败: {}", e.getMessage());
        }
    }
    
    /**
     * 获取最近的玩家
     */
    private net.minecraft.world.entity.player.Player getNearestPlayer(LivingEntity summoner) {
        var level = summoner.level();
        var players = level.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class,
            summoner.getBoundingBox().inflate(32.0));
        
        net.minecraft.world.entity.player.Player nearest = null;
        double minDist = Double.MAX_VALUE;
        
        for (var player : players) {
            if (!player.isCreative() && !player.isSpectator()) {
                double dist = player.distanceToSqr(summoner);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = player;
                }
            }
        }
        
        return nearest;
    }
    
    /**
     * 生成瞬移粒子效果
     */
    private void spawnTeleportParticles(LivingEntity entity) {
        var level = entity.level();
        if (level.isClientSide) {
            // 客户端直接生成粒子
            for (int i = 0; i < 20; i++) {
                double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
                double offsetY = level.random.nextDouble() * entity.getBbHeight();
                double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
                
                level.addParticle(
                    net.minecraft.core.particles.ParticleTypes.PORTAL,
                    entity.getX() + offsetX,
                    entity.getY() + offsetY,
                    entity.getZ() + offsetZ,
                    0, 0, 0
                );
            }
        }
    }
    
    /**
     * 获取暴怒修饰符ID
     */
    private net.minecraft.resources.ResourceLocation getEnrageModifierId() {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
            "endshopattribute", "enemy_enrage"
        );
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        
        ListTag abilitiesList = new ListTag();
        for (String ability : abilities) {
            abilitiesList.add(StringTag.valueOf(ability));
        }
        tag.put("abilities", abilitiesList);
        
        tag.putInt("teleportTimer", teleportTimer);
        tag.putInt("summonTimer", summonTimer);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        abilities.clear();
        
        if (tag.contains("abilities")) {
            ListTag abilitiesList = tag.getList("abilities", net.minecraft.nbt.Tag.TAG_STRING);
            for (int i = 0; i < abilitiesList.size(); i++) {
                abilities.add(abilitiesList.getString(i));
            }
        }
        
        teleportTimer = tag.getInt("teleportTimer");
        summonTimer = tag.getInt("summonTimer");
    }
}
