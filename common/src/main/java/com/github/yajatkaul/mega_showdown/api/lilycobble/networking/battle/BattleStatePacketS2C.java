package com.github.yajatkaul.mega_showdown.api.lilycobble.networking.battle;

import com.cobblemon.mod.common.api.battles.interpreter.BattleContext;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

@SuppressWarnings("unused")
public record BattleStatePacketS2C(List<String> fieldEffects,
                                   List<BattleSideState> sides) {
    public static final ResourceLocation PACKET_ID = new ResourceLocation(MegaShowdown.MOD_ID, "battle_state");
    public static final BattleStatePacketS2C NULL_PACKET = new BattleStatePacketS2C(List.of(), List.of());

    public static final Codec<BattleStatePacketS2C> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().optionalFieldOf("field_effects", List.of()).forGetter(BattleStatePacketS2C::fieldEffects),
            BattleSideState.CODEC.listOf().optionalFieldOf("sides", List.of()).forGetter(BattleStatePacketS2C::sides)
    ).apply(instance, BattleStatePacketS2C::new));

    public static BattleStatePacketS2C decode(FriendlyByteBuf buf) {
        List<String> fieldEffects = buf.readList(FriendlyByteBuf::readUtf);
        List<BattleSideState> sides = buf.readList(BattleSideState::decode);
        return new BattleStatePacketS2C(fieldEffects, sides);
    }

    public FriendlyByteBuf toBuffer() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeCollection(fieldEffects, FriendlyByteBuf::writeUtf);
        buf.writeCollection(sides, (b, side) -> side.encode(b));
        return buf;
    }

    public BattleStatePacketS2C(Set<String> fieldEffects, List<BattleSideState> sides) {
        this(fieldEffects.stream().toList(), sides);
    }

    public BattleStatePacketS2C(Collection<String> fieldEffects, BattleSideState... sides) {
        this(fieldEffects.stream().toList(), Arrays.stream(sides).toList());
    }

    public static BattleStatePacketS2C of(Function<BattlePokemon, BattlePokemonState> stateCreator, BattleSide... sides) {
        return of(stateCreator, Arrays.stream(sides).toList());
    }

    public static BattleStatePacketS2C of(Function<BattlePokemon, BattlePokemonState> stateCreator, List<BattleSide> sides) {
        if (sides.isEmpty()) return NULL_PACKET;

        Set<String> fieldEffects = getFieldEffects(sides.getFirst().getBattle());
        List<BattleSideState> sideStates = sides.stream().map(side -> BattleSideState.of(side, stateCreator)).toList();
        return new BattleStatePacketS2C(fieldEffects, sideStates);
    }

    public static BattleStatePacketS2C of(PokemonBattle battle) {
        return of(battle, BattlePokemonState::hidden);
    }

    public static BattleStatePacketS2C of(PokemonBattle battle, Function<BattlePokemon, BattlePokemonState> stateCreator) {
        return new BattleStatePacketS2C(
                getFieldEffects(battle),
                BattleSideState.of(battle.getSide1(), stateCreator),
                BattleSideState.of(battle.getSide2(), stateCreator)
        );
    }

    public static Set<String> getFieldEffects(PokemonBattle battle) {
        Set<String> fieldEffects = new HashSet<>();
        extractContext(fieldEffects, battle, BattleContext.Type.WEATHER);
        extractContext(fieldEffects, battle, BattleContext.Type.ROOM);
        extractContext(fieldEffects, battle, BattleContext.Type.TERRAIN);
        return fieldEffects;
    }

    public Optional<BattleSideState> getSide1() {
        if (this.sides.isEmpty()) return Optional.empty();
        return Optional.of(this.sides.getFirst());
    }

    public Optional<BattleSideState> getSide2() {
        if (this.sides.size() < 2) return Optional.empty();
        return Optional.of(this.sides.get(1));
    }

    public void sendTo(ServerPlayer player) {
        NetworkManager.sendToPlayer(player, PACKET_ID, toBuffer());
    }

    private static void extractContext(Collection<String> mutableCollection, PokemonBattle battle, BattleContext.Type contextType) {
        Collection<BattleContext> fullContext = battle.getContextManager().get(contextType);
        if (fullContext == null) return;

        fullContext.stream()
                .map(BattleContext::getId)
                .forEach(mutableCollection::add);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BattleStatePacketS2C os))
            return false;
        return Objects.equals(this.fieldEffects, os.fieldEffects()) && Objects.equals(this.sides, os.sides());
    }

    @Override
    public int hashCode() {
        return Objects.hash(fieldEffects, sides);
    }

    @Override
    public @NotNull String toString() {
        return "BattleStatePacketS2C{" +
                "fieldEffects=" + this.fieldEffects +
                ", sides=" + this.sides +
                '}';
    }
}
