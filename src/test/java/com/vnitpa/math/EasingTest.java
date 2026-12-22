package com.vnitpa.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EasingTest {
    @Test
    void endpointsAndClampingHold() {
        assertEquals(0.0, Easing.easeInCubic(-0.5), 1e-9);
        assertEquals(0.0, Easing.easeInCubic(0.0), 1e-9);
        assertEquals(1.0, Easing.easeInCubic(1.0), 1e-9);
        assertEquals(1.0, Easing.easeInCubic(2.0), 1e-9);

        assertEquals(0.0, Easing.easeOutExpo(-1.0), 1e-9);
        assertEquals(0.0, Easing.easeOutExpo(0.0), 1e-9);
        assertEquals(1.0, Easing.easeOutExpo(1.0), 1e-9);
        assertEquals(1.0, Easing.easeOutExpo(5.0), 1e-9);

        assertEquals(0.0, Easing.easeInOutSine(Double.NaN), 1e-9);
        assertEquals(0.5, Easing.easeInOutSine(0.5), 1e-9);
        assertEquals(1.0, Easing.easeInOutSine(1.0), 1e-9);

        assertEquals(0.0, Easing.easeOutBack(0.0), 1e-9);
        assertEquals(1.0, Easing.easeOutBack(1.0), 1e-9);
    }

    @Test
    void curvesFollowExpectedShape() {
        assertTrue(Easing.easeInCubic(0.5) < 0.25);
        assertTrue(Easing.easeOutExpo(0.5) > 0.95);
        assertTrue(Easing.easeOutBack(0.75) > 1.0, "easeOutBack should overshoot past 1.0 before settling");
    }

    @Test
    void monotonicWhereRequired() {
        double prevCubic = -1.0;
        double prevExpo = -1.0;
        double prevSine = -1.0;
        for (int i = 0; i <= 100; i++) {
            double t = i / 100.0;
            double c = Easing.easeInCubic(t);
            double e = Easing.easeOutExpo(t);
            double s = Easing.easeInOutSine(t);
            assertTrue(c >= prevCubic && c >= 0.0 && c <= 1.0);
            assertTrue(e >= prevExpo && e >= 0.0 && e <= 1.0);
            assertTrue(s >= prevSine && s >= 0.0 && s <= 1.0);
            prevCubic = c;
            prevExpo = e;
            prevSine = s;
        }
    }

    @Test
    void steppedEaseOutLandsAtBounds() {
        assertEquals(0.0, Easing.steppedEaseOut(0.0, 12), 1e-9);
        assertEquals(1.0, Easing.steppedEaseOut(1.0, 12), 1e-9);
        double mid = Easing.steppedEaseOut(0.5, 12);
        assertTrue(mid >= 0.45 && mid <= 0.55);
    }
}
