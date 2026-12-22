package com.vnitpa.tpa;

import java.util.UUID;

/**
 * Tracks warmup start coordinates and cancels only on XYZ displacement (ignoring yaw/pitch).
 */
public final class WarmupTracker {
    private final UUID moverId;
    private final UUID anchorId;
    private final String originWorld;
    private final double startX;
    private final double startY;
    private final double startZ;
    private final double thresholdSq;

    public WarmupTracker(
            UUID moverId,
            UUID anchorId,
            String originWorld,
            double startX,
            double startY,
            double startZ,
            double moveThresholdBlocks
    ) {
        this.moverId = moverId;
        this.anchorId = anchorId;
        this.originWorld = originWorld;
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        double safe = Math.max(0.0, moveThresholdBlocks);
        this.thresholdSq = safe * safe;
    }

    public UUID moverId() {
        return moverId;
    }

    public UUID anchorId() {
        return anchorId;
    }

    public String originWorld() {
        return originWorld;
    }

    /**
     * Checks strictly XYZ distance squared; yaw and pitch changes are completely ignored.
     */
    public boolean exceededMoveThreshold(double x, double y, double z) {
        double dx = x - startX;
        double dy = y - startY;
        double dz = z - startZ;
        return (dx * dx + dy * dy + dz * dz) > thresholdSq;
    }

    public boolean worldChanged(String currentWorld) {
        return !originWorld.equals(currentWorld);
    }
}
