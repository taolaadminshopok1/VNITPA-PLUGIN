package com.vnitpa.tpa;

import com.vnitpa.config.Messages;
import com.vnitpa.config.PlayerPrefs;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.math.PhaseScheduler;
import com.vnitpa.vfx.VfxManager;
import com.vnitpa.vfx.VfxPreset;
import com.vnitpa.vfx.VfxSession;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Orchestrates TPA requests, warmups, async chunk preloading via {@code getChunkAtAsync},
 * move/damage cancellation, departure ghost, and arrival VFX shockwave.
 */
public final class TpaService {
    private static final int BAR_WIDTH = 14;

    private final Plugin plugin;
    private final Messages messages;
    private final PlayerPrefs prefs;
    private final VfxManager vfxManager;
    private final TpaStore store = new TpaStore();
    private final Map<UUID, ActiveWarmup> activeWarmups = new HashMap<>();

    private PluginConfig config;
    private BukkitTask expiryTask;

    private static final class ActiveWarmup {
        final WarmupTracker tracker;
        final VfxPreset preset;
        final VfxSession vfxSession;
        final int totalTicks;
        int tick;
        boolean teleportInFlight;
        boolean cancelled;
        boolean shownImplodeTitle;

        ActiveWarmup(WarmupTracker tracker, VfxPreset preset, VfxSession vfxSession, int totalTicks) {
            this.tracker = tracker;
            this.preset = preset;
            this.vfxSession = vfxSession;
            this.totalTicks = totalTicks;
        }
    }

    public TpaService(Plugin plugin, Messages messages, PlayerPrefs prefs, VfxManager vfxManager, PluginConfig config) {
        this.plugin = plugin;
        this.messages = messages;
        this.prefs = prefs;
        this.vfxManager = vfxManager;
        this.config = config;
    }

    public void reload(PluginConfig newConfig) {
        this.config = newConfig;
    }

    public void start() {
        if (expiryTask != null) {
            return;
        }
        expiryTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickService, 1L, 1L);
    }

    public void shutdown() {
        if (expiryTask != null) {
            expiryTask.cancel();
            expiryTask = null;
        }
        for (ActiveWarmup warmup : activeWarmups.values()) {
            warmup.cancelled = true;
            if (warmup.vfxSession != null) {
                warmup.vfxSession.finish();
            }
        }
        activeWarmups.clear();
    }

    public TpaStore store() {
        return store;
    }

    public int activeWarmupCount() {
        return activeWarmups.size();
    }

    public void sendRequest(Player sender, Player target, TpaType type) {
        long now = System.currentTimeMillis();
        boolean bypassCd = sender.hasPermission("vnitpa.bypass.cooldown");
        TpaStore.SendStatus status = store.canSend(sender.getUniqueId(), target.getUniqueId(), now, bypassCd);
        switch (status) {
            case SELF -> {
                messages.send(sender, "errors.self-request");
                return;
            }
            case TARGET_TOGGLED -> {
                messages.send(sender, "errors.target-toggled", Map.of("player", target.getName()));
                return;
            }
            case COOLDOWN -> {
                long leftSec = (store.remainingCooldownMs(sender.getUniqueId(), now) + 999L) / 1000L;
                messages.send(sender, "errors.cooldown", Map.of("seconds", Long.toString(leftSec)));
                return;
            }
            case ALREADY_PENDING -> {
                messages.send(sender, "errors.already-pending", Map.of("player", target.getName()));
                return;
            }
            case OK -> {
            }
        }
        store.createRequest(
                sender.getUniqueId(),
                target.getUniqueId(),
                type,
                now,
                config.requestExpireSeconds * 1000L,
                config.cooldownSeconds * 1000L,
                bypassCd
        );
        String exp = Integer.toString(config.requestExpireSeconds);
        if (type == TpaType.TPA) {
            messages.send(sender, "tpa.sent-to", Map.of("player", target.getName(), "seconds", exp));
            messages.send(target, "tpa.received-to", Map.of("player", sender.getName()));
        } else {
            messages.send(sender, "tpa.sent-here", Map.of("player", target.getName(), "seconds", exp));
            messages.send(target, "tpa.received-here", Map.of("player", sender.getName()));
        }
    }

    public void accept(Player target, String senderNameArg) {
        UUID preferred = null;
        if (senderNameArg != null && !senderNameArg.isBlank()) {
            Player candidate = Bukkit.getPlayerExact(senderNameArg);
            if (candidate == null) {
                messages.send(target, "errors.no-pending-from", Map.of("player", senderNameArg));
                return;
            }
            preferred = candidate.getUniqueId();
        }
        TpaRequest req = store.popIncoming(target.getUniqueId(), preferred, System.currentTimeMillis());
        if (req == null) {
            if (senderNameArg != null && !senderNameArg.isBlank()) {
                messages.send(target, "errors.no-pending-from", Map.of("player", senderNameArg));
            } else {
                messages.send(target, "errors.no-pending");
            }
            return;
        }
        Player sender = Bukkit.getPlayer(req.sender());
        if (sender == null || !sender.isOnline()) {
            messages.send(target, "errors.player-not-found", Map.of("player", senderNameArg != null ? senderNameArg : "player"));
            return;
        }
        Player mover = req.type() == TpaType.TPA ? sender : target;
        Player anchor = req.type() == TpaType.TPA ? target : sender;

        if (activeWarmups.containsKey(mover.getUniqueId())) {
            messages.send(mover, "errors.already-warming");
            return;
        }

        messages.send(sender, "tpa.accepted-sender", Map.of("player", target.getName()));
        messages.send(target, "tpa.accepted-target", Map.of("player", sender.getName()));

        VfxPreset preset = resolveEffectivePreset(mover);
        int warmupTicks = mover.hasPermission("vnitpa.bypass.warmup") ? 0 : config.warmupTicks;
        if (warmupTicks <= 0) {
            preloadAndTeleport(mover, anchor, preset, null);
            return;
        }

        if (config.preloadChunk) {
            Location dest = anchor.getLocation();
            World destWorld = dest.getWorld();
            if (destWorld != null) {
                destWorld.getChunkAtAsync(dest.getBlockX() >> 4, dest.getBlockZ() >> 4, true);
            }
        }

        Location startLoc = mover.getLocation();
        WarmupTracker tracker = new WarmupTracker(
                mover.getUniqueId(),
                anchor.getUniqueId(),
                startLoc.getWorld().getName(),
                startLoc.getX(),
                startLoc.getY(),
                startLoc.getZ(),
                config.moveThresholdBlocks
        );
        VfxSession session = vfxManager.startWarmup(mover.getUniqueId(), preset, startLoc, warmupTicks);
        ActiveWarmup warmup = new ActiveWarmup(tracker, preset, session, warmupTicks);
        activeWarmups.put(mover.getUniqueId(), warmup);

        String secs = formatSeconds(warmupTicks);
        messages.send(mover, "tpa.warmup-start", Map.of("seconds", secs));
        if (config.hudTitle) {
            messages.sendTitle(mover, "vfx.title-warmup", "vfx.subtitle-warmup",
                    Map.of("seconds", secs, "preset", preset.name()), 100, 600, 150);
        }
    }

    public void deny(Player target, String senderNameArg) {
        UUID preferred = null;
        if (senderNameArg != null && !senderNameArg.isBlank()) {
            Player candidate = Bukkit.getPlayerExact(senderNameArg);
            if (candidate == null) {
                messages.send(target, "errors.no-pending-from", Map.of("player", senderNameArg));
                return;
            }
            preferred = candidate.getUniqueId();
        }
        TpaRequest req = store.popIncoming(target.getUniqueId(), preferred, System.currentTimeMillis());
        if (req == null) {
            messages.send(target, "errors.no-pending");
            return;
        }
        Player sender = Bukkit.getPlayer(req.sender());
        messages.send(target, "tpa.denied-target", Map.of("player", sender != null ? sender.getName() : "player"));
        if (sender != null && sender.isOnline()) {
            messages.send(sender, "tpa.denied-sender", Map.of("player", target.getName()));
        }
    }

    public void cancel(Player player) {
        ActiveWarmup warmup = activeWarmups.get(player.getUniqueId());
        if (warmup != null) {
            cancelWarmup(player.getUniqueId(), "tpa.warmup-cancelled", true);
            return;
        }
        TpaRequest req = store.cancelLatestOutgoing(player.getUniqueId(), System.currentTimeMillis());
        if (req == null) {
            messages.send(player, "errors.nothing-to-cancel");
            return;
        }
        Player target = Bukkit.getPlayer(req.target());
        messages.send(player, "tpa.cancelled-outgoing", Map.of("player", target != null ? target.getName() : "player"));
        if (target != null && target.isOnline()) {
            messages.send(target, "tpa.cancelled-incoming", Map.of("player", player.getName()));
        }
    }

    public void toggle(Player player) {
        boolean accepting = store.toggleIncoming(player.getUniqueId());
        messages.send(player, accepting ? "tpa.toggle-on" : "tpa.toggle-off");
    }

    public void handleDamage(Player player) {
        if (!config.cancelOnDamage) {
            return;
        }
        if (activeWarmups.containsKey(player.getUniqueId())) {
            cancelWarmup(player.getUniqueId(), "tpa.warmup-damaged", true);
        }
    }

    public void handleWorldChange(Player player) {
        ActiveWarmup warmup = activeWarmups.get(player.getUniqueId());
        if (warmup != null && warmup.tracker.worldChanged(player.getWorld().getName()) && !warmup.teleportInFlight) {
            cancelWarmup(player.getUniqueId(), "tpa.warmup-world-changed", false);
        }
        vfxManager.cancelByOwner(player.getUniqueId(), false);
    }

    public void handleQuit(Player player) {
        UUID id = player.getUniqueId();
        store.clearPlayerTransient(id);
        cancelWarmup(id, null, false);
        // Cancel warmups where the departing player was the anchor.
        activeWarmups.entrySet().removeIf(entry -> {
            if (entry.getValue().tracker.anchorId().equals(id)) {
                ActiveWarmup w = entry.getValue();
                w.cancelled = true;
                if (w.vfxSession != null) {
                    vfxManager.fizzleSession(w.vfxSession);
                }
                Player mover = Bukkit.getPlayer(entry.getKey());
                if (mover != null && mover.isOnline()) {
                    messages.send(mover, "tpa.warmup-target-left");
                }
                return true;
            }
            return false;
        });
        vfxManager.cancelByOwner(id, false);
    }

    public VfxPreset resolveEffectivePreset(Player player) {
        VfxPreset chosen = prefs.getStyle(player.getUniqueId(), config.defaultPreset);
        if (player.hasPermission("vnitpa.admin") || player.hasPermission(chosen.permission())) {
            return chosen;
        }
        return config.defaultPreset;
    }

    private void cancelWarmup(UUID moverId, String messageKey, boolean fizzle) {
        ActiveWarmup warmup = activeWarmups.remove(moverId);
        if (warmup == null) {
            return;
        }
        warmup.cancelled = true;
        if (warmup.vfxSession != null) {
            if (fizzle) {
                vfxManager.fizzleSession(warmup.vfxSession);
            } else {
                warmup.vfxSession.finish();
            }
        }
        Player mover = Bukkit.getPlayer(moverId);
        if (mover != null && mover.isOnline()) {
            if (messageKey != null) {
                messages.send(mover, messageKey);
            }
            if (config.hudTitle) {
                messages.sendTitle(mover, "vfx.title-cancelled", "vfx.subtitle-cancelled",
                        Map.of("preset", warmup.preset.name()), 50, 500, 150);
            }
        }
    }

    private void tickService() {
        long now = System.currentTimeMillis();
        // Periodically expire pending requests once per second.
        if (Bukkit.getCurrentTick() % 20 == 0) {
            List<TpaRequest> expired = store.pruneExpired(now);
            for (TpaRequest req : expired) {
                Player s = Bukkit.getPlayer(req.sender());
                Player t = Bukkit.getPlayer(req.target());
                if (s != null && s.isOnline()) {
                    messages.send(s, "tpa.expired-sender", Map.of("player", t != null ? t.getName() : "player"));
                }
                if (t != null && t.isOnline()) {
                    messages.send(t, "tpa.expired-target", Map.of("player", s != null ? s.getName() : "player"));
                }
            }
        }

        if (activeWarmups.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<UUID, ActiveWarmup>> it = activeWarmups.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ActiveWarmup> entry = it.next();
            ActiveWarmup warmup = entry.getValue();
            if (warmup.cancelled || warmup.teleportInFlight) {
                continue;
            }
            Player mover = Bukkit.getPlayer(entry.getKey());
            Player anchor = Bukkit.getPlayer(warmup.tracker.anchorId());
            if (mover == null || !mover.isOnline() || anchor == null || !anchor.isOnline()) {
                it.remove();
                warmup.cancelled = true;
                if (warmup.vfxSession != null) {
                    vfxManager.fizzleSession(warmup.vfxSession);
                }
                if (mover != null && mover.isOnline()) {
                    messages.send(mover, "tpa.warmup-target-left");
                }
                continue;
            }

            Location loc = mover.getLocation();
            if (warmup.tracker.worldChanged(loc.getWorld().getName())) {
                it.remove();
                warmup.cancelled = true;
                if (warmup.vfxSession != null) {
                    warmup.vfxSession.finish();
                }
                messages.send(mover, "tpa.warmup-world-changed");
                continue;
            }

            // Strictly XYZ displacement check; yaw and pitch changes are ignored.
            if (warmup.tracker.exceededMoveThreshold(loc.getX(), loc.getY(), loc.getZ())) {
                it.remove();
                warmup.cancelled = true;
                if (warmup.vfxSession != null) {
                    vfxManager.fizzleSession(warmup.vfxSession);
                }
                messages.send(mover, "tpa.warmup-moved");
                if (config.hudTitle) {
                    messages.sendTitle(mover, "vfx.title-cancelled", "vfx.subtitle-cancelled",
                            Map.of("preset", warmup.preset.name()), 50, 500, 150);
                }
                continue;
            }

            PhaseScheduler.Frame frame = PhaseScheduler.evaluateWarmup(warmup.tick, warmup.totalTicks);
            if (config.hudActionBar && warmup.tick % 2 == 0) {
                String bar = PhaseScheduler.buildProgressBar(frame.overallProgress(), BAR_WIDTH);
                String remaining = formatSeconds(Math.max(0, warmup.totalTicks - warmup.tick));
                String key = frame.phase() == PhaseScheduler.Phase.IMPLODE ? "vfx.action-bar-implode" : "vfx.action-bar";
                messages.sendActionBar(mover, key, Map.of(
                        "preset", warmup.preset.name(),
                        "bar", bar,
                        "seconds", remaining
                ));
            }
            if (config.hudTitle && frame.phase() == PhaseScheduler.Phase.IMPLODE && !warmup.shownImplodeTitle) {
                warmup.shownImplodeTitle = true;
                String remaining = formatSeconds(Math.max(0, warmup.totalTicks - warmup.tick));
                messages.sendTitle(mover, "vfx.title-implode", "vfx.subtitle-implode",
                        Map.of("seconds", remaining, "preset", warmup.preset.name()), 50, 450, 100);
            }

            warmup.tick++;
            if (warmup.tick >= warmup.totalTicks) {
                warmup.teleportInFlight = true;
                preloadAndTeleport(mover, anchor, warmup.preset, warmup);
            }
        }
    }

    private void preloadAndTeleport(Player mover, Player anchor, VfxPreset preset, ActiveWarmup warmup) {
        Location destination = anchor.getLocation().clone();
        World destWorld = destination.getWorld();
        if (destWorld == null) {
            if (warmup != null) {
                activeWarmups.remove(mover.getUniqueId());
                if (warmup.vfxSession != null) {
                    warmup.vfxSession.finish();
                }
            }
            messages.send(mover, "errors.chunk-failed");
            return;
        }
        int cx = destination.getBlockX() >> 4;
        int cz = destination.getBlockZ() >> 4;

        destWorld.getChunkAtAsync(cx, cz, true).whenComplete((chunk, err) ->
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (warmup != null) {
                        activeWarmups.remove(mover.getUniqueId());
                        if (warmup.cancelled) {
                            return;
                        }
                        if (warmup.vfxSession != null) {
                            warmup.vfxSession.finish();
                        }
                    }
                    if (!plugin.isEnabled() || !mover.isOnline() || !anchor.isOnline()) {
                        return;
                    }
                    if (err != null || chunk == null) {
                        messages.send(mover, "errors.chunk-failed");
                        return;
                    }
                    Location origin = mover.getLocation().clone();
                    Location finalDest = anchor.getLocation().clone();
                    vfxManager.playDepartureGhost(mover.getUniqueId(), preset, origin);

                    mover.teleportAsync(finalDest).thenAccept(success -> {
                        if (Boolean.TRUE.equals(success) && mover.isOnline()) {
                            vfxManager.playArrival(mover.getUniqueId(), preset, finalDest);
                            messages.send(mover, "tpa.teleported");
                            if (config.hudTitle) {
                                messages.sendTitle(mover, "vfx.title-arrive", "vfx.subtitle-arrive",
                                        Map.of("preset", preset.name()), 50, 500, 250);
                            }
                        }
                    });
                })
        );
    }

    private static String formatSeconds(int ticks) {
        double sec = Math.max(0.0, ticks / 20.0);
        return String.format(Locale.ROOT, "%.1f", sec);
    }
}
