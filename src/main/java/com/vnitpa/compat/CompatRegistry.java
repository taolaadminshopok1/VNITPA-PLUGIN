package com.vnitpa.compat;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Cross-version compatibility layer for Paper/Purpur 1.20.4 - 1.21.x.
 * <p>
 * Resolves renamed {@link Particle} enum constants via lookup tables and fallback chains,
 * and dispatches sounds solely via canonical string resource keys to avoid the 1.21.3+
 * {@code org.bukkit.Sound} enum-to-interface {@code IncompatibleClassChangeError}.
 */
public final class CompatRegistry {
    private static final Map<String, String[]> PARTICLE_ALIASES;
    private static final Map<String, String> SOUND_KEY_MAP;

    static {
        Map<String, String[]> particles = new HashMap<>();
        particles.put("DUST", new String[]{"DUST", "REDSTONE"});
        particles.put("REDSTONE", new String[]{"DUST", "REDSTONE"});
        particles.put("EXPLOSION", new String[]{"EXPLOSION", "EXPLOSION_LARGE", "POOF", "EXPLOSION_NORMAL"});
        particles.put("EXPLOSION_LARGE", new String[]{"EXPLOSION", "EXPLOSION_LARGE", "POOF", "EXPLOSION_NORMAL"});
        particles.put("EXPLOSION_EMITTER", new String[]{"EXPLOSION_EMITTER", "EXPLOSION_HUGE", "EXPLOSION", "EXPLOSION_LARGE"});
        particles.put("POOF", new String[]{"POOF", "EXPLOSION_NORMAL", "CLOUD"});
        particles.put("FIREWORK", new String[]{"FIREWORK", "FIREWORKS_SPARK", "END_ROD"});
        particles.put("BLOCK", new String[]{"BLOCK", "BLOCK_CRACK", "BLOCK_DUST", "CLOUD"});
        particles.put("SMOKE", new String[]{"SMOKE", "SMOKE_NORMAL", "LARGE_SMOKE", "SMOKE_LARGE"});
        particles.put("LARGE_SMOKE", new String[]{"LARGE_SMOKE", "SMOKE_LARGE", "SMOKE", "SMOKE_NORMAL"});
        particles.put("ENCHANT", new String[]{"ENCHANT", "ENCHANTMENT_TABLE", "PORTAL"});
        particles.put("ENCHANTED_HIT", new String[]{"ENCHANTED_HIT", "CRIT_MAGIC", "CRIT"});
        particles.put("EFFECT", new String[]{"EFFECT", "SPELL", "END_ROD"});
        particles.put("INSTANT_EFFECT", new String[]{"INSTANT_EFFECT", "SPELL_INSTANT", "END_ROD"});
        particles.put("ENTITY_EFFECT", new String[]{"ENTITY_EFFECT", "SPELL_MOB", "PORTAL"});
        particles.put("WITCH", new String[]{"WITCH", "SPELL_WITCH", "PORTAL"});
        particles.put("TOTEM_OF_UNDYING", new String[]{"TOTEM_OF_UNDYING", "TOTEM", "END_ROD"});
        particles.put("FLASH", new String[]{"FLASH", "END_ROD"});
        particles.put("DUST_COLOR_TRANSITION", new String[]{"DUST_COLOR_TRANSITION", "DUST", "REDSTONE"});
        particles.put("PORTAL", new String[]{"PORTAL", "REVERSE_PORTAL"});
        particles.put("REVERSE_PORTAL", new String[]{"REVERSE_PORTAL", "PORTAL"});
        particles.put("END_ROD", new String[]{"END_ROD", "FIREWORK", "FIREWORKS_SPARK"});
        particles.put("SOUL_FIRE_FLAME", new String[]{"SOUL_FIRE_FLAME", "SOUL", "FLAME"});
        particles.put("SOUL", new String[]{"SOUL", "SOUL_FIRE_FLAME", "SMOKE", "SMOKE_NORMAL"});
        particles.put("SQUID_INK", new String[]{"SQUID_INK", "LARGE_SMOKE", "SMOKE_LARGE", "SMOKE"});
        particles.put("SNOWFLAKE", new String[]{"SNOWFLAKE", "CLOUD", "END_ROD"});
        particles.put("ELECTRIC_SPARK", new String[]{"ELECTRIC_SPARK", "END_ROD", "CRIT"});
        particles.put("WAX_ON", new String[]{"WAX_ON", "ELECTRIC_SPARK", "END_ROD"});
        particles.put("SCULK_CHARGE_POP", new String[]{"SCULK_CHARGE_POP", "SOUL", "PORTAL"});
        particles.put("FLAME", new String[]{"FLAME", "END_ROD"});
        particles.put("CLOUD", new String[]{"CLOUD", "POOF", "EXPLOSION_NORMAL"});
        particles.put("CRIT", new String[]{"CRIT", "END_ROD"});
        PARTICLE_ALIASES = Collections.unmodifiableMap(particles);

        Map<String, String> sounds = new HashMap<>();
        sounds.put("ENTITY_ENDERMAN_TELEPORT", "entity.enderman.teleport");
        sounds.put("ENTITY_ENDERMAN_AMBIENT", "entity.enderman.ambient");
        sounds.put("BLOCK_PORTAL_TRIGGER", "block.portal.trigger");
        sounds.put("BLOCK_PORTAL_AMBIENT", "block.portal.ambient");
        sounds.put("BLOCK_AMETHYST_BLOCK_CHIME", "block.amethyst_block.chime");
        sounds.put("BLOCK_AMETHYST_CLUSTER_BREAK", "block.amethyst_cluster.break");
        sounds.put("BLOCK_BEACON_AMBIENT", "block.beacon.ambient");
        sounds.put("BLOCK_BEACON_ACTIVATE", "block.beacon.activate");
        sounds.put("BLOCK_BEACON_POWER_SELECT", "block.beacon.power_select");
        sounds.put("BLOCK_BEACON_DEACTIVATE", "block.beacon.deactivate");
        sounds.put("BLOCK_GLASS_BREAK", "block.glass.break");
        sounds.put("BLOCK_RESPAWN_ANCHOR_CHARGE", "block.respawn_anchor.charge");
        sounds.put("BLOCK_RESPAWN_ANCHOR_DEPLETE", "block.respawn_anchor.deplete");
        sounds.put("BLOCK_ENCHANTMENT_TABLE_USE", "block.enchantment_table.use");
        sounds.put("BLOCK_FIRE_EXTINGUISH", "block.fire.extinguish");
        sounds.put("BLOCK_BELL_USE", "block.bell.use");
        sounds.put("BLOCK_BELL_RESONATE", "block.bell.resonate");
        sounds.put("BLOCK_POWDER_SNOW_BREAK", "block.powder_snow.break");
        sounds.put("BLOCK_SCULK_CHARGE", "block.sculk.spread");
        sounds.put("BLOCK_WARDEN_HEARTBEAT", "entity.warden.heartbeat");
        sounds.put("ENTITY_EVOKER_PREPARE_SUMMON", "entity.evoker.prepare_summon");
        sounds.put("ENTITY_ILLUSIONER_MIRROR_MOVE", "entity.illusioner.mirror_move");
        sounds.put("ENTITY_ILLUSIONER_CAST_SPELL", "entity.illusioner.cast_spell");
        sounds.put("ENTITY_WARDEN_SONIC_BOOM", "entity.warden.sonic_boom");
        sounds.put("ENTITY_PHANTOM_FLAP", "entity.phantom.flap");
        sounds.put("ENTITY_PHANTOM_AMBIENT", "entity.phantom.ambient");
        sounds.put("ENTITY_PLAYER_LEVELUP", "entity.player.levelup");
        sounds.put("ENTITY_GENERIC_EXPLODE", "entity.generic.explode");
        sounds.put("ENTITY_FIREWORK_ROCKET_BLAST", "entity.firework_rocket.blast");
        sounds.put("ENTITY_BLAZE_AMBIENT", "entity.blaze.ambient");
        sounds.put("ENTITY_VEX_CHARGE", "entity.vex.charge");
        sounds.put("ITEM_TRIDENT_THUNDER", "item.trident.thunder");
        sounds.put("ITEM_CHORUS_FRUIT_TELEPORT", "item.chorus_fruit.teleport");
        sounds.put("UI_BUTTON_CLICK", "ui.button.click");
        SOUND_KEY_MAP = Collections.unmodifiableMap(sounds);
    }

    private final Map<String, Particle> particleCache = new HashMap<>();
    private final Map<String, BlockData> blockDataCache = new HashMap<>();

    public void warmUp() {
        for (String key : PARTICLE_ALIASES.keySet()) {
            particle(key);
        }
    }

    /**
     * Pure testable alias resolution that picks the first candidate present in {@code resolver}.
     */
    public static <T> T resolveFirst(String canonicalName, String[] fallbacks, Function<String, T> resolver) {
        if (canonicalName != null) {
            String upper = canonicalName.toUpperCase(Locale.ROOT);
            String[] aliases = PARTICLE_ALIASES.get(upper);
            if (aliases != null) {
                for (String alias : aliases) {
                    T found = safeApply(resolver, alias);
                    if (found != null) {
                        return found;
                    }
                }
            } else {
                T direct = safeApply(resolver, upper);
                if (direct != null) {
                    return direct;
                }
            }
        }
        if (fallbacks != null) {
            for (String fb : fallbacks) {
                T found = safeApply(resolver, fb);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Resolves a canonical lowercase Minecraft sound key (e.g. {@code entity.enderman.teleport})
     * from either a dot-key or legacy Bukkit enum name.
     */
    public static String resolveSoundKey(String nameOrKey, String fallbackKey) {
        String resolved = lookupSoundKey(nameOrKey);
        if (resolved != null) {
            return resolved;
        }
        String fb = lookupSoundKey(fallbackKey);
        return fb != null ? fb : "entity.enderman.teleport";
    }

    private static String lookupSoundKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.indexOf('.') >= 0) {
            String clean = trimmed.startsWith("minecraft:") ? trimmed.substring("minecraft:".length()) : trimmed;
            return clean.toLowerCase(Locale.ROOT);
        }
        String upper = trimmed.toUpperCase(Locale.ROOT);
        String mapped = SOUND_KEY_MAP.get(upper);
        if (mapped != null) {
            return mapped;
        }
        return upper.toLowerCase(Locale.ROOT).replace('_', '.');
    }

    private static <T> T safeApply(Function<String, T> fn, String key) {
        try {
            return fn.apply(key);
        } catch (IllegalArgumentException | LinkageError ignored) {
            return null;
        }
    }

    public Particle particle(String canonicalName) {
        Particle cached = particleCache.get(canonicalName);
        if (cached != null) {
            return cached;
        }
        Particle resolved = resolveFirst(canonicalName, new String[]{"END_ROD", "CLOUD"}, Particle::valueOf);
        if (resolved != null) {
            particleCache.put(canonicalName, resolved);
        }
        return resolved;
    }

    public BlockData blockData(Material material) {
        if (material == null || !material.isBlock()) {
            return Material.STONE.createBlockData();
        }
        return blockDataCache.computeIfAbsent(material.name(), ignored -> material.createBlockData());
    }

    public void spawnParticle(
            Player viewer,
            String canonicalName,
            Location loc,
            int count,
            double ox, double oy, double oz,
            double extra,
            Object data
    ) {
        Particle particle = particle(canonicalName);
        if (particle == null) {
            return;
        }
        Class<?> expected = particle.getDataType();
        if (expected == Void.class) {
            viewer.spawnParticle(particle, loc, count, ox, oy, oz, extra);
        } else if (data != null && expected.isInstance(data)) {
            viewer.spawnParticle(particle, loc, count, ox, oy, oz, extra, data);
        } else if (expected == Color.class) {
            // Minecraft 1.21.9+ FLASH requires a Color data argument.
            viewer.spawnParticle(particle, loc, count, ox, oy, oz, extra, Color.WHITE);
        }
    }

    public void spawnFlash(Player viewer, Location loc, Color color) {
        Particle flash = particle("FLASH");
        if (flash == null) {
            return;
        }
        Class<?> expected = flash.getDataType();
        if (expected == Void.class) {
            viewer.spawnParticle(flash, loc, 1, 0.0, 0.0, 0.0, 0.0);
        } else if (expected == Color.class) {
            viewer.spawnParticle(flash, loc, 1, 0.0, 0.0, 0.0, 0.0, color != null ? color : Color.WHITE);
        }
    }

    public void playSound(Player viewer, Location loc, String soundKey, float volume, float pitch) {
        if (volume <= 0.001f) {
            return;
        }
        String key = resolveSoundKey(soundKey, "entity.enderman.teleport");
        float safePitch = Math.max(0.5f, Math.min(2.0f, pitch));
        viewer.playSound(loc, key, SoundCategory.MASTER, volume, safePitch);
    }

    public static String[] getParticleAliases(String canonicalName) {
        String[] aliases = PARTICLE_ALIASES.get(canonicalName.toUpperCase(Locale.ROOT));
        return aliases == null ? new String[0] : aliases.clone();
    }
}
