package com.vnitpa.math;

import org.bukkit.World;
import org.bukkit.block.Block;

/**
 * Terrain surface snapping within +/- range (default 1.5 blocks) using passability checks
 * so ground rings hug stairs, slabs, and slopes naturally.
 */
public final class TerrainSnapper {
    public static final double DEFAULT_RANGE = 1.5;
    private static final double SURFACE_EPSILON = 0.04;

    @FunctionalInterface
    public interface PassableProbe {
        boolean isPassable(int x, int y, int z);
    }

    @FunctionalInterface
    public interface SurfaceHeightProbe {
        double surfaceOffset(int x, int y, int z);
    }

    private TerrainSnapper() {
    }

    /**
     * Pure testable solver that finds the nearest ground Y within {@code [baseY - range, baseY + range]}.
     * Falls back to {@code baseY} if no solid floor is found inside the search window.
     */
    public static double snapY(
            int blockX,
            double baseY,
            int blockZ,
            double range,
            PassableProbe passable,
            SurfaceHeightProbe surfaceHeight
    ) {
        double safeRange = Math.max(0.0, range);
        double minY = baseY - safeRange;
        double maxY = baseY + safeRange;

        int startY = (int) Math.floor(baseY + 0.01);
        int maxSearchY = (int) Math.floor(maxY);
        int minSearchY = (int) Math.floor(minY - 1.0);

        double bestY = Double.NaN;
        double bestDist = Double.MAX_VALUE;

        for (int y = startY; y >= minSearchY; y--) {
            if (!passable.isPassable(blockX, y, blockZ) && passable.isPassable(blockX, y + 1, blockZ)) {
                double candidate = y + clamp01(surfaceHeight.surfaceOffset(blockX, y, blockZ));
                if (candidate >= minY && candidate <= maxY) {
                    double dist = Math.abs(candidate - baseY);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestY = candidate;
                    }
                    break;
                }
            }
        }

        for (int y = startY + 1; y <= maxSearchY; y++) {
            if (!passable.isPassable(blockX, y, blockZ) && passable.isPassable(blockX, y + 1, blockZ)) {
                double candidate = y + clamp01(surfaceHeight.surfaceOffset(blockX, y, blockZ));
                if (candidate >= minY && candidate <= maxY) {
                    double dist = Math.abs(candidate - baseY);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestY = candidate;
                    }
                    break;
                }
            }
        }

        return Double.isNaN(bestY) ? baseY : clamp(bestY, minY, maxY);
    }

    /**
     * World-backed terrain snap with subtle vertical offset to avoid z-fighting.
     * Only reads already-loaded chunks; returns {@code baseY + SURFACE_EPSILON} if unloaded.
     */
    public static double snapWorldY(World world, double x, double baseY, double z, double range) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
            return baseY + SURFACE_EPSILON;
        }
        int minWorldY = world.getMinHeight();
        int maxWorldY = world.getMaxHeight() - 1;

        double snapped = snapY(
                bx,
                baseY,
                bz,
                range,
                (cx, cy, cz) -> {
                    if (cy < minWorldY || cy > maxWorldY) {
                        return cy > maxWorldY;
                    }
                    return world.getBlockAt(cx, cy, cz).isPassable();
                },
                (cx, cy, cz) -> {
                    if (cy < minWorldY || cy > maxWorldY) {
                        return 1.0;
                    }
                    Block block = world.getBlockAt(cx, cy, cz);
                    var box = block.getBoundingBox();
                    double h = box.getHeight();
                    if (h <= 0.0 || h > 1.0) {
                        return 1.0;
                    }
                    return h;
                }
        );
        return snapped + SURFACE_EPSILON;
    }

    private static double clamp01(double v) {
        if (v < 0.0) {
            return 0.0;
        }
        return Math.min(1.0, v);
    }

    private static double clamp(double v, double min, double max) {
        if (v < min) {
            return min;
        }
        return Math.min(max, v);
    }
}
