package com.vnitpa.config;

import com.vnitpa.vfx.VfxPreset;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Lightweight persistent store for per-player VFX preset selection and opt-out flag.
 */
public final class PlayerPrefs {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, VfxPreset> styles = new HashMap<>();
    private final Set<UUID> vfxDisabled = new HashSet<>();
    private boolean dirty;

    public PlayerPrefs(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
    }

    public void load() {
        styles.clear();
        vfxDisabled.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        var styleSection = cfg.getConfigurationSection("styles");
        if (styleSection != null) {
            for (String key : styleSection.getKeys(false)) {
                try {
                    UUID id = UUID.fromString(key);
                    VfxPreset preset = VfxPreset.parse(styleSection.getString(key));
                    if (preset != null) {
                        styles.put(id, preset);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        for (String key : cfg.getStringList("vfx-disabled")) {
            try {
                vfxDisabled.add(UUID.fromString(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
        dirty = false;
    }

    public void saveIfDirty() {
        if (!dirty) {
            return;
        }
        save();
    }

    public void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            return;
        }
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, VfxPreset> entry : styles.entrySet()) {
            cfg.set("styles." + entry.getKey(), entry.getValue().name());
        }
        cfg.set("vfx-disabled", vfxDisabled.stream().map(UUID::toString).toList());
        try {
            cfg.save(file);
            dirty = false;
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save players.yml: " + e.getMessage());
        }
    }

    public VfxPreset getStyle(UUID uuid, VfxPreset fallback) {
        return styles.getOrDefault(uuid, fallback);
    }

    public void setStyle(UUID uuid, VfxPreset preset) {
        styles.put(uuid, preset);
        dirty = true;
    }

    public boolean isVfxEnabled(UUID uuid) {
        return !vfxDisabled.contains(uuid);
    }

    public boolean toggleVfx(UUID uuid) {
        dirty = true;
        if (vfxDisabled.remove(uuid)) {
            return true;
        }
        vfxDisabled.add(uuid);
        return false;
    }
}
