package dev.whersss.altarLegendaryWH.utils;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Carve a sphere from the impact point, including non-solid surface blocks. */
public final class OrbitalCraterTask extends BukkitRunnable {
    private record Section(int x, int z) {}
    private record Ticket(World world, Section section) {}
    private static final java.util.Map<Ticket, Integer> tickets = new java.util.HashMap<>();
    private Ticket held;
    private final AltarLegendaryWH plugin;
    private final Player caster;
    private final Location center;
    private final World world;
    private final AbilityEffects effects;
    private final int radius;
    private final int scanBudget;
    private final long timeBudget;
    private final List<Section> sections = new ArrayList<>();
    private int index;
    private int column;
    private int bottom;
    private int y = Integer.MIN_VALUE;
    private CompletableFuture<Chunk> pending;

    public OrbitalCraterTask(AltarLegendaryWH plugin, Player caster, Location center, int radius) {
        this.plugin = plugin;
        this.caster = caster;
        this.center = center.clone();
        this.world = center.getWorld();
        this.radius = radius;
        scanBudget = Math.max(0, plugin.getWeaponsConfig().getInt("nuke-remote.blocks-per-tick", 32768));
        timeBudget = Math.max(1, plugin.getWeaponsConfig().getInt("nuke-remote.millis-per-tick", 12)) * 1_000_000L;
        effects = new AbilityEffects(plugin);
        int x = center.getBlockX(), z = center.getBlockZ();
        for (int cx = (x - radius) >> 4; cx <= (x + radius) >> 4; cx++) {
            for (int cz = (z - radius) >> 4; cz <= (z + radius) >> 4; cz++) sections.add(new Section(cx, cz));
        }
        sections.sort(Comparator.comparingDouble(s -> Math.hypot(s.x * 16 + 8 - x, s.z * 16 + 8 - z)));
    }

    @Override
    public void run() {
        int scanned = 0;
        long deadline = System.nanoTime() + timeBudget;
        while (index < sections.size() && (scanBudget == 0 || scanned < scanBudget && System.nanoTime() < deadline)) {
            Section section = sections.get(index);
            if (!pin(section)) return;
            int batchSize = scanBudget == 0 ? 1024 : Math.min(1024, scanBudget - scanned);
            scanned += carve(section, batchSize);
            if (column == 256) advance();
        }
    }

    private boolean pin(Section section) {
        if (held == null) {
            if (scanBudget != 0 && pending == null && !world.isChunkLoaded(section.x, section.z)) {
                pending = world.getChunkAtAsync(section.x, section.z, true);
            }
            if (pending != null && !pending.isDone()) return false;
            if (pending != null && pending.isCompletedExceptionally()) {
                plugin.getLogger().warning("Orbital strike could not load chunk " + section + " in " + world.getName());
                advance();
                return false;
            }
            // An async load's temporary ticket can expire before this scheduler tick.
            held = new Ticket(world, section);
            if (tickets.merge(held, 1, Integer::sum) == 1) world.addPluginChunkTicket(section.x, section.z, plugin);
            pending = null;
        }
        return true;
    }

    private int carve(Section section, int budget) {
        List<Block> blocks = new ArrayList<>();
        int scanned = 0;
        for (; scanned < budget && column < 256; scanned++) {
            int x = section.x * 16 + (column & 15);
            int z = section.z * 16 + (column >> 4);
            if (y == Integer.MIN_VALUE) {
                int dx = x - center.getBlockX(), dz = z - center.getBlockZ();
                int remaining = radius * radius - dx * dx - dz * dz;
                if (remaining < 0) {
                    column++;
                    continue;
                }
                int height = (int) Math.sqrt(remaining);
                bottom = Math.max(world.getMinHeight(), center.getBlockY() - height);
                int surface = world.getHighestBlockYAt(x, z, org.bukkit.HeightMap.WORLD_SURFACE);
                y = Math.min(surface, center.getBlockY() + height);
            }
            if (y >= bottom) {
                var block = world.getBlockAt(x, y--, z);
                if (!block.getType().isAir()) blocks.add(block);
            } else {
                y = Integer.MIN_VALUE;
                column++;
            }
        }
        effects.breakBlocks(caster, center, blocks);
        return scanned;
    }

    public static void releaseTickets(AltarLegendaryWH plugin) {
        for (var ticket : tickets.keySet()) {
            ticket.world.removePluginChunkTicket(ticket.section.x, ticket.section.z, plugin);
        }
        tickets.clear();
    }

    private void advance() {
        if (held != null) {
            if (tickets.merge(held, -1, Integer::sum) == 0) {
                tickets.remove(held);
                world.removePluginChunkTicket(held.section.x, held.section.z, plugin);
            }
            held = null;
        }
        pending = null;
        column = 0;
        y = Integer.MIN_VALUE;
        if (++index == sections.size()) cancel();
    }
}
