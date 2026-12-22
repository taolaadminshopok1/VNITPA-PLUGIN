package com.vnitpa.vfx;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Manages a fixed array of {@link BlockDisplay}/{@link ItemDisplay} entities for one VFX session,
 * with PDC crash-safe tagging, per-viewer culling, and reusable transform objects.
 */
public final class DisplayPool {
    private static final Display.Brightness FULL_BRIGHT = new Display.Brightness(15, 15);
    private static final Quaternionf IDENTITY_Q = new Quaternionf();
    private static final Vector3f TINY_SCALE = new Vector3f(0.001f, 0.001f, 0.001f);
    private static final Vector3f ZERO_VEC = new Vector3f();

    private final Plugin plugin;
    private final NamespacedKey vfxTag;
    private final Display[] displays;
    private final Set<UUID> activeEntityIds = new HashSet<>();
    private final Set<UUID> visibleViewers = new HashSet<>();
    private final int interpolationTicks;
    private final int teleportInterpolationTicks;

    // Reusable scratch vectors to avoid GC churn inside per-tick updates.
    private final Vector3f scratchPos = new Vector3f();
    private final Vector3f scratchScale = new Vector3f();
    private final Quaternionf scratchLeft = new Quaternionf();
    private final Quaternionf scratchRight = new Quaternionf();
    private final Transformation scratchTransform = new Transformation(
            new Vector3f(), new Quaternionf(), new Vector3f(0.001f, 0.001f, 0.001f), new Quaternionf()
    );

    public DisplayPool(Plugin plugin, NamespacedKey vfxTag, int capacity, int interpolationTicks, int teleportInterpolationTicks) {
        this.plugin = plugin;
        this.vfxTag = vfxTag;
        this.displays = new Display[capacity];
        this.interpolationTicks = interpolationTicks;
        this.teleportInterpolationTicks = teleportInterpolationTicks;
    }

    public int capacity() {
        return displays.length;
    }

    public int aliveCount() {
        int count = 0;
        for (Display d : displays) {
            if (d != null && d.isValid()) {
                count++;
            }
        }
        return count;
    }

    public boolean owns(UUID entityId) {
        return activeEntityIds.contains(entityId);
    }

    public void spawnBlock(int index, Location anchor, BlockData data) {
        if (index < 0 || index >= displays.length) {
            return;
        }
        World world = anchor.getWorld();
        if (world == null) {
            return;
        }
        BlockDisplay display = world.spawn(anchor, BlockDisplay.class, entity -> {
            entity.setBlock(data);
            configureCommon(entity);
        });
        displays[index] = display;
        activeEntityIds.add(display.getUniqueId());
    }

    public void spawnItem(int index, Location anchor, Material material) {
        if (index < 0 || index >= displays.length) {
            return;
        }
        World world = anchor.getWorld();
        if (world == null) {
            return;
        }
        ItemStack stack = new ItemStack(material);
        ItemDisplay display = world.spawn(anchor, ItemDisplay.class, entity -> {
            entity.setItemStack(stack);
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            configureCommon(entity);
        });
        displays[index] = display;
        activeEntityIds.add(display.getUniqueId());
    }

    private void configureCommon(Display entity) {
        entity.setPersistent(false);
        entity.setVisibleByDefault(false);
        entity.setBrightness(FULL_BRIGHT);
        entity.setShadowRadius(0.0f);
        entity.setShadowStrength(0.0f);
        entity.setViewRange(0.5f);
        entity.setInterpolationDelay(0);
        entity.setInterpolationDuration(interpolationTicks);
        entity.setTeleportDuration(teleportInterpolationTicks);
        entity.setGravity(false);
        entity.setInvulnerable(true);
        entity.setTransformation(new Transformation(ZERO_VEC, IDENTITY_Q, TINY_SCALE, IDENTITY_Q));
        entity.getPersistentDataContainer().set(vfxTag, PersistentDataType.BYTE, (byte) 1);
    }

    public Vector3f pos() {
        return scratchPos;
    }

    public Vector3f scale() {
        return scratchScale;
    }

    public Quaternionf leftRot() {
        return scratchLeft;
    }

    public Quaternionf rightRot() {
        return scratchRight;
    }

    /**
     * Applies the current scratch translation, rotation, and scale to display {@code index}.
     * Resets interpolation delay to 0 every update so client-side smoothing stays continuous.
     */
    public void applyTransform(int index) {
        if (index < 0 || index >= displays.length) {
            return;
        }
        Display d = displays[index];
        if (d == null || !d.isValid()) {
            return;
        }
        // Center block display cube offset is handled by caller if needed.
        scratchTransform.getTranslation().set(scratchPos);
        scratchTransform.getLeftRotation().set(scratchLeft);
        scratchTransform.getScale().set(scratchScale);
        scratchTransform.getRightRotation().set(scratchRight);
        d.setInterpolationDelay(0);
        d.setInterpolationDuration(interpolationTicks);
        d.setTransformation(scratchTransform);
    }

    /**
     * Applies a centered block transform (translates by -0.5 * scale so rotation pivots around the center).
     */
    public void applyCenteredBlockTransform(int index) {
        if (index < 0 || index >= displays.length) {
            return;
        }
        Display d = displays[index];
        if (d == null || !d.isValid()) {
            return;
        }
        // Shift local origin to cube center using left rotation so bars/shards spin cleanly in place.
        float hx = -0.5f * scratchScale.x;
        float hy = -0.5f * scratchScale.y;
        float hz = -0.5f * scratchScale.z;
        scratchRight.set(scratchLeft);
        scratchTransform.getTranslation().set(hx, hy, hz);
        scratchRight.transform(scratchTransform.getTranslation());
        scratchTransform.getTranslation().add(scratchPos);
        scratchTransform.getLeftRotation().set(scratchLeft);
        scratchTransform.getScale().set(scratchScale);
        scratchTransform.getRightRotation().identity();
        d.setInterpolationDelay(0);
        d.setInterpolationDuration(interpolationTicks);
        d.setTransformation(scratchTransform);
    }

    public void teleportAll(Location newAnchor) {
        for (Display d : displays) {
            if (d != null && d.isValid()) {
                d.setTeleportDuration(teleportInterpolationTicks);
                d.teleport(newAnchor);
            }
        }
    }

    public void syncViewers(Player[] viewers, int viewerCount) {
        for (int i = 0; i < viewerCount; i++) {
            Player p = viewers[i];
            UUID id = p.getUniqueId();
            if (visibleViewers.add(id)) {
                for (Display d : displays) {
                    if (d != null && d.isValid()) {
                        p.showEntity(plugin, d);
                    }
                }
            }
        }
        java.util.Iterator<UUID> it = visibleViewers.iterator();
        while (it.hasNext()) {
            UUID uuid = it.next();
            boolean stillVisible = false;
            for (int i = 0; i < viewerCount; i++) {
                if (viewers[i].getUniqueId().equals(uuid)) {
                    stillVisible = true;
                    break;
                }
            }
            if (!stillVisible) {
                Player p = plugin.getServer().getPlayer(uuid);
                if (p != null && p.isOnline()) {
                    for (Display d : displays) {
                        if (d != null && d.isValid()) {
                            p.hideEntity(plugin, d);
                        }
                    }
                }
                it.remove();
            }
        }
    }

    public void dispose() {
        for (int i = 0; i < displays.length; i++) {
            Display d = displays[i];
            if (d != null) {
                if (d.isValid()) {
                    d.remove();
                }
                displays[i] = null;
            }
        }
        activeEntityIds.clear();
        visibleViewers.clear();
    }
}
