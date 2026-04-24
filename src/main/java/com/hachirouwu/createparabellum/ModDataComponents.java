package com.hachirouwu.createparabellum;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTRY =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateParabellum.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CylinderContents>> CYLINDER_CONTENTS =
            REGISTRY.register("cylinder_contents", () ->
                    DataComponentType.<CylinderContents>builder()
                            .persistent(CylinderContents.CODEC)
                            .networkSynchronized(CylinderContents.STREAM_CODEC)
                            .build()
            );
}