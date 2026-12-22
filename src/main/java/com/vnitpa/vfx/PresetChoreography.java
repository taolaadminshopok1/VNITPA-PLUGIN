package com.vnitpa.vfx;

import com.vnitpa.compat.CompatRegistry;
import com.vnitpa.math.Easing;
import com.vnitpa.math.PhaseScheduler.Phase;
import com.vnitpa.math.TerrainSnapper;
import com.vnitpa.math.TrigLut;
import com.vnitpa.math.Vec3Math;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.joml.Vector3f;

/**
 * Six distinct low-GC showcase choreographies covering Charge (0-70%), Implosion (70-100%),
 * Departure Ghost, Arrival Shockwave, and Cancel Fizzle.
 */
public final class PresetChoreography {
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

    private final CompatRegistry compat;
    private final double snapRange;

    // Pre-allocated particle option payloads (reused across all sessions, zero hot-loop allocations).
    private final Particle.DustTransition riftVortex;
    private final Particle.DustOptions riftRing;
    private final Particle.DustOptions sigilGold;
    private final Particle.DustOptions sigilIvory;
    private final Particle.DustOptions solarAmber;
    private final Particle.DustOptions solarCore;
    private final Particle.DustOptions frostCyan;
    private final Particle.DustOptions frostWhite;
    private final Particle.DustOptions phantomTeal;
    private final Particle.DustOptions phantomDark;
    private final Particle.DustOptions chronoBrass;
    private final Particle.DustOptions chronoCopper;

    private final BlockData iceDebris;
    private final BlockData cryingObsidian;
    private final BlockData obsidian;
    private final BlockData amethystBlock;
    private final BlockData goldBlock;
    private final BlockData glowstone;
    private final BlockData orangeGlass;
    private final BlockData yellowGlass;
    private final BlockData packedIce;
    private final BlockData blueIce;
    private final BlockData tintedGlass;
    private final BlockData blackGlass;
    private final BlockData soulLantern;
    private final BlockData copperBlock;

    private final Vector3f scratchVec = new Vector3f();
    private final Location scratchLoc = new Location(null, 0, 0, 0);

    public PresetChoreography(CompatRegistry compat, double snapRange) {
        this.compat = compat;
        this.snapRange = snapRange;

        this.riftVortex = new Particle.DustTransition(Color.fromRGB(0xA855F7), Color.fromRGB(0x0D0618), 1.15f);
        this.riftRing = new Particle.DustOptions(Color.fromRGB(0x7E22CE), 0.9f);
        this.sigilGold = new Particle.DustOptions(Color.fromRGB(0xF5C451), 0.85f);
        this.sigilIvory = new Particle.DustOptions(Color.fromRGB(0xFFF8E7), 0.7f);
        this.solarAmber = new Particle.DustOptions(Color.fromRGB(0xFFB703), 1.0f);
        this.solarCore = new Particle.DustOptions(Color.fromRGB(0xFF6D00), 1.25f);
        this.frostCyan = new Particle.DustOptions(Color.fromRGB(0x7CE8FF), 0.9f);
        this.frostWhite = new Particle.DustOptions(Color.fromRGB(0xE0F7FF), 0.75f);
        this.phantomTeal = new Particle.DustOptions(Color.fromRGB(0x38BDF8), 0.8f);
        this.phantomDark = new Particle.DustOptions(Color.fromRGB(0x0F172A), 1.15f);
        this.chronoBrass = new Particle.DustOptions(Color.fromRGB(0xFBBF24), 0.85f);
        this.chronoCopper = new Particle.DustOptions(Color.fromRGB(0xC2783C), 0.8f);

        this.iceDebris = compat.blockData(Material.PACKED_ICE);
        this.cryingObsidian = compat.blockData(Material.CRYING_OBSIDIAN);
        this.obsidian = compat.blockData(Material.OBSIDIAN);
        this.amethystBlock = compat.blockData(Material.AMETHYST_BLOCK);
        this.goldBlock = compat.blockData(Material.GOLD_BLOCK);
        this.glowstone = compat.blockData(Material.GLOWSTONE);
        this.orangeGlass = compat.blockData(Material.ORANGE_STAINED_GLASS);
        this.yellowGlass = compat.blockData(Material.YELLOW_STAINED_GLASS);
        this.packedIce = compat.blockData(Material.PACKED_ICE);
        this.blueIce = compat.blockData(Material.BLUE_ICE);
        this.tintedGlass = compat.blockData(Material.TINTED_GLASS);
        this.blackGlass = compat.blockData(Material.BLACK_STAINED_GLASS);
        this.soulLantern = compat.blockData(Material.SOUL_LANTERN);
        this.copperBlock = compat.blockData(Material.COPPER_BLOCK);
    }

    public void spawnDisplays(VfxPreset preset, DisplayPool pool, Location anchor) {
        switch (preset) {
            case RIFT -> {
                for (int i = 0; i < 4; i++) {
                    pool.spawnBlock(i, anchor, cryingObsidian);
                }
                for (int i = 4; i < 8; i++) {
                    pool.spawnItem(i, anchor, Material.AMETHYST_SHARD);
                }
                pool.spawnBlock(8, anchor, obsidian);
                pool.spawnBlock(9, anchor, amethystBlock);
            }
            case SIGIL -> {
                for (int i = 0; i < 6; i++) {
                    pool.spawnBlock(i, anchor, goldBlock);
                }
                for (int i = 6; i < 10; i++) {
                    pool.spawnBlock(i, anchor, amethystBlock);
                }
            }
            case SOLAR -> {
                pool.spawnBlock(0, anchor, glowstone);
                pool.spawnBlock(1, anchor, yellowGlass);
                pool.spawnBlock(2, anchor, orangeGlass);
                for (int i = 3; i < 9; i++) {
                    pool.spawnBlock(i, anchor, goldBlock);
                }
            }
            case FROST -> {
                for (int i = 0; i < 6; i++) {
                    pool.spawnBlock(i, anchor, packedIce);
                }
                for (int i = 6; i < 10; i++) {
                    pool.spawnBlock(i, anchor, blueIce);
                }
            }
            case PHANTOM -> {
                for (int i = 0; i < 4; i++) {
                    pool.spawnBlock(i, anchor, tintedGlass);
                }
                for (int i = 4; i < 6; i++) {
                    pool.spawnBlock(i, anchor, blackGlass);
                }
                for (int i = 6; i < 9; i++) {
                    pool.spawnBlock(i, anchor, soulLantern);
                }
            }
            case CHRONO -> {
                for (int i = 0; i < 4; i++) {
                    pool.spawnBlock(i, anchor, copperBlock);
                }
                for (int i = 4; i < 8; i++) {
                    pool.spawnBlock(i, anchor, goldBlock);
                }
                pool.spawnBlock(8, anchor, goldBlock);
                pool.spawnBlock(9, anchor, copperBlock);
            }
        }
    }

    public void updateDisplays(VfxPreset preset, DisplayPool pool, Phase phase, double phaseProgress, double overall, int ageTicks) {
        switch (preset) {
            case RIFT -> animateRift(pool, phase, phaseProgress, ageTicks);
            case SIGIL -> animateSigil(pool, phase, phaseProgress, ageTicks);
            case SOLAR -> animateSolar(pool, phase, phaseProgress, ageTicks);
            case FROST -> animateFrost(pool, phase, phaseProgress, ageTicks);
            case PHANTOM -> animatePhantom(pool, phase, phaseProgress, ageTicks);
            case CHRONO -> animateChrono(pool, phase, phaseProgress, overall, ageTicks);
        }
    }

    public void emitParticles(
            VfxPreset preset,
            World world,
            Location anchor,
            Phase phase,
            double p,
            int ageTicks,
            Player[] viewers,
            int viewerCount,
            double lodScale
    ) {
        if (viewerCount == 0 || world == null) {
            return;
        }
        scratchLoc.setWorld(world);
        switch (preset) {
            case RIFT -> particlesRift(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
            case SIGIL -> particlesSigil(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
            case SOLAR -> particlesSolar(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
            case FROST -> particlesFrost(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
            case PHANTOM -> particlesPhantom(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
            case CHRONO -> particlesChrono(world, anchor, phase, p, ageTicks, viewers, viewerCount, lodScale);
        }
    }

    public void emitArrivalFlash(VfxPreset preset, World world, Location anchor, Player[] viewers, int viewerCount) {
        scratchLoc.setWorld(world);
        scratchLoc.setX(anchor.getX());
        scratchLoc.setY(anchor.getY() + 1.0);
        scratchLoc.setZ(anchor.getZ());
        for (int i = 0; i < viewerCount; i++) {
            compat.spawnFlash(viewers[i], scratchLoc, preset.primaryColor);
        }
    }

    // --- 1. RIFT (Dimensional Tear) ---
    private void animateRift(DisplayPool pool, Phase phase, double p, int tick) {
        float spin = tick * 8.5f;
        float radius;
        float coreScale;
        float shardScale;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(2.1f, 1.35f, e);
            coreScale = Vec3Math.lerp(0.05f, 0.42f, (float) Easing.easeInOutSine(p));
            shardScale = Vec3Math.lerp(0.05f, 0.28f, e);
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            radius = Vec3Math.lerp(1.35f, 0.14f, e);
            coreScale = Vec3Math.lerp(0.42f, 0.08f, e);
            shardScale = Vec3Math.lerp(0.28f, 0.16f, e);
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(0.25f, 2.8f, e);
            coreScale = Math.max(0.001f, Vec3Math.lerp(0.55f, 0.001f, e));
            shardScale = Math.max(0.001f, Vec3Math.lerp(0.32f, 0.001f, e));
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeInCubic(p);
            radius = Vec3Math.lerp(1.1f, 0.08f, e);
            coreScale = Math.max(0.001f, Vec3Math.lerp(0.38f, 0.001f, e));
            shardScale = Math.max(0.001f, Vec3Math.lerp(0.24f, 0.001f, e));
        } else {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.1f, 3.0f, e);
            coreScale = Math.max(0.001f, 0.3f * (1.0f - (float) p));
            shardScale = Math.max(0.001f, 0.22f * (1.0f - (float) p));
        }

        for (int i = 0; i < 4; i++) {
            Vec3Math.tiltedRingPoint(radius, spin + i * 90.0f, 0.94f, 0.0f, 0.34f, 34.0f, scratchVec);
            pool.pos().set(scratchVec.x, 1.15f + scratchVec.y, scratchVec.z);
            pool.scale().set(shardScale * 0.65f, shardScale * 1.9f, shardScale * 0.65f);
            Vec3Math.setTiltSpin(pool.leftRot(), 0.94f, 0.0f, 0.34f, 34.0f * DEG_TO_RAD, (spin + i * 90.0f) * DEG_TO_RAD);
            pool.applyCenteredBlockTransform(i);
        }
        for (int i = 0; i < 4; i++) {
            Vec3Math.tiltedRingPoint(radius * 0.78f, -spin * 1.3f + i * 90.0f + 45.0f, -0.37f, 0.0f, 0.93f, -42.0f, scratchVec);
            pool.pos().set(scratchVec.x, 1.15f + scratchVec.y, scratchVec.z);
            float itemScale = shardScale * 2.1f;
            pool.scale().set(itemScale, itemScale, itemScale);
            Vec3Math.setTiltSpin(pool.leftRot(), -0.37f, 0.0f, 0.93f, -42.0f * DEG_TO_RAD, (-spin * 1.6f) * DEG_TO_RAD);
            pool.applyTransform(4 + i);
        }
        // Collapsing core (outer obsidian + inner amethyst).
        pool.pos().set(0.0f, 1.15f, 0.0f);
        pool.scale().set(coreScale, coreScale, coreScale);
        pool.leftRot().identity().rotateY(tick * 0.22f).rotateX(tick * 0.17f);
        pool.applyCenteredBlockTransform(8);

        pool.pos().set(0.0f, 1.15f, 0.0f);
        float inner = Math.max(0.001f, coreScale * 0.62f);
        pool.scale().set(inner, inner, inner);
        pool.leftRot().identity().rotateY(-tick * 0.35f).rotateZ(tick * 0.2f);
        pool.applyCenteredBlockTransform(9);
    }

    private void particlesRift(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 1.1, "SMOKE", null, scale(10, lod), 0.25, 0.08, viewers, vc);
            emitBurst(w, a, 1.0, "DUST", riftRing, scale(8, lod), 0.35, 0.0, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double ringR = Vec3Math.lerp(0.35, 3.0, Easing.easeOutExpo(p));
            emitGroundRing(w, a, ringR, scale(20, lod), tick * 12, "DUST_COLOR_TRANSITION", riftVortex, viewers, vc);
            emitGroundRing(w, a, ringR * 0.72, scale(14, lod), -tick * 16, "REVERSE_PORTAL", null, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            double ringR = Vec3Math.lerp(1.4, 0.2, Easing.easeInCubic(p));
            emitGroundRing(w, a, ringR, scale(12, lod), -tick * 14, "REVERSE_PORTAL", null, viewers, vc);
            return;
        }
        double ringR = phase == Phase.CHARGE ? 1.55 : Vec3Math.lerp(1.55, 0.25, Easing.easeInCubic(p));
        emitGroundRing(w, a, ringR, scale(14, lod), tick * 9, "DUST_COLOR_TRANSITION", riftVortex, viewers, vc);
        emitHelix(w, a, ringR * 0.85, 2.3, scale(6, lod), tick * 14, "DUST_COLOR_TRANSITION", riftVortex, viewers, vc, 2);
        if (phase == Phase.IMPLODE) {
            emitBurst(w, a, 1.15, "REVERSE_PORTAL", null, scale(8, lod), ringR * 0.6, 0.14, viewers, vc);
        }
    }

    // --- 2. SIGIL (Arcane Rune Circle) ---
    private void animateSigil(DisplayPool pool, Phase phase, double p, int tick) {
        float spin = tick * 4.5f;
        float rOuter;
        float rInner;
        float thick;
        float barLen;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeOutBack(p);
            rOuter = Vec3Math.lerp(0.25f, 1.45f, Math.min(1.05f, e));
            rInner = Vec3Math.lerp(0.15f, 0.82f, e);
            thick = Vec3Math.lerp(0.01f, 0.065f, (float) p);
            barLen = Vec3Math.lerp(0.1f, 1.25f, (float) Easing.easeOutExpo(p));
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            rOuter = Vec3Math.lerp(1.45f, 0.18f, e);
            rInner = Vec3Math.lerp(0.82f, 0.08f, e);
            thick = Vec3Math.lerp(0.065f, 0.04f, e);
            barLen = Vec3Math.lerp(1.25f, 0.45f, e);
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            rOuter = Vec3Math.lerp(0.4f, 2.75f, e);
            rInner = Vec3Math.lerp(0.2f, 1.65f, e);
            thick = Math.max(0.001f, Vec3Math.lerp(0.075f, 0.001f, e));
            barLen = Math.max(0.001f, Vec3Math.lerp(1.35f, 0.2f, e));
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeOutExpo(p);
            rOuter = Vec3Math.lerp(1.4f, 2.1f, e);
            rInner = Vec3Math.lerp(0.8f, 1.2f, e);
            thick = Math.max(0.001f, Vec3Math.lerp(0.055f, 0.001f, e));
            barLen = Math.max(0.001f, Vec3Math.lerp(1.1f, 0.15f, e));
        } else {
            float e = (float) Easing.easeOutExpo(p);
            rOuter = Vec3Math.lerp(1.4f, 2.6f, e);
            rInner = Vec3Math.lerp(0.8f, 1.8f, e);
            thick = Math.max(0.001f, 0.055f * (1.0f - (float) p));
            barLen = Math.max(0.001f, 0.9f * (1.0f - (float) p));
        }

        // 6 outer gilded hexagram bars.
        for (int i = 0; i < 6; i++) {
            float deg = spin + i * 60.0f;
            float rad = deg * DEG_TO_RAD;
            pool.pos().set(TrigLut.cosDeg(deg) * rOuter * 0.65f, 0.14f, TrigLut.sinDeg(deg) * rOuter * 0.65f);
            pool.scale().set(thick, thick * 0.8f, barLen);
            pool.leftRot().identity().rotateY(-rad + (float) (Math.PI * 0.5));
            pool.applyCenteredBlockTransform(i);
        }
        // 4 inner counter-rotating amethyst crosshair bars.
        float lift = phase == Phase.DEPARTURE_GHOST ? (float) (0.25 + p * 1.4) : 0.24f;
        for (int i = 0; i < 4; i++) {
            float deg = -spin * 1.5f + i * 90.0f;
            float rad = deg * DEG_TO_RAD;
            pool.pos().set(TrigLut.cosDeg(deg) * rInner * 0.55f, lift, TrigLut.sinDeg(deg) * rInner * 0.55f);
            pool.scale().set(thick * 0.85f, thick * 0.85f, barLen * 0.68f);
            pool.leftRot().identity().rotateY(-rad);
            pool.applyCenteredBlockTransform(6 + i);
        }
    }

    private void particlesSigil(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 0.8, "END_ROD", null, scale(8, lod), 0.35, 0.08, viewers, vc);
            emitBurst(w, a, 0.4, "SMOKE", null, scale(8, lod), 0.3, 0.04, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double r = Vec3Math.lerp(0.4, 2.9, Easing.easeOutExpo(p));
            emitGroundRing(w, a, r, scale(20, lod), tick * 8, "DUST", sigilGold, viewers, vc);
            emitGroundRing(w, a, r * 0.65, scale(14, lod), -tick * 10, "DUST", sigilIvory, viewers, vc);
            emitBurst(w, a, 0.6, "END_ROD", null, scale(8, lod), 0.4, 0.12, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            emitGroundRing(w, a, Vec3Math.lerp(1.5, 2.2, p), scale(12, lod), tick * 6, "DUST", sigilIvory, viewers, vc);
            return;
        }
        double outerR = phase == Phase.CHARGE ? 1.65 : Vec3Math.lerp(1.65, 0.35, Easing.easeInCubic(p));
        emitGroundRing(w, a, outerR, scale(16, lod), tick * 5, "DUST", sigilGold, viewers, vc);
        emitGroundRing(w, a, outerR * 0.62, scale(10, lod), -tick * 8, "DUST", sigilIvory, viewers, vc);
        // Rising gold-white sparks.
        int sparks = scale(3, lod);
        for (int i = 0; i < sparks; i++) {
            float deg = (tick * 17 + i * 120) % 360;
            scratchLoc.setX(a.getX() + TrigLut.cosDeg(deg) * outerR * 0.8);
            scratchLoc.setY(a.getY() + 0.15 + ((tick * 0.12 + i * 0.5) % 2.1));
            scratchLoc.setZ(a.getZ() + TrigLut.sinDeg(deg) * outerR * 0.8);
            spawnToAll(viewers, vc, "END_ROD", 1, 0.0, 0.0, 0.0, 0.01, null);
        }
    }

    // --- 3. SOLAR (Astral Beam) ---
    private void animateSolar(DisplayPool pool, Phase phase, double p, int tick) {
        float beamW;
        float beamH = 9.5f;
        float haloR;
        float nodeScale;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeOutExpo(p);
            beamW = Vec3Math.lerp(0.03f, 0.28f, (float) Easing.easeInOutSine(p));
            haloR = Vec3Math.lerp(2.2f, 1.35f, e);
            nodeScale = Vec3Math.lerp(0.02f, 0.22f, e);
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            beamW = Vec3Math.lerp(0.28f, 0.58f, e);
            haloR = Vec3Math.lerp(1.35f, 0.22f, e);
            nodeScale = Vec3Math.lerp(0.22f, 0.16f, e);
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            beamW = Math.max(0.001f, Vec3Math.lerp(0.65f, 0.001f, e));
            haloR = Vec3Math.lerp(0.4f, 3.1f, e);
            nodeScale = Math.max(0.001f, Vec3Math.lerp(0.26f, 0.001f, e));
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeOutExpo(p);
            beamW = Math.max(0.001f, Vec3Math.lerp(0.42f, 0.001f, e));
            haloR = Vec3Math.lerp(0.9f, 1.9f, e);
            nodeScale = Math.max(0.001f, Vec3Math.lerp(0.18f, 0.001f, e));
        } else {
            float e = (float) Easing.easeOutExpo(p);
            beamW = Math.max(0.001f, 0.22f * (1.0f - (float) p));
            haloR = Vec3Math.lerp(1.2f, 2.8f, e);
            nodeScale = Math.max(0.001f, 0.16f * (1.0f - (float) p));
        }

        // Core sky beam layers.
        pool.pos().set(0.0f, beamH * 0.5f, 0.0f);
        pool.scale().set(beamW, beamH, beamW);
        pool.leftRot().identity().rotateY(tick * 0.08f);
        pool.applyCenteredBlockTransform(0);

        pool.pos().set(0.0f, beamH * 0.5f, 0.0f);
        pool.scale().set(beamW * 1.45f, beamH, beamW * 1.45f);
        pool.leftRot().identity().rotateY(-tick * 0.11f + 0.78f);
        pool.applyCenteredBlockTransform(1);

        pool.pos().set(0.0f, beamH * 0.5f, 0.0f);
        pool.scale().set(beamW * 1.95f, beamH * 0.9f, beamW * 1.95f);
        pool.leftRot().identity().rotateY(tick * 0.05f + 0.39f);
        pool.applyCenteredBlockTransform(2);

        // 6 orbiting golden halo nodes.
        for (int i = 0; i < 6; i++) {
            float deg = tick * 6.5f + i * 60.0f;
            float bob = TrigLut.sinDeg(tick * 9 + i * 60) * 0.18f;
            pool.pos().set(TrigLut.cosDeg(deg) * haloR, 0.55f + bob, TrigLut.sinDeg(deg) * haloR);
            pool.scale().set(nodeScale, nodeScale * 1.3f, nodeScale);
            pool.leftRot().identity().rotateY(-deg * DEG_TO_RAD).rotateX(0.35f);
            pool.applyCenteredBlockTransform(3 + i);
        }
    }

    private void particlesSolar(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 1.0, "SMOKE", null, scale(10, lod), 0.35, 0.06, viewers, vc);
            emitBurst(w, a, 0.6, "DUST", solarAmber, scale(8, lod), 0.4, 0.0, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double r = Vec3Math.lerp(0.35, 3.2, Easing.easeOutExpo(p));
            emitGroundRing(w, a, r, scale(22, lod), tick * 10, "DUST", solarAmber, viewers, vc);
            emitGroundRing(w, a, r * 0.78, scale(14, lod), -tick * 8, "FLAME", null, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            emitGroundRing(w, a, Vec3Math.lerp(0.8, 2.0, p), scale(12, lod), tick * 6, "DUST", solarCore, viewers, vc);
            return;
        }
        double r = phase == Phase.CHARGE ? 1.45 : Vec3Math.lerp(1.45, 0.25, Easing.easeInCubic(p));
        emitGroundRing(w, a, r, scale(16, lod), tick * 6, "DUST", solarAmber, viewers, vc);
        emitGroundRing(w, a, r * 0.55, scale(8, lod), -tick * 12, "FLAME", null, viewers, vc);
        // Vertical converging sky sparks.
        int count = scale(4, lod);
        for (int i = 0; i < count; i++) {
            float deg = (tick * 21 + i * 90) % 360;
            scratchLoc.setX(a.getX() + TrigLut.cosDeg(deg) * r * 0.32);
            scratchLoc.setY(a.getY() + 0.5 + (i * 1.4 + (tick * 0.25) % 1.4));
            scratchLoc.setZ(a.getZ() + TrigLut.sinDeg(deg) * r * 0.32);
            spawnToAll(viewers, vc, "DUST", 1, 0.0, 0.0, 0.0, 0.0, solarCore);
        }
    }

    // --- 4. FROST (Cryo Domain) ---
    private void animateFrost(DisplayPool pool, Phase phase, double p, int tick) {
        float spin = tick * 5.0f;
        float radius;
        float spikeH;
        float tiltOut;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeOutBack(p);
            radius = Vec3Math.lerp(2.0f, 1.35f, Math.min(1.0f, e));
            spikeH = Vec3Math.lerp(0.05f, 1.15f, (float) Easing.easeOutExpo(p));
            tiltOut = -0.45f;
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            radius = Vec3Math.lerp(1.35f, 0.22f, e);
            spikeH = Vec3Math.lerp(1.15f, 0.85f, e);
            tiltOut = Vec3Math.lerp(-0.45f, 0.28f, e);
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(0.35f, 2.9f, e);
            spikeH = Math.max(0.001f, Vec3Math.lerp(0.9f, 0.001f, e));
            tiltOut = 0.85f;
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.0f, 2.3f, e);
            spikeH = Math.max(0.001f, Vec3Math.lerp(0.75f, 0.001f, e));
            tiltOut = 0.6f;
        } else {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.2f, 2.8f, e);
            spikeH = Math.max(0.001f, 0.65f * (1.0f - (float) p));
            tiltOut = 0.7f;
        }

        // 6 tilted packed-ice crystal spikes.
        for (int i = 0; i < 6; i++) {
            float deg = spin + i * 60.0f;
            float rad = deg * DEG_TO_RAD;
            pool.pos().set(TrigLut.cosDeg(deg) * radius, 0.85f, TrigLut.sinDeg(deg) * radius);
            float w = Math.max(0.001f, spikeH * 0.22f);
            pool.scale().set(w, spikeH, w);
            pool.leftRot().identity().rotateY(-rad).rotateZ(tiltOut);
            pool.applyCenteredBlockTransform(i);
        }
        // 4 inner blue-ice diamond prism shards.
        float innerR = radius * 0.56f;
        float ds = Math.max(0.001f, spikeH * 0.28f);
        for (int i = 0; i < 4; i++) {
            float deg = -spin * 1.4f + i * 90.0f + 45.0f;
            pool.pos().set(TrigLut.cosDeg(deg) * innerR, 1.35f + TrigLut.sinDeg(tick * 8 + i * 90) * 0.2f, TrigLut.sinDeg(deg) * innerR);
            pool.scale().set(ds, ds * 1.4f, ds);
            pool.leftRot().identity().rotateY(tick * 0.14f).rotateX(0.78f).rotateZ(0.78f);
            pool.applyCenteredBlockTransform(6 + i);
        }
    }

    private void particlesFrost(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 1.0, "BLOCK", iceDebris, scale(12, lod), 0.4, 0.12, viewers, vc);
            emitBurst(w, a, 0.8, "SNOWFLAKE", null, scale(8, lod), 0.35, 0.05, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double r = Vec3Math.lerp(0.3, 2.8, Easing.easeOutExpo(p));
            emitGroundRing(w, a, r, scale(18, lod), tick * 9, "DUST", frostCyan, viewers, vc);
            if (p < 0.35) {
                emitBurst(w, a, 1.0, "BLOCK", iceDebris, scale(16, lod), 0.55, 0.16, viewers, vc);
            }
            emitBurst(w, a, 1.1, "SNOWFLAKE", null, scale(8, lod), r * 0.45, 0.05, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            emitBurst(w, a, 1.0, "BLOCK", iceDebris, scale(8, lod), 0.45, 0.1, viewers, vc);
            emitGroundRing(w, a, Vec3Math.lerp(1.2, 2.2, p), scale(10, lod), tick * 6, "DUST", frostWhite, viewers, vc);
            return;
        }
        double r = phase == Phase.CHARGE ? 1.45 : Vec3Math.lerp(1.45, 0.25, Easing.easeInCubic(p));
        emitGroundRing(w, a, r, scale(14, lod), tick * 7, "DUST", frostCyan, viewers, vc);
        // Double-helix frost mist.
        emitHelix(w, a, r * 0.78, 2.2, scale(6, lod), tick * 12, "SNOWFLAKE", null, viewers, vc, 2);
        emitHelix(w, a, r * 0.78, 2.2, scale(4, lod), tick * 12 + 90, "DUST", frostWhite, viewers, vc, 2);
    }

    // --- 5. PHANTOM (Wraith Slipstream) ---
    private void animatePhantom(DisplayPool pool, Phase phase, double p, int tick) {
        float spin = tick * 7.0f;
        float radius;
        float vaneH;
        float lift = 0.0f;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeInOutSine(p);
            radius = Vec3Math.lerp(1.9f, 1.15f, e);
            vaneH = Vec3Math.lerp(0.08f, 1.55f, e);
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            radius = Vec3Math.lerp(1.15f, 0.15f, e);
            vaneH = Vec3Math.lerp(1.55f, 0.7f, e);
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(0.25f, 2.5f, e);
            vaneH = Math.max(0.001f, Vec3Math.lerp(1.6f, 0.001f, e));
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeInOutSine(p);
            radius = Vec3Math.lerp(0.85f, 1.75f, e);
            vaneH = Math.max(0.001f, Vec3Math.lerp(1.35f, 0.001f, e));
            lift = e * 1.45f;
        } else {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.0f, 2.4f, e);
            vaneH = Math.max(0.001f, 0.9f * (1.0f - (float) p));
        }

        // 6 translucent dark-glass afterimage shards.
        for (int i = 0; i < 6; i++) {
            float deg = spin + i * 60.0f;
            float lag = i * 0.06f;
            pool.pos().set(TrigLut.cosDeg(deg) * radius, 0.95f + lift + lag, TrigLut.sinDeg(deg) * radius);
            pool.scale().set(0.08f + vaneH * 0.08f, vaneH, Math.max(0.001f, 0.42f * (vaneH > 0.05f ? 1.0f : 0.01f)));
            pool.leftRot().identity().rotateY(-deg * DEG_TO_RAD).rotateX(0.18f * (i % 2 == 0 ? 1 : -1));
            pool.applyCenteredBlockTransform(i);
        }
        // 3 orbiting soul lanterns.
        float ls = Math.max(0.001f, vaneH * 0.24f);
        for (int i = 0; i < 3; i++) {
            float deg = -spin * 1.3f + i * 120.0f;
            pool.pos().set(TrigLut.cosDeg(deg) * (radius * 0.72f), 1.15f + lift + TrigLut.sinDeg(tick * 11 + i * 120) * 0.35f, TrigLut.sinDeg(deg) * (radius * 0.72f));
            pool.scale().set(ls, ls, ls);
            pool.leftRot().identity().rotateY(deg * DEG_TO_RAD);
            pool.applyCenteredBlockTransform(6 + i);
        }
    }

    private void particlesPhantom(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 1.0, "SQUID_INK", null, scale(10, lod), 0.35, 0.05, viewers, vc);
            emitBurst(w, a, 0.9, "SOUL", null, scale(6, lod), 0.3, 0.04, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double r = Vec3Math.lerp(0.3, 2.7, Easing.easeOutExpo(p));
            emitGroundRing(w, a, r, scale(16, lod), tick * 12, "SOUL_FIRE_FLAME", null, viewers, vc);
            emitBurst(w, a, 1.0, "SCULK_CHARGE_POP", null, scale(8, lod), 0.45, 0.06, viewers, vc);
            emitBurst(w, a, 0.9, "SQUID_INK", null, scale(6, lod), 0.5, 0.05, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            emitBurst(w, a, 1.1 + p * 0.8, "SOUL", null, scale(6, lod), 0.35, 0.03, viewers, vc);
            emitBurst(w, a, 1.0, "SQUID_INK", null, scale(6, lod), 0.4, 0.02, viewers, vc);
            return;
        }
        double r = phase == Phase.CHARGE ? 1.35 : Vec3Math.lerp(1.35, 0.25, Easing.easeInCubic(p));
        emitGroundRing(w, a, r, scale(12, lod), tick * 8, "DUST", phantomDark, viewers, vc);
        emitHelix(w, a, r * 0.85, 2.0, scale(6, lod), -tick * 15, "SOUL_FIRE_FLAME", null, viewers, vc, 2);
        emitBurst(w, a, 1.0, "SMOKE", null, scale(4, lod), 0.45, 0.015, viewers, vc);
        if (phase == Phase.IMPLODE) {
            emitBurst(w, a, 1.1, "DUST", phantomTeal, scale(5, lod), 0.35, 0.0, viewers, vc);
        }
    }

    // --- 6. CHRONO (Clockwork Shift) ---
    private void animateChrono(DisplayPool pool, Phase phase, double p, double overall, int tick) {
        double stepped = Easing.steppedEaseOut(phase == Phase.CHARGE ? p : (phase == Phase.IMPLODE ? p : overall), 12);
        float clockAngleDeg = (float) (stepped * 360.0);
        float radius;
        float barThick;
        if (phase == Phase.CHARGE) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(0.5f, 1.45f, e);
            barThick = Vec3Math.lerp(0.02f, 0.08f, e);
        } else if (phase == Phase.IMPLODE) {
            float e = (float) Easing.easeInCubic(p);
            radius = Vec3Math.lerp(1.45f, 0.25f, e);
            barThick = Vec3Math.lerp(0.08f, 0.05f, e);
            clockAngleDeg *= 2.0f;
        } else if (phase == Phase.ARRIVAL) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(0.35f, 2.75f, e);
            barThick = Math.max(0.001f, Vec3Math.lerp(0.09f, 0.001f, e));
            clockAngleDeg = (float) (e * 180.0);
        } else if (phase == Phase.DEPARTURE_GHOST) {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.3f, 2.0f, e);
            barThick = Math.max(0.001f, Vec3Math.lerp(0.07f, 0.001f, e));
            clockAngleDeg = (float) (-e * 360.0);
        } else {
            float e = (float) Easing.easeOutExpo(p);
            radius = Vec3Math.lerp(1.3f, 2.5f, e);
            barThick = Math.max(0.001f, 0.06f * (1.0f - (float) p));
        }

        // 4 outer copper astrolabe rim bars (tilted 24 deg).
        for (int i = 0; i < 4; i++) {
            float deg = clockAngleDeg * 0.5f + i * 90.0f;
            Vec3Math.tiltedRingPoint(radius, deg, 1.0f, 0.0f, 0.0f, 24.0f, scratchVec);
            pool.pos().set(scratchVec.x, 1.05f + scratchVec.y, scratchVec.z);
            pool.scale().set(barThick, barThick, Math.max(0.001f, radius * 0.95f));
            Vec3Math.setTiltSpin(pool.leftRot(), 1.0f, 0.0f, 0.0f, 24.0f * DEG_TO_RAD, (-deg) * DEG_TO_RAD);
            pool.applyCenteredBlockTransform(i);
        }
        // 4 golden horizontal clock dial ticks (counter-stepping).
        for (int i = 0; i < 4; i++) {
            float deg = -clockAngleDeg + i * 90.0f + 45.0f;
            pool.pos().set(TrigLut.cosDeg(deg) * radius * 0.85f, 0.22f, TrigLut.sinDeg(deg) * radius * 0.85f);
            pool.scale().set(barThick * 0.9f, barThick * 0.9f, Math.max(0.001f, radius * 0.42f));
            pool.leftRot().identity().rotateY(-deg * DEG_TO_RAD);
            pool.applyCenteredBlockTransform(4 + i);
        }
        // 2 mechanical clock hands (hour + minute 1:4 ratio).
        float minuteDeg = clockAngleDeg * 2.0f;
        float hourDeg = clockAngleDeg * 0.5f;
        pool.pos().set(TrigLut.cosDeg(minuteDeg) * radius * 0.36f, 0.25f, TrigLut.sinDeg(minuteDeg) * radius * 0.36f);
        pool.scale().set(barThick * 0.7f, barThick * 0.55f, Math.max(0.001f, radius * 0.72f));
        pool.leftRot().identity().rotateY(-minuteDeg * DEG_TO_RAD + (float) (Math.PI * 0.5));
        pool.applyCenteredBlockTransform(8);

        pool.pos().set(TrigLut.cosDeg(hourDeg) * radius * 0.24f, 0.30f, TrigLut.sinDeg(hourDeg) * radius * 0.24f);
        pool.scale().set(barThick * 0.95f, barThick * 0.7f, Math.max(0.001f, radius * 0.48f));
        pool.leftRot().identity().rotateY(-hourDeg * DEG_TO_RAD + (float) (Math.PI * 0.5));
        pool.applyCenteredBlockTransform(9);
    }

    private void particlesChrono(World w, Location a, Phase phase, double p, int tick, Player[] viewers, int vc, double lod) {
        if (phase == Phase.CANCEL_FIZZLE) {
            emitBurst(w, a, 0.8, "ELECTRIC_SPARK", null, scale(8, lod), 0.35, 0.1, viewers, vc);
            emitBurst(w, a, 0.5, "SMOKE", null, scale(8, lod), 0.3, 0.04, viewers, vc);
            return;
        }
        if (phase == Phase.ARRIVAL) {
            double r = Vec3Math.lerp(0.35, 2.8, Easing.easeOutExpo(p));
            emitGroundRing(w, a, r, scale(12, lod), tick * 15, "DUST", chronoBrass, viewers, vc);
            emitBurst(w, a, 0.9, "WAX_ON", null, scale(10, lod), 0.55, 0.08, viewers, vc);
            emitBurst(w, a, 1.0, "ELECTRIC_SPARK", null, scale(8, lod), 0.45, 0.1, viewers, vc);
            return;
        }
        if (phase == Phase.DEPARTURE_GHOST) {
            emitGroundRing(w, a, Vec3Math.lerp(1.4, 2.1, p), scale(12, lod), -tick * 15, "DUST", chronoCopper, viewers, vc);
            return;
        }
        double r = phase == Phase.CHARGE ? 1.55 : Vec3Math.lerp(1.55, 0.35, Easing.easeInCubic(p));
        emitGroundRing(w, a, r, scale(12, lod), (tick / 4) * 30, "DUST", chronoBrass, viewers, vc);
        // Reverse-rising sparks (descend or rise backwards).
        int sparks = scale(3, lod);
        for (int i = 0; i < sparks; i++) {
            float deg = (-tick * 15 + i * 120) % 360;
            double h = 2.2 - ((tick * 0.14 + i * 0.7) % 2.1);
            scratchLoc.setX(a.getX() + TrigLut.cosDeg(deg) * r * 0.65);
            scratchLoc.setY(a.getY() + h);
            scratchLoc.setZ(a.getZ() + TrigLut.sinDeg(deg) * r * 0.65);
            spawnToAll(viewers, vc, i == 0 ? "REVERSE_PORTAL" : "WAX_ON", 1, 0.0, 0.0, 0.0, 0.01, null);
        }
    }

    // --- Shared Low-GC Particle Emitters ---
    private void emitGroundRing(
            World world, Location anchor, double radius, int points, int phaseDeg,
            String particleName, Object data, Player[] viewers, int viewerCount
    ) {
        int step = Math.max(1, 360 / Math.max(4, points));
        double cx = anchor.getX();
        double baseY = anchor.getY();
        double cz = anchor.getZ();
        for (int deg = 0; deg < 360; deg += step) {
            int angle = deg + phaseDeg;
            double px = cx + TrigLut.cosDeg(angle) * radius;
            double pz = cz + TrigLut.sinDeg(angle) * radius;
            double py = TerrainSnapper.snapWorldY(world, px, baseY, pz, snapRange);
            scratchLoc.setX(px);
            scratchLoc.setY(py);
            scratchLoc.setZ(pz);
            spawnToAll(viewers, viewerCount, particleName, 1, 0.0, 0.0, 0.0, 0.0, data);
        }
    }

    private void emitHelix(
            World world, Location anchor, double radius, double height, int points, int phaseDeg,
            String particleName, Object data, Player[] viewers, int viewerCount, int strands
    ) {
        double cx = anchor.getX();
        double baseY = anchor.getY();
        double cz = anchor.getZ();
        for (int i = 0; i < points; i++) {
            double frac = (double) i / Math.max(1, points);
            double py = baseY + 0.1 + frac * height;
            int strandOffset = (360 / Math.max(1, strands)) * (i % Math.max(1, strands));
            int angle = phaseDeg + (int) (frac * 240.0) + strandOffset;
            scratchLoc.setX(cx + TrigLut.cosDeg(angle) * radius);
            scratchLoc.setY(py);
            scratchLoc.setZ(cz + TrigLut.sinDeg(angle) * radius);
            spawnToAll(viewers, viewerCount, particleName, 1, 0.0, 0.0, 0.0, 0.0, data);
        }
    }

    private void emitBurst(
            World world, Location anchor, double yOffset,
            String particleName, Object data, int count, double spread, double extra,
            Player[] viewers, int viewerCount
    ) {
        scratchLoc.setWorld(world);
        scratchLoc.setX(anchor.getX());
        scratchLoc.setY(anchor.getY() + yOffset);
        scratchLoc.setZ(anchor.getZ());
        spawnToAll(viewers, viewerCount, particleName, count, spread, spread * 0.6, spread, extra, data);
    }

    private void spawnToAll(
            Player[] viewers, int viewerCount,
            String particleName, int count,
            double ox, double oy, double oz, double extra, Object data
    ) {
        for (int i = 0; i < viewerCount; i++) {
            compat.spawnParticle(viewers[i], particleName, scratchLoc, count, ox, oy, oz, extra, data);
        }
    }

    private static int scale(int base, double lod) {
        return Math.max(1, (int) Math.round(base * lod));
    }
}
