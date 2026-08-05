package com.github.yajatkaul.mega_showdown.client;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.interaction.PokemonInteractionGUICreationEvent;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.github.yajatkaul.mega_showdown.MegaShowdown;
import com.github.yajatkaul.mega_showdown.config.MegaShowdownConfig;
import com.github.yajatkaul.mega_showdown.networking.server.packet.MegaEvoPacket;
import com.github.yajatkaul.mega_showdown.networking.server.packet.UltraBurstPacket;
import com.github.yajatkaul.mega_showdown.utils.Observables;
import dev.architectury.networking.NetworkManager;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.Objects;

public class CobbleClientEvents {
    public static void register() {
        CobblemonEvents.POKEMON_INTERACTION_GUI_CREATION.subscribe(Priority.NORMAL, Observables.handler(CobbleClientEvents::addGimmickButtons));
    }

    private static void addGimmickButtons(PokemonInteractionGUICreationEvent event) {
        Pokemon pokemon = CobblemonClient.INSTANCE.getStorage().getMyParty().getSlots().stream()
                .filter(Objects::nonNull)
                .filter(slot -> slot.getEntity() != null && slot.getEntity().getUUID().equals(event.getPokemonID()))
                .findFirst()
                .orElse(null);

        if (MegaShowdownConfig.debugMode) {
            MegaShowdown.LOGGER.info(
                    "[msd-debug] interact wheel: partyMatch={} outSideMega={} shouldMega={} canMega={} shouldUltra={} canUltra={}",
                    pokemon != null, MegaShowdownConfig.outSideMega, WheelDataClient.shouldMega, WheelDataClient.canMega,
                    WheelDataClient.shouldUltra, WheelDataClient.canUltra
            );
        }

        if (pokemon == null) return;

        // 1.5.2's InteractWheelOption has no "enabled" flag (13.x takes one as its third argument), so a
        // disabled-looking option cannot be rendered. Omit the option entirely instead of showing one that
        // does nothing when clicked — otherwise the mega button appears on every eligible species regardless
        // of whether the player is actually holding a keystone, has a mega stone on the Pokemon, etc.
        if (MegaShowdownConfig.outSideMega && WheelDataClient.shouldMega && WheelDataClient.canMega) {
            InteractWheelOption wheelOption = new InteractWheelOption(
                    new ResourceLocation(MegaShowdown.MOD_ID, "textures/gui/interact/mega_evolve_wheel.png"),
                    "mega_showdown.ui.mega_evolve",
                    () -> new Vector3f(1),
                    () -> {
                        NetworkManager.sendToServer(MegaEvoPacket.PACKET_ID, new MegaEvoPacket(event.getPokemonID()).toBuffer());
                        closeGUI();
                        return Unit.INSTANCE;
                    });
            event.addFillingOption(wheelOption);
        }
        if (MegaShowdownConfig.outSideUltraBurst && WheelDataClient.shouldUltra && WheelDataClient.canUltra) {
            InteractWheelOption wheelOption = new InteractWheelOption(
                    new ResourceLocation(MegaShowdown.MOD_ID, "textures/gui/interact/ultra_burst_wheel.png"),
                    "mega_showdown.ui.ultra_burst",
                    () -> new Vector3f(1),
                    () -> {
                        NetworkManager.sendToServer(UltraBurstPacket.PACKET_ID, new UltraBurstPacket(event.getPokemonID()).toBuffer());
                        closeGUI();
                        return Unit.INSTANCE;
                    });
            event.addFillingOption(wheelOption);
        }
    }

    private static void closeGUI() {
        Minecraft.getInstance().setScreen(null);
    }
}
