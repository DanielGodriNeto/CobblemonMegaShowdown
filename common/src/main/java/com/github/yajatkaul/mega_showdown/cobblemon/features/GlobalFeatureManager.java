package com.github.yajatkaul.mega_showdown.cobblemon.features;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.cobblemon.aspect.ForcedAspectProvider;
import com.github.yajatkaul.mega_showdown.utils.Observables;
import kotlin.Unit;

public class GlobalFeatureManager {
    public static void update(Pokemon pokemon) {
        DynamaxLevelHandler.update(pokemon);
    }

    public static void registerEarly() {
        ForcedAspectProvider.INSTANCE.register();
        // TODO(Phase 3): 1.5.2's CobblemonEvents has no POKEMON_PROPERTY_INITIALISED observable, so the species
        // feature is registered eagerly here instead of on the property-initialisation hook.
        DynamaxLevelHandler.register();
    }
}
