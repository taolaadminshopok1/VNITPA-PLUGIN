package com.vnitpa.math;

/**
 * Dynamic particle Level-Of-Detail controller reacting to concurrent VFX sessions and server MSPT.
 */
public final class LodController {
    private int softSessionThreshold;
    private int hardSessionThreshold;
    private double softMsptThreshold;
    private double hardMsptThreshold;
    private double minScale;

    public LodController(
            int softSessionThreshold,
            int hardSessionThreshold,
            double softMsptThreshold,
            double hardMsptThreshold,
            double minScale
    ) {
        configure(softSessionThreshold, hardSessionThreshold, softMsptThreshold, hardMsptThreshold, minScale);
    }

    public void configure(
            int softSessionThreshold,
            int hardSessionThreshold,
            double softMsptThreshold,
            double hardMsptThreshold,
            double minScale
    ) {
        this.softSessionThreshold = Math.max(1, softSessionThreshold);
        this.hardSessionThreshold = Math.max(this.softSessionThreshold + 1, hardSessionThreshold);
        this.softMsptThreshold = Math.max(1.0, softMsptThreshold);
        this.hardMsptThreshold = Math.max(this.softMsptThreshold + 1.0, hardMsptThreshold);
        this.minScale = Math.max(0.1, Math.min(1.0, minScale));
    }

    public double computeScale(int activeSessions, double mspt) {
        double sessionScale = linearDrop(activeSessions, softSessionThreshold, hardSessionThreshold);
        double msptScale = linearDrop(mspt, softMsptThreshold, hardMsptThreshold);
        double combined = Math.min(sessionScale, msptScale);
        return Math.max(minScale, Math.min(1.0, combined));
    }

    public int scaleCount(int baseCount, double lodScale) {
        if (baseCount <= 0) {
            return 0;
        }
        return Math.max(1, (int) Math.round(baseCount * lodScale));
    }

    private double linearDrop(double value, double soft, double hard) {
        if (value <= soft) {
            return 1.0;
        }
        if (value >= hard) {
            return minScale;
        }
        double t = (value - soft) / (hard - soft);
        return Vec3Math.lerp(1.0, minScale, t);
    }
}
