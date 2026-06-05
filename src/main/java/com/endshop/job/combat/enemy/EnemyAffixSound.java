package com.endshop.job.combat.enemy;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * 敌人词缀音效系统
 * 为不同词缀添加独特的音效反馈
 */
public class EnemyAffixSound {
    
    /**
     * 播放词缀触发音效
     */
    public static void playAffixSound(LivingEntity entity, String affixName, SoundType soundType) {
        if (entity.level().isClientSide) {
            return;
        }
        
        // 获取音效资源位置
        ResourceLocation soundLocation = getSoundLocation(affixName, soundType);
        
        if (soundLocation != null) {
            // 播放音效
            var soundEvent = BuiltInRegistries.SOUND_EVENT.get(soundLocation);
            if (soundEvent != null) {
                entity.level().playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    soundEvent,
                    SoundSource.HOSTILE,
                    1.0f,
                    1.0f
                );
            }
        }
    }
    
    /**
     * 获取音效资源位置
     */
    private static ResourceLocation getSoundLocation(String affixName, SoundType soundType) {
        String soundName = switch (affixName.toUpperCase()) {
            case "BERSERKER" -> "entity.generic.angry";
            case "DEVASTATOR" -> "entity.generic.explode";
            case "PRECISION" -> "entity.arrow.hit";
            case "ASSASSIN" -> "entity.fox.teleport";
            case "VAMPIRE" -> "entity.player.hurt";
            case "TANK" -> "block.anvil.land";
            case "ARMORED" -> "item.armor.equip_iron";
            case "REGENERATION" -> "block.beacon.activate";
            case "PHANTOM" -> "entity.phantom.flap";
            case "UNDEAD" -> "entity.zombie.break_wooden_door";
            case "SWIFT" -> "entity.enderman.teleport";
            case "AGILE" -> "entity.bat.takeoff";
            case "TELEPORTER" -> "entity.enderman.teleport";
            case "INFERNO" -> "entity.blaze.shoot";
            case "STORM" -> "entity.lightning_bolt.thunder";
            case "VOID" -> "entity.ender_dragon.growl";
            case "CURSED" -> "entity.witch.drink";
            case "EXPLOSIVE" -> "entity.generic.explode";
            case "POISONOUS" -> "entity.spider.step";
            case "FREEZING" -> "block.glass.break";
            case "SUMMONER" -> "entity.evoker.cast_spell";
            case "REFLECTOR" -> "block.note_block.bell";
            case "TIMEWARP" -> "entity.ender_dragon.flap";
            default -> null;
        };
        
        if (soundName == null) {
            return null;
        }
        
        // 根据音效类型调整
        return ResourceLocation.parse("minecraft:" + soundName);
    }
    
    /**
     * 播放组合触发音效
     */
    public static void playComboSound(LivingEntity entity, String comboName) {
        if (entity.level().isClientSide) {
            return;
        }
        
        // 组合音效更华丽
        ResourceLocation soundLocation = switch (comboName) {
            case "HasInfernalStormCombo" -> ResourceLocation.parse("minecraft:entity.lightning_bolt.thunder");
            case "HasVoidCurseCombo" -> ResourceLocation.parse("minecraft:entity.ender_dragon.growl");
            case "HasUndeadRegenCombo" -> ResourceLocation.parse("minecraft:block.beacon.activate");
            case "HasAssassinPhantomCombo" -> ResourceLocation.parse("minecraft:entity.fox.teleport");
            case "HasDevastatorTankCombo" -> ResourceLocation.parse("minecraft:entity.wither.spawn");
            default -> null;
        };
        
        if (soundLocation != null) {
            var soundEvent = BuiltInRegistries.SOUND_EVENT.get(soundLocation);
            if (soundEvent != null) {
                entity.level().playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    soundEvent,
                    SoundSource.HOSTILE,
                    1.5f, // 组合音效更大声
                    1.0f
                );
            }
        }
    }
    
    /**
     * 播放升级音效
     */
    public static void playUpgradeSound(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return;
        }
        
        // 播放升级音效序列
        var soundEvent1 = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("minecraft:block.beacon.activate"));
        if (soundEvent1 != null) {
            entity.level().playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                soundEvent1,
                SoundSource.HOSTILE,
                1.0f,
                1.0f
            );
        }
        
        // 延迟播放第二个音效
        var soundEvent2 = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("minecraft:entity.player.levelup"));
        if (soundEvent2 != null) {
            entity.level().playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                soundEvent2,
                SoundSource.HOSTILE,
                1.0f,
                1.2f // 音调稍高
            );
        }
    }
    
    /**
     * 播放弱点克制音效
     */
    public static void playWeaknessHitSound(LivingEntity entity, float multiplier) {
        if (entity.level().isClientSide) {
            return;
        }
        
        if (multiplier >= 2.0f) {
            // 2倍伤害：清脆的打击声
            var soundEvent = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("minecraft:entity.player.attack.crit"));
            if (soundEvent != null) {
                entity.level().playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    soundEvent,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.5f
                );
            }
        } else if (multiplier > 1.0f) {
            // 1.x倍伤害：普通打击声
            var soundEvent = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("minecraft:entity.player.attack.strong"));
            if (soundEvent != null) {
                entity.level().playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    soundEvent,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
                );
            }
        }
    }
    
    /**
     * 音效类型枚举
     */
    public enum SoundType {
        ATTACK,      // 攻击触发
        DEFENSE,     // 防御触发
        SPECIAL,     // 特殊触发
        DEATH        // 死亡触发
    }
}
