package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.persistence.PersistentDataContainer;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class WandOfIllusionManager {
    private final AltarLegendaryWH plugin;
    private final AbilityCooldowns cooldowns;
    private final AbilityEffects effects;
    private final PlayerVisibilityManager visibility;
    private final BorrowedPowers powers;
    private final NamespacedKey flightKey;
    private final NamespacedKey formKey;
    private final NamespacedKey skinKey;
    private final NamespacedKey avatarKey;
    private final Map<UUID, IllusionForm> forms = new HashMap<>();

    public WandOfIllusionManager(AltarLegendaryWH plugin, PlayerVisibilityManager visibility) {
        this.plugin = plugin;
        this.visibility = visibility;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
        powers = new BorrowedPowers(plugin, effects, cooldowns);
        flightKey = new NamespacedKey(plugin, "illusion_flight");
        formKey = new NamespacedKey(plugin, "illusion_form");
        skinKey = new NamespacedKey(plugin, "illusion_skin");
        avatarKey = new NamespacedKey(plugin, "illusion_owner");
    }

    public void start() {
        Bukkit.getOnlinePlayers().forEach(this::restoreFlight);
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1, 1);
    }

    public void resetCooldowns(Player player) {
        cooldowns.reset(player);
    }

    public void capture(LivingEntity victim) {
        var player = victim.getKiller();
        if (player == null || victim.getPersistentDataContainer().has(avatarKey) || victim instanceof Player trusted
                && plugin.getFriendManager().isFriend(player.getUniqueId(), trusted.getUniqueId())) return;
        var item = player.getInventory().getItemInMainHand();
        if (!WeaponFactory.isAltarWeapon(item, "wand_of_illusion")) return;
        var meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(formKey, PersistentDataType.STRING, victim.getType().name());
        var data = meta.getPersistentDataContainer();
        for (String key : List.of("illusion_name", "illusion_texture", "illusion_signature")) data.remove(new NamespacedKey(plugin, key));
        data.remove(skinKey);
        data.set(new NamespacedKey(plugin, "illusion_width"), PersistentDataType.FLOAT, (float) victim.getWidth());
        data.set(new NamespacedKey(plugin, "illusion_height"), PersistentDataType.FLOAT, (float) victim.getHeight());
        if (victim.customName() != null) data.set(new NamespacedKey(plugin, "illusion_name"), PersistentDataType.STRING,
                PlainTextComponentSerializer.plainText().serialize(victim.customName()));
        if (victim instanceof Player target) {
            data.set(skinKey, PersistentDataType.STRING, target.getUniqueId().toString());
            data.set(new NamespacedKey(plugin, "illusion_name"), PersistentDataType.STRING, target.getName());
            for (var property : target.getPlayerProfile().getProperties()) {
                if (!property.getName().equals("textures")) continue;
                data.set(new NamespacedKey(plugin, "illusion_texture"), PersistentDataType.STRING, property.getValue());
                if (property.getSignature() != null) data.set(new NamespacedKey(plugin, "illusion_signature"), PersistentDataType.STRING, property.getSignature());
            }
        }
        item.setItemMeta(meta);
        player.getInventory().setItemInMainHand(item);
        var current = forms.get(player.getUniqueId());
        if (current != null && current.type == EntityType.PLAYER) clear(player);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 0.9f, 1.25f);
        player.sendActionBar(message(plugin.tr("Облик сохранён", "Form captured"), victim.name()));
    }

    public boolean use(Player player, ItemStack item) {
        if (!effects.allowed(player, player.getLocation())) return false;
        var data = item.getItemMeta().getPersistentDataContainer();
        String stored = data.get(formKey, PersistentDataType.STRING);
        if (stored == null) {
            player.sendActionBar(Component.text(plugin.tr("Победи моба или игрока жезлом, чтобы сохранить облик.", "Defeat a mob or player with the wand to capture their form."), NamedTextColor.GOLD));
            return false;
        }
        if (forms.containsKey(player.getUniqueId())) {
            clear(player);
            return true;
        }
        if (!cooldowns.use(player, "wand-of-illusion.transform.cooldown", 2)) return true;
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1, 1);
        player.getWorld().spawnParticle(Particle.SQUID_INK, player.getEyeLocation(), 24, 0.35, 0.6, 0.35, 0.05);
        transform(player, EntityType.valueOf(stored), data);
        return true;
    }

    public boolean useFormPower(Player player) {
        var form = forms.get(player.getUniqueId());
        if (form == null) return false;
        if (effects.allowed(player, player.getLocation())) powers.cast(player, form.type, () -> forms.get(player.getUniqueId()) == form);
        return true;
    }

    private static Component message(String title, Component name) {
        return Component.text(title + " ", NamedTextColor.LIGHT_PURPLE).append(name.color(NamedTextColor.YELLOW));
    }

    private PlayerProfile skin(PersistentDataContainer data) {
        UUID captured = UUID.fromString(data.get(skinKey, PersistentDataType.STRING));
        // Vanilla picks an unskinned player's default from UUID.hashCode(). Preserve that hash while giving
        // this unlisted client profile a separate ID and team entry from the actual player.
        long salt = UUID.randomUUID().getLeastSignificantBits() & 0x3fffffffffff0fffL;
        UUID id = new UUID(captured.getMostSignificantBits() ^ salt, captured.getLeastSignificantBits() ^ salt);
        PlayerProfile skin = Bukkit.createProfileExact(id, "alw" + id.toString().replace("-", "").substring(0, 13));
        String texture = data.get(new NamespacedKey(plugin, "illusion_texture"), PersistentDataType.STRING);
        if (texture != null) {
            String signature = data.get(new NamespacedKey(plugin, "illusion_signature"), PersistentDataType.STRING);
            skin.setProperty(new ProfileProperty("textures", texture, signature));
        }
        return skin;
    }

    private void transform(Player player, EntityType type, PersistentDataContainer data) {
        String name = data.get(new NamespacedKey(plugin, "illusion_name"), PersistentDataType.STRING);
        Component title = name == null ? Component.translatable(type.translationKey()) : Component.text(name);
        try {
            var appearance = type == EntityType.PLAYER ? skin(data) : null;
            var form = new IllusionForm(player, type, title, appearance,
                    data.getOrDefault(new NamespacedKey(plugin, "illusion_width"), PersistentDataType.FLOAT, 0.6f),
                    data.getOrDefault(new NamespacedKey(plugin, "illusion_height"), PersistentDataType.FLOAT, 1.8f), avatarKey,
                    plugin.getWeaponsConfig().getInt("wand-of-illusion.transform.mob-duration-seconds", 600));
            forms.put(player.getUniqueId(), form);
            updateFlight(player, type);
            visibility.setDisguised(player, true);
            player.sendActionBar(message(plugin.tr("Облик принят", "Disguised as"), title));
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(player, e);
        }
    }

    public void moved(Player owner, Location to) {
        var form = forms.get(owner.getUniqueId());
        if (form == null) return;
        try {
            form.move(to);
        } catch (ReflectiveOperationException e) {
            failed(owner, e);
        }
    }

    public void attackDragonPart(Player attacker, int id) {
        for (var entry : forms.entrySet()) {
            if (!entry.getValue().isDragonPart(attacker, id)) continue;
            Player owner = Bukkit.getPlayer(entry.getKey());
            if (owner == null || owner == attacker || owner.getWorld() != attacker.getWorld()) return;
            var range = attacker.getAttribute(org.bukkit.attribute.Attribute.ENTITY_INTERACTION_RANGE);
            double reach = range == null ? 3 : range.getValue();
            if (owner.getBoundingBox().expand(reach).contains(attacker.getEyeLocation().toVector())
                    && attacker.hasLineOfSight(owner)) attacker.attack(owner);
            return;
        }
    }

    public void swung(Player owner, boolean offhand) {
        var form = forms.get(owner.getUniqueId());
        if (form == null) return;
        try {
            form.swing(offhand);
        } catch (ReflectiveOperationException e) {
            failed(owner, e);
        }
    }

    private void failed(Player owner, Exception cause) {
        clear(owner);
        plugin.getLogger().log(java.util.logging.Level.WARNING, "Could not display a captured form", cause);
        owner.sendActionBar(Component.text(plugin.tr("Не удалось показать облик.", "Could not display the captured form."), NamedTextColor.GOLD));
    }

    public UUID getAvatarOwner(Entity entity) {
        String id = entity.getPersistentDataContainer().get(avatarKey, PersistentDataType.STRING);
        return id == null ? null : UUID.fromString(id);
    }

    private void updateFlight(Player player, EntityType type) {
        boolean airborne = switch (type) {
            case WITHER, ENDER_DRAGON, GHAST, HAPPY_GHAST, BLAZE, VEX, PHANTOM, ALLAY, BEE, BAT, PARROT -> true;
            default -> false;
        };
        if (airborne && effects.allowed(player, player.getLocation())) {
            if (!player.getAllowFlight()) {
                player.getPersistentDataContainer().set(flightKey, PersistentDataType.BOOLEAN, true);
                player.setAllowFlight(true);
            }
        } else restoreFlight(player);
    }

    public void restoreFlight(Player player) {
        if (!player.getPersistentDataContainer().has(flightKey)) return;
        player.getPersistentDataContainer().remove(flightKey);
        if (player.getGameMode() == org.bukkit.GameMode.CREATIVE || player.getGameMode() == org.bukkit.GameMode.SPECTATOR) return;
        player.setFlying(false);
        player.setAllowFlight(false);
        player.setFallDistance(0);
    }

    public void clear(Player player) {
        var avatar = forms.remove(player.getUniqueId());
        if (avatar != null) {
            avatar.remove();
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 0.9f, 0.75f);
        }
        restoreFlight(player);
        visibility.setDisguised(player, false);
    }

    private void tick() {
        for (UUID id : List.copyOf(forms.keySet())) {
            var player = Bukkit.getPlayer(id);
            var avatar = forms.get(id);
            if (player == null) { forms.remove(id).remove(); continue; }
            if (!avatar.valid(player) || player.isDead()
                    || avatar.type == EntityType.PLAYER && !WeaponFactory.isAltarWeapon(player.getInventory().getItemInMainHand(), "wand_of_illusion")
                    && !WeaponFactory.isAltarWeapon(player.getInventory().getItemInOffHand(), "wand_of_illusion")) clear(player);
            else {
                try {
                    avatar.update(player);
                    if (player.getTicksLived() % 10 == 0) updateFlight(player, avatar.type);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    failed(player, e);
                    continue;
                }
                // Keep the avatar visible in third person. The brief effect also expires if the server stops.
                var invisibility = player.getPotionEffect(PotionEffectType.INVISIBILITY);
                if (invisibility == null || invisibility.getDuration() <= 4 && !invisibility.isInfinite()) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 8, 0, false, false, false));
                }
            }
        }
    }

    public void cleanup() {
        for (Player player : Bukkit.getOnlinePlayers()) clear(player);
        forms.values().forEach(IllusionForm::remove);
        forms.clear();
    }
}
