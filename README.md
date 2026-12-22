# VNITPA

Showcase-grade TPA and 3D Display teleport VFX plugin for Paper and Purpur servers.

## Requirements

- Paper or Purpur `1.20.4` - `1.21.x`
- Java `21`
- Zero mandatory runtime dependencies

## Features

- Safe core TPA with configurable expiry, cooldown, warmup (default 3s / 60 ticks), XYZ move cancellation (ignores yaw/pitch), damage cancellation, and async chunk preloading via `getChunkAtAsync`.
- Low-GC 3D VFX engine built on `BlockDisplay`/`ItemDisplay`, 360-step trig LUT, analytical easing curves, Rodrigues tilt rotation, smooth 2-tick interpolation, and `PersistentDataContainer` (`vnitpa:vfx`) crash-safe sweeping.
- 3-act choreography: Charge-up (0-70%), Implosion/Tension (70-100%), and Arrival Shockwave (`FLASH` + terrain-snapped expanding rings), plus dedicated Departure Ghost and 6-tick Cancel Fizzle.
- 3-layer spatial audio dispatched via cross-version string sound keys (`CompatRegistry` handles 1.20.4 <-> 1.21.x particle renames and `FLASH` data changes).
- Per-viewer distance culling (default 32 blocks), `/vnitpa vfx` opt-out toggle, global session cap, and dynamic LOD scaling by active sessions and MSPT.
- Clean English (`en`) and Vietnamese (`vi`) `&#RRGGBB` localization with ActionBar/Title warmup indicators.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/tpa <player>` | Request to teleport to a player | `vnitpa.use` |
| `/tpahere <player>` | Request a player to teleport to you | `vnitpa.use` |
| `/tpaccept [player]` | Accept a pending teleport request | `vnitpa.use` |
| `/tpdeny [player]` | Deny a pending teleport request | `vnitpa.use` |
| `/tpcancel` | Cancel your outgoing request or active warmup | `vnitpa.use` |
| `/tptoggle` | Toggle incoming teleport requests | `vnitpa.use` |
| `/vnitpa gui` (`/tpavfx`) | Open the minimalist 27-slot VFX selector GUI | `vnitpa.use` |
| `/vnitpa preview [preset]` | Preview the full 3-act sequence at your location | `vnitpa.preview` |
| `/vnitpa vfx` | Toggle personal visibility of teleport VFX | `vnitpa.use` |
| `/vnitpa reload` | Reload config and language files | `vnitpa.admin` |
| `/vnitpa status` | Inspect active VFX sessions, displays, LOD, and MSPT | `vnitpa.admin` |
| `/vnitpa style <player> <preset>` | Set a player's selected VFX preset | `vnitpa.admin` |

## Presets

| Preset | Theme | Permission |
| --- | --- | --- |
| `RIFT` | Dimensional Tear (crying obsidian/amethyst shards, violet-to-black vortex) | `vnitpa.style.rift` (default: `true`) |
| `SIGIL` | Arcane Rune Circle (dual counter-rotating rings, gold/amethyst star bars) | `vnitpa.style.sigil` |
| `SOLAR` | Astral Beam (vertical amber/gold display core, heatwave halo, corona ring) | `vnitpa.style.solar` |
| `FROST` | Cryo Domain (packed/blue ice crystal spikes, ice debris shatter, double helix) | `vnitpa.style.frost` |
| `PHANTOM` | Wraith Slipstream (soul-fire ribbon, dark-glass vanes, ink shroud) | `vnitpa.style.phantom` |
| `CHRONO` | Clockwork Shift (stepped ease-out golden/copper astrolabe, reverse sparks) | `vnitpa.style.chrono` |

Grant all presets with `vnitpa.style.*` (default: `op`).

## Installation

1. Download the latest `VNITPA-*.jar` from GitHub Releases (or build locally with `mvn clean test package`).
2. Place the JAR into your server's `plugins/` directory.
3. Restart the server to generate `config.yml`, `messages_en.yml`, and `messages_vi.yml`.
4. Adjust `language: en` or `language: vi` and VFX/TPA thresholds as needed, then run `/vnitpa reload`.
