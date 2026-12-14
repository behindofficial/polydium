# Polydium

[![Modrinth downloads](https://img.shields.io/modrinth/dt/hbSfT032?style=flat&logo=modrinth&label=Modrinth&color=1bd96a)](https://modrinth.com/mod/hbSfT032)
[![CurseForge downloads](https://img.shields.io/curseforge/dt/1740837?style=flat&logo=curseforge&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/polydium)

Miscellaneous client-side optimization mod built by Polyfrost. On average, adding Polydium alongside the [OneClient modpack](https://modrinth.com/modpack/oneclient-modpack) **improves average FPS by 40%.**

The magic of this mod is how it works with other mods. Polydium works the best alongside Sodium, using its infrastructure to improve performance in mods such as 3D Skin Layers.

## Vulkan backend on 1.21.11-26.1.2
This mod brings Vulkan to 1.21.11-26.1.2 by backporting Mojang's Vulkan implementation to these older versions. Any mod which supports Vulkan on MC 26.2+ supports Polydium's Vulkan backend (including Sodium).

By pairing this alongside Polydium's own Vulkan optimizations, you can expect better FPS than VulkanMod whilst maintaining compatibility with every mod in your mods folder.

## Other notable features
- Batched particle rendering (works ALONGSIDE Particle Core), writing whole particle layers straight into the vertex buffer
- Particle section culling, skipping particles in chunk sections Sodium has already culled
- GUI item baking, redrawing animated items only when their animation actually moves
- Cached block entity lighting, entity cull boxes, and entity shadow lookups
- Faster startup and resource reloads through shader, pipeline, and resource pack caching
- Optimizations for the new Vulkan backend
- F3 debug screen caching, refreshing entries on an interval instead of every frame

## Supported versions

- Minecraft 1.21.1, 1.21.11, and 26.1-26.4 on Fabric (upstream).

## Minecraft 1.20.4 (Fabric) port

This repository is the **1.20.4 Fabric port** of Polydium 1.4.43 (tag `v1.4.43+1.20.4`).

- **Runtime:** Minecraft 1.20.4, Fabric Loader ≥ 0.16.10, **Java 17**, Fabric API,
  Fabric Language Kotlin, [OneConfig](../oneconfig) 1.11.3 (built for 1.20.4).
  Sodium/Iris/Xaero/Skyboxify compat mixins are omitted on 1.20.4 (their sources
  are excluded by the build when unpinned — see [PORTING.md](PORTING.md)); the
  vanilla-side optimizations still apply.
- **Building:** JDK 21+ for Gradle (the mod targets Java 17). Publish the sibling
  ports first, then build:

  ```sh
  cd ../polycompose && ./gradlew ":1.20.4-fabric:publishToMavenLocal" :core:publishToMavenLocal :compose-ui:publishToMavenLocal
  cd ../oneconfig && ./gradlew :modules:config:publishToMavenLocal :modules:config-impl:publishToMavenLocal :modules:hud:publishToMavenLocal :modules:events:publishToMavenLocal :modules:notifications:publishToMavenLocal :modules:ui:publishToMavenLocal :modules:ui-compat:publishToMavenLocal :modules:internal:publishToMavenLocal :modules:utils:publishToMavenLocal :modules:mod-toggles:publishToMavenLocal :minecraft:1.20.4-fabric:publishToMavenLocal
  cd ../polydium && ./gradlew ":1.20.4-fabric:build"
  ```

- Full port notes (including mixin-target risk areas): [PORTING.md](PORTING.md)
