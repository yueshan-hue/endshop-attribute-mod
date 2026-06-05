package com.endshop.job.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 冻结弹投射物实体
 * 类似于箭，击中目标时造成冰冻伤害和减速效果
 */
public class FreezeProjectileEntity extends ThrowableProjectile implements GeoEntity {
    
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    
    // 伤害值
    private float damage = 8.0f;
    
    public FreezeProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }
    
    public FreezeProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter, level);
    }
    
    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        // 冻结弹不需要额外的同步数据
    }
    
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 冻结弹不需要动画，使用空控制器
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }
    
    private PlayState predicate(AnimationState<FreezeProjectileEntity> event) {
        // 不播放任何动画
        return PlayState.STOP;
    }
    
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
    
    /**
     * 设置伤害值
     */
    public void setDamage(float damage) {
        this.damage = damage;
    }
    
    /**
     * 获取伤害值
     */
    public float getDamage() {
        return this.damage;
    }
    
    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        
        if (!this.level().isClientSide) {
            // 击中时生成冰冻粒子效果
            spawnIceParticles();
            
            // 移除投射物
            this.discard();
        }
    }
    
    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        
        if (!this.level().isClientSide) {
            var entity = result.getEntity();
            var owner = this.getOwner();
            
            // 对击中的实体造成伤害
            float actualDamage = this.damage;
            entity.hurt(this.damageSources().thrown(this, owner), actualDamage);
            
            // 施加冰冻效果（缓慢 + 挖掘疲劳）
            if (entity instanceof LivingEntity livingEntity) {
                // 添加冰元素附着（持续6秒，强度4.0）
                com.endshop.job.combat.element.ElementAttachmentHelper.applyCold(
                    livingEntity, 120, 4.0f);
                
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2)); // 5秒缓慢III
                livingEntity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1)); // 5秒挖掘疲劳II
            }
            
            // 生成冰冻粒子
            spawnIceParticles();
            
            // 移除投射物
            this.discard();
        }
    }
    
    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        
        if (!this.level().isClientSide) {
            // 在击中位置生成冰冻粒子
            spawnIceParticlesAtPos(result.getBlockPos().getCenter());
            
            // 移除投射物
            this.discard();
        }
    }
    
    /**
     * 生成冰冻粒子效果
     */
    private void spawnIceParticles() {
        for (int i = 0; i < 20; i++) {
            this.level().addParticle(
                ParticleTypes.SNOWFLAKE,
                this.getX() + (Math.random() - 0.5) * 0.5,
                this.getY() + (Math.random() - 0.5) * 0.5,
                this.getZ() + (Math.random() - 0.5) * 0.5,
                (Math.random() - 0.5) * 0.2,
                Math.random() * 0.2,
                (Math.random() - 0.5) * 0.2
            );
        }
        
        // 添加冰霜粒子
        for (int i = 0; i < 10; i++) {
            this.level().addParticle(
                ParticleTypes.ITEM_SNOWBALL,
                this.getX() + (Math.random() - 0.5) * 0.3,
                this.getY() + (Math.random() - 0.5) * 0.3,
                this.getZ() + (Math.random() - 0.5) * 0.3,
                0.0,
                0.05,
                0.0
            );
        }
    }
    
    /**
     * 在指定位置生成冰冻粒子
     */
    private void spawnIceParticlesAtPos(net.minecraft.world.phys.Vec3 pos) {
        for (int i = 0; i < 15; i++) {
            this.level().addParticle(
                ParticleTypes.SNOWFLAKE,
                pos.x + (Math.random() - 0.5) * 0.5,
                pos.y + (Math.random() - 0.5) * 0.5,
                pos.z + (Math.random() - 0.5) * 0.5,
                (Math.random() - 0.5) * 0.2,
                Math.random() * 0.2,
                (Math.random() - 0.5) * 0.2
            );
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // 飞行时生成尾迹粒子
        if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(
                ParticleTypes.SNOWFLAKE,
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
