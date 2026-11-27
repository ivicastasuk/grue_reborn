# 1.0.0-rc.2 release audit

## Platform decision

Grue Reborn now targets **Minecraft 1.21.1 only**.

- Minecraft metadata range: `[1.21.1]`
- NeoForge development target: `21.1.249`
- Java: `21`
- ModDevGradle: `2.0.146`

Cross-version support for later 1.21.x releases has been intentionally removed.

## Fixed in rc.2

- Removed the broad Minecraft `[1.21,1.22)` compatibility declaration.
- Removed the broad NeoForge `[21.0,22)` compatibility declaration.
- Updated the development target to NeoForge `21.1.249`.
- Updated ModDevGradle to `2.0.146` to match the current official 1.21.1 MDK baseline.
- Removed reflection-based `kill()` / `kill(ServerLevel)` probing; the mod now calls the native Minecraft 1.21.1 `Entity#kill()` API directly.
- Renderer planning no longer requires per-version adapters. The final custom renderer can target the Minecraft 1.21.1 rendering API directly.

## Stabilization retained from rc.1

- Real Grue runtime body uses `setNoAi(true)` so vanilla Enderman AI cannot interfere with custom hunt behavior.
- Real Grue runtime body is persistent and cannot disappear due to ordinary mob despawn rules.
- Manifestation runtime bodies are persistent for the duration of their controlled lifecycle.
- Orderly server-stop cleanup removes tracked player states, manifestations, and Grue runtime entities.

## Release blockers before 1.0.0

1. Bootstrap a complete official Gradle Wrapper and run a real NeoForge `build` against Minecraft 1.21.1 / NeoForge 21.1.249.
2. Run `runClient` and validate one complete darkness-to-capture cycle.
3. Implement and validate the final custom Grue entity/model/renderer against the 1.21.1 renderer API.
4. Dedicated-server test with 2+ players, including logout during capture, dimension transfer, death/respawn, and server shutdown.
5. Validate every selected vanilla particle and sound under Minecraft 1.21.1.
