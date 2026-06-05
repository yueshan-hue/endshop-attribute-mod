package com.endshop.job.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 庄方宜天理合真变身外观（GeckoLib）— 变身 / 待机 / 疾电法攻击动画。
 */
public class ZhuangFangyiTransformedEntity extends Mob implements GeoEntity {

    public static final int ACTION_NONE = 0;
    public static final int ACTION_TRANSFORM = 10;
    public static final int ACTION_ATTACK = 1;
    public static final int ACTION_HEAVY = 5;

    private static final EntityDataAccessor<Integer> DATA_ACTION =
        SynchedEntityData.defineId(ZhuangFangyiTransformedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS =
        SynchedEntityData.defineId(ZhuangFangyiTransformedEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("fangzhuangyi.idle");
    private static final RawAnimation TRANSFORM = RawAnimation.begin().thenPlay("fangzhuangyi.transform");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("fangzhuangyi.attack");
    private static final RawAnimation HEAVY = RawAnimation.begin().thenPlay("fangzhuangyi.heavy");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ZhuangFangyiTransformedEntity(EntityType<? extends ZhuangFangyiTransformedEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, ACTION_NONE);
        builder.define(DATA_ACTION_TICKS, 0);
    }

    public void beginTransformSequence() {
        this.entityData.set(DATA_ACTION, ACTION_TRANSFORM);
        this.entityData.set(DATA_ACTION_TICKS, 40);
    }

    public void playAttackAnimation(int segment) {
        boolean heavy = segment >= 5;
        this.entityData.set(DATA_ACTION, heavy ? ACTION_HEAVY : ACTION_ATTACK);
        this.entityData.set(DATA_ACTION_TICKS, heavy ? 18 : 10);
    }

    public boolean isTransforming() {
        return this.entityData.get(DATA_ACTION) == ACTION_TRANSFORM
            && this.entityData.get(DATA_ACTION_TICKS) > 0;
    }

    public boolean isActionPlaying() {
        return this.entityData.get(DATA_ACTION_TICKS) > 0;
    }

    @Override
    public void tick() {
        super.tick();
        int ticks = this.entityData.get(DATA_ACTION_TICKS);
        if (ticks > 0) {
            this.entityData.set(DATA_ACTION_TICKS, ticks - 1);
            if (ticks == 1 && this.entityData.get(DATA_ACTION) != ACTION_TRANSFORM) {
                this.entityData.set(DATA_ACTION, ACTION_NONE);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "transform", 20, this::transformPredicate));
        controllers.add(new AnimationController<>(this, "combat", 10, this::combatPredicate));
        controllers.add(new AnimationController<>(this, "idle", 0, this::idlePredicate));
    }

    private PlayState transformPredicate(AnimationState<ZhuangFangyiTransformedEntity> state) {
        if (entityData.get(DATA_ACTION) == ACTION_TRANSFORM && entityData.get(DATA_ACTION_TICKS) > 0) {
            return state.setAndContinue(TRANSFORM);
        }
        return PlayState.STOP;
    }

    private PlayState combatPredicate(AnimationState<ZhuangFangyiTransformedEntity> state) {
        int action = entityData.get(DATA_ACTION);
        if (entityData.get(DATA_ACTION_TICKS) <= 0) {
            return PlayState.STOP;
        }
        if (action == ACTION_HEAVY) {
            return state.setAndContinue(HEAVY);
        }
        if (action == ACTION_ATTACK) {
            return state.setAndContinue(ATTACK);
        }
        return PlayState.STOP;
    }

    private PlayState idlePredicate(AnimationState<ZhuangFangyiTransformedEntity> state) {
        if (entityData.get(DATA_ACTION_TICKS) > 0 && entityData.get(DATA_ACTION) != ACTION_NONE) {
            return PlayState.STOP;
        }
        return state.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
