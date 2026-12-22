package com.vnitpa.math;

/**
 * Precomputed 360-step sine and cosine lookup table to avoid trig calls in hot VFX loops.
 */
public final class TrigLut {
    public static final int STEPS = 360;
    private static final float[] SIN = new float[STEPS];
    private static final float[] COS = new float[STEPS];
    private static final double RAD_TO_INDEX = STEPS / (Math.PI * 2.0);

    static {
        for (int i = 0; i < STEPS; i++) {
            double rad = (i * Math.PI * 2.0) / STEPS;
            SIN[i] = (float) Math.sin(rad);
            COS[i] = (float) Math.cos(rad);
        }
    }

    private TrigLut() {
    }

    public static int wrapIndex(int degrees) {
        int idx = degrees % STEPS;
        return idx < 0 ? idx + STEPS : idx;
    }

    public static float sinDeg(int degrees) {
        return SIN[wrapIndex(degrees)];
    }

    public static float cosDeg(int degrees) {
        return COS[wrapIndex(degrees)];
    }

    public static float sinDeg(double degrees) {
        return SIN[wrapIndex((int) Math.floor(degrees))];
    }

    public static float cosDeg(double degrees) {
        return COS[wrapIndex((int) Math.floor(degrees))];
    }

    public static float sinRad(double radians) {
        return SIN[wrapIndex((int) Math.floor(radians * RAD_TO_INDEX))];
    }

    public static float cosRad(double radians) {
        return COS[wrapIndex((int) Math.floor(radians * RAD_TO_INDEX))];
    }
}
