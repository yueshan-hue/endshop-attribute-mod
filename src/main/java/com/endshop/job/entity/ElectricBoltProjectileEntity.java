package com.endshop.job.entity;

import com.endshop.job.combat.element.ElementAttachmentHelper;
import com.endshop.job.entity.EndshopEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 电磁弹投射物 — 庄方宜右键远程攻击（疾电法远程射击）
 */
public class ElectricBoltProjectileEntity extends ThrowableProjectile implements GeoEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private float damage = 10.0f;

    public ElectricBoltProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public ElectricBoltProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter, level);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private PlayState predicate(AnimationState<ElectricBoltProjectileEntity> event) {
        return PlayState.STOP;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof EndshopEntity || entity == getOwner()) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            spawnImpactParticles(this.getX(), this.getY(), this.getZ());
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }

        var entity = result.getEntity();
        var owner = this.getOwner();
        if (owner != null && (entity == owner || entity.isAlliedTo(owner))) {
            return;
        }

        entity.hurt(this.damageSources().thrown(this, owner), damage);

        if (entity instanceof LivingEntity livingEntity) {
            ElementAttachmentHelper.applyElectromagnetic(livingEntity, 100, 3.5f);
            if (livingEntity instanceof Monster) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
            }
        }

        spawnImpactParticles(entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            var pos = result.getBlockPos().getCenter();
            spawnImpactParticles(pos.x, pos.y, pos.z);
            this.discard();
        }
    }

    private void spawnImpactParticles(double x, double y, double z) {
        for (int i = 0; i < 12; i++) {
            this.level().addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                x + (Math.random() - 0.5) * 0.4,
                y + (Math.random() - 0.5) * 0.4,
                z + (Math.random() - 0.5) * 0.4,
                (Math.random() - 0.5) * 0.15,
                Math.random() * 0.1,
                (Math.random() - 0.5) * 0.15
            );
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                this.getX(),
                this.getY(),
                this.getZ(),
                0.0,
                0.0,
                0.0
            );
        }
    }
}
