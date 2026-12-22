package com.vnitpa;

import com.vnitpa.command.TpaCommands;
import com.vnitpa.command.VniTpaCommand;
import com.vnitpa.compat.CompatRegistry;
import com.vnitpa.config.Messages;
import com.vnitpa.config.PlayerPrefs;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.gui.StyleGui;
import com.vnitpa.listener.PlayerStateListener;
import com.vnitpa.tpa.TpaService;
import com.vnitpa.vfx.VfxManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entrypoint for VNITPA. Wires configuration, compatibility registry, core TPA,
 * 3D Display VFX engine, GUI, commands, and crash-safe display sweeping.
 */
public final class VniTpaPlugin extends JavaPlugin {
    private PluginConfig pluginConfig;
    private Messages messages;
    private PlayerPrefs playerPrefs;
    private CompatRegistry compat;
    private VfxManager vfxManager;
    private TpaService tpaService;
    private StyleGui styleGui;
    private VniTpaCommand vniTpaCommand;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.pluginConfig = new PluginConfig(getConfig());
        this.messages = new Messages(this);
        this.messages.load(pluginConfig.language);

        this.playerPrefs = new PlayerPrefs(this);
        this.playerPrefs.load();

        this.compat = new CompatRegistry();
        this.compat.warmUp();

        this.vfxManager = new VfxManager(this, compat, playerPrefs, pluginConfig);
        this.tpaService = new TpaService(this, messages, playerPrefs, vfxManager, pluginConfig);
        this.styleGui = new StyleGui(messages, playerPrefs, vfxManager, tpaService, compat, pluginConfig);
        this.vniTpaCommand = new VniTpaCommand(this, messages, playerPrefs, vfxManager, tpaService, styleGui, pluginConfig);

        int swept = vfxManager.sweepLoadedWorlds();
        if (swept > 0) {
            getLogger().info("Swept " + swept + " orphaned VFX display entities from loaded chunks.");
        }

        registerCommands();
        getServer().getPluginManager().registerEvents(new PlayerStateListener(tpaService, vfxManager), this);
        getServer().getPluginManager().registerEvents(styleGui, this);

        vfxManager.start();
        tpaService.start();
    }

    @Override
    public void onDisable() {
        if (tpaService != null) {
            tpaService.shutdown();
        }
        if (vfxManager != null) {
            vfxManager.shutdown();
            vfxManager.sweepLoadedWorlds();
        }
        if (playerPrefs != null) {
            playerPrefs.saveIfDirty();
        }
    }

    public void reloadAll() {
        reloadConfig();
        this.pluginConfig = new PluginConfig(getConfig());
        this.messages.load(pluginConfig.language);
        this.playerPrefs.load();
        this.vfxManager.reload(pluginConfig);
        this.tpaService.reload(pluginConfig);
        this.styleGui.reload(pluginConfig);
        this.vniTpaCommand.reload(pluginConfig);
    }

    private void registerCommands() {
        TpaCommands tpaCommands = new TpaCommands(tpaService, messages);
        for (String name : new String[]{"tpa", "tpahere", "tpaccept", "tpdeny", "tpcancel", "tptoggle"}) {
            PluginCommand cmd = getCommand(name);
            if (cmd != null) {
                cmd.setExecutor(tpaCommands);
                cmd.setTabCompleter(tpaCommands);
            }
        }
        PluginCommand admin = getCommand("vnitpa");
        if (admin != null) {
            admin.setExecutor(vniTpaCommand);
            admin.setTabCompleter(vniTpaCommand);
        }
    }
}
