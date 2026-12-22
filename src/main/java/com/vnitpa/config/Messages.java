package com.vnitpa.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads {@code messages_en.yml} / {@code messages_vi.yml} and parses {@code &#RRGGBB} + legacy color codes
 * into Adventure components.
 */
public final class Messages {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private final JavaPlugin plugin;
    private YamlConfiguration yaml = new YamlConfiguration();
    private String prefix = "";

    public Messages(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(String language) {
        String lang = "vi".equalsIgnoreCase(language) ? "vi" : "en";
        ensureDefaultFile("messages_en.yml");
        ensureDefaultFile("messages_vi.yml");

        String fileName = "messages_" + lang + ".yml";
        File file = new File(plugin.getDataFolder(), fileName);
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(file);
        try (InputStream in = plugin.getResource(fileName)) {
            if (in != null) {
                loaded.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (Exception ignored) {
        }
        this.yaml = loaded;
        this.prefix = loaded.getString("prefix", "&#7C5CFF[VNITPA] &7");
    }

    private void ensureDefaultFile(String name) {
        File out = new File(plugin.getDataFolder(), name);
        if (!out.exists()) {
            plugin.saveResource(name, false);
        }
    }

    public String raw(String key) {
        return yaml.getString(key, key);
    }

    public String raw(String key, Map<String, String> placeholders) {
        String text = raw(key);
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                text = text.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return text;
    }

    public Component component(String key) {
        return parse(raw(key));
    }

    public Component component(String key, Map<String, String> placeholders) {
        return parse(raw(key, placeholders));
    }

    public void send(CommandSender target, String key) {
        target.sendMessage(parse(prefix + raw(key)));
    }

    public void send(CommandSender target, String key, Map<String, String> placeholders) {
        target.sendMessage(parse(prefix + raw(key, placeholders)));
    }

    public void sendActionBar(Player player, String key, Map<String, String> placeholders) {
        player.sendActionBar(parse(raw(key, placeholders)));
    }

    public void sendTitle(Player player, String titleKey, String subtitleKey, Map<String, String> placeholders,
                          long fadeInMs, long stayMs, long fadeOutMs) {
        Title.Times times = Title.Times.times(
                Duration.ofMillis(fadeInMs),
                Duration.ofMillis(stayMs),
                Duration.ofMillis(fadeOutMs)
        );
        player.showTitle(Title.title(
                parse(raw(titleKey, placeholders)),
                parse(raw(subtitleKey, placeholders)),
                times
        ));
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        String normalized = normalizeHex(input);
        return SERIALIZER.deserialize(normalized).decoration(TextDecoration.ITALIC, false);
    }

    public static String normalizeHex(String input) {
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder(input.length() + 16);
        while (matcher.find()) {
            matcher.appendReplacement(sb, "&#" + matcher.group(1));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
