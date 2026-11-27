# Grue Reborn difficulty and multiplayer balance

## Presets

`difficulty_preset` accepts `CASUAL`, `CLASSIC`, `HORROR`, `NIGHTMARE`, or `CUSTOM`.

Preset multipliers are applied at runtime to the existing configured base values. This keeps a single hunt engine and makes `CUSTOM` a neutral 1.0x preset for server owners who want direct control over every raw setting.

| Preset | Phase delay | Hunt speed | Reposition interval | Cue/ambience interval | Capture delay | Anti-cheese pressure |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Casual | 1.35x | 0.78x | 1.30x | 1.25x | 1.20x | 0.90x |
| Classic | 1.00x | 1.00x | 1.00x | 1.00x | 1.00x | 1.00x |
| Horror | 0.82x | 1.14x | 0.82x | 0.82x | 0.90x | 1.08x |
| Nightmare | 0.68x | 1.32x | 0.65x | 0.68x | 0.78x | 1.18x |
| Custom | 1.00x | 1.00x | 1.00x | 1.00x | 1.00x | 1.00x |

## Multiplayer pressure

Multiplayer remains per-player: each darkness state and hunt belongs to the player who triggered it. Nearby living non-spectator players can influence an active hunt through bounded group-pressure scaling.

Defaults:

```properties
difficulty_preset=CLASSIC
multiplayer_scaling_enabled=true
multiplayer_pressure_radius=24.0
multiplayer_speed_per_extra_player=0.05
multiplayer_max_speed_multiplier=1.20
multiplayer_reposition_reduction_per_extra_player=0.06
multiplayer_min_reposition_multiplier=0.72
multiplayer_allies_can_freeze_grue=true
```

With defaults, every nearby ally adds 5% hunt speed until the 1.20x cap and reduces the reposition interval by 6% until the 0.72x floor. This prevents large groups from trivializing the predator without making group play scale without limit.

Nearby allies may freeze the target player's Grue by directly looking at it when `multiplayer_allies_can_freeze_grue=true`. Nightmare always disables ally gaze-freeze; the hunted player must manage their own line of sight.
