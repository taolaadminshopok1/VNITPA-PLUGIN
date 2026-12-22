package com.vnitpa.listener;

import com.vnitpa.tpa.TpaService;
import com.vnitpa.vfx.VfxManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.EntitiesLoadEvent;

/**
 * Handles damage cancel, quit cleanup, world-change cleanup, and leftover tagged display sweeps.
 */
public final class PlayerStateListener implements Listener {
    private final TpaService tpaService;
    private final VfxManager vfxManager;

    public PlayerStateListener(TpaService tpaService, VfxManager vfxManager) {
        this.tpaService = tpaService;
        this.vfxManager = vfxManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            tpaService.handleDamage(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        tpaService.handleQuit(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        tpaService.handleWorldChange(event.getPlayer());
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        vfxManager.sweepEntities(event.getEntities());
    }
}
