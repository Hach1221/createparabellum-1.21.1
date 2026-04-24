package com.hachirouwu.createparabellum;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY =
            DeferredRegister.create(Registries.SOUND_EVENT, CreateParabellum.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_FIRE =
            REGISTRY.register("revolver_fire",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "revolver_fire")));

    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_LOAD =
            REGISTRY.register("revolver_load",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "revolver_load")));

    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_UNLOAD_ONE =
            REGISTRY.register("revolver_unload_one",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "revolver_unload_one")));

    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_DRY_FIRE =
            REGISTRY.register("revolver_dry_fire",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "revolver_dry_fire")));

    // New sonic-specific fire sound
    public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_FIRE_SONIC =
            REGISTRY.register("revolver_fire_sonic",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "revolver_fire_sonic")));
}