# Configuration

Starting with 1.0.0-rc.5.2, `config/grue-reborn.properties` is self-documenting.

Every setting is written in a stable logical order with a short explanation directly above it. Existing legacy configuration files are upgraded once while preserving the values already chosen by the server owner.

Time values are Minecraft ticks unless a setting explicitly says otherwise. 20 ticks = 1 second.

## Dimensions and activation height

```properties
dimension_whitelist=[
    minecraft:overworld
]
dimension_blacklist=[]
activation_max_y=64
```

Write one dimension ID per line. For example, add a comma after `minecraft:overworld` and add `minecraft:the_nether` on the next line to also allow the Nether. Existing comma-separated values are still accepted and are migrated when the config layout is updated.

An empty whitelist (`[]`) allows all dimensions, and the blacklist takes priority when an ID appears on both lists. A nonempty whitelist only allows the valid IDs it contains.

The threshold is exclusive and is measured at the player's feet. With the defaults, Y 63.9 is eligible and Y 64 is outside the activation area. The same threshold applies in every permitted dimension and can be set to a negative value.

Leaving the activation area removes any tracked Grue or apparition, clears its warning and resets the player's darkness timer. Configuration changes take effect on restart.

## Phase HUD overlay

The cinematic phase overlay is built into Grue Reborn and does not require another client mod.

The master phase-warning switch is `show_phase_warnings`. When `phase_overlay_enabled=true`, both phase-change warnings and intermittent ambient text cues use the center-screen overlay. When it is false, Grue Reborn uses vanilla action-bar text for those warnings.

Each phase accepts a pipe-separated random message list:

```properties
overlay_uneasy_messages=THE DARKNESS IS LISTENING.|SOMETHING STIRS IN THE DARK.
overlay_watched_messages=YOU ARE NOT ALONE.|SOMETHING IS WATCHING YOU.
overlay_hunted_messages=DON'T TURN AROUND.|IT IS GETTING CLOSER.
overlay_grue_messages=IT FOUND YOU.|RUN TO THE LIGHT.
```

Visual controls:

```properties
overlay_duration_ticks=60
overlay_fade_in_ticks=10
overlay_fade_out_ticks=16
overlay_scale=1.30
overlay_shake_strength=1.50
overlay_vertical_offset=-18
overlay_text_color=E8E8E8
overlay_panel_alpha=52
```

`overlay_text_color` is a six-digit RGB hexadecimal value without `#`. Shake is intentionally phase-weighted: UNEASY is subtle, WATCHED is more noticeable, HUNTED is strong, and GRUE uses the configured maximum intensity.
