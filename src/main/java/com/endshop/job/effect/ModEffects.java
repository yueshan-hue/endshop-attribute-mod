package com.endshop.job.effect;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.element.ElementReactionType;
import com.endshop.job.effect.reaction.CombustionEffect;
import com.endshop.job.effect.reaction.ConductionEffect;
import com.endshop.job.effect.reaction.CorrosionEffect;
import com.endshop.job.effect.reaction.FreezeEffect;
import com.endshop.job.effect.reaction.ElementBurstEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义效果注册表
 */
public class ModEffects {
    
    public static final DeferredRegister<MobEffect> EFFECTS = 
            DeferredRegister.create(Registries.MOB_EFFECT, EndshopJob.MODID);
    
    // === 基础附着效果 ===
    public static final DeferredHolder<MobEffect, MobEffect> COLD_ATTACHMENT = 
            EFFECTS.register("cold_attachment", ColdAttachmentEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> BURNING_ATTACHMENT = 
            EFFECTS.register("burning_attachment", BurningAttachmentEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> ELECTROMAGNETIC_ATTACHMENT = 
            EFFECTS.register("electromagnetic_attachment", ElectromagneticAttachmentEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> NATURE_ATTACHMENT = 
            EFFECTS.register("nature_attachment", NatureAttachmentEffect::new);
    
    // === 元素爆发效果（同元素叠加）===
    public static final DeferredHolder<MobEffect, MobEffect> BURNING_BURST = 
            EFFECTS.register("burning_burst", () -> new ElementBurstEffect(ElementReactionType.BURNING_BURST));
    
    public static final DeferredHolder<MobEffect, MobEffect> ELECTROMAGNETIC_BURST = 
            EFFECTS.register("electromagnetic_burst", () -> new ElementBurstEffect(ElementReactionType.ELECTROMAGNETIC_BURST));
    
    public static final DeferredHolder<MobEffect, MobEffect> COLD_BURST = 
            EFFECTS.register("cold_burst", () -> new ElementBurstEffect(ElementReactionType.COLD_BURST));
    
    public static final DeferredHolder<MobEffect, MobEffect> NATURE_BURST = 
            EFFECTS.register("nature_burst", () -> new ElementBurstEffect(ElementReactionType.NATURE_BURST));
    
    // === 元素异常效果（跨元素反应）===
    public static final DeferredHolder<MobEffect, MobEffect> COMBUSTION = 
            EFFECTS.register("combustion", CombustionEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> CONDUCTION = 
            EFFECTS.register("conduction", ConductionEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> FREEZE = 
            EFFECTS.register("freeze", FreezeEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> CORROSION = 
            EFFECTS.register("corrosion", CorrosionEffect::new);
    
    // === 其他效果 ===
    public static final DeferredHolder<MobEffect, MobEffect> EROSION = 
            EFFECTS.register("erosion", ErosionEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> DEFENSE_BREAK = 
            EFFECTS.register("defense_break", DefenseBreakEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> KNOCKUP = 
            EFFECTS.register("knockup", KnockupEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> ARMOR_CRUSH = 
            EFFECTS.register("armor_crush", ArmorCrushEffect::new);
    
    // === 控制效果 ===
    public static final DeferredHolder<MobEffect, MobEffect> STUN = 
            EFFECTS.register("stun", StunEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> STAGGER = 
            EFFECTS.register("stagger", StaggerEffect::new);
    
    // === 增益减益效果（暂时禁用）===
    /*
    public static final DeferredHolder<MobEffect, MobEffect> SHIELD = 
            EFFECTS.register("shield", com.endshop.job.effect.buff.ShieldEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> WEAKNESS = 
            EFFECTS.register("weakness", com.endshop.job.effect.buff.WeaknessEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> SANCTUARY = 
            EFFECTS.register("sanctuary", com.endshop.job.effect.buff.SanctuaryEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> VULNERABILITY = 
            EFFECTS.register("vulnerability", com.endshop.job.effect.buff.VulnerabilityEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> AMPLIFY = 
            EFFECTS.register("amplify", com.endshop.job.effect.buff.AmplifyEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> HASTE = 
            EFFECTS.register("haste", com.endshop.job.effect.buff.HasteEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> SLOW = 
            EFFECTS.register("slow", com.endshop.job.effect.buff.SlowEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> COMBO_BUFF = 
            EFFECTS.register("combo_buff", com.endshop.job.effect.buff.ComboBuffEffect::new);
    
    public static final DeferredHolder<MobEffect, MobEffect> ENERGY_REFUND = 
            EFFECTS.register("energy_refund", com.endshop.job.effect.buff.EnergyRefundEffect::new);
    */
    
    /**
     * 注册所有效果
     */
    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
