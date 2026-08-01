package com.github.yajatkaul.mega_showdown.components;

import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.1 backport: data components are replaced by NBT-backed {@link ModComponent}s.
 * <p>
 * Call sites change shape from {@code stack.<op>(COMP.get(), ...)} to {@code COMP.<op>(stack, ...)}.
 * The {@code register()} hook is retained as a no-op so existing bootstrap calls keep working.
 */
public class MegaShowdownDataComponents {
    private static String key(String path) {
        return MegaShowdown.MOD_ID + ":" + path;
    }

    public static final ModComponent<PokemonStorge> POKEMON_STORAGE =
            new ModComponent<>(key("pokemon_storage"), PokemonStorge.CODEC);

    // 1.5.2 TeraType has no codec; serialize by its ResourceLocation id via TeraTypes.get(id).
    private static final Codec<TeraType> TERA_TYPE_CODEC =
            ResourceLocation.CODEC.xmap(TeraTypes::get, TeraType::getId);

    public static final ModComponent<TeraType> TERA_TYPE =
            new ModComponent<>(key("tera_type"), TERA_TYPE_CODEC);

    public static final ModComponent<InventoryStorage> INVENTORY =
            new ModComponent<>(key("inventory"), InventoryStorage.CODEC);

    public static final ModComponent<Integer> LIKO_PENDANT_TICK_COMPONENT =
            new ModComponent<>(key("liko_pendant_tick_component"), Codec.INT);

    public static final ModComponent<String> REGISTRY_TYPE_COMPONENT =
            new ModComponent<>(key("registry_type_component"), Codec.STRING);

    public static final ModComponent<ResourceLocation> RESOURCE_LOCATION_COMPONENT =
            new ModComponent<>(key("registry_location_component"), ResourceLocation.CODEC);

    public static void register() {
        // No-op on 1.20.1: NBT-backed components need no registry. Retained for bootstrap compatibility.
    }
}
