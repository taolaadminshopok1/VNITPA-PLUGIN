package com.vnitpa.math;

import com.vnitpa.math.PhaseScheduler.Frame;
import com.vnitpa.math.PhaseScheduler.Phase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhaseSchedulerTest {
    @Test
    void splitsWarmupAtSeventyPercent() {
        Frame start = PhaseScheduler.evaluateWarmup(0, 60);
        assertEquals(Phase.CHARGE, start.phase());
        assertEquals(0.0, start.phaseProgress(), 1e-9);
        assertEquals(0.5f, start.riserPitch(), 1e-5f);

        Frame chargeLast = PhaseScheduler.evaluateWarmup(41, 60);
        assertEquals(Phase.CHARGE, chargeLast.phase());
        assertTrue(chargeLast.overallProgress() < 0.70);

        Frame implodeStart = PhaseScheduler.evaluateWarmup(42, 60);
        assertEquals(Phase.IMPLODE, implodeStart.phase());
        assertEquals(0.0, implodeStart.phaseProgress(), 1e-9);

        Frame end = PhaseScheduler.evaluateWarmup(60, 60);
        assertEquals(Phase.IMPLODE, end.phase());
        assertEquals(1.0, end.phaseProgress(), 1e-9);
        assertEquals(2.0f, end.riserPitch(), 1e-5f);
    }

    @Test
    void postPhasesTerminateCleanly() {
        assertEquals(Phase.ARRIVAL, PhaseScheduler.evaluatePost(Phase.ARRIVAL, 0, 18).phase());
        assertEquals(0.5, PhaseScheduler.evaluatePost(Phase.ARRIVAL, 9, 18).phaseProgress(), 1e-9);
        assertEquals(Phase.DONE, PhaseScheduler.evaluatePost(Phase.ARRIVAL, 18, 18).phase());
        assertEquals(Phase.CANCEL_FIZZLE, PhaseScheduler.evaluatePost(Phase.CANCEL_FIZZLE, 3, 6).phase());
        assertEquals(Phase.DONE, PhaseScheduler.evaluatePost(Phase.CANCEL_FIZZLE, 6, 6).phase());
    }

    @Test
    void cadenceUpdatesEveryIntervalTicks() {
        assertTrue(PhaseScheduler.shouldUpdateDisplays(0, 2));
        assertFalse(PhaseScheduler.shouldUpdateDisplays(1, 2));
        assertTrue(PhaseScheduler.shouldUpdateDisplays(2, 2));
        assertFalse(PhaseScheduler.shouldUpdateDisplays(4, 3));
        assertTrue(PhaseScheduler.shouldUpdateDisplays(6, 3));
    }

    @Test
    void progressBarContainsOnlyAsciiCharacters() {
        String bar = PhaseScheduler.buildProgressBar(0.5, 10);
        assertEquals("|||||-----", bar);
    }
}
