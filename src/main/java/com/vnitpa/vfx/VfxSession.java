package com.vnitpa.vfx;

import com.vnitpa.compat.CompatRegistry;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.math.PhaseScheduler;
import com.vnitpa.math.PhaseScheduler.Frame;
import com.vnitpa.math.PhaseScheduler.Phase;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Single active VFX playback session supporting WARMUP (3-act), PREVIEW (full 3-act in place),
 * DEPARTURE_GHOST, ARRIVAL shockwave, and CANCEL_FIZZLE.
 */
public final class VfxSession {
    public enum Mode {
        WARMUP,
        PREVIEW,
        DEPARTURE_GHOST,
        ARRIVAL,
        CANCEL_FIZZLE
    }

    private final UUID id = UUID.randomUUID();
    private final UUID ownerId;
    private final VfxPreset preset;
    private final DisplayPool pool;
    private final PresetChoreography choreography;
    private final CompatRegistry compat;
    private final PluginConfig config;

    private Mode mode;
    private Location anchor;
    private int ageTicks;
    private int totalDurationTicks;
    private boolean finished;
    private boolean subPlayed;
    private boolean impactPlayed;
    private boolean flashPlayed;
    private boolean followOwner;

    public VfxSession(
            UUID ownerId,
            VfxPreset preset,
            Mode mode,
            Location anchor,
            int durationTicks,
            boolean followOwner,
            DisplayPool pool,
            PresetChoreography choreography,
            CompatRegistry compat,
            PluginConfig config
    ) {
        this.ownerId = ownerId;
        this.preset = preset;
        this.mode = mode;
        this.anchor = anchor.clone();
        this.totalDurationTicks = Math.max(1, durationTicks);
        this.followOwner = followOwner;
        this.pool = pool;
        this.choreography = choreography;
        this.compat = compat;
        this.config = config;
        this.choreography.spawnDisplays(preset, pool, this.anchor);
    }

    public UUID id() {
        return id;
    }

    public UUID ownerId() {
        return ownerId;
    }

    public VfxPreset preset() {
        return preset;
    }

    public Mode mode() {
        return mode;
    }

    public Location anchor() {
        return anchor;
    }

    public boolean isFinished() {
        return finished;
    }

    public DisplayPool pool() {
        return pool;
    }

    /**
     * Transitions a warmup or preview session into the 6-tick Cancel Fizzle without respawning displays.
     */
    public void beginFizzle(Player[] viewers, int viewerCount) {
        if (finished || mode == Mode.CANCEL_FIZZLE) {
            return;
        }
        this.mode = Mode.CANCEL_FIZZLE;
        this.ageTicks = 0;
        this.totalDurationTicks = config.fizzleTicks;
        this.followOwner = false;
        if (config.soundEnabled) {
            for (int i = 0; i < viewerCount; i++) {
                compat.playSound(viewers[i], anchor, preset.cancelSound, config.masterVolume * 0.8f, preset.cancelPitch);
            }
        }
    }

    public void tick(Player ownerOnline, Player[] viewers, int viewerCount, double lodScale) {
        if (finished) {
            return;
        }
        World world = anchor.getWorld();
        if (world == null) {
            finish();
            return;
        }

        if (followOwner && ownerOnline != null && ownerOnline.isOnline() && ownerOnline.getWorld().equals(world)) {
            Location pLoc = ownerOnline.getLocation();
            if (pLoc.distanceSquared(anchor) > 0.0025) {
                anchor.setX(pLoc.getX());
                anchor.setY(pLoc.getY());
                anchor.setZ(pLoc.getZ());
                if (PhaseScheduler.shouldUpdateDisplays(ageTicks, config.updateIntervalTicks)) {
                    pool.teleportAll(anchor);
                }
            }
        }

        pool.syncViewers(viewers, viewerCount);

        Frame frame;
        switch (mode) {
            case WARMUP -> frame = PhaseScheduler.evaluateWarmup(ageTicks, totalDurationTicks);
            case PREVIEW -> {
                if (ageTicks < totalDurationTicks) {
                    frame = PhaseScheduler.evaluateWarmup(ageTicks, totalDurationTicks);
                } else {
                    int arrivalTick = ageTicks - totalDurationTicks;
                    frame = PhaseScheduler.evaluatePost(Phase.ARRIVAL, arrivalTick, config.arrivalTicks);
                    if (arrivalTick == 0) {
                        playImpactAndFlash(world, viewers, viewerCount);
                    }
                }
            }
            case DEPARTURE_GHOST -> frame = PhaseScheduler.evaluatePost(Phase.DEPARTURE_GHOST, ageTicks, totalDurationTicks);
            case ARRIVAL -> {
                frame = PhaseScheduler.evaluatePost(Phase.ARRIVAL, ageTicks, totalDurationTicks);
                if (!impactPlayed) {
                    playImpactAndFlash(world, viewers, viewerCount);
                }
            }
            case CANCEL_FIZZLE -> frame = PhaseScheduler.evaluatePost(Phase.CANCEL_FIZZLE, ageTicks, totalDurationTicks);
            default -> {
                finish();
                return;
            }
        }

        if (frame.phase() == Phase.DONE) {
            finish();
            return;
        }

        // 3-layer spatial audio.
        if (config.soundEnabled && viewerCount > 0) {
            if (!subPlayed && (mode == Mode.WARMUP || mode == Mode.PREVIEW)) {
                subPlayed = true;
                playLayer(viewers, viewerCount, preset.subSound, config.masterVolume * 0.72f, preset.subPitch);
            }
            if ((mode == Mode.WARMUP || mode == Mode.PREVIEW)
                    && (frame.phase() == Phase.CHARGE || frame.phase() == Phase.IMPLODE)
                    && ageTicks % (frame.phase() == Phase.IMPLODE ? 5 : 10) == 0) {
                float vol = config.masterVolume * (frame.phase() == Phase.IMPLODE ? 0.58f : 0.34f);
                playLayer(viewers, viewerCount, preset.riserSound, vol, frame.riserPitch());
            }
        }

        if (PhaseScheduler.shouldUpdateDisplays(ageTicks, config.updateIntervalTicks)) {
            choreography.updateDisplays(preset, pool, frame.phase(), frame.phaseProgress(), frame.overallProgress(), ageTicks);
        }

        // Particles emit every 2 ticks during warmup/preview to match cadence and keep GC low; every tick on bursts.
        boolean emitNow = (frame.phase() == Phase.ARRIVAL || frame.phase() == Phase.CANCEL_FIZZLE)
                || ageTicks % 2 == 0;
        if (emitNow) {
            choreography.emitParticles(preset, world, anchor, frame.phase(), frame.phaseProgress(), ageTicks, viewers, viewerCount, lodScale);
        }

        ageTicks++;
        if (mode == Mode.WARMUP && ageTicks >= totalDurationTicks) {
            finish();
        }
    }

    private void playImpactAndFlash(World world, Player[] viewers, int viewerCount) {
        if (!impactPlayed) {
            impactPlayed = true;
            if (config.soundEnabled) {
                playLayer(viewers, viewerCount, preset.impactSound, config.masterVolume, preset.impactPitch);
            }
        }
        if (!flashPlayed) {
            flashPlayed = true;
            choreography.emitArrivalFlash(preset, world, anchor, viewers, viewerCount);
        }
    }

    private void playLayer(Player[] viewers, int viewerCount, String key, float volume, float pitch) {
        for (int i = 0; i < viewerCount; i++) {
            compat.playSound(viewers[i], anchor, key, volume, pitch);
        }
    }

    public void finish() {
        if (!finished) {
            finished = true;
            pool.dispose();
        }
    }
}
