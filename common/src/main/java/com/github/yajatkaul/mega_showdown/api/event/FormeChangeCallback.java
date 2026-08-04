package com.github.yajatkaul.mega_showdown.api.event;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;

/**
 * Stand-in for 13.x's {@code CobblemonEvents.FORME_CHANGE}, which does not exist in Cobblemon 1.5.2
 * (the whole {@code api.events.battles.instruction} package is a later addition). Fired by
 * {@link com.github.yajatkaul.mega_showdown.cobblemon.battle.instruction.FormeChangeInstruction} for
 * Showdown's {@code |-formechange|} and by {@code DetailsChangeInstructionMixin} for
 * {@code |detailschange|}.
 *
 * <p>{@code formeName} follows the same convention the datapack's {@code showdown_form_change_id}
 * uses: the segment of the Showdown species name after the final hyphen, lowercased
 * ({@code Aegislash-Blade} → {@code blade}, {@code Darmanitan-Galar-Zen} → {@code zen}, and a
 * hyphen-less {@code Aegislash} → {@code aegislash}).
 */
public interface FormeChangeCallback {
    Event<FormeChangeCallback> EVENT = EventFactory.createLoop(FormeChangeCallback.class);

    void onFormeChange(PokemonBattle battle, BattlePokemon pokemon, String formeName);

    /**
     * Derives the datapack-facing forme id from a Showdown species/details argument.
     * Details strings carry extra comma-separated fields ({@code Aegislash-Blade, L50, M}).
     */
    static String formeNameOf(String showdownSpecies) {
        if (showdownSpecies == null) {
            return null;
        }

        String species = showdownSpecies.split(",")[0].trim();
        int lastHyphen = species.lastIndexOf('-');

        return (lastHyphen == -1 ? species : species.substring(lastHyphen + 1)).toLowerCase(java.util.Locale.ROOT);
    }
}
