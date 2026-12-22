package com.vnitpa.vfx;

import com.vnitpa.compat.CompatRegistry;
import com.vnitpa.config.PlayerPrefs;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.math.LodController;
import com.vnitpa.vfx.VfxSession.Mode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Coordinates all active VFX sessions, global concurrent cap, dynamic LOD scaling,
 * viewer distance/opt-out culling, and crash-safe PDC entity sweeping.
 */
public final class VfxManager {
    public static final String TAG_KEY = "vfx";
    private static final int MAX_VIEWER_BUFFER = 64;

    private final Plugin plugin;
    private final NamespacedKey vfxKey;
    private final CompatRegistry compat;
    private final PlayerPrefs prefs;
    private final LodController lodController;
    private final List<VfxSession> sessions = new ArrayList<>();
    private final Player[] viewerBuffer = new Player[MAX_VIEWER_BUFFER];

    private PluginConfig config;
    private PresetChoreography choreography;
    private BukkitTask loopTask;
    private double lastLodScale = 1.0;

    public VfxManager(Plugin plugin, CompatRegistry compat, PlayerPrefs prefs, PluginConfig config) {
        this.plugin = plugin;
        this.vfxKey = new NamespacedKey(plugin, TAG_KEY);
        this.compat = compat;
        this.prefs = prefs;
        this.config = config;
        this.choreography = new PresetChoreography(compat, config.terrainSnapRange);
        this.lodController = new LodController(
                config.lodSoftSessions,
                config.lodHardSessions,
                config.lodSoftMspt,
                config.lodHardMspt,
                config.lodMinScale
        );
    }

    public void reload(PluginConfig newConfig) {
        this.config = newConfig;
        this.choreography = new PresetChoreography(compat, newConfig.terrainSnapRange);
        this.lodController.configure(
                newConfig.lodSoftSessions,
                newConfig.lodHardSessions,
                newConfig.lodSoftMspt,
                newConfig.lodHardMspt,
                newConfig.lodMinScale
        );
    }

    public void start() {
        if (loopTask != null) {
            return;
        }
        loopTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickAll, 1L, 1L);
    }

    public void shutdown() {
        if (loopTask != null) {
            loopTask.cancel();
            loopTask = null;
        }
        for (VfxSession session : sessions) {
            session.finish();
        }
        sessions.clear();
    }

    public VfxSession startWarmup(UUID ownerId, VfxPreset preset, Location anchor, int warmupTicks) {
        if (!config.vfxEnabled || !canAcceptNewSession()) {
            return null;
        }
        return spawnSession(ownerId, preset, Mode.WARMUP, anchor, Math.max(1, warmupTicks), true);
    }

    public VfxSession startPreview(Player player, VfxPreset preset) {
        if (!config.vfxEnabled || !canAcceptNewSession()) {
            return null;
        }
        // Cancel any existing preview owned by this player so rapid previews never stack.
        cancelByOwner(player.getUniqueId(), false);
        return spawnSession(player.getUniqueId(), preset, Mode.PREVIEW, player.getLocation(), config.warmupTicks, false);
    }

    public void playDepartureGhost(UUID ownerId, VfxPreset preset, Location origin) {
        if (!config.vfxEnabled || !canAcceptNewSession()) {
            return;
        }
        spawnSession(ownerId, preset, Mode.DEPARTURE_GHOST, origin, config.departureGhostTicks, false);
    }

    public void playArrival(UUID ownerId, VfxPreset preset, Location destination) {
        if (!config.vfxEnabled || !canAcceptNewSession()) {
            return;
        }
        spawnSession(ownerId, preset, Mode.ARRIVAL, destination, config.arrivalTicks, false);
    }

    public void fizzleSession(VfxSession session) {
        if (session == null || session.isFinished()) {
            return;
        }
        int vc = collectViewers(session.anchor());
        session.beginFizzle(viewerBuffer, vc);
    }

    public void cancelByOwner(UUID ownerId, boolean fizzle) {
        for (VfxSession session : sessions) {
            if (!session.isFinished() && session.ownerId().equals(ownerId)) {
                if (fizzle && (session.mode() == Mode.WARMUP || session.mode() == Mode.PREVIEW)) {
                    fizzleSession(session);
                } else {
                    session.finish();
                }
            }
        }
    }

    public boolean canAcceptNewSession() {
        return sessions.size() < config.maxConcurrentSessions;
    }

    public int activeSessions() {
        return sessions.size();
    }

    public int activeDisplays() {
        int total = 0;
        for (VfxSession session : sessions) {
            total += session.pool().aliveCount();
        }
        return total;
    }

    public double lastLodScale() {
        return lastLodScale;
    }

    public int maxSessions() {
        return config.maxConcurrentSessions;
    }

    public NamespacedKey vfxKey() {
        return vfxKey;
    }

    public int sweepLoadedWorlds() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            // Never force-load chunks: inspect only currently loaded Display entities.
            for (Display display : world.getEntitiesByClass(Display.class)) {
                if (isOrphanedTagged(display)) {
                    display.remove();
                    removed++;
                }
            }
        }
        return removed;
    }

    public int sweepEntities(Collection<Entity> entities) {
        int removed = 0;
        for (Entity entity : entities) {
            if (entity instanceof Display && isOrphanedTagged(entity)) {
                entity.remove();
                removed++;
            }
        }
        return removed;
    }

    private boolean isOrphanedTagged(Entity entity) {
        if (!entity.getPersistentDataContainer().has(vfxKey, PersistentDataType.BYTE)) {
            return false;
        }
        UUID id = entity.getUniqueId();
        for (VfxSession session : sessions) {
            if (!session.isFinished() && session.pool().owns(id)) {
                return false;
            }
        }
        return true;
    }

    private VfxSession spawnSession(
            UUID ownerId, VfxPreset preset, Mode mode, Location anchor, int durationTicks, boolean followOwner
    ) {
        DisplayPool pool = new DisplayPool(
                plugin,
                vfxKey,
                preset.displayCount,
                config.interpolationTicks,
                config.teleportInterpolationTicks
        );
        VfxSession session = new VfxSession(
                ownerId, preset, mode, anchor, durationTicks, followOwner, pool, choreography, compat, config
        );
        sessions.add(session);
        return session;
    }

    private void tickAll() {
        if (sessions.isEmpty()) {
            lastLodScale = 1.0;
            return;
        }
        double mspt = Bukkit.getServer().getAverageTickTime();
        lastLodScale = lodController.computeScale(sessions.size(), mspt);

        Iterator<VfxSession> it = sessions.iterator();
        while (it.hasNext()) {
            VfxSession session = it.next();
            if (session.isFinished()) {
                it.remove();
                continue;
            }
            Player owner = Bukkit.getPlayer(session.ownerId());
            int vc = collectViewers(session.anchor());
            session.tick(owner, viewerBuffer, vc, lastLodScale);
            if (session.isFinished()) {
                it.remove();
            }
        }
    }

    private int collectViewers(Location anchor) {
        World world = anchor.getWorld();
        if (world == null) {
            return 0;
        }
        double maxDistSq = config.viewDistance * config.viewDistance;
        int count = 0;
        for (Player player : world.getPlayers()) {
            if (count >= viewerBuffer.length) {
                break;
            }
            if (!prefs.isVfxEnabled(player.getUniqueId())) {
                continue;
            }
            if (player.getLocation().distanceSquared(anchor) <= maxDistSq) {
                viewerBuffer[count++] = player;
            }
        }
        return count;
    }
}
