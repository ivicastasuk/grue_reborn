# Custom Grue entity phase

Target: Minecraft 1.21.1 / NeoForge 21.1.x

## Goal

Replace the temporary Enderman runtime body with a registered `grue_reborn:grue`
entity while preserving the already-tested darkness, hunt, gaze-freeze,
adaptation, anti-cheese, multiplayer and capture systems.

## Physical contract

- Width: 0.72 blocks
- Height: 2.95 blocks
- Eye height: 2.58 blocks
- Renderer shadow radius: 0.42 blocks
- Tall, narrow humanoid silhouette
- Elongated arms and minimal facial detail
- Eyes remain the only clearly readable feature in darkness

## Migration order

1. Register a custom entity type.
2. Implement a minimal server-side Grue entity with no autonomous vanilla AI.
3. Add attributes and spawn construction.
4. Adapt the existing controllers from `EnderMan` to the custom entity.
5. Verify gameplay parity in a dedicated client/server run.
6. Add the 1.21.1 client model, texture and renderer.
7. Remove the Enderman fallback only after parity tests pass.

The rc.4 runtime intentionally still uses the tested fallback entity. This
prevents renderer/entity registration work from regressing the gameplay build.
