package dev.whersss.altarLegendaryWH.weapons.echo.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.weapons.echo.tasks.EchoProjectileTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class EchoManager {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;

    public EchoManager(AltarLegendaryWH plugin) {
        this.plugin = plugin;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    public void cast(Player player, ItemStack held) {
        if (!effects.allowed(player, player.getLocation())) return;
        if (player.isSneaking()) {
            if (!cooldowns.use(player, "echo.shriek.cooldown", 60)) return;
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.5f, 0.9f);
            player.getWorld().spawnParticle(Particle.SONIC_BOOM, player.getEyeLocation(), 1);
            for (LivingEntity target : player.getWorld().getNearbyLivingEntities(player.getLocation(), 12)) {
                double d = target.getLocation().distanceSquared(player.getLocation());
                if (d > 144 || !effects.enemy(player, target)) continue;
                target.removePotionEffect(PotionEffectType.INVISIBILITY);
                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
                if (d <= 49) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1));
                }
            }
            return;
        }
        if (!cooldowns.use(player, "echo.blast.cooldown", 40)) return;
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_CHARGE, 1, 1);
        var world = player.getWorld();
        ItemStack model = held.clone();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline() || player.getWorld() != world || !effects.allowed(player, player.getLocation())) return;
            Location position = player.getEyeLocation();
            Vector direction = position.getDirection().normalize();
            var blade = world.spawn(position, ItemDisplay.class, e -> {
                e.setItemStack(model);
                e.setPersistent(false);
                e.setTeleportDuration(1);
            });
            plugin.getVisualCleanupManager().track(blade);
            world.playSound(position, Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
            new EchoProjectileTask(plugin, effects, player, blade, position, direction).runTaskTimer(plugin, 0, 1);
        }, 30);
    }
}
