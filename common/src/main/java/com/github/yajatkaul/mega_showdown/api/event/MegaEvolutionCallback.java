package com.github.yajatkaul.mega_showdown.api.event;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;

public interface MegaEvolutionCallback {
    Event<MegaEvolutionCallback> EVENT = EventFactory.createLoop(MegaEvolutionCallback.class);

    void onMegaEvolution(PokemonBattle battle, BattlePokemon pokemon);
}
