package com.github.yajatkaul.mega_showdown.utils

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.net.messages.client.animation.PlayPoseableAnimationPacket
import com.cobblemon.mod.common.net.messages.client.effect.SpawnSnowstormEntityParticlePacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

class PokemonBehaviourHelper {
    companion object {
        fun playAnimation(pokemon: Entity, animations: Set<String>, expressions: List<String> = emptyList()) {
            // 1.5.2: PlayPoseableAnimationPacket(entityId, animations: Set, expressions: Set)
            val playPoseableAnimationPacket = PlayPoseableAnimationPacket(pokemon.id, animations, expressions.toSet())
            playPoseableAnimationPacket.sendToPlayersAround(
                pokemon.x,
                pokemon.y,
                pokemon.z,
                128.0,
                pokemon.level().dimension()
            )
        }

        fun snowStormPartileSpawner(
            entity: PokemonEntity,
            particleId: ResourceLocation,
            source: List<String>?,
            targetEntity: PokemonEntity?,
            target: List<String>?
        ) {
            // 1.5.2 SpawnSnowstormEntityParticlePacket only supports (effectId, entityId, locator:String).
            // Source->target beam locators (1.6+) are unavailable; emit on the source entity's first locator.
            // TODO(Phase 4): restore source/target beam particles if backported.
            val packet = SpawnSnowstormEntityParticlePacket(
                particleId,
                entity.id,
                source?.firstOrNull() ?: "root"
            )

            packet.sendToPlayersAround(
                entity.x,
                entity.y,
                entity.z,
                64.0,
                entity.level().dimension()
            ) { false }
        }
    }
}