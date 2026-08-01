# Plan of Action — Backport to Minecraft 1.20.1

**Scope:** Full feature parity · Fabric only · Minecraft 1.20.1 · Cobblemon 1.5.2 · Java 17
**Branch:** `backport/1.20.1`
**Companion docs:** [`BACKPORT-1.20.1-PHASE0.md`](BACKPORT-1.20.1-PHASE0.md) (API map / go-no-go)

Phase 0 concluded **GO**: Cobblemon 1.5.2 natively models all five gimmicks (`ShowdownMoveset.Gimmick`), so this is a re-fit, not a reimplementation. This document is the running plan and the risk register.

---

## Dependency set (all verified available for 1.20.1 Fabric)

| Dependency | 1.21.1 (current) | 1.20.1 (target) |
|---|---|---|
| Minecraft | 1.21.1 | **1.20.1** |
| Java | 21 | **17** |
| Cobblemon | `1.7.3+1.21.1` | **`1.5.2+1.20.1`** (fabric + mod, on cobblemon maven) |
| Architectury API | `13.0.8` | **`9.2.14+fabric`** |
| Fabric API | `0.116.7+1.21.1` | **`~0.92.x+1.20.1`** (pick latest 1.20.1) |
| Fabric Loader | `0.17.3` | **`~0.16.x`** |
| fabric-language-kotlin | `1.13.7+kotlin.2.2.21` | **`1.13.13+kotlin.2.4.10`** |
| Accessories (io.wispforest) | `1.1.0-beta.52+1.21.1` | **`1.0.0-beta.47+1.20.1`** |
| owo-lib | (transitive) | **`0.11.2+1.20`** |
| Jade | `15.10.5+fabric` | **`11.13.3+fabric`** |
| NeoForge | `21.1.214` | **removed** (Fabric-only backport) |

---

## Phased plan

### Phase 1 — Toolchain ✅ COMPLETE
- [x] Create branch `backport/1.20.1`
- [x] `settings.gradle`: `neoforge` module excluded
- [x] Root `build.gradle`: Java 21→17; NeoForge publish blocks removed; publish MC version → `1.20.1`
- [x] `gradle.properties`: all version pins; `minecraft_version=1.20.1`
- [x] `fabric.mod.json`: `depends` updated to 1.20.1 / Java 17 / Cobblemon 1.5.2 / Accessories beta.47
- [x] `neoforge/` excluded from build graph (dir left on disk, not compiled)
- **Gate PASSED:** `./gradlew :fabric:dependencies` → BUILD SUCCESSFUL; Cobblemon `1.5.2+1.20.1` + all deps resolve and remap.
- **Fix applied (R4):** FLK `1.13.13+kotlin.2.4.10` wrote Kotlin metadata 2.4.0, which Architectury Loom 1.11's remapper cannot handle (max 2.3.0) → "Failed to remap accessories-fabric". Downgraded to `1.13.7+kotlin.2.2.21` (metadata 2.2.0). **Lesson:** on 1.20.1 keep the FLK/Kotlin bundle ≤ 2.3 to stay within Loom's remapper ceiling.

### Phase 2 — Mechanical MC 1.21→1.20.1 API port (gimmicks temporarily stubbed)
- **Data components → NBT** (~14 files + all `item/custom/**`). No `DataComponentType` registry in 1.20.1. Delete `components/MegaShowdownDataComponents.java`; re-express state via `CompoundTag` on `ItemStack.getOrCreateTag()`. Introduce a `compat/ItemData` helper so the ~200 call sites change shape once.
- **Networking**: `CustomPacketPayload`/`StreamCodec`/`RegistryFriendlyByteBuf` → `FriendlyByteBuf` + Fabric `ServerPlayNetworking`/`ClientPlayNetworking` (~10 files).
- **Registries**: keep Architectury `DeferredRegister`; drop the component registry; verify `BuiltInRegistries`, creative tab, block-entity, `ResourceLocation.CODEC` names.
- **Rendering / ItemStack**: 1.20.1 uses `PoseStack` not `GuiGraphics`; fix `LivingEntityRenderer`, `ItemInHandRenderer`, BER signatures.
- **Datagen**: NeoForge `neoforge/datagen/**` providers are gone; port needed ones to Fabric datagen or hand-author JSON.
- **Gate:** core compiles; mod loads on 1.20.1 + Cobblemon 1.5.2 client with gimmicks disabled; items/blocks exist, no crash.

#### Phase 2 error surface (`:common:compileJava`, after Kotlin + Java-17-lang fixes)
Peeled in layers (each shallow layer hid the next): **Kotlin (8 files) → Java-21 language features (6: record deconstruction + `case null,default`) → real API surface**. Real surface = ~200 lines / ~100 unique. Most "cannot find symbol" (122) are **downstream** of the missing-package imports and will cascade-resolve once imports are fixed. Buckets:
| Bucket | Signal | Task |
|---|---|---|
| Data components → NBT | `net.minecraft.core.component`/`world.item.component` (18) | #2 |
| Networking (StreamCodec/CustomPacketPayload) | `net.minecraft.network.codec` (20) + `protocol.common(.custom)` (4) | #3 |
| RED gimmick events | `api.events.battles.instruction` (8: Mega/Tera/ZMove/FormeChange) | #5 → Phase 3 |
| RED misc | NPCEntity (4), pokedex (2), healing (2), RidePokemonEvent (2) | #5 |
| Event renames | BattleStartedEvent (4), PokemonSentEvent (2) → Pre/Post | #5 |
| MixinExtras dep | `com.llamalad7.mixinextras.*` wrapoperation/sugar/v0 (8) | #6 |
| Mixin no-targets | 2 mixins target classes absent/renamed in 1.5.2 | Phase 3 |
| Fabric util moved | `net.fabricmc.fabric.api.util` (2) | #3/#4 |

### Phase 3 — Re-fit gimmicks onto Cobblemon 1.5.2 (per-gimmick milestones)
1. **Mega Evolution** — reference impl / go-no-go spike: `GraalShowdownUnbundlerMixin` → `ShowdownInterpreterMixin` → `BattleGimmickButton`/`InBattleGimmickMove` → fire a mega in a real battle.
2. **Z-Moves** (`ZPowerButton` exists) · 3. **Dynamax/Gmax** (`DynamaxButton` exists) · 4. **Terastallization** (`TeraTypes` exists) · 5. **Fusions / form changes** (item-data driven).
- For each: re-map mixin `@Inject`/`@Redirect` targets to 1.5.2 signatures; rewrite the four missing gimmick-*event* subscriptions (`MegaEvolutionEvent`, `TerastallizationEvent`, `ZMoveUsedEvent`, `FormeChangeEvent`) to read the interpreter/instruction stream instead.

### Phase 4 — Data, config, polish
- Regenerate datagen for 1.20.1 (loot/models/tags/recipes/biome modifiers).
- Reconcile `mega_showdown.accesswidener` against 1.20.1 + Cobblemon 1.5.2 (widened members may have moved).
- Rework RED-bucket APIs: aspect properties, `HealingSource`, Pokédex progress, `GeneralPlayerData`; drop riding + NPC hooks.

### Phase 5 — Test matrix
Client+server; each gimmick fired in an actual battle; item state persists across save/load (validates NBT rewrite); PC/party mixins; **multiplayer** (1.5.2 had server-only storage bugs — regression-test there).

---

## Risk register / future considerations

| # | Risk | Likelihood | Mitigation |
|---|---|---|---|
| R1 | **`ShowdownInterpreterMixin` re-target** — 1.5.2's internal `splitInstructionParser` structure differs from 1.7.3; injection points may not line up | High | Decompile the exact 1.5.2 method bodies before writing injects; this is the single most fragile mixin |
| R2 | **Data-component → NBT rewrite touches ~200 call sites** — easy to introduce silent state-loss bugs (item data not persisting) | High | Central `compat/ItemData` helper + a save/load round-trip test per custom item early |
| R3 | **Missing gimmick events** force reading raw interpreter messages — message format may differ between bundled showdown (mod) and 1.5.2's expectations | Medium | Validated per-gimmick in Phase 3; Mega spike de-risks the pattern |
| R4 | **Kotlin version skew** — FLK bundles kotlin 2.4.10, project compiles with kotlin plugin 2.2.x; Cobblemon 1.5.2 built against older kotlin | Medium | Runtime kotlin is backward-compatible; align kotlin plugin down or FLK build if metadata clashes appear |
| R5 | **Battle-UI mixins** (`GuiGraphics`→`PoseStack`) — every render inject signature changes; refmap must resolve against 1.5.2 + 1.20.1 | Medium | Overlaps with the mandatory MC render port; do UI mixins in one pass |
| R6 | **RED features with no 1.5.2 equivalent** — riding, NPC, aspect properties, HealingSource, Pokédex progress, double-battle target selection | Medium | Drop riding/NPC; re-fit the rest to 1.5.2 shapes; document any user-facing feature removed |
| R7 | **Graal/showdown bundling differences** — mod ships modified pokémon-showdown; `attemptUnbundle()` present but bundle layout/version may differ from what 1.5.2 expects | Medium | Verify unbundle path in Mega spike; the mod's `CobblemonDataProviderMixin` injection of showdown data must match 1.5.2's data-load lifecycle |
| R8 | **Accessories API drift** — beta.48 (1.20.1) predates beta.52 (1.21.1); accessory slot/registration API may differ | Low-Med | Isolate accessory usage behind an interface; verify slot registration on first client boot |
| R9 | **owo-lib API version** (`0.11.x` vs current) — any owo UI/config usage may have changed | Low | Audit owo call sites during Phase 2 compile |
| R10 | **Loom/Architectury plugin vs 1.20.1** — loom `1.11-SNAPSHOT` targeting 1.20.1 | Low | Downgrade loom/architectury-plugin if resolution fails |
| R11 | **Lost NeoForge parity** — this backport is Fabric-only by decision; NeoForge users on 1.20.1 unsupported | Accepted | Documented scope decision; 1.20.1 Cobblemon is Forge, not NeoForge, so NeoForge was never an option |
| R12 | **`graalvm.polyglot.Value` relocation path differs** in 1.5.2 | Low | Single call site; confirm actual relocated package and fix import |

## Definition of done
All five gimmicks fire in real 1.20.1 battles; item state persists across save/load; single- and multiplayer stable; RED-feature removals documented; Fabric jar builds and launches on Cobblemon 1.5.2.
