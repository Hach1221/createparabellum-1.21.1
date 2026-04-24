package com.hachirouwu.createparabellum;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items REGISTRY =
            DeferredRegister.createItems(CreateParabellum.MODID);

    public static final DeferredItem<Item> BULLET_CASING =
            REGISTRY.registerSimpleItem("bullet_casing");
    public static final DeferredItem<Item> COPPER_ROUND =
            REGISTRY.registerSimpleItem("copper_round");
    public static final DeferredItem<Item> ZINC_ROUND =
            REGISTRY.registerSimpleItem("zinc_round");
    public static final DeferredItem<Item> SCRAP_ROUND =
            REGISTRY.registerSimpleItem("scrap_round");
    public static final DeferredItem<Item> HELLFIRE_ROUND =
            REGISTRY.registerSimpleItem("hellfire_round");
    public static final DeferredItem<Item> TRANQUILIZER_ROUND =
            REGISTRY.registerSimpleItem("tranquilizer_round");
    public static final DeferredItem<Item> SONIC_ROUND =
            REGISTRY.registerSimpleItem("sonic_round");
    public static final DeferredItem<Item> CYLINDER =
            REGISTRY.registerSimpleItem("cylinder");
    public static final DeferredItem<Item> REVOLVER =
            REGISTRY.registerItem("revolver",
                    props -> new RevolverItem(props.stacksTo(1).durability(216)));
}