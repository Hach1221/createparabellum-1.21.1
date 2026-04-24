package com.hachirouwu.createparabellum;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CylinderContents {
    public static final int MAX_SLOTS = 6;
    private final NonNullList<ItemStack> items;

    // ── Constructors (always ensure a mutable NonNullList)
    CylinderContents(NonNullList<ItemStack> items) {
        // Guarantee mutable copy
        this.items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(items.size(), MAX_SLOTS); i++) {
            this.items.set(i, items.get(i).copy());
        }
    }

    public static CylinderContents empty() {
        return new CylinderContents(NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY));
    }

    /** Create a new CylinderContents from a list (defensive mutable copy). */
    public static CylinderContents of(NonNullList<ItemStack> list) {
        return new CylinderContents(list);
    }

    /** Read-only view of the items. For mutations use the insert/extract methods. */
    public NonNullList<ItemStack> items() {
        // Return a copy to prevent external mutation
        NonNullList<ItemStack> copy = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < MAX_SLOTS; i++) {
            copy.set(i, items.get(i).copy());
        }
        return copy;
    }

    // ── Codecs ────────────────────────────────────────────
    public static final Codec<CylinderContents> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    NonNullList.codecOf(ItemStack.OPTIONAL_CODEC)
                            .fieldOf("items").forGetter(CylinderContents::items)
            ).apply(instance, CylinderContents::of)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, CylinderContents> STREAM_CODEC =
            StreamCodec.composite(
                    ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.collection(NonNullList::createWithCapacity)),
                    CylinderContents::items,
                    CylinderContents::of
            );

    // ── Logic (mutate internal mutable list)
    public int size() {
        return (int) items.stream().filter(s -> !s.isEmpty()).count();
    }

    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    public boolean isFull() {
        return size() >= MAX_SLOTS;
    }

    /** Insert a single bullet. Call only on a freshly‑created mutable copy. */
    public boolean insert(Item bullet) {
        if (isFull()) return false;
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, new ItemStack(bullet));
                return true;
            }
        }
        return false;
    }

    public ItemStack extractOne() {
        for (int i = MAX_SLOTS - 1; i >= 0; i--) {
            ItemStack slot = items.get(i);
            if (!slot.isEmpty()) {
                ItemStack extracted = slot.copy();
                items.set(i, ItemStack.EMPTY);
                return extracted;
            }
        }
        return ItemStack.EMPTY;
    }

    public NonNullList<ItemStack> extractAll() {
        NonNullList<ItemStack> all = NonNullList.create();
        for (int i = MAX_SLOTS - 1; i >= 0; i--) {
            ItemStack slot = items.get(i);
            if (!slot.isEmpty()) {
                all.add(slot.copy());
                items.set(i, ItemStack.EMPTY);
            }
        }
        return all;
    }

    public List<Component> tooltipLines() {
        List<Component> lines = new ArrayList<>();
        for (ItemStack slot : items) {
            if (!slot.isEmpty()) {
                lines.add(Component.literal(" ● ").append(slot.getDisplayName()));
            }
        }
        return lines;
    }
}