package dev.whersss.altarLegendaryWH.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerVisibilityManager implements Listener {
    private final AltarLegendaryWH plugin;
    private final Set<UUID> disguised = new HashSet<>();
    private final Map<UUID, Long> cloakedUntil = new HashMap<>();

    public PlayerVisibilityManager(AltarLegendaryWH plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::expireCloaks, 1, 2);
    }

    public void setDisguised(Player player, boolean active) {
        if (active) {
            disguised.add(player.getUniqueId());
            hide(player);
        } else if (disguised.remove(player.getUniqueId()) && !hidden(player)) {
            show(player);
        }
    }

    public void cloak(Player player, int ticks) {
        cloakedUntil.put(player.getUniqueId(), System.currentTimeMillis() + ticks * 50L);
        hide(player);
    }

    private boolean hidden(Player player) {
        UUID id = player.getUniqueId();
        return disguised.contains(id) || cloakedUntil.containsKey(id);
    }

    private void hide(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer != player) viewer.hidePlayer(plugin, player);
        }
    }

    private void show(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) viewer.showPlayer(plugin, player);
    }

    private void expireCloaks() {
        long now = System.currentTimeMillis();
        var iterator = cloakedUntil.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (entry.getValue() > now) continue;
            Player player = Bukkit.getPlayer(entry.getKey());
            iterator.remove();
            if (player != null && !hidden(player)) show(player);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player != event.getPlayer() && hidden(player)) event.getPlayer().hidePlayer(plugin, player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clear(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        clear(event.getEntity());
    }

    public void cleanup() {
        for (Player player : Bukkit.getOnlinePlayers()) clear(player);
        disguised.clear();
        cloakedUntil.clear();
    }

    private void clear(Player player) {
        UUID id = player.getUniqueId();
        boolean wasHidden = hidden(player);
        disguised.remove(id);
        cloakedUntil.remove(id);
        if (wasHidden) show(player);
    }
}
