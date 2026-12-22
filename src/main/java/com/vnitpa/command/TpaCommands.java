package com.vnitpa.command;

import com.vnitpa.config.Messages;
import com.vnitpa.tpa.TpaService;
import com.vnitpa.tpa.TpaType;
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
 * Handles /tpa, /tpahere, /tpaccept, /tpdeny, /tpcancel, and /tptoggle.
 */
public final class TpaCommands implements CommandExecutor, TabCompleter {
    private final TpaService service;
    private final Messages messages;

    public TpaCommands(TpaService service, Messages messages) {
        this.service = service;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "errors.player-only");
            return true;
        }
        String name = command.getName().toLowerCase(Locale.ROOT);
        switch (name) {
            case "tpa" -> handleSend(player, args, TpaType.TPA, "errors.usage-tpa");
            case "tpahere" -> handleSend(player, args, TpaType.TPAHERE, "errors.usage-tpahere");
            case "tpaccept" -> service.accept(player, args.length > 0 ? args[0] : null);
            case "tpdeny" -> service.deny(player, args.length > 0 ? args[0] : null);
            case "tpcancel" -> service.cancel(player);
            case "tptoggle" -> service.toggle(player);
            default -> {
                return false;
            }
        }
        return true;
    }

    private void handleSend(Player sender, String[] args, TpaType type, String usageKey) {
        if (args.length < 1) {
            messages.send(sender, usageKey);
            return;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            messages.send(sender, "errors.player-not-found", Map.of("player", args[0]));
            return;
        }
        service.sendRequest(sender, target, type);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase(Locale.ROOT);
        if (args.length == 1 && (name.equals("tpa") || name.equals("tpahere") || name.equals("tpaccept") || name.equals("tpdeny"))) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> matches = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (sender instanceof Player sp && sp.getUniqueId().equals(p.getUniqueId())) {
                    continue;
                }
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    matches.add(p.getName());
                }
            }
            return matches;
        }
        return Collections.emptyList();
    }
}
