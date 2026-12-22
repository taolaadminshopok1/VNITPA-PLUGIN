package com.vnitpa.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerrainSnapperTest {
    @Test
    void snapsDownToSlopeWithinRange() {
        // Solid block at y=62, air at y=63+, player baseY=64.0 -> surface is 63.0 (diff = -1.0, inside +/-1.5).
        double y = TerrainSnapper.snapY(0, 64.0, 0, 1.5,
                (x, cy, z) -> cy >= 63,
                (x, cy, z) -> 1.0);
        assertEquals(63.0, y, 1e-9);
    }

    @Test
    void snapsUpToStairOrSlabWithinRange() {
        // Solid slab at y=64 with height 0.5, air above -> surface is 64.5 (+0.5 from baseY=64.0).
        double y = TerrainSnapper.snapY(0, 64.0, 0, 1.5,
                (x, cy, z) -> cy >= 65,
                (x, cy, z) -> cy == 64 ? 0.5 : 1.0);
        assertEquals(64.5, y, 1e-9);
    }

    @Test
    void clampsAndFallsBackWhenSurfaceExceedsRange() {
        // Solid floor at y=59 (surface=60.0), far below baseY=64.0 +/- 1.5.
        double y = TerrainSnapper.snapY(0, 64.0, 0, 1.5,
                (x, cy, z) -> cy >= 60,
                (x, cy, z) -> 1.0);
        assertEquals(64.0, y, 1e-9);
    }

    @Test
    void choosesClosestSurfaceInsideWindow() {
        // Solid ledge at y=62 (surface 63.0, dist 1.0) and overhang at y=65 (surface 66.0, dist 2.0 out of range).
        double y = TerrainSnapper.snapY(0, 64.0, 0, 1.5,
                (x, cy, z) -> cy != 62 && cy != 65,
                (x, cy, z) -> 1.0);
        assertEquals(63.0, y, 1e-9);
    }
}
