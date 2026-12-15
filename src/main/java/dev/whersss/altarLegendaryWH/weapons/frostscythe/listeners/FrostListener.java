package dev.whersss.altarLegendaryWH.weapons.frostscythe.listeners;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.frostscythe.managers.FrostAbilityManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@SuppressWarnings("deprecation")
public class FrostListener implements Listener {

    private final FrostAbilityManager abilityManager;
    private final AltarLegendaryWH plugin;
    private final Set<UUID> checkingPlayers = new HashSet<>();

    public FrostListener(FrostAbilityManager abilityManager) {
        this.abilityManager = abilityManager;
        this.plugin = abilityManager.getPlugin();
    }

    private boolean isFrostScythe(ItemStack item) {
        return WeaponFactory.isAltarWeapon(item, "frost_scythe");
    }

    public static void setScytheModel(ItemStack item, boolean isDrawing) {
        if (item == null || !item.hasItemMeta()) return;
        try {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return;
            AltarLegendaryWH plugin = AltarLegendaryWH.getInstance();
            String keyStr = "altar:frost_scythe";
            int cmd = 4;
            if (plugin != null && plugin.getModelsConfig() != null) {
                String configured = plugin.getModelsConfig().getString("weapons.frost_scythe.item-model");
                if (configured != null) {
                    keyStr = configured.isBlank() ? "minecraft:netherite_sword" : configured.trim();
                }
                cmd = plugin.getModelsConfig().getInt("weapons.frost_scythe.custom-model-data", 4);
            }
            if (cmd > 0) {
                meta.setCustomModelData(cmd);
            }
            if (keyStr != null && !keyStr.isBlank()) {
                NamespacedKey key = NamespacedKey.fromString(keyStr);
                if (key != null) {
                    meta.setItemModel(key);
                }
            }
            item.setItemMeta(meta);
        } catch (Throwable ignored) {
        }
    }

    private void morphScythe(ItemStack item, Material targetMaterial) {
        if (item.getType() == targetMaterial) {
            setScytheModel(item, false);
            return;
        }
        item.setType(targetMaterial);
        setScytheModel(item, false);
    }

    private void forceResetHands(Player p) {
        ItemStack main = p.getInventory().getItemInMainHand();
        ItemStack off = p.getInventory().getItemInOffHand();
        boolean changed = false;

        if (isFrostScythe(main)) {
            setScytheModel(main, false);
            changed = true;
        }
        if (isFrostScythe(off)) {
            setScytheModel(off, false);
            changed = true;
        }
        if (changed && p.getGameMode() != GameMode.CREATIVE) {
            p.updateInventory();
        }
    }

    private void startCooldownCheck(Player p) {
        if (checkingPlayers.contains(p.getUniqueId())) return;
        checkingPlayers.add(p.getUniqueId());

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!p.isOnline() || !abilityManager.isOnCooldown(p, "ScytheThrow")) {
                    if (p.isOnline()) {
                        for (int i = 0; i < p.getInventory().getSize(); i++) {
                            ItemStack item = p.getInventory().getItem(i);
                            if (isFrostScythe(item) && item.getType() == Material.NETHERITE_SWORD) {
                                morphScythe(item, Material.TRIDENT);
                            }
                        }
                        p.updateInventory();
                    }
                    checkingPlayers.remove(p.getUniqueId());
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 10L, 10L);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        ItemStack item = e.getItem();
        if (item == null) {
            item = (e.getHand() == EquipmentSlot.OFF_HAND) ? p.getInventory().getItemInOffHand() : p.getInventory().getItemInMainHand();
        }

        if (!isFrostScythe(item)) return;

        if (e.getHand() == EquipmentSlot.OFF_HAND && isFrostScythe(p.getInventory().getItemInMainHand())) {
            return;
        }

        if (item.getType() != Material.TRIDENT) {
            morphScythe(item, Material.TRIDENT);
            p.updateInventory();
        }

        if (plugin.getWorldGuardManager() != null && !plugin.getWorldGuardManager().canUseAbilities(p)) {
            e.setCancelled(true);
            plugin.getWorldGuardManager().notifyDenied(p);
            return;
        }

        if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (p.isSneaking()) {
                e.setCancelled(true);
                e.setUseItemInHand(Event.Result.DENY);
                abilityManager.castCommandOfIce(p);
                return;
            } else {
                if (abilityManager.isOnCooldown(p, "ScytheThrow")) {
                    e.setCancelled(true);
                    e.setUseItemInHand(Event.Result.DENY);
                } else {
                    if (item.getType() == Material.TRIDENT) {
                        setScytheModel(item, true);
                        p.updateInventory();

                        final EquipmentSlot hand = e.getHand();

                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!p.isOnline()) {
                                    this.cancel();
                                    return;
                                }

                                if (plugin.getWorldGuardManager() != null && !plugin.getWorldGuardManager().canUseAbilities(p)) {
                                    forceResetHands(p);
                                    this.cancel();
                                    return;
                                }

                                ItemStack currentItem = (hand == EquipmentSlot.HAND) ?
                                        p.getInventory().getItemInMainHand() : p.getInventory().getItemInOffHand();

                                if (!p.isHandRaised() || !isFrostScythe(currentItem) || currentItem.getType() != Material.TRIDENT) {
                                    forceResetHands(p);
                                    this.cancel();
                                }
                            }
                        }.runTaskTimer(plugin, 1L, 1L);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent e) {
        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack item = (hand == EquipmentSlot.OFF_HAND) ? p.getInventory().getItemInOffHand() : p.getInventory().getItemInMainHand();

        if (!isFrostScythe(item)) return;

        if (hand == EquipmentSlot.OFF_HAND && isFrostScythe(p.getInventory().getItemInMainHand())) {
            return;
        }

        if (item.getType() != Material.TRIDENT) {
            morphScythe(item, Material.TRIDENT);
            p.updateInventory();
        }

        if (p.isSneaking()) {
            e.setCancelled(true);
            if (plugin.getWorldGuardManager() != null && !plugin.getWorldGuardManager().canUseAbilities(p)) {
                plugin.getWorldGuardManager().notifyDenied(p);
                return;
            }
            abilityManager.castCommandOfIce(p);
        }
    }

    @EventHandler
    public void onSlotChange(PlayerItemHeldEvent e) {
        Player p = e.getPlayer();
        ItemStack oldItem = p.getInventory().getItem(e.getPreviousSlot());
        if (isFrostScythe(oldItem)) {
            setScytheModel(oldItem, false);
        }
        forceResetHands(p);
    }

    @EventHandler
    public void onHandSwap(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        ItemStack main = e.getMainHandItem();
        ItemStack off = e.getOffHandItem();

        boolean isMain = isFrostScythe(main);
        boolean isOff = isFrostScythe(off);

        if (!isMain && !isOff) return;

        if (isMain) setScytheModel(main, false);
        if (isOff) setScytheModel(off, false);

        if (p.isSneaking()) {
            e.setCancelled(true);
            if (plugin.getWorldGuardManager() != null && !plugin.getWorldGuardManager().canUseAbilities(p)) {
                plugin.getWorldGuardManager().notifyDenied(p);
                return;
            }
            abilityManager.castCommandOfIce(p);
            p.updateInventory();
            return;
        }

        p.updateInventory();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLaunch(ProjectileLaunchEvent e) {
        if (e.getEntity() instanceof Trident trident && trident.getShooter() instanceof Player p) {
            ItemStack main = p.getInventory().getItemInMainHand();
            ItemStack off = p.getInventory().getItemInOffHand();

            EquipmentSlot hand = null;
            ItemStack item = null;

            if (isFrostScythe(main) && main.getType() == Material.TRIDENT) {
                item = main;
                hand = EquipmentSlot.HAND;
            } else if (isFrostScythe(off) && off.getType() == Material.TRIDENT) {
                item = off;
                hand = EquipmentSlot.OFF_HAND;
            }

            if (item != null) {
                e.setCancelled(true);

                if (plugin.getWorldGuardManager() != null && !plugin.getWorldGuardManager().canUseAbilities(p)) {
                    plugin.getWorldGuardManager().notifyDenied(p);
                    p.updateInventory();
                    return;
                }

                p.updateInventory();

                if (!abilityManager.isOnCooldown(p, "ScytheThrow")) {
                    abilityManager.executeScytheThrow(p, item, hand);
                    startCooldownCheck(p);
                }
            }
        }
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK && e.getCause() != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) return;

        if (e.getDamager() instanceof Player p) {
            ItemStack item = p.getInventory().getItemInMainHand();
            if (isFrostScythe(item) && e.getEntity() instanceof org.bukkit.entity.LivingEntity victim) {
                if (victim instanceof Player targetPlayer && targetPlayer.getGameMode() == GameMode.SPECTATOR) return;

                Vector dir = p.getLocation().getDirection();
                Location sweepLoc = victim.getLocation().clone().add(0, 1.2, 0).subtract(dir.clone().normalize().multiply(1.2));
                abilityManager.playSweepEffect(sweepLoc, dir);
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        ItemStack item = e.getItemDrop().getItemStack();
        if (isFrostScythe(item)) {
            setScytheModel(item, false);
            forceResetHands(e.getPlayer());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        for (ItemStack item : e.getDrops()) {
            if (isFrostScythe(item)) {
                setScytheModel(item, false);
            }
        }
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player p) {
            Item itemEntity = e.getItem();
            ItemStack itemStack = itemEntity.getItemStack();

            if (isFrostScythe(itemStack)) {
                if (itemStack.getType() != Material.TRIDENT) {
                    morphScythe(itemStack, Material.TRIDENT);
                    itemEntity.setItemStack(itemStack);
                }
                startCooldownCheck(p);
            }
        }
    }
}