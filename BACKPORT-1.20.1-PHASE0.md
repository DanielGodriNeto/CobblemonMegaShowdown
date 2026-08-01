# Phase 0 — Cobblemon 1.5.2 API Map (1.20.1 backport)

**Target:** Minecraft 1.20.1, Fabric only, Cobblemon **1.5.2+1.20.1** (last 1.20.1 release; Fabric + Forge, no NeoForge), full feature parity.
**Method:** Decompiled/`javap`'d the Cobblemon 1.5.2 Fabric jar (`MdwFAVRL` / `EVozVxCq`, 6,950 Cobblemon classes) and cross-referenced every `com.cobblemon.*` symbol the mod imports (164 unique) plus all ~40 mixin targets. Note: Minecraft types in the jar are **intermediary** (`class_2540` = `FriendlyByteBuf`, `class_4587` = `PoseStack`, etc.); Cobblemon's own class/method names are intact.

## Verdict: GO ✅

The core gimmick machinery this mod is built on is **fully present** in Cobblemon 1.5.2. This is a *re-fit* (renames, event-split, rendering-signature changes, mixin re-targeting) layered on the mechanical MC 1.21→1.20.1 port — **not** a from-scratch reimplementation of gimmicks. 132 of 164 imported classes exist by exact name; of the 32 that don't, ~9 are Kotlin extension/util functions that live under `*Kt` containers, leaving ~10 genuinely-absent *features* to rework or drop.

### The key discovery
`com.cobblemon.mod.common.battles.ShowdownMoveset$Gimmick` in 1.5.2 already enumerates:
`MEGA_EVOLUTION`, `ULTRA_BURST`, `Z_POWER`, `DYNAMAX`, `TERASTALLIZATION`.
Combined with `BattleGimmickButton(ShowdownMoveset.Gimmick, float, float)`, `DynamaxButton`, `ZPowerButton`, `InBattleGimmickMove`, and `TeraTypes` (18 types + `STELLAR`), every gimmick the mod ships is natively modeled. The mod triggers gimmicks by bundling its own pokémon-showdown scripts and mixing into `ShowdownInterpreter` + the instruction classes — all of which exist in 1.5.2 — so it does not actually need the missing Kotlin event classes.

---

## GREEN — exists and usable (132 imports; minor signature diffs only)

Core gimmick / battle infra confirmed by `javap`:

| Symbol | Note |
|---|---|
| `ShowdownMoveset` + `$Gimmick` enum | All 5 gimmicks present |
| `InBattleGimmickMove` | `move`, `getTarget()`, `getDisabled()`, `saveToBuffer(FriendlyByteBuf)` |
| `BattleGimmickButton`, `DynamaxButton`, `ZPowerButton` | UI infra present; **render sig uses `PoseStack` (class_4587)** — see YELLOW |
| `TeraType`, `TeraTypes` | Full 18 types + `STELLAR` |
| `ShowdownInterpreter` | Present; internal structure differs (`splitInstructionParser` map) — mixin must re-target |
| `AbilityInstruction`, `BagItemInstruction`, `EndInstruction`, `EndItemInstruction`, `StartInstruction`, `MoveInstruction`, `IgnoredInstruction` | All present |
| `GraalShowdownUnbundler` | `attemptUnbundle()` — exact signature the mixin targets |
| `BattleRegistry`, `ShowdownActionRequest`, `PokemonBattle`, `BattleActor`/`EntityBackedBattleActor`, `ActiveBattlePokemon`, `BattlePokemon`, `BagItem`, `BagItemActionResponse` | Present |

Plus the general Cobblemon surface the mod uses: `Pokemon`, `Species`, `FormData`, `PokemonSpecies`, `PokemonProperties`, species features (`Flag/Int/StringSpeciesFeature`, `GlobalSpeciesFeatures`), storage (`PlayerPartyStore`, `PCStore`, `PokemonStore`), events (`CobblemonEvents`, `HeldItemEvent`, `PokemonCapturedEvent`, `ThrownPokeballHitEvent`, `LootDroppedEvent`, `BattleFaintedEvent`), `CobblemonDataProvider`, `JsonDataRegistry`, `ShowdownIdentifiable`, `PokemonEntity`, `CobblemonHeldItemManager`, `CobblemonItems`, `CobblemonSounds`, moves API, status API.

---

## YELLOW — renamed / restructured (mechanical adaptation)

| Mod uses (1.7.3) | 1.5.2 equivalent | Impact |
|---|---|---|
| `client.render...blockbench.PosableModel` | `PoseableEntityModel` | `PokemonRendererMixin`, `PokemonClientDelegateMixin`, `LivingEntityRendererMixin` |
| `PosableState` / `FloatingState` | `PoseableEntityState` | same renderers |
| `bedrock.animation.BedrockActiveAnimation` | `BedrockStatefulAnimation` / `BedrockStatelessAnimation` | animation code |
| `api.events.battles.BattleStartedEvent` | split into `BattleStartedPreEvent` / `BattleStartedPostEvent` | event subscriptions |
| `api.events.pokemon.PokemonSentEvent` | split into `PokemonSentPreEvent` / `PokemonSentPostEvent` | event subscriptions |
| `net...PlayPosableAnimationPacket` | (posable rename) — verify packet name | animation packet |
| Battle-UI rendering: `GuiGraphics` | 1.5.2 uses `PoseStack` (class_4587) | **all** battle-UI mixins (`BattleOverlay`, `BattleMoveSelection`, `BattleGimmickButtonCompanion`, `MoveTile`, `Summary`, `PCGUI`, `MoveSlotWidget`) — overlaps with the MC 1.20.1 render port anyway |
| Kotlin ext funcs: `party`, `isHeld`, `isInBattle`, `resolve`, `blitk`, `red`, `battleLang`, `cobblemonResource`, `asExpressionLike` | live in `*Kt` containers (`PlayerExtensionsKt`, `EntityExtensionsKt`, `ResourceLocationExtensionsKt`, `MoLangExtensionsKt`, etc.) | confirm import paths per call site |
| `com.cobblemon.mod.relocations...polyglot.Value` | relocation path differs (not under `relocations/graalvm/`) | 1 call site — confirm actual path |

---

## RED — genuinely absent (rework, or drop the feature)

| Missing symbol | Reason | Recommended action |
|---|---|---|
| `MegaEvolutionEvent`, `TerastallizationEvent`, `ZMoveUsedEvent`, `FormeChangeEvent` | Kotlin event wrappers added in 1.6/1.7 | **Mitigated** — gimmicks are natively modeled; rewrite these subscriptions to read the interpreter/instruction stream the mod already mixes into |
| `RidePokemonEvent` | Pokémon riding added in 1.6 | Drop/stub riding-related hooks |
| `AspectPropertyType`, `UnaspectPropertyType` | aspect-property syntax added 1.6 | Use 1.5.2's aspect/`FlagSpeciesFeature` mechanism instead |
| `HealingSource` | added 1.6 | Rework healing-item source parameter to 1.5.2 signatures |
| `PokedexEntryProgress`, `PokedexGUIConstants` | Pokédex reworked in 1.6 | Re-fit to 1.5.2 Pokédex API, or drop pokedex-progress logic |
| `GeneralPlayerData`, `storage.player.*` | player-data API changed in 1.6 | Re-fit to 1.5.2 player-data storage |
| `BattleTargetSelection` subscreen | double-battle target selection absent | `BattleTargetSelectionMixin` has no target — double-battle gimmick targeting may not work; single-battle unaffected |
| `ShiftActionResponse` | triple/rotation battle shift | minor; likely unused in practice |
| `NPCEntity` | NPC system added in 1.6 | Drop NPC interaction paths |
| `PokemonHealedEvent` | renamed/removed | find 1.5.2 heal hook or drop |

---

## Mixin re-fit checklist (≈40 mixins)

All target classes exist except `BattleTargetSelection` (RED). Each needs signature verification against 1.5.2 + the MC 1.20.1 render API. Highest-risk (deepest Cobblemon coupling):
`ShowdownInterpreterMixin` (internal parser structure differs), the 5 instruction mixins, `BattleRegistryMixin`, `ShowdownActionRequestMixin`, `GraalShowdownUnbundlerMixin`, and the client render mixins (Posable→Poseable rename). Accessors (`ElementsAccessor`, `MovesAccessor`, `TeraTypesAccessor`) need field-name verification against 1.5.2.

## Next step (Phase 3.1 — recommended go/no-go spike)
Wire the toolchain (Phase 1) to Cobblemon 1.5.2 Fabric and re-fit **Mega Evolution only** end-to-end: `GraalShowdownUnbundlerMixin` → `ShowdownInterpreterMixin` → `BattleGimmickButton`/`InBattleGimmickMove` → trigger a mega in an actual battle. If that fires, the remaining gimmicks are the same pattern and the full parity backport is confirmed low-risk.
