package com.hachirouwu.createparabellum;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateParabellum.MODID);

    public static final Supplier<CreativeModeTab> PARABELLUM_TAB = REGISTRY.register("parabellum_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.createparabellum.parabellum_tab")) // Placeholder lang key
                    .icon(() -> new ItemStack(ModItems.REVOLVER.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.REVOLVER.get());
                        output.accept(ModItems.COPPER_ROUND.get());
                        output.accept(ModItems.ZINC_ROUND.get());
                        output.accept(ModItems.SCRAP_ROUND.get());
                        output.accept(ModItems.HELLFIRE_ROUND.get());
                        output.accept(ModItems.SONIC_ROUND.get());
                        output.accept(ModItems.TRANQUILIZER_ROUND.get());
                        output.accept(ModItems.BULLET_CASING.get());
                        output.accept(ModItems.CYLINDER.get());
                    })
                    .build());
}