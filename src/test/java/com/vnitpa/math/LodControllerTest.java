package com.vnitpa.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LodControllerTest {
    @Test
    void scalesDownBySessionsOrMspt() {
        LodController lod = new LodController(6, 12, 35.0, 45.0, 0.25);

        assertEquals(1.0, lod.computeScale(2, 15.0), 1e-9);
        assertEquals(1.0, lod.computeScale(6, 35.0), 1e-9);
        assertEquals(0.25, lod.computeScale(12, 15.0), 1e-9);
        assertEquals(0.25, lod.computeScale(2, 45.0), 1e-9);
        assertEquals(0.25, lod.computeScale(20, 60.0), 1e-9);

        double midSession = lod.computeScale(9, 15.0);
        assertTrue(midSession > 0.5 && midSession < 0.7);
        assertEquals(1, lod.scaleCount(2, 0.25));
    }
}
