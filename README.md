# Marvel: Doomsday — 0.1.0 (development starter)

Unofficial fan-made Minecraft mod project. Not affiliated with or endorsed by Marvel, Disney, or Mojang.

## Target environment

- Minecraft Java Edition: **1.21.11**
- Mod loader: **NeoForge 21.11.48**
- Java: **21**
- Build system: **Gradle 9.2.1 + NeoGradle 7.1.39**
- Mod ID: `avengers_doomsday`

## What this first build contains

- A minimal NeoForge mod entry point.
- Mod metadata and version configuration.
- GitHub Actions workflow that builds the mod and uploads the JAR as an artifact.

This is a **technical starter**, not yet a playable superhero release. No character models, textures, custom NPCs, powers, or combat AI have been added yet. Those will be developed and tested in later versions.

## Build locally

1. Install a 64-bit Java 21 JDK.
2. Install Gradle 9.2.1.
3. Open this folder in IntelliJ IDEA as a Gradle project, or run `gradle build` in this folder.
4. The built mod JAR will appear in `build/libs/`.

To launch a development client, run `gradle runClient`.

## Build on GitHub

Push this project to the `springcell3105/Marvel-Doomsday` repository. The workflow in `.github/workflows/build.yml` runs automatically. When it succeeds, open **Actions → latest Build mod run → Artifacts** and download `avengers-doomsday-0.1.0`.

## Planned development order

1. Verify the mod loads in Minecraft.
2. Add a first test enemy and hero NPC.
3. Implement team relationships and friendly-fire prevention.
4. Add keyboard-triggered abilities.
5. Expand the roster, models, animations, and AI.

## Copyright note

Marvel characters and related names are the property of their respective rights holders. This is an unofficial fan project. Use original or properly licensed assets; do not include ripped game/movie assets or imply official affiliation.
