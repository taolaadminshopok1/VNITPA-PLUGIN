package com.vnitpa.config;

import com.vnitpa.vfx.VfxPreset;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Typed snapshot of {@code config.yml} with safe clamping and zero-config defaults.
 */
public final class PluginConfig {
    public final String language;
    public final int requestExpireSeconds;
    public final int cooldownSeconds;
    public final int warmupTicks;
    public final double moveThresholdBlocks;
    public final boolean cancelOnDamage;
    public final boolean preloadChunk;

    public final boolean vfxEnabled;
    public final VfxPreset defaultPreset;
    public final int updateIntervalTicks;
    public final int interpolationTicks;
    public final int teleportInterpolationTicks;
    public final double viewDistance;
    public final int maxConcurrentSessions;
    public final int previewCooldownSeconds;
    public final double terrainSnapRange;
    public final int arrivalTicks;
    public final int departureGhostTicks;
    public final int fizzleTicks;

    public final int lodSoftSessions;
    public final int lodHardSessions;
    public final double lodSoftMspt;
    public final double lodHardMspt;
    public final double lodMinScale;

    public final boolean soundEnabled;
    public final float masterVolume;
    public final boolean hudActionBar;
    public final boolean hudTitle;

    public PluginConfig(FileConfiguration cfg) {
        String lang = cfg.getString("language", "en");
        this.language = (lang != null && lang.equalsIgnoreCase("vi")) ? "vi" : "en";

        this.requestExpireSeconds = Math.max(5, cfg.getInt("tpa.request-expire-seconds", 60));
        this.cooldownSeconds = Math.max(0, cfg.getInt("tpa.cooldown-seconds", 10));
        this.warmupTicks = Math.max(0, cfg.getInt("tpa.warmup-ticks", 60));
        this.moveThresholdBlocks = Math.max(0.05, cfg.getDouble("tpa.move-threshold-blocks", 0.35));
        this.cancelOnDamage = cfg.getBoolean("tpa.cancel-on-damage", true);
        this.preloadChunk = cfg.getBoolean("tpa.preload-chunk", true);

        this.vfxEnabled = cfg.getBoolean("vfx.enabled", true);
        this.defaultPreset = VfxPreset.parseOrDefault(cfg.getString("vfx.default-preset", "RIFT"), VfxPreset.RIFT);
        this.updateIntervalTicks = clampInt(cfg.getInt("vfx.update-interval-ticks", 2), 1, 4);
        this.interpolationTicks = clampInt(cfg.getInt("vfx.interpolation-ticks", 2), 1, 5);
        this.teleportInterpolationTicks = clampInt(cfg.getInt("vfx.teleport-interpolation-ticks", 2), 1, 5);
        this.viewDistance = Math.max(8.0, cfg.getDouble("vfx.view-distance", 32.0));
        this.maxConcurrentSessions = Math.max(1, cfg.getInt("vfx.max-concurrent-sessions", 16));
        this.previewCooldownSeconds = Math.max(0, cfg.getInt("vfx.preview-cooldown-seconds", 5));
        this.terrainSnapRange = Math.max(0.0, Math.min(4.0, cfg.getDouble("vfx.terrain-snap-range", 1.5)));
        this.arrivalTicks = clampInt(cfg.getInt("vfx.arrival-ticks", 18), 6, 40);
        this.departureGhostTicks = clampInt(cfg.getInt("vfx.departure-ghost-ticks", 12), 4, 30);
        this.fizzleTicks = clampInt(cfg.getInt("vfx.fizzle-ticks", 6), 4, 20);

        this.lodSoftSessions = Math.max(1, cfg.getInt("vfx.lod.soft-session-threshold", 6));
        this.lodHardSessions = Math.max(this.lodSoftSessions + 1, cfg.getInt("vfx.lod.hard-session-threshold", 12));
        this.lodSoftMspt = Math.max(10.0, cfg.getDouble("vfx.lod.soft-mspt-threshold", 35.0));
        this.lodHardMspt = Math.max(this.lodSoftMspt + 1.0, cfg.getDouble("vfx.lod.hard-mspt-threshold", 45.0));
        this.lodMinScale = Math.max(0.1, Math.min(1.0, cfg.getDouble("vfx.lod.min-scale", 0.25)));

        this.soundEnabled = cfg.getBoolean("vfx.sound.enabled", true);
        this.masterVolume = (float) Math.max(0.0, Math.min(1.5, cfg.getDouble("vfx.sound.master-volume", 0.85)));
        this.hudActionBar = cfg.getBoolean("vfx.hud.action-bar", true);
        this.hudTitle = cfg.getBoolean("vfx.hud.title", true);
    }

    private static int clampInt(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        return Math.min(max, value);
    }
}
