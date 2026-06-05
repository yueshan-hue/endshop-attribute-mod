package com.endshop.job.item.weapon;

import com.endshop.job.client.renderer.LonelyBoatRenderer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

/**
 * 孤舟·方庄宜专武 - 支持GeckoLib 3D渲染的武器
 */
public class LonelyBoatFangzhuangyiItem extends WeaponItem implements GeoItem {
    
    // GeckoLib动画实例缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    
    // 动画定义 - 待机动画
    private static final RawAnimation IDLE_ANIMATION = RawAnimation.begin()
        .thenLoop("animation.model.idle");
    
    public LonelyBoatFangzhuangyiItem(Properties properties, WeaponType weaponType, int baseAttack, int knockback, float attackSpeed) {
        super(properties, weaponType, baseAttack, knockback, attackSpeed);
    }
    
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 注册动画控制器
        controllers.add(new AnimationController<>(this, "weapon_controller", 0, this::predicate));
    }
    
    private PlayState predicate(AnimationState<LonelyBoatFangzhuangyiItem> event) {
        // 播放待机动画
        return event.setAndContinue(IDLE_ANIMATION);
    }
    
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
    
    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private LonelyBoatRenderer renderer;
            
            @Override
            public @Nullable LonelyBoatRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new LonelyBoatRenderer();
                }
                return this.renderer;
            }
        });
    }
}
