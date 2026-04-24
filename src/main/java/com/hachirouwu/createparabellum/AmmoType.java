package com.hachirouwu.createparabellum;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public enum AmmoType {
    COPPER(1.0f, 0.0f) {
        @Override public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {}
    },
    ZINC(0.8f, 0.5f) {
        @Override public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {}
    },
    SCRAP(3.0f, 0.0f) {
        @Override public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {}
    },
    HELLFIRE(1.0f, 0.0f) {
        @Override
        public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {
            level.explode(bullet.getOwner(), target.getX(), target.getY(), target.getZ(),
                    1.0f, Level.ExplosionInteraction.NONE);
            target.igniteForSeconds(5);
        }
    },
    TRANQUILIZER(0.5f, 0.0f) {
        @Override
        public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 0));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 0));
        }
    },
    SONIC(1.0f, 0.0f) { // Sonic boom ignores armor; damage multiplier applied before piercing
        @Override public void applyEffect(Level level, LivingEntity target, BulletEntity bullet) {}
    };

    public final float damageMultiplier;
    public final float armorPiercingFactor;

    AmmoType(float damageMultiplier, float armorPiercingFactor) {
        this.damageMultiplier = damageMultiplier;
        this.armorPiercingFactor = armorPiercingFactor;
    }

    public abstract void applyEffect(Level level, LivingEntity target, BulletEntity bullet);
}