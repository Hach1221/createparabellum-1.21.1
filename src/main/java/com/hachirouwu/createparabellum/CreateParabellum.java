package com.hachirouwu.createparabellum;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(CreateParabellum.MODID)
public class CreateParabellum {
    public static final String MODID = "createparabellum";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CreateParabellum(IEventBus modEventBus) {
        ModItems.REGISTRY.register(modEventBus);
        ModCreativeTabs.REGISTRY.register(modEventBus);
        ModEntities.REGISTRY.register(modEventBus);
        ModSounds.REGISTRY.register(modEventBus);
        ModDataComponents.REGISTRY.register(modEventBus);

        LOGGER.info("Create Parabellum initialised");
    }
}