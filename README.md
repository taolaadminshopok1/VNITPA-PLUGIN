<div align="center">

<!-- Optional banner: drop an image at docs/banner.png and uncomment below -->
<!-- <img src="docs/banner.png" alt="VNITPA Banner" width="100%" /> -->

# VNITPA

**Showcase-grade TPA and 3D Display teleport VFX for Paper / Purpur servers.**

Made by **Madoez Vn**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-2F81F7?style=for-the-badge)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Paper / Purpur](https://img.shields.io/badge/Paper%2FPurpur-1.20.4--1.21.x-2EA44F?style=for-the-badge)](https://papermc.io/)
[![Zero Runtime Deps](https://img.shields.io/badge/Runtime%20Deps-Zero-6E7681?style=for-the-badge)](#requirements)
[![Latest Release](https://img.shields.io/github/v/release/taolaadminshopok1/VNITPA-PLUGIN?style=for-the-badge&color=7C5CFF&label=Release)](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/releases/latest)
[![CI Status](https://img.shields.io/github/actions/workflow/status/taolaadminshopok1/VNITPA-PLUGIN/release.yml?branch=main&style=for-the-badge&label=CI)](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/actions/workflows/release.yml)

<br />

[English](#english) · [Tiếng Việt](#tiếng-việt) · [Download](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/releases/latest) · [Issues](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/issues)

</div>

---

<a id="english"></a>

## Overview

VNITPA pairs a safe, tight TPA core with a native low-GC 3D Display VFX engine. Built directly on the Paper API with zero mandatory runtime dependencies, every preset renders smooth client-interpolated `BlockDisplay` / `ItemDisplay` choreography, terrain-snapped rings, and 3-layer spatial audio across Paper and Purpur **1.20.4 - 1.21.x**.

### 3-Act Choreography & Display Pipeline

```text
  Warmup Start (tick 0)               70% (tick 42)            100% (tick 60)
  +------------------------+          +-------------------+    +-----------------------+
  |  ACT 1: CHARGE-UP      | -------> |  ACT 2: IMPLOSION | -> |  getChunkAtAsync()    |
  |  Anchor ring + aura    |          |  Inward collapse  |    |  teleportAsync()      |
  |  Sub/bass swell        |          |  Riser 0.5 -> 2.0 |    +-----------+-----------+
  +-----------+------------+          +---------+---------+                |
              |                                 |                 +--------v--------+
              | XYZ move > 0.35 / damage        |                 |  DEPARTURE:     |
              +----------------+----------------+                 |  Ghost (12t)    |
                               v                                  +--------+--------+
                    +---------------------+                                |
                    |  CANCEL FIZZLE (6t) |                       +--------v--------+
                    |  Burst + scale -> 0 |                       |  ACT 3: ARRIVAL |
                    |  Extinguish audio   |                       |  Shockwave(18t) |
                    +---------------------+                       |  FLASH + fade   |
                                                                  +-----------------+

  Display Entity Interpolation Pipeline (every 2 ticks)
  [360-step TrigLut + Easing + Rodrigues tilt]
        -> [Reusable JOML scratch Vector3f / Quaternionf / Transformation]
        -> [BlockDisplay / ItemDisplay: persistent=false, visibleByDefault=false]
        -> [interpolationDelay=0, interpolationDuration=2, teleportDuration=2]
        -> [Per-viewer showEntity/hideEntity within 32m + OPT-OUT filter]
        -> [PDC tag "vnitpa:vfx" -> swept on onEnable(), onDisable(), EntitiesLoadEvent]
```

## Features

| Feature | Details |
| :--- | :--- |
| **Core TPA** | `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpcancel`, `/tptoggle` with expiry (`60s`), cooldown (`10s`), warmup (`60` ticks / `3.0s`), XYZ move threshold (`0.35` blocks, ignores yaw/pitch), damage cancel, and async chunk preloading via `getChunkAtAsync`. |
| **Low-GC 3D Display Engine** | 360-step precomputed `TrigLut`, analytical easing (`easeInCubic`, `easeOutExpo`, `easeInOutSine`, `easeOutBack`, `steppedEaseOut`), Rodrigues 3D tilt rotation, reusable JOML scratch transforms, and `BlockDisplay` / `ItemDisplay` spawned with `setPersistent(false)`, `setBrightness(15, 15)`, `shadowRadius=0f`, `viewRange=0.5f`, and 2-tick interpolation. |
| **Crash-Safe Cleanup** | Every display is tagged via `PersistentDataContainer` (`vnitpa:vfx`), removed on finish, fizzle, quit, world change, and `onDisable()`, and swept on `onEnable()` and `EntitiesLoadEvent` without force-loading chunks. |
| **Terrain Snapping** | Ground rings probe local `isPassable()` surfaces and bounding box heights within `+/-1.5` blocks so sigils conform to stairs, slabs, and slopes naturally. |
| **3-Layer Spatial Audio** | Per-viewer audio within culling radius: sub/bass swell, pitch-ramped riser (`0.5f -> 2.0f`), and preset-specific impact transient plus distinct cancel fizzle sound. |
| **`CompatRegistry`** | Safely maps renamed `Particle` enums across `1.20.4 <-> 1.21.x` (`DUST`/`REDSTONE`, `EXPLOSION`/`EXPLOSION_LARGE`, `BLOCK`/`BLOCK_CRACK`, etc.), handles `FLASH` `Void`/`Color` data types (1.21.9+), and dispatches sounds via string resource keys to avoid `org.bukkit.Sound` enum-to-interface linkage errors. |
| **Per-Viewer Culling & LOD** | Distance culling (`32.0` blocks default), personal `/vnitpa vfx` opt-out toggle, global concurrent session cap (`16`), and dynamic `LodController` scaling when active sessions (`6..12`) or MSPT (`35..45ms`) climb. |
| **`en` / `vi` Hex UX** | Clean English and Vietnamese `&#RRGGBB` localization, ASCII ActionBar/Title warmup progress bars, `/vnitpa preview`, and a minimalist 27-slot chest GUI (`/vnitpa gui` / `/tpavfx`) free of `InventoryView` bytecode traps. |

## 6 VFX Presets

All presets include dedicated Charge-up, Implosion, Departure Ghost (`12t`), Arrival Shockwave (`18t`), and Cancel Fizzle (`6t`) routines defined in `VfxPreset.java` and `PresetChoreography.java`.

| Preset | Subtitle | Visual Look & Displays | Audio Profile (Sub / Riser / Impact) | Permission |
| :--- | :--- | :--- | :--- | :--- |
| **`RIFT`** | Dimensional Tear | 10 displays: 4 tilted `CRYING_OBSIDIAN` shards, 4 counter-tilted `AMETHYST_SHARD` `ItemDisplay`s, 2 collapsing `OBSIDIAN`/`AMETHYST_BLOCK` core blocks; violet-to-black `#A855F7 -> #0D0618` `DUST_COLOR_TRANSITION` vortex and `REVERSE_PORTAL` shockwave. | `block.portal.trigger` / `block.respawn_anchor.charge` / `entity.enderman.teleport` | `vnitpa.style.rift` (`default: true`) |
| **`SIGIL`** | Arcane Rune Circle | 10 displays: 6 `GOLD_BLOCK` outer hexagram bars + 4 counter-rotating `AMETHYST_BLOCK` crosshair bars; dual terrain-snapped `#F5C451`/`#FFF8E7` rings with rising `END_ROD` sparks. | `block.enchantment_table.use` / `block.amethyst_block.chime` / `block.beacon.activate` | `vnitpa.style.sigil` (`default: op`) |
| **`SOLAR`** | Astral Beam | 9 displays: 3 concentric vertical `GLOWSTONE` / `YELLOW_STAINED_GLASS` / `ORANGE_STAINED_GLASS` sky beam layers + 6 orbiting `GOLD_BLOCK` halo nodes; `FLAME` + `#FFB703`/`#FF6D00` heatwave floor halo and expanding corona ring with `FLASH`. | `block.beacon.ambient` / `entity.blaze.ambient` / `entity.player.levelup` | `vnitpa.style.solar` (`default: op`) |
| **`FROST`** | Cryo Domain | 10 displays: 6 tilted `PACKED_ICE` crystal spikes snapping inward + 4 inner `BLUE_ICE` diamond prism shards; double-helix `SNOWFLAKE`/`#E0F7FF` mist and `BLOCK` `PACKED_ICE` shatter debris on arrival/fizzle. | `block.powder_snow.break` / `block.amethyst_block.chime` / `block.glass.break` | `vnitpa.style.frost` (`default: op`) |
| **`PHANTOM`** | Wraith Slipstream | 9 displays: 6 `TINTED_GLASS`/`BLACK_STAINED_GLASS` afterimage vanes + 3 orbiting `SOUL_LANTERN` displays; `SOUL_FIRE_FLAME` double ribbon, `SMOKE`/`SQUID_INK` shroud, and `SOUL`/`SCULK_CHARGE_POP` warp burst. | `entity.warden.heartbeat` / `entity.phantom.flap` / `item.chorus_fruit.teleport` | `vnitpa.style.phantom` (`default: op`) |
| **`CHRONO`** | Clockwork Shift | 10 displays: 4 tilted `COPPER_BLOCK` astrolabe rim bars, 4 `GOLD_BLOCK` dial ticks, and 2 `GOLD_BLOCK`/`COPPER_BLOCK` clock hands (1:4 ratio) driven by `steppedEaseOut(..., 12)`; reverse-rising `REVERSE_PORTAL`/`WAX_ON` sparks and `ELECTRIC_SPARK` chime burst. | `block.note_block.bass` / `block.note_block.chime` / `block.bell.resonate` | `vnitpa.style.chrono` (`default: op`) |

## Commands & Permissions

Verified directly from `src/main/resources/plugin.yml`.

### Commands

| Command | Aliases | Description | Permission |
| :--- | :--- | :--- | :--- |
| `/tpa <player>` | — | Send a teleport request to a player | `vnitpa.use` |
| `/tpahere <player>` | — | Request a player to teleport to you | `vnitpa.use` |
| `/tpaccept [player]` | — | Accept a pending teleport request | `vnitpa.use` |
| `/tpdeny [player]` | — | Deny a pending teleport request | `vnitpa.use` |
| `/tpcancel` | — | Cancel your outgoing request or active warmup | `vnitpa.use` |
| `/tptoggle` | — | Toggle incoming teleport requests | `vnitpa.use` |
| `/vnitpa gui` | `/tpavfx` | Open the 27-slot VFX selector GUI (Left-click: select, Right-click: preview) | `vnitpa.use` |
| `/vnitpa preview [preset]` | `/tpavfx preview` | Run the full 3-act sequence at your location without teleporting | `vnitpa.preview` + `vnitpa.style.<preset>` |
| `/vnitpa vfx` | `/tpavfx vfx` | Toggle personal visibility of teleport VFX | `vnitpa.use` |
| `/vnitpa reload` | `/tpavfx reload` | Reload `config.yml`, localization files, and `players.yml` | `vnitpa.admin` |
| `/vnitpa status` | `/tpavfx status` | Show active VFX sessions, displays, LOD %, MSPT, pending TPAs, and warmups | `vnitpa.admin` |
| `/vnitpa style <player> <preset>` | `/tpavfx style` | Assign a player's active VFX preset | `vnitpa.admin` |

### Permissions

| Permission | Default | Description |
| :--- | :--- | :--- |
| `vnitpa.use` | `true` | Core TPA commands, `/vnitpa vfx`, and `/vnitpa gui` |
| `vnitpa.preview` | `true` | Preview owned teleport VFX presets without teleporting |
| `vnitpa.bypass.cooldown` | `op` | Bypass TPA request cooldown |
| `vnitpa.bypass.warmup` | `op` | Bypass TPA warmup delay |
| `vnitpa.style.rift` | `true` | Use the `RIFT` preset |
| `vnitpa.style.sigil` / `solar` / `frost` / `phantom` / `chrono` | `op` | Use each respective VFX preset |
| `vnitpa.style.*` | `op` | Grants access to all 6 VFX presets |
| `vnitpa.admin` | `op` | Full admin access (includes `vnitpa.preview` and `vnitpa.style.*`) |

## Requirements

- **Server**: Paper or Purpur `1.20.4` - `1.21.x`
- **Runtime**: Java `21`
- **Dependencies**: None (zero mandatory runtime dependencies)

## Quick Install

<a href="https://github.com/taolaadminshopok1/VNITPA-PLUGIN/releases/latest">
  <img src="https://img.shields.io/badge/Download-Latest%20Release-7C5CFF?style=for-the-badge&logo=github&logoColor=white" alt="Download Latest Release" />
</a>

1. Download the latest `VNITPA-*.jar` from [Releases](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/releases/latest).
2. Drop the JAR into your server's `plugins/` folder.
3. Restart the server to generate `config.yml`, `messages_en.yml`, and `messages_vi.yml`.
4. Optionally change `language: vi` or tune thresholds, then apply live with `/vnitpa reload`.

## Configuration Highlights

- **`language`**: `en` (default) or `vi`.
- **TPA timings**: `request-expire-seconds: 60`, `cooldown-seconds: 10`, `warmup-ticks: 60`, `move-threshold-blocks: 0.35`, `cancel-on-damage: true`, `preload-chunk: true`.
- **Smooth interpolation**: `update-interval-ticks: 2`, `interpolation-ticks: 2`, `teleport-interpolation-ticks: 2`.
- **Safety & performance**: `view-distance: 32.0`, `max-concurrent-sessions: 16`, `terrain-snap-range: 1.5`, dynamic LOD (`soft/hard-session-threshold: 6 / 12`, `soft/hard-mspt-threshold: 35.0 / 45.0`, `min-scale: 0.25`).

<details>
<summary><b>Sample config.yml</b> (click to expand)</summary>

```yaml
language: en

tpa:
  request-expire-seconds: 60
  cooldown-seconds: 10
  warmup-ticks: 60
  move-threshold-blocks: 0.35
  cancel-on-damage: true
  preload-chunk: true

vfx:
  enabled: true
  default-preset: RIFT
  update-interval-ticks: 2
  interpolation-ticks: 2
  teleport-interpolation-ticks: 2
  view-distance: 32.0
  max-concurrent-sessions: 16
  preview-cooldown-seconds: 5
  terrain-snap-range: 1.5
  arrival-ticks: 18
  departure-ghost-ticks: 12
  fizzle-ticks: 6
  lod:
    soft-session-threshold: 6
    hard-session-threshold: 12
    soft-mspt-threshold: 35.0
    hard-mspt-threshold: 45.0
    min-scale: 0.25
  sound:
    enabled: true
    master-volume: 0.85
  hud:
    action-bar: true
    title: true
```

</details>

## Build from Source

```bash
git clone https://github.com/taolaadminshopok1/VNITPA-PLUGIN.git
cd VNITPA-PLUGIN
mvn -B clean test package
```

The built plugin JAR is written to `target/VNITPA-<version>.jar`.

---

<a id="tiếng-việt"></a>

## Tổng quan (Tiếng Việt)

VNITPA kết hợp hệ thống TPA gọn nhẹ, an toàn với engine hiệu ứng 3D Display tối ưu GC chạy trực tiếp trên Paper API (không cần plugin phụ thuộc). Hỗ trợ Paper và Purpur **1.20.4 - 1.21.x** trên **Java 21**, nội suy mượt mà `BlockDisplay`/`ItemDisplay`, bám địa hình `+/-1.5` block và âm thanh không gian 3 lớp.

### Tính năng nổi bật

| Tính năng | Chi tiết |
| :--- | :--- |
| **TPA cốt lõi an toàn** | Đầy đủ `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpcancel`, `/tptoggle` với hết hạn (`60s`), hồi chiêu (`10s`), warmup (`60` tick / `3.0s`), hủy khi lệch XYZ (`0.35` block, bỏ qua quay camera), hủy khi nhận sát thương và tải trước chunk bất đồng bộ qua `getChunkAtAsync`. |
| **Engine 3D Display tối ưu GC** | Bảng tra `TrigLut` 360 bước, hàm easing (`easeInCubic`, `easeOutExpo`, `easeInOutSine`, `easeOutBack`, `steppedEaseOut`), xoay nghiêng 3D Rodrigues, tái sử dụng đối tượng JOML và cập nhật mỗi 2 tick với `interpolationDuration=2`, `teleportDuration=2`. |
| **Dọn dẹp an toàn khi crash** | Gắn thẻ PDC `vnitpa:vfx` cho mọi display (`setPersistent(false)`), xóa khi hoàn tất/hủy/thoát/đổi thế giới/`onDisable()`, và quét entity sót lại trong `onEnable()` / `EntitiesLoadEvent` mà không ép tải chunk. |
| **Bám địa hình & âm thanh 3 lớp** | Vòng tròn nền tự khớp độ cao bề mặt trong khoảng `+/-1.5` block (`isPassable`). Âm thanh gồm lớp trầm (sub swell), riser tăng cao độ (`0.5f -> 2.0f`), và tiếng nổ/chime riêng cho từng preset kèm tiếng fizzle khi hủy. |
| **Tương thích `1.20.4 - 1.21.x`** | `CompatRegistry` xử lý đổi tên `Particle` (`DUST`/`REDSTONE`, `EXPLOSION`/`EXPLOSION_LARGE`, `BLOCK`/`BLOCK_CRACK`), kiểm tra kiểu dữ liệu `FLASH` (`Void`/`Color`), và phát âm thanh bằng khóa chuỗi để tránh lỗi `org.bukkit.Sound` trên 1.21.3+. |
| **Culling & LOD động** | Giới hạn hiển thị theo bán kính (`32` block), lệnh tắt hiệu ứng cá nhân `/vnitpa vfx`, giới hạn session toàn server (`16`), và tự giảm mật độ hạt theo số session / MSPT. |
| **Ngôn ngữ `en` / `vi` mã hex** | Hỗ trợ `&#RRGGBB`, thanh tiến độ ASCII trên ActionBar/Title, `/vnitpa preview`, và GUI 27 ô tối giản (`/vnitpa gui` / `/tpavfx`). |

### 6 Hiệu ứng (Presets)

| Preset | Tên | Mô tả hình ảnh | Quyền |
| :--- | :--- | :--- | :--- |
| **`RIFT`** | Dimensional Tear | 10 display (`CRYING_OBSIDIAN`, `AMETHYST_SHARD`, lõi `OBSIDIAN`/`AMETHYST_BLOCK`), xoáy tím đen `DUST_COLOR_TRANSITION` và sóng xung kích `REVERSE_PORTAL`. | `vnitpa.style.rift` (mặc định: `true`) |
| **`SIGIL`** | Arcane Rune Circle | 10 display (6 thanh `GOLD_BLOCK`, 4 thanh `AMETHYST_BLOCK` xoay ngược chiều), 2 vòng tròn vàng/trắng bám đất cùng tia `END_ROD`. | `vnitpa.style.sigil` (`op`) |
| **`SOLAR`** | Astral Beam | 9 display (cột sáng dọc `GLOWSTONE`/kính vàng cam + 6 nút `GOLD_BLOCK`), vòng nhiệt `FLAME` và sóng corona kèm `FLASH`. | `vnitpa.style.solar` (`op`) |
| **`FROST`** | Cryo Domain | 10 display (6 mũi băng `PACKED_ICE` + 4 mảnh `BLUE_ICE`), sương xoắn kép `SNOWFLAKE` và mảnh vỡ `BLOCK` băng khi đáp/hủy. | `vnitpa.style.frost` (`op`) |
| **`PHANTOM`** | Wraith Slipstream | 9 display (6 cánh kính tối `TINTED_GLASS`/`BLACK_STAINED_GLASS` + 3 `SOUL_LANTERN`), dải lửa linh hồn `SOUL_FIRE_FLAME`, khói `SQUID_INK` và `SCULK_CHARGE_POP`. | `vnitpa.style.phantom` (`op`) |
| **`CHRONO`** | Clockwork Shift | 10 display (khung `COPPER_BLOCK`, vạch/kim đồng hồ `GOLD_BLOCK` chuyển động giật cơ học `steppedEaseOut`), tia sáng đảo chiều và tiếng chuông cộng hưởng. | `vnitpa.style.chrono` (`op`) |

### Lệnh & Quyền hạn

| Lệnh | Bí danh | Chức năng | Quyền |
| :--- | :--- | :--- | :--- |
| `/tpa <player>` | — | Gửi yêu cầu dịch chuyển tới người chơi khác | `vnitpa.use` |
| `/tpahere <player>` | — | Mời người chơi khác dịch chuyển tới bạn | `vnitpa.use` |
| `/tpaccept [player]` | — | Chấp nhận yêu cầu đang chờ | `vnitpa.use` |
| `/tpdeny [player]` | — | Từ chối yêu cầu đang chờ | `vnitpa.use` |
| `/tpcancel` | — | Hủy yêu cầu đã gửi hoặc warmup hiện tại | `vnitpa.use` |
| `/tptoggle` | — | Bật/tắt nhận yêu cầu dịch chuyển | `vnitpa.use` |
| `/vnitpa gui` | `/tpavfx` | Mở GUI 27 ô chọn và xem trước hiệu ứng | `vnitpa.use` |
| `/vnitpa preview [preset]` | `/tpavfx preview` | Xem trước đủ 3 hồi tại chỗ không dịch chuyển | `vnitpa.preview` + `vnitpa.style.<preset>` |
| `/vnitpa vfx` | `/tpavfx vfx` | Bật/tắt hiển thị hiệu ứng VFX cá nhân | `vnitpa.use` |
| `/vnitpa reload` | `/tpavfx reload` | Tải lại `config.yml`, file ngôn ngữ và `players.yml` | `vnitpa.admin` |
| `/vnitpa status` | `/tpavfx status` | Xem số session, display, LOD %, MSPT, TPA chờ | `vnitpa.admin` |
| `/vnitpa style <player> <preset>` | `/tpavfx style` | Đặt preset hiệu ứng cho người chơi | `vnitpa.admin` |

### Cài đặt nhanh

1. Tải bản `VNITPA-*.jar` mới nhất tại [Releases](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/releases/latest).
2. Chép file JAR vào thư mục `plugins/` của server (Paper/Purpur `1.20.4 - 1.21.x`, Java `21`).
3. Khởi động lại server để tạo `config.yml`, `messages_en.yml`, và `messages_vi.yml`.
4. Đổi `language: vi` nếu muốn tiếng Việt mặc định, sau đó chạy `/vnitpa reload`.

---

## License

Released under the [GNU General Public License v3.0](LICENSE). Report bugs or feature requests on [GitHub Issues](https://github.com/taolaadminshopok1/VNITPA-PLUGIN/issues).
