# Nexus Performance 1.8.0

Fabric client mod for Minecraft 1.21.11 (Java 21).

## What this version really optimizes

This version applies actual vanilla client settings that reduce work:
- Render distance: fewer chunks need to be rendered.
- Simulation distance: fewer chunks/entities need active simulation.
- Particle setting: reduces particle rendering.
- Clouds and entity shadows: disables selected visual passes.
- Entity distance scaling: reduces the distance at which entities are rendered.
- Biome blend and mipmap settings: trades visual quality for potentially lower graphics cost.
- Optional adaptive render distance: steps render distance down after sustained low FPS and cautiously restores it after sustained headroom.

## Important limitations

This is **not** a custom chunk renderer, GPU driver optimizer, or Sodium replacement.
It does not implement new occlusion culling, chunk meshing, draw-call batching, or GPU memory management.
The FPS limit only caps frame production; it does not create extra performance.
Actual gains depend on the device, world, shaders, resource packs, and whether the bottleneck is CPU or GPU.

For deeper renderer-level gains, use a compatible renderer optimization mod such as Sodium where the target platform supports it. Avoid claiming a fixed FPS uplift without repeatable benchmark results.

## Build

Run `./gradlew build` (or `gradlew.bat build`) with Java 21.
