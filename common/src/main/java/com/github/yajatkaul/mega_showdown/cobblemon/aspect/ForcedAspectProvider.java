package com.github.yajatkaul.mega_showdown.cobblemon.aspect;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.aspect.AspectProvider;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Cobblemon 1.5.2 has no "forced aspects" on {@link Pokemon} — aspects are recomputed from the
 * registered {@link AspectProvider}s by {@link Pokemon#updateAspects()}. This provider gives the
 * mod the same escape hatch: aspects written into the Pokémon's persistent data (so they survive
 * saving/loading and form changes) are contributed back on every recalculation.
 */
public class ForcedAspectProvider implements AspectProvider {
    public static final ForcedAspectProvider INSTANCE = new ForcedAspectProvider();

    private static final String TAG = "msd:forced_aspects";

    /** The aspects currently forced onto {@code pokemon}, in insertion order. */
    public static Set<String> read(Pokemon pokemon) {
        Set<String> aspects = new LinkedHashSet<>();
        CompoundTag persistentData = pokemon.getPersistentData();

        if (persistentData.contains(TAG, Tag.TAG_LIST)) {
            ListTag list = persistentData.getList(TAG, Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                aspects.add(list.getString(i));
            }
        }

        return aspects;
    }

    /** Replaces the forced aspects of {@code pokemon} and recalculates its aspect set. */
    public static void write(Pokemon pokemon, Set<String> aspects) {
        CompoundTag persistentData = pokemon.getPersistentData();

        if (aspects.isEmpty()) {
            persistentData.remove(TAG);
        } else {
            ListTag list = new ListTag();
            for (String aspect : aspects) {
                list.add(StringTag.valueOf(aspect));
            }
            persistentData.put(TAG, list);
        }

        // Recalculates from every provider (this one included) and, through the aspects setter,
        // re-resolves the form and syncs to the client.
        pokemon.updateAspects();
        pokemon.getAnyChangeObservable().emit(pokemon);
    }

    @Override
    public Set<String> provide(Pokemon pokemon) {
        return read(pokemon);
    }

    @Override
    public Set<String> provide(PokemonProperties properties) {
        return Set.of();
    }

    @Override
    public AspectProvider register() {
        // 1.5.2 is compiled without JVM default methods, so the interface default has to be restated.
        return AspectProvider.DefaultImpls.register(this);
    }
}
