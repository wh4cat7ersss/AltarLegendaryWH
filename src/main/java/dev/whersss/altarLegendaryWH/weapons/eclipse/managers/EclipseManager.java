package dev.whersss.altarLegendaryWH.weapons.eclipse.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class EclipseManager {
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final PlayerVisibilityManager visibility;

    public EclipseManager(AltarLegendaryWH plugin, PlayerVisibilityManager visibility) {
        this.visibility = visibility;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    public void cast(Player player) {
        if (!effects.allowed(player, player.getLocation())) return;
        boolean day = player.getWorld().isDayTime();
        Location position = player.getLocation();
        if (day && player.isSneaking()) {
            if (!cooldowns.use(player, "eclipse.leap.cooldown", 30)) return;
            player.setVelocity(position.getDirection().multiply(1.6).setY(1.2));
            player.getWorld().spawnParticle(Particle.FLAME, position, 45, 0.3, 0.2, 0.3, 0.06);
            player.getWorld().playSound(position, Sound.ITEM_TRIDENT_RIPTIDE_2, 1, 1.2f);
        } else if (day) {
            if (!cooldowns.use(player, "eclipse.inferno.cooldown", 30)) return;
            player.getWorld().spawnParticle(Particle.FLAME, position, 120, 2, 0.6, 2, 0.1);
            effects.burst(player, position, 5, 8);
        } else if (player.isSneaking()) {
            if (!cooldowns.use(player, "eclipse.shadows.cooldown", 30)) return;
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 80, 0, false, false));
            visibility.cloak(player, 80);
            player.getWorld().playSound(position, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0.7f);
        } else if (cooldowns.use(player, "eclipse.stars.cooldown", 30)) {
            player.getWorld().playSound(position, Sound.ENTITY_BLAZE_SHOOT, 1, 1.6f);
            effects.beam(player, 50, 6, Particle.END_ROD);
        }
    }
}
