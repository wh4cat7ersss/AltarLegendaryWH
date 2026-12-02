package dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.utils.AbilityCooldowns;
import dev.whersss.altarLegendaryWH.utils.AbilityEffects;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.persistence.PersistentDataContainer;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Mob;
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
    private final NamespacedKey formKey;
    private final NamespacedKey skinKey;
    private final NamespacedKey avatarKey;
    private final Map<UUID, LivingEntity> forms = new HashMap<>();

    public WandOfIllusionManager(AltarLegendaryWH plugin, PlayerVisibilityManager visibility) {
        this.plugin = plugin;
        this.visibility = visibility;
        cooldowns = new AbilityCooldowns(plugin);
        effects = new AbilityEffects(plugin);
        formKey = new NamespacedKey(plugin, "illusion_form");
        skinKey = new NamespacedKey(plugin, "illusion_skin");
        avatarKey = new NamespacedKey(plugin, "illusion_owner");
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1, 2);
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
        clear(player);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.4f);
        player.sendActionBar(Component.text(plugin.tr("Облик сохранён: ", "Form captured: ")).append(victim.name()));
    }

    public boolean use(Player player, ItemStack item) {
        if (!effects.allowed(player, player.getLocation())) return false;
        var data = item.getItemMeta().getPersistentDataContainer();
        String stored = data.get(formKey, PersistentDataType.STRING);
        if (stored == null) {
            player.sendActionBar(Component.text(plugin.tr("Победи моба жезлом, чтобы сохранить облик.", "Defeat a mob with the wand to capture its form.")));
            return false;
        }
        if (forms.containsKey(player.getUniqueId())) return true;
        if (!cooldowns.use(player, "wand-of-illusion.transform.cooldown", 2)) return true;
        player.getWorld().spawnParticle(Particle.SQUID_INK, player.getEyeLocation(), 24, 0.35, 0.6, 0.35, 0.05);
        transform(player, EntityType.valueOf(stored), data);
        return true;
    }

    public void useFormPower(Player player, ItemStack wand) {
        if (!forms.containsKey(player.getUniqueId()) || !effects.allowed(player, player.getLocation())) return;
        String form = wand.getItemMeta().getPersistentDataContainer().get(formKey, PersistentDataType.STRING);
        if (form != null) power(player, EntityType.valueOf(form));
    }

    private void transform(Player player, EntityType type, PersistentDataContainer data) {
        String skin = data.get(skinKey, PersistentDataType.STRING);
        Class<? extends Entity> cls = type.getEntityClass();
        boolean useMob = cls != null && Mob.class.isAssignableFrom(cls) && type.isSpawnable()
                && type != EntityType.ENDER_DRAGON && type != EntityType.WITHER;
        LivingEntity avatar;
        if (useMob) {
            avatar = player.getWorld().spawn(player.getLocation(), cls.asSubclass(Mob.class), mob -> {
                mob.setAware(false);
                mob.setSilent(true);
                mob.setAI(false);
                mob.setCanPickupItems(false);
                prepare(player, mob);
            });
        } else {
            avatar = player.getWorld().spawn(player.getLocation(), Mannequin.class, model -> {
                prepare(player, model);
                model.setDescription(null);
                if (skin != null) {
                    var profile = ResolvableProfile.resolvableProfile().uuid(UUID.fromString(skin));
                    String name = data.get(new NamespacedKey(plugin, "illusion_name"), PersistentDataType.STRING);
                    String texture = data.get(new NamespacedKey(plugin, "illusion_texture"), PersistentDataType.STRING);
                    if (name != null) {
                        profile.name(name);
                        model.customName(Component.text(name));
                        model.setCustomNameVisible(true);
                    }
                    if (texture != null) {
                        String signature = data.get(new NamespacedKey(plugin, "illusion_signature"), PersistentDataType.STRING);
                        profile.addProperty(new ProfileProperty("textures", texture, signature));
                    }
                    model.setProfile(profile.build());
                } else if (type == EntityType.ENDER_DRAGON || type == EntityType.WITHER) {
                    model.getEquipment().setHelmet(new ItemStack(type == EntityType.WITHER ? Material.WITHER_SKELETON_SKULL : Material.DRAGON_HEAD));
                }
            });
        }
        forms.put(player.getUniqueId(), avatar);
        player.sendActionBar(Component.text(plugin.tr("Облик принят: ", "Disguised as: ")).append(avatar.name()));
        visibility.setDisguised(player, true);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1);
    }

    private void prepare(Player owner, LivingEntity entity) {
        entity.setPersistent(false);
        entity.setGravity(false);
        entity.setCollidable(false);
        entity.setSilent(true);
        entity.getPersistentDataContainer().set(avatarKey, PersistentDataType.STRING, owner.getUniqueId().toString());
    }

    public UUID getAvatarOwner(Entity entity) {
        String id = entity.getPersistentDataContainer().get(avatarKey, PersistentDataType.STRING);
        return id == null ? null : UUID.fromString(id);
    }

    private void power(Player player, EntityType type) {
        if (!cooldowns.use(player, "wand-of-illusion.power.cooldown", 15)) return;
        var position = player.getLocation();
        switch (type) {
            case ENDERMAN -> {
                var block = player.getTargetBlockExact(24);
                if (block != null) {
                    Location dest = block.getLocation().add(0.5, 1, 0.5);
                    dest.setDirection(position.getDirection());
                    if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable() && effects.allowed(player, dest)) player.teleport(dest);
                }
                player.getWorld().playSound(position, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
            }
            case SQUID, GLOW_SQUID, DOLPHIN, TURTLE, COD, SALMON -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 120, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 200, 0));
                player.getWorld().spawnParticle(Particle.BUBBLE_POP, position, 28, 0.5, 0.5, 0.5, 0.08);
            }
            case SPIDER, CAVE_SPIDER, RABBIT, SLIME -> {
                player.setVelocity(position.getDirection().multiply(0.9).setY(0.85));
                player.getWorld().playSound(position, Sound.ENTITY_SLIME_JUMP, 1, 1);
            }
            case CREEPER -> effects.burst(player, position, 5, 8);
            case WARDEN, ELDER_GUARDIAN, GUARDIAN -> {
                player.getWorld().playSound(position, Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
                effects.beam(player, 24, 8, Particle.SONIC_BOOM);
            }
            case BLAZE, GHAST, ENDER_DRAGON, WITHER -> {
                player.getWorld().playSound(position, Sound.ENTITY_BLAZE_SHOOT, 1, 0.8f);
                effects.beam(player, 28, 6, Particle.FLAME);
            }
            default -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 1));
                player.getWorld().spawnParticle(Particle.PORTAL, player.getEyeLocation(), 30, 0.4, 0.5, 0.4, 0.1);
                player.playSound(position, Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 1.3f);
            }
        }
    }

    public void clear(Player player) {
        LivingEntity avatar = forms.remove(player.getUniqueId());
        if (avatar != null) avatar.remove();
        visibility.setDisguised(player, false);
    }

    private void tick() {
        for (UUID id : List.copyOf(forms.keySet())) {
            var player = Bukkit.getPlayer(id);
            var avatar = forms.get(id);
            if (player == null) { forms.remove(id).remove(); continue; }
            if (!avatar.isValid() || player.isDead() || avatar.getWorld() != player.getWorld()
                    || !WeaponFactory.isAltarWeapon(player.getInventory().getItemInMainHand(), "wand_of_illusion")
                    && !WeaponFactory.isAltarWeapon(player.getInventory().getItemInOffHand(), "wand_of_illusion")) clear(player);
            else {
                avatar.teleport(player.getLocation());
                // Keep the avatar visible in third person. The brief effect also expires if the server stops.
                var invisibility = player.getPotionEffect(PotionEffectType.INVISIBILITY);
                if (invisibility == null || invisibility.getDuration() <= 4 && !invisibility.isInfinite()) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 8, 0, false, false, false));
                }
                if (avatar instanceof Mannequin mannequin) {
                    mannequin.setSneaking(player.isSneaking());
                    mannequin.getEquipment().setArmorContents(player.getInventory().getArmorContents());
                    mannequin.getEquipment().setItemInMainHand(player.getInventory().getItemInMainHand());
                    mannequin.getEquipment().setItemInOffHand(player.getInventory().getItemInOffHand());
                }
            }
        }
    }

    public void cleanup() {
        for (Player player : Bukkit.getOnlinePlayers()) clear(player);
        forms.values().forEach(Entity::remove);
        forms.clear();
    }
}
