package com.vnitpa.gui;

import com.vnitpa.compat.CompatRegistry;
import com.vnitpa.config.Messages;
import com.vnitpa.config.PlayerPrefs;
import com.vnitpa.config.PluginConfig;
import com.vnitpa.tpa.TpaService;
import com.vnitpa.vfx.VfxManager;
import com.vnitpa.vfx.VfxPreset;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Minimalist 27-slot chest GUI for selecting and previewing the six VFX presets.
 * Uses a custom {@link InventoryHolder} and avoids {@code InventoryView} bytecode traps on 1.21+.
 */
public final class StyleGui implements Listener {
    private static final int SIZE = 27;
    private static final int[] PRESET_SLOTS = {10, 11, 12, 14, 15, 16};
    private static final int TOGGLE_SLOT = 22;
    private static final int CLOSE_SLOT = 26;

    private final Messages messages;
    private final PlayerPrefs prefs;
    private final VfxManager vfxManager;
    private final TpaService tpaService;
    private final CompatRegistry compat;
    private PluginConfig config;

    private static final class Holder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public StyleGui(
            Messages messages,
            PlayerPrefs prefs,
            VfxManager vfxManager,
            TpaService tpaService,
            CompatRegistry compat,
            PluginConfig config
    ) {
        this.messages = messages;
        this.prefs = prefs;
        this.vfxManager = vfxManager;
        this.tpaService = tpaService;
        this.compat = compat;
        this.config = config;
    }

    public void reload(PluginConfig newConfig) {
        this.config = newConfig;
    }

    public void open(Player player) {
        Holder holder = new Holder();
        Inventory inv = Bukkit.createInventory(holder, SIZE, messages.component("gui.title"));
        holder.inventory = inv;

        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "), List.of());
        for (int i = 0; i < SIZE; i++) {
            inv.setItem(i, filler);
        }

        VfxPreset[] presets = VfxPreset.values();
        VfxPreset active = prefs.getStyle(player.getUniqueId(), config.defaultPreset);
        for (int i = 0; i < presets.length && i < PRESET_SLOTS.length; i++) {
            VfxPreset preset = presets[i];
            boolean unlocked = hasAccess(player, preset);
            boolean selected = preset == active;
            String tagKey = selected ? "gui.selected-tag" : (unlocked ? "gui.unlocked-tag" : "gui.locked-tag");
            Component name = Messages.parse(preset.hexTag + "&l" + preset.name() + " &8- &7" + preset.subtitle);
            List<Component> lore = new ArrayList<>(5);
            lore.add(messages.component(tagKey));
            lore.add(Component.empty());
            lore.add(messages.component("gui.lore-select"));
            lore.add(messages.component("gui.lore-preview"));
            if (!unlocked) {
                lore.add(messages.component("gui.lore-perm", Map.of("perm", preset.permission())));
            }
            inv.setItem(PRESET_SLOTS[i], createItem(preset.icon, name, lore));
        }

        boolean vfxOn = prefs.isVfxEnabled(player.getUniqueId());
        inv.setItem(TOGGLE_SLOT, createItem(
                vfxOn ? Material.LIME_DYE : Material.GRAY_DYE,
                messages.component(vfxOn ? "gui.toggle-name-on" : "gui.toggle-name-off"),
                List.of(messages.component("gui.toggle-lore"))
        ));
        inv.setItem(CLOSE_SLOT, createItem(Material.BARRIER, messages.component("gui.close-name"), List.of()));

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof Holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= SIZE) {
            return;
        }
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            compat.playSound(player, player.getLocation(), "ui.button.click", 0.5f, 1.0f);
            return;
        }
        if (slot == TOGGLE_SLOT) {
            boolean enabled = prefs.toggleVfx(player.getUniqueId());
            prefs.saveIfDirty();
            messages.send(player, enabled ? "vfx.opt-on" : "vfx.opt-off");
            compat.playSound(player, player.getLocation(), "ui.button.click", 0.6f, enabled ? 1.2f : 0.8f);
            open(player);
            return;
        }
        VfxPreset clicked = presetAtSlot(slot);
        if (clicked == null) {
            return;
        }
        if (!hasAccess(player, clicked)) {
            messages.send(player, "errors.style-locked", Map.of("preset", clicked.name()));
            compat.playSound(player, player.getLocation(), "block.fire.extinguish", 0.4f, 0.8f);
            return;
        }
        if (event.isRightClick()) {
            long now = System.currentTimeMillis();
            long leftMs = tpaService.store().remainingPreviewCooldownMs(player.getUniqueId(), now);
            if (!player.hasPermission("vnitpa.admin") && leftMs > 0L) {
                messages.send(player, "errors.preview-cooldown", Map.of("seconds", Long.toString((leftMs + 999L) / 1000L)));
                return;
            }
            if (vfxManager.startPreview(player, clicked) == null) {
                messages.send(player, "vfx.preview-limit");
                return;
            }
            tpaService.store().setPreviewCooldown(player.getUniqueId(), now, config.previewCooldownSeconds * 1000L);
            player.closeInventory();
            messages.send(player, "vfx.preview-start", Map.of("preset", clicked.name()));
            return;
        }

        prefs.setStyle(player.getUniqueId(), clicked);
        prefs.saveIfDirty();
        messages.send(player, "vfx.style-selected", Map.of("preset", clicked.name()));
        compat.playSound(player, player.getLocation(), "block.amethyst_block.chime", 0.7f, 1.35f);
        open(player);
    }

    private static VfxPreset presetAtSlot(int slot) {
        VfxPreset[] presets = VfxPreset.values();
        for (int i = 0; i < PRESET_SLOTS.length && i < presets.length; i++) {
            if (PRESET_SLOTS[i] == slot) {
                return presets[i];
            }
        }
        return null;
    }

    private static boolean hasAccess(Player player, VfxPreset preset) {
        return player.hasPermission("vnitpa.admin") || player.hasPermission(preset.permission());
    }

    private static ItemStack createItem(Material material, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            if (!lore.isEmpty()) {
                meta.lore(lore);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
