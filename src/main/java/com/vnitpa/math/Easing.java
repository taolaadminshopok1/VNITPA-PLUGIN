package com.vnitpa.math;

/**
 * Analytical easing curves clamped to [0, 1] input domain.
 */
public final class Easing {
    private static final double C1 = 1.70158;
    private static final double C3 = C1 + 1.0;

    private Easing() {
    }

    public static double clamp01(double t) {
        if (t <= 0.0 || Double.isNaN(t)) {
            return 0.0;
        }
        return Math.min(1.0, t);
    }

    public static double easeInCubic(double t) {
        double x = clamp01(t);
        return x * x * x;
    }

    public static double easeOutExpo(double t) {
        double x = clamp01(t);
        if (x == 0.0) {
            return 0.0;
        }
        if (x == 1.0) {
            return 1.0;
        }
        return 1.0 - Math.pow(2.0, -10.0 * x);
    }

    public static double easeInOutSine(double t) {
        double x = clamp01(t);
        return -(Math.cos(Math.PI * x) - 1.0) * 0.5;
    }

    public static double easeOutBack(double t) {
        double x = clamp01(t);
        double xm1 = x - 1.0;
        return 1.0 + C3 * xm1 * xm1 * xm1 + C1 * xm1 * xm1;
    }

    /**
     * Mechanical stepped ease-out curve for clockwork/astrolabe motion.
     */
    public static double steppedEaseOut(double t, int steps) {
        if (steps <= 1) {
            return easeOutExpo(t);
        }
        double x = clamp01(t);
        double scaled = x * steps;
        int whole = (int) Math.floor(scaled);
        if (whole >= steps) {
            return 1.0;
        }
        double frac = scaled - whole;
        return (whole + easeOutBack(Math.min(1.0, frac * 1.35))) / steps;
    }
}
