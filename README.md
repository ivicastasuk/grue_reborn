# Grue Reborn 1.1.1

Grue Reborn is an independent clean-room reimagining of the classic darkness-predator concept. Stay in deep darkness too long and the Grue begins to notice you, stalk you, and eventually hunt you.

No source code, models, textures, sounds, or other assets from the original Grue mod are included.

## Supported platforms

| Minecraft | Modloader | Java |
| --- | --- | --- |
| 1.21.1 | NeoForge 21.1.249 through 21.1.x | 21 |
| 1.20.1 | Forge 47.4.28 or later in the 47.x series | 17 |

Use the JAR for your Minecraft version and modloader on both ends of a multiplayer connection. See [BUILDING.md](BUILDING.md) for the two build commands and GitHub Actions artifacts.

## Gameplay

- Threat progression: `DARK -> UNEASY -> WATCHED -> HUNTED -> GRUE`.
- Configurable light thresholds and escalation timings.
- Spatial ambience, manifestations, cinematic center-screen warnings, and configurable death messages.
- Custom `grue_reborn:grue` entity with its own model, renderer, texture, collision box, and shadow effects.
- Gaze-freeze behavior: looking directly at the Grue can stop its approach.
- Stalk and rush movement with tactical repositioning.
- Per-hunt Stalker, Hunter, and Watcher behavior profiles.
- Adaptive reactions to torch use, repeated look-backs, and predictable escape patterns.
- Anti-cheese pressure for sustained light-edge camping, pillaring, and confined refuge tactics without destroying blocks or phasing through walls.
- Multiplayer-aware pressure and optional ally gaze assistance.
- Short capture sequence and custom Grue death messages.

## Difficulty presets

`config/grue-reborn.properties` supports:

- `CASUAL`
- `CLASSIC`
- `HORROR`
- `NIGHTMARE`
- `CUSTOM`

`CLASSIC` is the default.

## Configuration

The mod creates:

```text
config/grue-reborn.properties
```

The generated file groups options into labeled sections. Existing values are preserved when the file is migrated.

By default, Grue activates only in the Overworld when the player's feet are below Y 64. See [configuration](docs/CONFIGURATION.md) for dimension lists and height settings.

## Multiplayer and dedicated servers

Threat state is tracked per player. HUD payload handling is physically separated from common/server networking code so a dedicated server does not load Minecraft client classes.

Creative and Spectator players are ignored by default and can be controlled through configuration where applicable.

## Build

Use JDK 21:

```bash
./gradlew build
```

On Windows, the included helper may be used:

```powershell
.\build-windows.bat
```

The helper copies the distributable mod JAR to `dist/`.

## License

Grue Reborn source code and original project assets are provided under the license in `LICENSE`.
