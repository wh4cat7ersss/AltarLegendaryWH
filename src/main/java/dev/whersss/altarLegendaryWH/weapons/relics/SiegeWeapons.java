package dev.whersss.altarLegendaryWH.weapons.relics;

import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.ThreadLocalRandom;

final class SiegeWeapons implements Listener {
    private final RelicAbilities abilities;
    private final NamespacedKey mode;

    SiegeWeapons(RelicAbilities abilities) {
        this.abilities = abilities;
        mode = new NamespacedKey(abilities.plugin, "striker_orbital");
    }

    void switchMode(Player p, ItemStack bow) {
        var meta = bow.getItemMeta();
        boolean orbital = !meta.getPersistentDataContainer().has(mode);
        if (orbital) meta.getPersistentDataContainer().set(mode, PersistentDataType.BYTE, (byte) 1);
        else meta.getPersistentDataContainer().remove(mode);
        bow.setItemMeta(meta);
        p.getInventory().setItemInMainHand(bow);
        p.sendActionBar(net.kyori.adventure.text.Component.text(orbital
                ? abilities.plugin.tr("Орбитальный залп", "Orbital Shot") : abilities.plugin.tr("Пробивающий луч", "Stab Shot")));
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1, orbital ? 1.4f : 0.8f);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void shoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player p) || !WeaponFactory.isAltarWeapon(event.getBow(), "striker")) return;
        boolean orbital = event.getBow().getItemMeta().getPersistentDataContainer().has(mode);
        if (abilities.allowed(p, p.getLocation()) && abilities.use(p, orbital ? "striker.orbital" : "striker.stab", orbital ? 120 : 60)) {
            event.getProjectile().getPersistentDataContainer().set(mode, PersistentDataType.BYTE, (byte) (orbital ? 1 : 0));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void hit(ProjectileHitEvent event) {
        var arrow = event.getEntity();
        Byte shot = arrow.getPersistentDataContainer().get(mode, PersistentDataType.BYTE);
        if (shot == null || !(arrow.getShooter() instanceof Player p)) return;
        arrow.getPersistentDataContainer().remove(mode);
        Location pos = arrow.getLocation();
        if (!abilities.allowed(p, pos)) return;
        pos.getWorld().playSound(pos, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, 1, 0.7f);
        new BukkitRunnable() {
            int strikes;
            public void run() {
                if (!abilities.allowed(p, pos)) { cancel(); return; }
                if (shot == 0) {
                    double top = Math.min(pos.getWorld().getMaxHeight() - 1, pos.getY() + 100);
                    for (double y = pos.getY(); y <= top; y += 1.5) {
                        pos.getWorld().spawnParticle(Particle.END_ROD, pos.getX(), y, pos.getZ(), 3, 0.2, 0.2, 0.2, 0);
                    }
                    pos.getWorld().playSound(pos, Sound.BLOCK_ANVIL_LAND, 1, 0.65f);
                    for (var target : pos.getWorld().getNearbyLivingEntities(pos, 5, 100, 5)) {
                        if (abilities.enemy(p, target)) abilities.plugin.getCleanDamageManager().apply(target, p, 8);
                    }
                    cancel();
                } else {
                    var random = ThreadLocalRandom.current();
                    Location hit = pos.clone().add(random.nextDouble(-14, 14), 0, random.nextDouble(-14, 14));
                    if (abilities.allowed(p, hit)) {
                        var ground = pos.getWorld().rayTraceBlocks(hit.clone().add(0, 12, 0), new org.bukkit.util.Vector(0, -1, 0), 24);
                        if (ground != null) hit.setY(ground.getHitPosition().getY());
                        abilities.burst(p, hit, 3.5, 4);
                    }
                    if (++strikes >= 40) cancel();
                }
            }
        }.runTaskTimer(abilities.plugin, 20L, 3L);
    }

    void mark(Player p) {
        var block = p.getTargetBlockExact(100);
        if (block == null) {
            p.sendActionBar(net.kyori.adventure.text.Component.text(abilities.plugin.tr("Наведи на блок в пределах 100 блоков.", "Aim at a block within 100 blocks.")));
            return;
        }
        Location pos = block.getLocation().add(0.5, 1, 0.5);
        if (!abilities.allowed(p, pos) || !abilities.use(p, "nuke-remote", 600)) return;
        String coords = pos.getWorld().getName() + " (" + block.getX() + ", " + block.getY() + ", " + block.getZ() + ")";
        int countdown = Math.clamp(abilities.plugin.getWeaponsConfig().getInt("nuke-remote.countdown", 30), 1, 300);
        new BukkitRunnable() {
            int left = countdown;
            public void run() {
                if (!abilities.allowed(p, pos)) { cancel(); return; }
                if (left == 0) {
                    double radius = Math.clamp(abilities.plugin.getWeaponsConfig().getDouble("nuke-remote.radius", 100), 1, 100);
                    abilities.burst(p, pos, radius, 100);
                    cancel();
                    return;
                }
                if (left == countdown || left % 10 == 0 || left <= 3) {
                    Bukkit.broadcast(net.kyori.adventure.text.Component.text("[Nuke Remote] " + coords + " · " + left + "s"));
                    pos.getWorld().playSound(pos, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 2, 1.4f);
                }
                pos.getWorld().spawnParticle(Particle.FIREWORK, pos, 25, 0.3, 2, 0.3, 0.02);
                left--;
            }
        }.runTaskTimer(abilities.plugin, 0, 20);
    }
}
