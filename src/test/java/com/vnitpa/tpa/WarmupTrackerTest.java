package com.vnitpa.tpa;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarmupTrackerTest {
    @Test
    void cancelsOnlyOnXyzThresholdNotYawPitch() {
        WarmupTracker tracker = new WarmupTracker(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "world",
                100.5, 64.0, -50.25,
                0.35
        );

        // Same XYZ (yaw/pitch are not passed at all) and tiny drift below threshold.
        assertFalse(tracker.exceededMoveThreshold(100.5, 64.0, -50.25));
        assertFalse(tracker.exceededMoveThreshold(100.7, 64.1, -50.25));
        assertTrue(tracker.exceededMoveThreshold(100.9, 64.0, -50.25));
        assertTrue(tracker.exceededMoveThreshold(100.5, 64.4, -50.25));
        assertTrue(tracker.exceededMoveThreshold(100.5, 64.0, -49.8));

        assertFalse(tracker.worldChanged("world"));
        assertTrue(tracker.worldChanged("world_nether"));
    }
}
