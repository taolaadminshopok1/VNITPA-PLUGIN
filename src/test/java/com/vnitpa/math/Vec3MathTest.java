package com.vnitpa.math;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Vec3MathTest {
    @Test
    void rodriguesRotatesNinetyDegreesAroundZ() {
        Vector3f out = new Vector3f();
        Vec3Math.rotateRodrigues(1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 90.0f, out);
        assertEquals(0.0f, out.x, 1e-4f);
        assertEquals(1.0f, out.y, 1e-4f);
        assertEquals(0.0f, out.z, 1e-4f);
    }

    @Test
    void tiltedRingPreservesRadius() {
        Vector3f out = new Vector3f();
        float radius = 1.75f;
        for (int deg = 0; deg < 360; deg += 15) {
            Vec3Math.tiltedRingPoint(radius, deg, 0.6f, 0.0f, 0.8f, 38.0f, out);
            assertEquals(radius, out.length(), 1e-4f, "radius drift at deg=" + deg);
        }
    }
}
