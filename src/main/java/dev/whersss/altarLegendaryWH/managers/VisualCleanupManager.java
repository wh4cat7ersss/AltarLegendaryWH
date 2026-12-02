package dev.whersss.altarLegendaryWH.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the lifecycle of temporary display and effect entities spawned by legendary weapons.
 * Ensures zero entity leaks on plugin reload, disable, server stop, or crash recovery.
 */
public class VisualCleanupManager implements org.bukkit.event.Listener {

    private final AltarLegendaryWH plugin;
    private final NamespacedKey tagKey;
    private final Set<Entity> trackedEntities = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private final NamespacedKey altarTag;
    private final java.util.Set<org.bukkit.Chunk> pendingChunks = new java.util.LinkedHashSet<>();
    private java.util.Iterator<Entity> chunkEntities = Collections.emptyIterator();

    public VisualCleanupManager(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        this.tagKey = new NamespacedKey(plugin, "altar_temp_display");
        this.altarTag = new NamespacedKey(plugin, "altar_entity");
        for (World world : Bukkit.getWorlds()) Collections.addAll(pendingChunks, world.getLoadedChunks());
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, this::cleanLoadedChunks, 1, 1);
    }

    /**
     * Tags and registers a temporary visual entity for automatic tracking and cleanup.
     */
    public void track(Entity entity) {
        if (entity == null || !entity.isValid()) return;
        try {
            entity.setPersistent(false);
            entity.getPersistentDataContainer().set(tagKey, PersistentDataType.BYTE, (byte) 1);
        } catch (Throwable ignored) {
        }
        trackedEntities.add(entity);
    }

    /**
     * Untracks an entity if removed normally.
     */
    public void untrack(Entity entity) {
        if (entity != null) {
            trackedEntities.remove(entity);
        }
    }

    public boolean isTrackedEntity(Entity entity) {
        if (entity == null) return false;
        return trackedEntities.contains(entity)
                || entity.getPersistentDataContainer().has(tagKey, PersistentDataType.BYTE);
    }

    /**
     * Safely removes all tracked entities and cleans up orphaned display entities in loaded worlds.
     */
    public void cleanupAll() {
        for (Entity entity : trackedEntities) {
            try {
                if (entity != null && entity.isValid()) {
                    entity.remove();
                }
            } catch (Throwable ignored) {
            }
        }
        trackedEntities.clear();
        pendingChunks.clear();
        chunkEntities = Collections.emptyIterator();
    }

    @org.bukkit.event.EventHandler
    public void entitiesLoaded(org.bukkit.event.world.EntitiesLoadEvent event) {
        pendingChunks.add(event.getChunk());
    }

    private void cleanLoadedChunks() {
        int chunks = 0;
        for (int checked = 0; checked < 512; checked++) {
            if (!chunkEntities.hasNext()) {
                var queued = pendingChunks.iterator();
                if (!queued.hasNext() || ++chunks > 4) return;
                var chunk = queued.next();
                queued.remove();
                if (!chunk.isLoaded() || !chunk.isEntitiesLoaded()) continue;
                chunkEntities = java.util.Arrays.asList(chunk.getEntities()).iterator();
                if (!chunkEntities.hasNext()) continue;
            }
            Entity entity = chunkEntities.next();
            if (!entity.isValid() || !entity.isPersistent()) continue;
            var data = entity.getPersistentDataContainer();
            if (data.has(altarTag, PersistentDataType.BYTE) || data.has(tagKey, PersistentDataType.BYTE)) entity.remove();
        }
    }
}
