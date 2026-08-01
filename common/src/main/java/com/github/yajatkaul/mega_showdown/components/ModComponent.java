package com.github.yajatkaul.mega_showdown.components;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 backport shim for data components.
 * <p>
 * Minecraft 1.20.1 has no {@code DataComponentType} registry; item state lives in NBT.
 * Each {@code ModComponent} stores one Codec-serialized value under a namespaced key inside
 * {@link ItemStack}'s tag, exposing the same get / getOrDefault / set / remove / has surface the
 * 1.21 component call sites used — so consumers change from
 * {@code stack.getOrDefault(COMP.get(), def)} to {@code COMP.getOrDefault(stack, def)}.
 * <p>
 * NOTE: uses {@link NbtOps#INSTANCE}, so the backing Codec must not require registry access.
 * All current mod components (PokemonStorge/InventoryStorage/TeraType-by-id/Integer/String/
 * ResourceLocation) satisfy this.
 */
public class ModComponent<T> {
    private final String key;
    private final Codec<T> codec;

    public ModComponent(String key, Codec<T> codec) {
        this.key = key;
        this.codec = codec;
    }

    public String key() {
        return key;
    }

    /** @return the stored value, or {@code null} if absent / unreadable. */
    public T get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(key)) {
            return null;
        }
        Tag stored = tag.get(key);
        if (stored == null) {
            return null;
        }
        return codec.parse(NbtOps.INSTANCE, stored).result().orElse(null);
    }

    public T getOrDefault(ItemStack stack, T fallback) {
        T value = get(stack);
        return value != null ? value : fallback;
    }

    public boolean has(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(key);
    }

    public void set(ItemStack stack, T value) {
        Tag encoded = codec.encodeStart(NbtOps.INSTANCE, value)
                .result()
                .orElseThrow(() -> new IllegalStateException("Failed to encode component " + key));
        stack.getOrCreateTag().put(key, encoded);
    }

    public void remove(ItemStack stack) {
        if (stack.getTag() != null) {
            stack.removeTagKey(key);
        }
    }
}
