package com.vnitpa.math;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Rodrigues 3D axis-angle rotation and zero-allocation JOML helpers for tilted rings/shards.
 */
public final class Vec3Math {
    private Vec3Math() {
    }

    /**
     * Rotates vector {@code (vx, vy, vz)} around unit axis {@code (kx, ky, kz)} by {@code angleDeg}
     * using Rodrigues' rotation formula, writing the result into {@code out}.
     */
    public static Vector3f rotateRodrigues(
            float vx, float vy, float vz,
            float kx, float ky, float kz,
            float angleDeg,
            Vector3f out
    ) {
        float cos = TrigLut.cosDeg(angleDeg);
        float sin = TrigLut.sinDeg(angleDeg);
        float oneMinusCos = 1.0f - cos;

        float dot = kx * vx + ky * vy + kz * vz;
        float cx = ky * vz - kz * vy;
        float cy = kz * vx - kx * vz;
        float cz = kx * vy - ky * vx;

        out.set(
                vx * cos + cx * sin + kx * dot * oneMinusCos,
                vy * cos + cy * sin + ky * dot * oneMinusCos,
                vz * cos + cz * sin + kz * dot * oneMinusCos
        );
        return out;
    }

    /**
     * Computes a local ring point in XZ, applies Rodrigues tilt around a unit axis, and writes into {@code out}.
     */
    public static Vector3f tiltedRingPoint(
            float radius,
            float ringAngleDeg,
            float tiltAxisX, float tiltAxisY, float tiltAxisZ,
            float tiltDeg,
            Vector3f out
    ) {
        float lx = TrigLut.cosDeg(ringAngleDeg) * radius;
        float lz = TrigLut.sinDeg(ringAngleDeg) * radius;
        return rotateRodrigues(lx, 0.0f, lz, tiltAxisX, tiltAxisY, tiltAxisZ, tiltDeg, out);
    }

    /**
     * Writes an orientation quaternion representing tilt + local yaw/spin without allocating.
     */
    public static Quaternionf setTiltSpin(
            Quaternionf out,
            float tiltAxisX, float tiltAxisY, float tiltAxisZ,
            float tiltRad,
            float spinYRad
    ) {
        return out.identity()
                .rotateAxis(tiltRad, tiltAxisX, tiltAxisY, tiltAxisZ)
                .rotateY(spinYRad);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
