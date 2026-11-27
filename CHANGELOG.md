# Changelog

## 1.1.1

- Write dimension lists as multiline bracketed lists and automatically migrate existing comma-separated entries.

## 1.1.0

- Reorganized the generated configuration into labeled sections. Existing settings are carried over automatically.
- Added comma-separated dimension whitelist and blacklist settings. The whitelist defaults to the Overworld and the blacklist takes priority.
- Added an exclusive activation height, defaulting to Y 64. Crossing the height limit or entering a blocked dimension ends the hunt and resets the darkness timer.

## 1.0.0

First stable public release for Minecraft 1.21.1 / NeoForge 21.1.x.

- Prevented runtime Grue and apparition entities from being persisted in world saves, avoiding orphaned threat entities after an abnormal shutdown.
- Finalized dedicated-server-safe HUD networking with no direct Minecraft client dependency from common/server code.
- Kept immediate HUD cleanup when reaching safe light, dying, or becoming ineligible for the threat system.
- Restricted NeoForge metadata to `21.1.249 <= version < 21.2` and Minecraft to exactly `1.21.1`.
- Finalized the custom `grue_reborn:grue` entity, renderer, model, texture, shadow effects, apparition state, and runtime lifecycle.
- Finalized self-documenting configuration, configurable random death messages, cinematic phase overlays, difficulty presets, multiplayer scaling, adaptive hunt behavior, anti-cheese behavior, capture sequences, behavior profiles, manifestations, ambience, and darkness threat progression.

## 1.0.0-rc.7.2

- Corrected NeoForge 1.21.1 clientbound payload registration to use the actual three-argument `PayloadRegistrar.playToClient` API.
- Changed the overlay payload codec to `RegistryFriendlyByteBuf`, matching NeoForge 21.1.x requirements.
- Removed the unavailable `RegisterClientPayloadHandlersEvent` integration.
- Kept dedicated-server safety by resolving the client overlay handler only when a clientbound payload is handled on the physical client.

## 1.0.0-rc.7.1

- Fixed Gradle metadata generation by including `neo_version_range` in the template expansion map.
- No gameplay changes from rc.7.

## 1.0.0-rc.7

Release-stabilization candidate.

- Physically separated client-only overlay handling from common/server networking.
- Added immediate overlay cleanup when a player becomes ineligible for a Grue threat, including death or gamemode changes.
- Restricted NeoForge metadata to `21.1.249 <= version < 21.2`, matching the Minecraft 1.21.1-only target.
- Rewrote README to reflect the current custom Grue entity rather than obsolete Enderman-backed prototypes.
- Preserved the rc.6.3 safe-light overlay lifecycle fix.

## 1.0.0-rc.6.3

- Cleared the active HUD overlay immediately on reaching safe light.
- Prevented descending threat phases during darkness decay from generating new warning messages.

## 1.0.0-rc.6.2

- Routed ambient threat text through the cinematic HUD when the overlay is enabled.
- Preserved action-bar messages as the fallback when the overlay is disabled.

## 1.0.0-rc.6.1

- Corrected Minecraft 1.21.1 overlay networking registration after the initial rc.6 implementation.

## 1.0.0-rc.6

- Added configurable cinematic phase HUD messages with fade, scale, backing panel, and phase-weighted shake.

## 1.0.0-rc.5.3

- Added configurable random custom Grue death messages and a dedicated Grue damage type.

## 1.0.0-rc.5.2

- Added self-documenting configuration output with value-preserving migration.
- Corrected the rendered eye-effect position.

## 1.0.0-rc.5.1

- Corrected NeoForge 1.21.1 entity-type DeferredRegister usage.

## 1.0.0-rc.5

- Replaced the temporary Enderman runtime body with the custom `grue_reborn:grue` entity.
- Added the custom model, renderer, texture, dimensions, attributes, and apparition state.

## 1.0.0-rc.3

- Fixed sub-block hunt movement so stalk/rush motion no longer snaps back to the current block center.
- Corrected `ServerLevel` handling for Minecraft 1.21.1.

## 0.10.0 and earlier

- Added difficulty presets, multiplayer scaling, adaptive hunt behavior, anti-cheese behavior, capture sequences, behavior profiles, manifestations, ambience, and the darkness threat state machine.
