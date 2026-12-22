package com.vnitpa.math;

/**
 * Pure 3-act choreography phase scheduler:
 * Act 1 (CHARGE): 0% - 70% of warmup
 * Act 2 (IMPLODE): 70% - 100% of warmup
 * Act 3 (ARRIVAL): post-teleport shockwave linger
 * Plus dedicated DEPARTURE_GHOST and CANCEL_FIZZLE phases.
 */
public final class PhaseScheduler {
    public static final double CHARGE_END_RATIO = 0.70;

    public enum Phase {
        CHARGE,
        IMPLODE,
        ARRIVAL,
        DEPARTURE_GHOST,
        CANCEL_FIZZLE,
        DONE
    }

    public record Frame(Phase phase, double overallProgress, double phaseProgress, float riserPitch) {
    }

    private PhaseScheduler() {
    }

    /**
     * Resolves the current warmup phase for {@code tick} within {@code warmupTicks}.
     * Maps Act 2 riser pitch smoothly from 0.5f (start of warmup) to 2.0f (end of warmup).
     */
    public static Frame evaluateWarmup(int tick, int warmupTicks) {
        if (warmupTicks <= 0) {
            return new Frame(Phase.IMPLODE, 1.0, 1.0, 2.0f);
        }
        int clamped = Math.max(0, Math.min(tick, warmupTicks));
        double overall = (double) clamped / warmupTicks;
        float riserPitch = (float) Vec3Math.lerp(0.5, 2.0, overall);

        if (overall < CHARGE_END_RATIO) {
            double local = overall / CHARGE_END_RATIO;
            return new Frame(Phase.CHARGE, overall, Easing.clamp01(local), riserPitch);
        }
        double local = (overall - CHARGE_END_RATIO) / (1.0 - CHARGE_END_RATIO);
        return new Frame(Phase.IMPLODE, overall, Easing.clamp01(local), riserPitch);
    }

    public static Frame evaluatePost(Phase postPhase, int postTick, int durationTicks) {
        if (durationTicks <= 0 || postTick >= durationTicks) {
            return new Frame(Phase.DONE, 1.0, 1.0, 1.0f);
        }
        double progress = Easing.clamp01((double) Math.max(0, postTick) / durationTicks);
        return new Frame(postPhase, progress, progress, 1.0f);
    }

    /**
     * Returns true if transforms should be updated on this tick to match interpolation cadence.
     */
    public static boolean shouldUpdateDisplays(int tick, int intervalTicks) {
        int safe = Math.max(1, intervalTicks);
        return tick == 0 || tick % safe == 0;
    }

    /**
     * Maps normalized progress to an ASCII progress bar of {@code width} characters (zero emojis).
     */
    public static String buildProgressBar(double progress, int width) {
        int safeWidth = Math.max(4, width);
        int filled = (int) Math.round(Easing.clamp01(progress) * safeWidth);
        StringBuilder sb = new StringBuilder(safeWidth);
        for (int i = 0; i < safeWidth; i++) {
            sb.append(i < filled ? '|' : '-');
        }
        return sb.toString();
    }
}
