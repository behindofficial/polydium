# Polydium 1.20.4 Fabric port

This copy of Polydium (upstream 1.4.43) adds Minecraft **1.20.4 on Fabric** as a new
Stonecutter node at `versions/1.20.4-fabric`, next to the existing 1.21.1 / 1.21.11 /
26.x nodes. Build order: `../polycompose`, then `../oneconfig`, then
`../evergreenhud`, then this (see `../README.md`).

The port was written source-only: **nothing was built** (no Gradle run). Polydium is a
large performance mod (~950 Java files, most of them version-gated mixins), so this
port focuses on build wiring and the systematic breaks; see "Known risk areas".

## What changed for 1.20.4

### Build / version wiring

- `settings.gradle.kts`: registered `"1.20.4"` in the Stonecutter versions list.
- `stonecutter.properties.toml`: new `["1.20.4"]` section — Loader **0.16.10** (last
  Java-17 line), Fabric API **0.97.0+1.20.4**, `deps.oneconfig = "1.11.3"` (sibling
  `../oneconfig` build via Maven Local).
  **Sodium / Iris / Xaero / Skyboxify pins are deliberately omitted.** Their compat
  mixin sources and shared perf classes are excluded by the existing build logic when
  the property is absent (`stonecutter.constants` `sodium`/`iris`/..., plus the
  `if (!sodium)`/`if (!iris)` source-set exclusions), so the mod builds and runs
  without them on 1.20.4. Re-adding them later means pinning era versions
  (Sodium `mc1.20.4-0.5.x-fabric`, Iris `1.7.x+1.20.4-fabric`) and branching the
  compat code where their APIs moved.
- `build.gradle.kts`: Java target **21** for this node (retargeted during the
  first CI builds: OneConfig's `design-ui` 0.1.0 is Java 21 bytecode);
  `fabric.mod.json` now expands `java_version` instead of hardcoding `>=21`.
- The Vulkan backport remains excluded for `<1.21.11` by the existing build logic.

### Source

- `MixinEntityCullPartialTick`: added a `<1.21.1` variant using the `float`
  partial tick from `LevelRenderer.renderLevel` (no `DeltaTracker` on 1.20.4).
- `mixins.polydium.json`: 42 entries whose classes are gated `>=1.21.1` in source
  (so they compile empty on 1.20.4) were listed ungated. Each now has a
  `//? if >= 1.21.1` gate above it, matching the file's existing style. Without
  this, startup would fail on missing `@Mixin` classes.

Everything else already falls through `<1.21.x` branches shared with 1.21.1
(`GuiGraphics` immediate rendering, `schedule`→`tell`, `DebugScreenOverlay`,
`PotionUtils`-free item code — no DataComponents usage in shared code).

### Verification done without building

- A Stonecutter-condition simulator was run over all 556 mixin registrations:
  for 1.20.4 the processed `mixins.polydium.json` contains no entry whose class
  compiles empty, and processed output for 1.21.1/26.4 is identical to upstream.
- Swept shared sources for `DeltaTracker`, DataComponents, `RenderPipelines`,
  `GuiRenderState`, `extractRenderState`, `addVertexWith2DPose`, `nextStratum`,
  `usesBlockLight`, `schedule(`, `getFrameTimeNs` — all remaining hits are behind
  version gates inactive on 1.20.4, except the `MixinEntityCullPartialTick` case
  fixed above (verified by simulating that file for all versions).

## Known risk areas (check at first build/run)

- **Mixin targets:** dozens of `<1.21.11` mixin branches were written against
  1.21.1. Most target stable 1.20.4 methods, but a few may miss on 1.20.4
  (shadow fields, exact descriptors). `defaultRequire: 1` means a missed target
  fails startup loudly — find them in the log and add `require = 0` or a
  `<1.21.1` branch where appropriate.
- **Sodium/Iris absence:** perf features tied to Sodium (occlusion culling,
  chunk renderer hooks) and Iris (shader hooks) are compiled out. The mod still
  applies its vanilla-side optimizations.
- **FLK range:** `fabric.mod.json` requires `fabric-language-kotlin >=1.13.13`
  (bundled Kotlin 2.4.10, matching the compile toolchain). Confirm that FLK build
  declares 1.20.4 support at launch.
- **Loom:** if Loom 1.19-SNAPSHOT refuses 1.20.4, pin an older Loom via
  `loomx.loom_version` in `stonecutter.properties.toml`.

## First-build checklist

1. Publish `../polycompose`, `../oneconfig` (and `../evergreenhud` if wanted) to
   Maven Local.
2. `./gradlew ":1.20.4-fabric:build"` (JDK 25 for the Gradle daemon in CI; node
   targets Java 21 via the Adoptium toolchain).

First-build fixes: `MeshData` → `BufferBuilder.RenderedBuffer` (nested
`SortState`/`DrawState` stay on `BufferBuilder`) for `<1.21.1`; perf mixins
needing `ByteBufferBuilder`/`SectionCompiler` (1.21.1+), `SyncedDataHolder`
(1.21.4+), per-model pose resets (<1.21.1 has neither reset API) and Fabric's
`itemgroup` client API gated out on 1.20.4 (source + mixins json); Sodium
gpuprofile mixins added to the no-Sodium exclusion list; 1.20.4
`ParticleRenderType` (`begin(BufferBuilder, …)` + `end(Tesselator)`) branched in
`OpaqueParticles`.
3. Confirm Loader `0.16.10` / Fabric API `0.97.0+1.20.4` resolve.
4. Launch once and read the mixin log for failed targets; fix or `require = 0`
   them per "Known risk areas".
