package com.vnitpa.command;

import com.vnitpa.VniTpaPlugin;
import com.vnitpa.config.Messages;
import com.vnitpa.config.PlayerPrefs;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.gui.StyleGui;
import com.vnitpa.tpa.TpaService;
import com.vnitpa.vfx.VfxManager;
import com.vnitpa.vfx.VfxPreset;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles {@code /vnitpa} (alias {@code /tpavfx}): gui, preview, vfx, reload, status, and style.
 */
public final class VniTpaCommand implements CommandExecutor, TabCompleter {
    private static final String[] USER_SUBS = {"gui", "preview", "vfx"};
    private static final String[] ADMIN_SUBS = {"gui", "preview", "vfx", "reload", "status", "style"};

    private final VniTpaPlugin plugin;
    private final Messages messages;
    private final PlayerPrefs prefs;
    private final VfxManager vfxManager;
    private final TpaService tpaService;
    private final StyleGui styleGui;
    private PluginConfig config;

    public VniTpaCommand(
            VniTpaPlugin plugin,
            Messages messages,
            PlayerPrefs prefs,
            VfxManager vfxManager,
            TpaService tpaService,
            StyleGui styleGui,
            PluginConfig config
    ) {
        this.plugin = plugin;
        this.messages = messages;
        this.prefs = prefs;
        this.vfxManager = vfxManager;
        this.tpaService = tpaService;
        this.styleGui = styleGui;
        this.config = config;
    }

    public void reload(PluginConfig newConfig) {
        this.config = newConfig;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
            if (!(sender instanceof Player player)) {
                messages.send(sender, "errors.player-only");
                return true;
            }
            if (!player.hasPermission("vnitpa.use")) {
                messages.send(player, "errors.no-permission");
                return true;
            }
            styleGui.open(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "vfx" -> {
                if (!(sender instanceof Player player)) {
                    messages.send(sender, "errors.player-only");
                    return true;
                }
                if (!player.hasPermission("vnitpa.use")) {
                    messages.send(player, "errors.no-permission");
                    return true;
                }
                boolean enabled = prefs.toggleVfx(player.getUniqueId());
                prefs.saveIfDirty();
                messages.send(player, enabled ? "vfx.opt-on" : "vfx.opt-off");
            }
            case "preview" -> handlePreview(sender, args);
            case "reload" -> {
                if (!sender.hasPermission("vnitpa.admin")) {
                    messages.send(sender, "errors.no-permission");
                    return true;
                }
                plugin.reloadAll();
                messages.send(sender, "vfx.reloaded");
            }
            case "status" -> {
                if (!sender.hasPermission("vnitpa.admin")) {
                    messages.send(sender, "errors.no-permission");
                    return true;
                }
                messages.send(sender, "vfx.status", Map.of(
                        "sessions", Integer.toString(vfxManager.activeSessions()),
                        "cap", Integer.toString(vfxManager.maxSessions()),
                        "displays", Integer.toString(vfxManager.activeDisplays()),
                        "lod", Integer.toString((int) Math.round(vfxManager.lastLodScale() * 100.0)),
                        "mspt", String.format(Locale.ROOT, "%.1f", Bukkit.getServer().getAverageTickTime()),
                        "pending", Integer.toString(tpaService.store().countPending()),
                        "warmups", Integer.toString(tpaService.activeWarmupCount())
                ));
            }
            case "style" -> handleAdminStyle(sender, args);
            default -> messages.send(sender, "errors.usage-vnitpa");
        }
        return true;
    }

    private void handlePreview(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "errors.player-only");
            return;
        }
        if (!player.hasPermission("vnitpa.preview")) {
            messages.send(player, "errors.no-permission");
            return;
        }
        VfxPreset preset;
        if (args.length < 2) {
            preset = tpaService.resolveEffectivePreset(player);
        } else {
            preset = VfxPreset.parse(args[1]);
            if (preset == null) {
                messages.send(player, "errors.invalid-preset", Map.of(
                        "preset", args[1],
                        "list", VfxPreset.listNames()
                ));
                return;
            }
        }
        if (!player.hasPermission("vnitpa.admin") && !player.hasPermission(preset.permission())) {
            messages.send(player, "errors.style-locked", Map.of("preset", preset.name()));
            return;
        }
        long now = System.currentTimeMillis();
        long leftMs = tpaService.store().remainingPreviewCooldownMs(player.getUniqueId(), now);
        if (!player.hasPermission("vnitpa.admin") && leftMs > 0L) {
            messages.send(player, "errors.preview-cooldown", Map.of("seconds", Long.toString((leftMs + 999L) / 1000L)));
            return;
        }
        if (vfxManager.startPreview(player, preset) == null) {
            messages.send(player, "vfx.preview-limit");
            return;
        }
        tpaService.store().setPreviewCooldown(player.getUniqueId(), now, config.previewCooldownSeconds * 1000L);
        messages.send(player, "vfx.preview-start", Map.of("preset", preset.name()));
    }

    private void handleAdminStyle(CommandSender sender, String[] args) {
        if (!sender.hasPermission("vnitpa.admin")) {
            messages.send(sender, "errors.no-permission");
            return;
        }
        if (args.length < 3) {
            messages.send(sender, "errors.usage-vnitpa");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            messages.send(sender, "errors.player-not-found", Map.of("player", args[1]));
            return;
        }
        VfxPreset preset = VfxPreset.parse(args[2]);
        if (preset == null) {
            messages.send(sender, "errors.invalid-preset", Map.of(
                    "preset", args[2],
                    "list", VfxPreset.listNames()
            ));
            return;
        }
        prefs.setStyle(target.getUniqueId(), preset);
        prefs.saveIfDirty();
        messages.send(sender, "vfx.style-set-admin", Map.of(
                "player", target.getName(),
                "preset", preset.name()
        ));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            String[] pool = sender.hasPermission("vnitpa.admin") ? ADMIN_SUBS : USER_SUBS;
            List<String> out = new ArrayList<>();
            for (String s : pool) {
                if (s.startsWith(prefix)) {
                    out.add(s);
                }
            }
            return out;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && sub.equals("preview")) {
            return presetCompletions(sender, args[1]);
        }
        if (args.length == 2 && sub.equals("style") && sender.hasPermission("vnitpa.admin")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            List<String> out = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    out.add(p.getName());
                }
            }
            return out;
        }
        if (args.length == 3 && sub.equals("style") && sender.hasPermission("vnitpa.admin")) {
            return presetCompletions(sender, args[2]);
        }
        return Collections.emptyList();
    }

    private static List<String> presetCompletions(CommandSender sender, String rawPrefix) {
        String prefix = rawPrefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (VfxPreset preset : VfxPreset.values()) {
            if (!sender.hasPermission("vnitpa.admin") && !sender.hasPermission(preset.permission())) {
                continue;
            }
            String lower = preset.name().toLowerCase(Locale.ROOT);
            if (lower.startsWith(prefix)) {
                out.add(preset.name());
            }
        }
        return out;
    }
}
