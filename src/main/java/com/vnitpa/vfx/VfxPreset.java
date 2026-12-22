package com.vnitpa.vfx;

import org.bukkit.Color;
import org.bukkit.Material;

import java.util.Locale;

/**
 * Six curated showcase presets with distinct palettes, GUI icons, and 3-layer spatial sound profiles.
 */
public enum VfxPreset {
    RIFT(
            "Dimensional Tear",
            Material.CRYING_OBSIDIAN,
            Color.fromRGB(0xA855F7),
            Color.fromRGB(0x0D0618),
            "&#A855F7",
            "block.portal.trigger", 0.55f,
            "block.respawn_anchor.charge",
            "entity.enderman.teleport", 0.85f,
            "block.respawn_anchor.deplete", 0.70f,
            10
    ),
    SIGIL(
            "Arcane Rune Circle",
            Material.AMETHYST_CLUSTER,
            Color.fromRGB(0xF5C451),
            Color.fromRGB(0xFFF8E7),
            "&#F5C451",
            "block.enchantment_table.use", 0.60f,
            "block.amethyst_block.chime",
            "block.beacon.activate", 1.15f,
            "block.beacon.deactivate", 0.80f,
            10
    ),
    SOLAR(
            "Astral Beam",
            Material.GOLD_BLOCK,
            Color.fromRGB(0xFFB703),
            Color.fromRGB(0xFF6D00),
            "&#FFB703",
            "block.beacon.ambient", 0.60f,
            "entity.blaze.ambient",
            "entity.player.levelup", 1.10f,
            "block.fire.extinguish", 0.70f,
            9
    ),
    FROST(
            "Cryo Domain",
            Material.BLUE_ICE,
            Color.fromRGB(0x7CE8FF),
            Color.fromRGB(0xE0F7FF),
            "&#7CE8FF",
            "block.powder_snow.break", 0.55f,
            "block.amethyst_block.chime",
            "block.glass.break", 0.90f,
            "block.powder_snow.break", 0.80f,
            10
    ),
    PHANTOM(
            "Wraith Slipstream",
            Material.SOUL_LANTERN,
            Color.fromRGB(0x38BDF8),
            Color.fromRGB(0x0F172A),
            "&#38BDF8",
            "entity.warden.heartbeat", 0.55f,
            "entity.phantom.flap",
            "item.chorus_fruit.teleport", 0.75f,
            "block.fire.extinguish", 0.60f,
            9
    ),
    CHRONO(
            "Clockwork Shift",
            Material.CLOCK,
            Color.fromRGB(0xFBBF24),
            Color.fromRGB(0xC2783C),
            "&#FBBF24",
            "block.note_block.bass", 0.55f,
            "block.note_block.chime",
            "block.bell.resonate", 1.00f,
            "block.bell.use", 0.65f,
            10
    );

    public final String subtitle;
    public final Material icon;
    public final Color primaryColor;
    public final Color secondaryColor;
    public final String hexTag;
    public final String subSound;
    public final float subPitch;
    public final String riserSound;
    public final String impactSound;
    public final float impactPitch;
    public final String cancelSound;
    public final float cancelPitch;
    public final int displayCount;

    VfxPreset(
            String subtitle,
            Material icon,
            Color primaryColor,
            Color secondaryColor,
            String hexTag,
            String subSound,
            float subPitch,
            String riserSound,
            String impactSound,
            float impactPitch,
            String cancelSound,
            float cancelPitch,
            int displayCount
    ) {
        this.subtitle = subtitle;
        this.icon = icon;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.hexTag = hexTag;
        this.subSound = subSound;
        this.subPitch = subPitch;
        this.riserSound = riserSound;
        this.impactSound = impactSound;
        this.impactPitch = impactPitch;
        this.cancelSound = cancelSound;
        this.cancelPitch = cancelPitch;
        this.displayCount = displayCount;
    }

    public String permission() {
        return "vnitpa.style." + name().toLowerCase(Locale.ROOT);
    }

    public static VfxPreset parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static VfxPreset parseOrDefault(String raw, VfxPreset fallback) {
        VfxPreset parsed = parse(raw);
        return parsed != null ? parsed : fallback;
    }

    public static String listNames() {
        VfxPreset[] values = values();
        StringBuilder sb = new StringBuilder(64);
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i].name());
        }
        return sb.toString();
    }
}
