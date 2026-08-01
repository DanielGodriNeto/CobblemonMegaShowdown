package com.github.yajatkaul.mega_showdown.api.lilycobble.networking.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleContext;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

@SuppressWarnings("unused")
public record BattleSideState(List<String> sideEffects, List<BattleActorState> actors) {
    public static final Codec<BattleSideState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().optionalFieldOf("sided_effects", List.of()).forGetter(BattleSideState::sideEffects),
            BattleActorState.CODEC.listOf().optionalFieldOf("actors", List.of()).forGetter(BattleSideState::actors)
    ).apply(instance, BattleSideState::new));

    public static BattleSideState decode(FriendlyByteBuf buf) {
        List<String> sideEffects = buf.readList(FriendlyByteBuf::readUtf);
        List<BattleActorState> actors = buf.readList(BattleActorState::decode);
        return new BattleSideState(sideEffects, actors);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeCollection(sideEffects, FriendlyByteBuf::writeUtf);
        buf.writeCollection(actors, (b, actor) -> actor.encode(b));
    }

    public static BattleSideState of(BattleSide side) {
        return of(side, BattlePokemonState::hidden);
    }

    public static BattleSideState of(BattleSide side, Function<BattlePokemon, BattlePokemonState> stateCreator) {
        Set<String> sidedEffects = new HashSet<>();
        extractContext(sidedEffects, side, BattleContext.Type.HAZARD);
        extractContext(sidedEffects, side, BattleContext.Type.SCREEN);
        extractContext(sidedEffects, side, BattleContext.Type.TAILWIND);
        extractContext(sidedEffects, side, BattleContext.Type.MISC);

        List<BattleActorState> actors = Arrays.stream(side.getActors())
                .sorted(Comparator.comparing(actor -> actor.getUuid().toString()))
                .map(actor -> BattleActorState.of(actor, stateCreator))
                .toList();

        return new BattleSideState(sidedEffects.stream().toList(), actors);
    }

    public List<BattlePokemonState> getPokemon() {
        return this.actors.stream()
                .flatMap(state -> state.team().stream())
                .toList();
    }

    public boolean isFor(Player player) {
        return this.actors.stream().anyMatch(actor -> actor.isFor(player));
    }

    private static void extractContext(Collection<String> mutableCollection, BattleSide side, BattleContext.Type contextType) {
        Collection<BattleContext> fullContext = side.getContextManager().get(contextType);
        if (fullContext == null) return;

        fullContext.stream()
                .map(BattleContext::getId)
                .forEach(mutableCollection::add);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BattleSideState os))
            return false;
        return Objects.equals(this.sideEffects, os.sideEffects()) && Objects.equals(this.actors, os.actors());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.sideEffects, this.actors);
    }

    @Override
    public @NotNull String toString() {
        return "BattleSideState{" +
                "sideEffects=" + this.sideEffects +
                ", actors=" + this.actors +
                '}';
    }
}
