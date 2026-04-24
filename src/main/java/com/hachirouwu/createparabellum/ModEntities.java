package com.hachirouwu.createparabellum;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY =
            DeferredRegister.create(Registries.ENTITY_TYPE, CreateParabellum.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BulletEntity>> BULLET =
            REGISTRY.register("bullet", () -> EntityType.Builder.<BulletEntity>of(BulletEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)   // larger hitbox
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("bullet"));
}