package com.vnitpa.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrigLutTest {
    @Test
    void matchesMathSinAndCosAcrossAllDegrees() {
        for (int deg = -720; deg <= 720; deg++) {
            double rad = Math.toRadians(deg);
            assertEquals(Math.sin(rad), TrigLut.sinDeg(deg), 1e-5, "sin mismatch at " + deg);
            assertEquals(Math.cos(rad), TrigLut.cosDeg(deg), 1e-5, "cos mismatch at " + deg);
        }
    }

    @Test
    void matchesRadiansWithinOneDegreeStep() {
        for (int i = 0; i < 360; i++) {
            double rad = (i + 0.5) * Math.PI * 2.0 / 360.0;
            // One-degree step max delta is <= 2*pi/360 ~= 0.0175.
            assertTrue(Math.abs(Math.sin(rad) - TrigLut.sinRad(rad)) < 0.02);
            assertTrue(Math.abs(Math.cos(rad) - TrigLut.cosRad(rad)) < 0.02);
        }
    }

    @Test
    void wrapsIndicesSafely() {
        assertEquals(0, TrigLut.wrapIndex(360));
        assertEquals(359, TrigLut.wrapIndex(-1));
        assertEquals(90, TrigLut.wrapIndex(-270));
        assertEquals(45, TrigLut.wrapIndex(765));
    }
}
