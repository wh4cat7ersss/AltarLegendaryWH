package dev.whersss.altarLegendaryWH.weapons.nukeremote.tasks;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.OrbitalCraterTask;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Consumer;

public final class NukeCountdownTask extends BukkitRunnable {
    private final AltarLegendaryWH plugin;
    private final AbilityEffects effects;
    private final Player player;
    private final Location position;
    private final String coordinates;
    private final int countdown;
    private final int radius;
    private final Consumer<NukeCountdownTask> onFinish;
    private final BossBar warning;
    private ItemDisplay charge;
    private int left;

    public NukeCountdownTask(AltarLegendaryWH plugin, AbilityEffects effects, Player player,
                             Location position, String coordinates, int countdown, Consumer<NukeCountdownTask> onFinish) {
        this.onFinish = onFinish;
        this.plugin = plugin;
        this.effects = effects;
        this.player = player;
        this.position = position;
        this.coordinates = coordinates;
        this.countdown = countdown;
        radius = Math.clamp(plugin.getWeaponsConfig().getInt("nuke-remote.radius", 100), 1, 100);
        warning = Bukkit.createBossBar(plugin.tr("ᴛы ʙ зонᴇ орбиᴛᴀльного удᴀрᴀ", "ʏᴏᴜ ᴀʀᴇ ɪɴ ᴛʜᴇ sᴛʀɪᴋᴇ ʀᴀᴅɪᴜs"), BarColor.YELLOW, BarStyle.SOLID);
        left = countdown;
    }

    @Override
    public void run() {
        if (!effects.allowed(player, position)) {
            cancel();
            return;
        }
        var world = position.getWorld();
        if (left == 0) {
            world.spawnParticle(Particle.EXPLOSION_EMITTER, position, 4);
            for (Player listener : Bukkit.getOnlinePlayers()) {
                listener.playSound(listener.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, org.bukkit.SoundCategory.MASTER, 16f, 0.55f);
            }
            for (var target : world.getNearbyLivingEntities(position, radius)) {
                if (target.getLocation().distanceSquared(position) > radius * radius) continue;
                boolean exposedCaster = target == player && (player.getGameMode() == GameMode.SURVIVAL
                        || player.getGameMode() == GameMode.ADVENTURE);
                if (exposedCaster || effects.enemy(player, target)) {
                    plugin.getCleanDamageManager().apply(target, player, target.getHealth() + target.getAbsorptionAmount() + 1);
                }
            }
            new OrbitalCraterTask(plugin, player, position, radius).runTaskTimer(plugin, 0, 1);
            cancel();
            return;
        }
        if (left == countdown || left % 10 == 0 || left <= 3) {
            String announcement = plugin.tr("Орбитальный удар через " + left + " с по координатам " + coordinates,
                    "Nuke Remote will strike " + coordinates + " in " + left + plugin.tr("с", "s"));
            Bukkit.broadcast(Component.text(announcement, net.kyori.adventure.text.format.NamedTextColor.YELLOW,
                    net.kyori.adventure.text.format.TextDecoration.BOLD));
            world.playSound(position, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 2, 1.4f);
        }
        warning.setProgress((double) left / countdown);
        warning.setTitle("§e§l" + plugin.tr("ᴛы ʙ зонᴇ орбиᴛᴀльного удᴀрᴀ", "ʏᴏᴜ ᴀʀᴇ ɪɴ ᴛʜᴇ sᴛʀɪᴋᴇ ʀᴀᴅɪᴜs") + " · " + left + plugin.tr("с", "s"));
        for (var viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.getWorld() == world && viewer.getLocation().distanceSquared(position) <= radius * radius) warning.addPlayer(viewer);
            else warning.removePlayer(viewer);
        }
        if (left <= 5) {
            var sky = position.clone().add(0, Math.min(60, world.getMaxHeight() - 1 - position.getY()) * left / Math.min(5, countdown), 0);
            if (charge == null) {
                var model = new ItemStack(Material.PAPER);
                model.editMeta(meta -> meta.setItemModel(new NamespacedKey("altar", "orbital_charge")));
                charge = world.spawn(sky, ItemDisplay.class, display -> {
                    display.setItemStack(model);
                    display.setPersistent(false);
                    display.setTeleportDuration(20);
                    var transform = display.getTransformation();
                    transform.getScale().set(4f);
                    display.setTransformation(transform);
                });
                plugin.getVisualCleanupManager().track(charge);
            }
            sky.subtract(0, Math.min(60, world.getMaxHeight() - 1 - position.getY()) / Math.min(5, countdown), 0);
            charge.teleport(sky);
            world.spawnParticle(Particle.FLAME, sky, 40, 0.5, 1, 0.5, 0.04);
        }
        world.spawnParticle(Particle.FIREWORK, position, 25, 0.3, 2, 0.3, 0.02);
        left--;
    }

    public void clearVisuals() {
        warning.removeAll();
        if (charge != null) {
            charge.remove();
            plugin.getVisualCleanupManager().untrack(charge);
        }
    }

    @Override
    public synchronized void cancel() {
        clearVisuals();
        onFinish.accept(this);
        super.cancel();
    }
}
