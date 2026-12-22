package com.vnitpa.compat;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CompatRegistryTest {
    @Test
    void resolvesRenamedParticlesAcross120And121() {
        Set<String> v120 = Set.of("REDSTONE", "EXPLOSION_LARGE", "BLOCK_CRACK", "EXPLOSION_NORMAL", "FIREWORKS_SPARK", "SMOKE_NORMAL");
        Set<String> v121 = Set.of("DUST", "EXPLOSION", "BLOCK", "POOF", "FIREWORK", "SMOKE");

        assertEquals("REDSTONE", CompatRegistry.resolveFirst("DUST", null, s -> v120.contains(s) ? s : null));
        assertEquals("DUST", CompatRegistry.resolveFirst("REDSTONE", null, s -> v121.contains(s) ? s : null));

        assertEquals("EXPLOSION_LARGE", CompatRegistry.resolveFirst("EXPLOSION", null, s -> v120.contains(s) ? s : null));
        assertEquals("EXPLOSION", CompatRegistry.resolveFirst("EXPLOSION_LARGE", null, s -> v121.contains(s) ? s : null));

        assertEquals("BLOCK_CRACK", CompatRegistry.resolveFirst("BLOCK", null, s -> v120.contains(s) ? s : null));
        assertEquals("BLOCK", CompatRegistry.resolveFirst("BLOCK", null, s -> v121.contains(s) ? s : null));

        assertEquals("EXPLOSION_NORMAL", CompatRegistry.resolveFirst("POOF", null, s -> v120.contains(s) ? s : null));
        assertEquals("FIREWORKS_SPARK", CompatRegistry.resolveFirst("FIREWORK", null, s -> v120.contains(s) ? s : null));
    }

    @Test
    void usesFallbackChainAndHandlesMissing() {
        Set<String> minimal = Set.of("CLOUD");
        assertEquals("CLOUD", CompatRegistry.resolveFirst("NONEXISTENT_PARTICLE", new String[]{"END_ROD", "CLOUD"},
                s -> minimal.contains(s) ? s : null));
        assertNull(CompatRegistry.resolveFirst("NONEXISTENT_PARTICLE", new String[]{"MISSING"}, s -> null));
    }

    @Test
    void normalizesLegacyAndDotSoundKeys() {
        assertEquals("entity.enderman.teleport", CompatRegistry.resolveSoundKey("ENTITY_ENDERMAN_TELEPORT", null));
        assertEquals("block.amethyst_block.chime", CompatRegistry.resolveSoundKey("BLOCK_AMETHYST_BLOCK_CHIME", null));
        assertEquals("block.bell.resonate", CompatRegistry.resolveSoundKey("minecraft:block.bell.resonate", null));
        assertEquals("entity.enderman.teleport", CompatRegistry.resolveSoundKey("   ", null));
    }
}
