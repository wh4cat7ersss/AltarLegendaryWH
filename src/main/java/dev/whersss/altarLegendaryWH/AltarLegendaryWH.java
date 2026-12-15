package dev.whersss.altarLegendaryWH;

import dev.whersss.altarLegendaryWH.utils.TextUtils;
import net.kyori.adventure.text.Component;

import dev.whersss.altarLegendaryWH.commands.AltarLegendaryCommand;
import dev.whersss.altarLegendaryWH.commands.AltarLegendaryTabCompleter;
import dev.whersss.altarLegendaryWH.commands.FriendListCommand;
import dev.whersss.altarLegendaryWH.commands.FriendListTabCompleter;
import dev.whersss.altarLegendaryWH.listeners.MenuListener;
import dev.whersss.altarLegendaryWH.listeners.ChatInputListener;

import dev.whersss.altarLegendaryWH.managers.FriendManager;
import dev.whersss.altarLegendaryWH.utils.CleanDamageManager;

import dev.whersss.altarLegendaryWH.weapons.boneblade.managers.BoneCooldownManager;
import dev.whersss.altarLegendaryWH.weapons.bloodlust.managers.BloodAbilityManager;
import dev.whersss.altarLegendaryWH.weapons.bloodlust.managers.BloodBossBarManager;
import dev.whersss.altarLegendaryWH.weapons.knightfall.managers.KnightfallManager;
import dev.whersss.altarLegendaryWH.weapons.knightfall.tasks.KnightfallPassiveTask;
import dev.whersss.altarLegendaryWH.weapons.nightpiercer.listeners.NightAbilityListener;
import dev.whersss.altarLegendaryWH.weapons.nightpiercer.managers.NightBossBarCooldown;
import dev.whersss.altarLegendaryWH.weapons.nightpiercer.managers.NightHealthStealManager;
import dev.whersss.altarLegendaryWH.weapons.vulcan.managers.VulcanChargeManager;
import dev.whersss.altarLegendaryWH.weapons.vulcan.managers.VulcanCooldownManager;
import dev.whersss.altarLegendaryWH.weapons.frostscythe.managers.FrostBossBarManager;
import dev.whersss.altarLegendaryWH.weapons.frostscythe.managers.FrostAbilityManager;
import dev.whersss.altarLegendaryWH.weapons.frostscythe.listeners.FrostListener;
import dev.whersss.altarLegendaryWH.weapons.palegun.listeners.PaleGunListener;
import dev.whersss.altarLegendaryWH.weapons.palegun.managers.PaleGunAbilityManager;
import dev.whersss.altarLegendaryWH.weapons.pureblade.managers.PureBladeManager;
import dev.whersss.altarLegendaryWH.weapons.pureblade.listeners.PureBladeListener;
import dev.whersss.altarLegendaryWH.weapons.pureblade.managers.PureBossBarManager;

import dev.whersss.altarLegendaryWH.weapons.shadowblade.managers.ShadowBladeManager;
import dev.whersss.altarLegendaryWH.weapons.shadowblade.listeners.ShadowBladeListener;
import dev.whersss.altarLegendaryWH.weapons.shadowblade.tasks.ShadowBladePassiveTask;
import dev.whersss.altarLegendaryWH.weapons.windweaver.listeners.WindWeaverListener;

import dev.whersss.altarLegendaryWH.weapons.hyperion.listeners.HyperionListener;
import dev.whersss.altarLegendaryWH.weapons.hyperion.managers.HyperionCooldownManager;

import dev.whersss.altarLegendaryWH.utils.ItemUtils;
import dev.whersss.altarLegendaryWH.utils.WeaponFactory;
import dev.whersss.altarLegendaryWH.weapons.witherblade.managers.WitherManager;
import dev.whersss.altarLegendaryWH.weapons.witherblade.listeners.WitherBladeListener;

import dev.whersss.altarLegendaryWH.weapons.crazyslots.managers.CrazySlotsManager;
import dev.whersss.altarLegendaryWH.weapons.crazyslots.listeners.CrazySlotsListener;

import dev.whersss.altarLegendaryWH.weapons.earthgauntlet.managers.EarthGauntletManager;
import dev.whersss.altarLegendaryWH.weapons.earthgauntlet.listeners.EarthGauntletListener;

import dev.whersss.altarLegendaryWH.weapons.cutlass.managers.CutlassManager;
import dev.whersss.altarLegendaryWH.weapons.cutlass.listeners.CutlassListener;

import dev.whersss.altarLegendaryWH.items.copperarmor.listeners.CopperArmorListener;
import dev.whersss.altarLegendaryWH.items.copperarmor.tasks.CopperArmorTask;

import dev.whersss.altarLegendaryWH.items.copperpickaxe.listeners.CopperPickaxeListener;

import dev.whersss.altarLegendaryWH.items.weaponshandle.WeaponsHandleItem;
import dev.whersss.altarLegendaryWH.items.illusioncore.IllusionCoreItem;
import dev.whersss.altarLegendaryWH.items.vulcanskull.VulcanSkullItem;
import dev.whersss.altarLegendaryWH.altars.Altar;
import dev.whersss.altarLegendaryWH.altars.AltarManager;
import dev.whersss.altarLegendaryWH.altars.AltarLanguageManager;
import dev.whersss.altarLegendaryWH.altars.commands.EditAltarCommand;
import dev.whersss.altarLegendaryWH.altars.listeners.AltarListener;
import dev.whersss.altarLegendaryWH.altars.listeners.AltarBlockListener;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

import dev.whersss.altarLegendaryWH.weapons.paladinsbattleaxe.managers.PaladinsBattleAxeManager;
import dev.whersss.altarLegendaryWH.weapons.paladinsbattleaxe.listeners.PaladinsBattleAxeListener;
import dev.whersss.altarLegendaryWH.integrations.worldguard.WorldGuardManager;
import dev.whersss.altarLegendaryWH.integrations.worldguard.WorldGuardAbilityGate;
import dev.whersss.altarLegendaryWH.managers.VisualCleanupManager;
import dev.whersss.altarLegendaryWH.managers.PlayerVisibilityManager;
import dev.whersss.altarLegendaryWH.weapons.echo.listeners.EchoListener;
import dev.whersss.altarLegendaryWH.weapons.echo.managers.EchoManager;
import dev.whersss.altarLegendaryWH.weapons.eclipse.listeners.EclipseListener;
import dev.whersss.altarLegendaryWH.weapons.eclipse.managers.EclipseManager;
import dev.whersss.altarLegendaryWH.weapons.nukeremote.listeners.NukeRemoteListener;
import dev.whersss.altarLegendaryWH.weapons.striker.listeners.StrikerListener;
import dev.whersss.altarLegendaryWH.weapons.wandofillusion.listeners.WandOfIllusionListener;
import dev.whersss.altarLegendaryWH.weapons.wandofillusion.managers.WandOfIllusionManager;

public class AltarLegendaryWH extends JavaPlugin {
    @Override
    public void onLoad() {
        WorldGuardManager.registerFlag();
    }


    private static AltarLegendaryWH instance;

    private NamespacedKey killsKey;
    private NamespacedKey vulcanKey;
    private NamespacedKey arrowKey;
    private NamespacedKey paleGunKey;
    private NamespacedKey hyperionKey;
    private NamespacedKey witherKey;
    private NamespacedKey paladinsBattleAxeKey;
    private NamespacedKey knightfallTierKey;
    private PaladinsBattleAxeManager paladinsBattleAxeManager;
    private PaladinsBattleAxeListener paladinsBattleAxeListener;
    private PlayerVisibilityManager visibilityManager;
    private EchoManager echoManager;
    private EclipseManager eclipseManager;
    private WandOfIllusionManager wandOfIllusionManager;
    private StrikerListener strikerListener;
    private NukeRemoteListener nukeRemoteListener;
    private CrazySlotsManager crazySlotsManager;
    private CrazySlotsListener crazySlotsListener;
    private WorldGuardManager worldGuardManager;
    private VisualCleanupManager visualCleanupManager;
    private EditAltarCommand editAltarCommand;


    private FriendManager friendManager;
    private CleanDamageManager cleanDamageManager;
    private EarthGauntletManager earthGauntletManager;
    private CutlassManager cutlassManager;

    private BoneCooldownManager boneCooldownManager;
    private BloodAbilityManager bloodAbilityManager;
    private BloodBossBarManager bloodBossBarManager;
    private NightAbilityListener nightAbilityListener;
    private NightHealthStealManager nightHealthManager;
    private FrostBossBarManager frostBossBarManager;
    private FrostAbilityManager frostAbilityManager;
    private PaleGunAbilityManager paleGunAbilityManager;
    private KnightfallManager knightfallManager;
    private PureBossBarManager pureBossBarManager;
    private PureBladeManager pureBladeManager;
    private ShadowBladeManager shadowBladeManager;
    private WindWeaverListener windWeaverListener;
    private CopperArmorTask copperArmorTask;
    private WitherManager witherManager;
    private File weaponsFile;
    private FileConfiguration weaponsConfig;
    private File itemsFile;
    private FileConfiguration itemsConfig;
    private File altarsConfigFile;
    private FileConfiguration altarsConfig;
    private File modelsFile;
    private FileConfiguration modelsConfig;
    private AltarManager altarManager;
    private AltarLanguageManager altarLanguageManager;
    private final java.util.Map<Integer, Boolean> wasAltarOnCooldown = new java.util.HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveDefaultWeaponsConfig();
        saveDefaultItemsConfig();
        saveDefaultAltarsConfig();
        saveDefaultModelsConfig();

        killsKey = new NamespacedKey(this, "bloodlust_kills");
        vulcanKey = new NamespacedKey(this, "vulcan_crossbow");
        arrowKey = new NamespacedKey(this, "vulcan_arrow");
        paleGunKey = new NamespacedKey(this, "pale_gun");
        hyperionKey = new NamespacedKey(this, "hyperion_sword");
        witherKey = new NamespacedKey(this, "wither_blade");
        knightfallTierKey = new NamespacedKey(this, "knightfall_tier");
        visualCleanupManager = new VisualCleanupManager(this);
        worldGuardManager = new WorldGuardManager(this);
        getServer().getPluginManager().registerEvents(new WorldGuardAbilityGate(this, worldGuardManager), this);

        paladinsBattleAxeKey = new NamespacedKey(this, "paladins_battle_axe");
        paladinsBattleAxeManager = new PaladinsBattleAxeManager(this);
        paladinsBattleAxeListener = new PaladinsBattleAxeListener(this, paladinsBattleAxeManager);
        getServer().getPluginManager().registerEvents(paladinsBattleAxeListener, this);

        crazySlotsManager = new CrazySlotsManager(this);
        crazySlotsListener = new CrazySlotsListener(this, crazySlotsManager);
        getServer().getPluginManager().registerEvents(crazySlotsListener, this);

        friendManager = new FriendManager(this);
        cleanDamageManager = new CleanDamageManager(this);
        visibilityManager = new PlayerVisibilityManager(this);
        visibilityManager.start();
        echoManager = new EchoManager(this);
        eclipseManager = new EclipseManager(this, visibilityManager);
        wandOfIllusionManager = new WandOfIllusionManager(this, visibilityManager);
        wandOfIllusionManager.start();
        strikerListener = new StrikerListener(this);
        nukeRemoteListener = new NukeRemoteListener(this);
        earthGauntletManager = new EarthGauntletManager(this);
        cutlassManager = new CutlassManager(this);

        boneCooldownManager = new BoneCooldownManager(this);
        bloodBossBarManager = new BloodBossBarManager(this);
        bloodAbilityManager = new BloodAbilityManager(this, bloodBossBarManager);
        nightAbilityListener = new NightAbilityListener(this);
        nightHealthManager = new NightHealthStealManager(this);
        knightfallManager = new KnightfallManager(this);
        shadowBladeManager = new ShadowBladeManager(this);
        witherManager = new WitherManager(this);
        windWeaverListener = new WindWeaverListener(this);

        frostBossBarManager = new FrostBossBarManager(this);
        frostAbilityManager = new FrostAbilityManager(this, frostBossBarManager);
        paleGunAbilityManager = new PaleGunAbilityManager(this);

        pureBossBarManager = new PureBossBarManager(this);
        pureBladeManager = new PureBladeManager(this, pureBossBarManager);

        PluginCommand cmd = getCommand("altarlegendary");
        if (cmd != null) {
            cmd.setExecutor(new AltarLegendaryCommand(this));
            cmd.setTabCompleter(new AltarLegendaryTabCompleter(this));
        }

        PluginCommand friendCmd = getCommand("friendlist");
        if (friendCmd != null) {
            friendCmd.setExecutor(new FriendListCommand(this));
            friendCmd.setTabCompleter(new FriendListTabCompleter(this));
        }

        var weaponUpgrades = new dev.whersss.altarLegendaryWH.listeners.WeaponUpgradeListener(this);
        getServer().getPluginManager().registerEvents(weaponUpgrades, this);
        getServer().getOnlinePlayers().forEach(weaponUpgrades::upgradeInventory);
        getServer().getPluginManager().registerEvents(visibilityManager, this);
        getServer().getPluginManager().registerEvents(new EchoListener(echoManager), this);
        getServer().getPluginManager().registerEvents(new EclipseListener(eclipseManager), this);
        getServer().getPluginManager().registerEvents(new WandOfIllusionListener(wandOfIllusionManager), this);
        getServer().getPluginManager().registerEvents(strikerListener, this);
        getServer().getPluginManager().registerEvents(nukeRemoteListener, this);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.weapons.boneblade.listeners.BladeListener(this), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.weapons.bloodlust.listeners.BloodLustListener(this, bloodAbilityManager), this);
        new dev.whersss.altarLegendaryWH.weapons.bloodlust.tasks.PassiveAuraTask(this).runTaskTimer(this, 0L, 1L);
        getServer().getPluginManager().registerEvents(nightAbilityListener, this);
        new dev.whersss.altarLegendaryWH.weapons.nightpiercer.tasks.NightPassiveTask().runTaskTimer(this, 0L, 20L);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.weapons.vulcan.listeners.VulcanShootListener(), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.weapons.vulcan.listeners.VulcanHitListener(), this);
        getServer().getPluginManager().registerEvents(new PaleGunListener(this, paleGunAbilityManager), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.listeners.ItemProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new FrostListener(frostAbilityManager), this);
        getServer().getPluginManager().registerEvents(new PureBladeListener(pureBladeManager), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.weapons.knightfall.listeners.KnightfallListener(this, knightfallManager), this);
        new KnightfallPassiveTask(this).runTaskTimer(this, 0L, 1L);
        getServer().getPluginManager().registerEvents(new ShadowBladeListener(this, shadowBladeManager), this);
        new ShadowBladePassiveTask().runTaskTimer(this, 0L, 1L);
        getServer().getPluginManager().registerEvents(windWeaverListener, this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.items.wardenheart.listeners.WardenHeartDropListener(this), this);

        getServer().getPluginManager().registerEvents(new HyperionListener(), this);

        getServer().getPluginManager().registerEvents(new CopperArmorListener(this), this);
        copperArmorTask = new CopperArmorTask(this);
        getServer().getPluginManager().registerEvents(copperArmorTask, this);
        copperArmorTask.runTaskTimer(this, 0L, 1L);

        getServer().getPluginManager().registerEvents(new WitherBladeListener(this, witherManager), this);

        getServer().getPluginManager().registerEvents(new EarthGauntletListener(this, earthGauntletManager), this);

        getServer().getPluginManager().registerEvents(new CutlassListener(cutlassManager), this);

        getServer().getPluginManager().registerEvents(new CopperPickaxeListener(this), this);
        getServer().getPluginManager().registerEvents(new dev.whersss.altarLegendaryWH.utils.SpeedBuffUtils(), this);

        altarLanguageManager = new AltarLanguageManager(this);
        altarLanguageManager.reload();

        altarManager = new AltarManager(this);
        altarManager.loadAltars();

        editAltarCommand = new EditAltarCommand(this);

        getServer().getPluginManager().registerEvents(new AltarListener(this), this);
        getServer().getPluginManager().registerEvents(new AltarBlockListener(this), this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (altarManager == null) return;
            for (Integer id : altarManager.getAltarsIds()) {
                Altar altar = altarManager.getAltar(id);
                if (!altar.canRender()) {
                    if (altar.hasTrackedVisuals()) altar.removeAllEntities();
                    continue;
                }
                long remaining = altar.getCooldownRemaining();
                boolean currentlyOnCooldown = remaining > 0;

                boolean finished = !currentlyOnCooldown && wasAltarOnCooldown.getOrDefault(id, false);
                if (finished || altar.needsVisuals(currentlyOnCooldown)) altar.spawnEntities();
                else if (currentlyOnCooldown) altar.updateRecipeDisplay();
                if (finished) handleAltarCooldownEnd(altar);
                altar.rotateItemDisplay();
                wasAltarOnCooldown.put(id, currentlyOnCooldown);
            }
        }, 1L, 10L);

        registerRecipes();

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : getServer().getOnlinePlayers()) {
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if (WeaponFactory.isAltarWeapon(item, "knightfall")) {
                        int kills = item.getItemMeta().getPersistentDataContainer().getOrDefault(killsKey, PersistentDataType.INTEGER, 0);
                        int cmd = item.getItemMeta().hasCustomModelData() ? item.getItemMeta().getCustomModelData() : 0;
                        boolean hasDensity = item.getItemMeta().hasEnchant(Enchantment.DENSITY);
                        int tier = item.getItemMeta().getPersistentDataContainer().getOrDefault(knightfallTierKey, PersistentDataType.INTEGER,
                                (cmd >= 3003 || cmd == 3) ? 3 : (hasDensity ? 2 : ((cmd >= 3002 || cmd == 2) ? 1 : 0)));

                        if ((kills >= 4 && tier < 1) || (kills >= 8 && tier < 2) || (kills >= 10 && tier < 3)) {
                            TextUtils.sendActionBar(p, TextUtils.legacy(tr("&aНажмите &2[Смена руки] &aчтобы улучшить оружие.", "&aPress &2[OffHand] &ato upgrade the weapon.")));
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);

        getLogger().info("AltarLegendaryWH enabled.");
    }

    private final java.util.Set<NamespacedKey> recipeKeys = new java.util.LinkedHashSet<>();

    public void discoverRecipes(Player player) {
        player.discoverRecipes(recipeKeys);
    }

    public void registerRecipes() {
        recipeKeys.clear();
        registerConfiguredRecipe(
                new NamespacedKey(this, "weapons_handle"),
                WeaponsHandleItem.create(),
                "items.recipes.weapon-handle",
                new String[]{" N ", " S ", " N "},
                new char[]{'N', 'S'},
                new Material[]{Material.NETHERITE_INGOT, Material.NETHER_STAR}
        );
        registerConfiguredRecipe(
                new NamespacedKey(this, "illusion_core"),
                IllusionCoreItem.create(),
                "items.recipes.illusion-core",
                new String[]{"DSD", "SHS", "DSD"},
                new char[]{'D', 'S', 'H'},
                new Material[]{Material.ANCIENT_DEBRIS, Material.SKELETON_SKULL, Material.HEAVY_CORE}
        );
        registerConfiguredRecipe(
                new NamespacedKey(this, "vulcan_skull"),
                VulcanSkullItem.create(),
                "items.recipes.vulcan-skull",
                new String[]{"DMD", "MSM", "DMD"},
                new char[]{'D', 'M', 'S'},
                new Material[]{Material.ANCIENT_DEBRIS, Material.MAGMA_BLOCK, Material.WITHER_SKELETON_SKULL}
        );
        Bukkit.updateRecipes();
        Bukkit.getOnlinePlayers().forEach(this::discoverRecipes);
    }

    private void registerConfiguredRecipe(NamespacedKey key, ItemStack result, String path, String[] defaultShape, char[] ingredientKeys, Material[] defaultMaterials) {
        Bukkit.removeRecipe(key, false);
        if (!getItemsConfig().getBoolean(path + ".enabled", true)) {
            return;
        }

        try {
            ShapedRecipe recipe = new ShapedRecipe(key, result);
            List<String> shapeList = getItemsConfig().getStringList(path + ".shape");
            String[] shape = shapeList.isEmpty() ? defaultShape : shapeList.toArray(String[]::new);
            recipe.shape(shape);

            String keys = new String(ingredientKeys);
            for (char symbol : recipe.getIngredientMap().keySet()) {
                if (symbol == ' ') continue;
                int index = keys.indexOf(symbol);
                Material fallback = index < 0 ? null : defaultMaterials[index];
                Material material = resolveMaterial(getItemsConfig().getString(path + ".ingredients." + symbol), fallback);
                if (material == null || !material.isItem() || material.isAir()) {
                    throw new IllegalArgumentException("Invalid ingredient " + symbol);
                }
                recipe.setIngredient(symbol, material);
            }

            if (Bukkit.addRecipe(recipe, false)) recipeKeys.add(key);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            getLogger().warning("Invalid recipe " + path + ": " + ex.getMessage());
        }
    }

    public void saveDefaultWeaponsConfig() {
        weaponsFile = new File(getDataFolder(), "weapons.yml");
        if (!weaponsFile.exists()) {
            saveResource("weapons.yml", false);
        }
        reloadWeaponsConfig();
    }

    public void reloadWeaponsConfig() {
        if (weaponsFile == null) {
            weaponsFile = new File(getDataFolder(), "weapons.yml");
        }
        weaponsConfig = loadSettings(weaponsFile, weaponsConfig);
    }

    private FileConfiguration loadSettings(File file, FileConfiguration previous) {
        var settings = new YamlConfiguration();
        var defaults = new YamlConfiguration();
        try (var reader = new InputStreamReader(getResource(file.getName()), StandardCharsets.UTF_8)) {
            defaults.load(reader);
            settings.load(file);
        } catch (IOException | InvalidConfigurationException ex) {
            getLogger().warning("Could not load " + file.getName() + ". Keeping previous settings. " + ex.getMessage());
            return previous != null ? previous : defaults;
        }

        for (String path : defaults.getKeys(true)) {
            if (defaults.isConfigurationSection(path) && settings.contains(path) && !settings.isConfigurationSection(path)) {
                getLogger().warning("Expected a section at " + path + " in " + file.getName() + ". Skipping migration.");
                return settings;
            }
        }
        boolean changed = false;
        if (file.equals(modelsFile)) {
            changed = migrateModels(settings, defaults);
        } else if (file.equals(weaponsFile) && !settings.contains("wand-of-illusion.transform.mob-duration-seconds")
                && settings.getInt("wand-of-illusion.power.cooldown") == 15) {
            // Preserve the previous upgrade path for the original 1.5.0 cooldown.
            settings.set("wand-of-illusion.power.cooldown", 1);
            changed = true;
        }
        // Copy individual missing keys. Keep custom values, additional sections and lists intact.
        for (String path : defaults.getKeys(true)) {
            if (defaults.isConfigurationSection(path) || settings.contains(path)) continue;
            settings.set(path, defaults.get(path));
            settings.setComments(path, defaults.getComments(path));
            changed = true;
        }
        if (changed) {
            try {
                var temporary = Files.createTempFile(file.getParentFile().toPath(), file.getName(), ".tmp");
                try {
                    settings.save(temporary.toFile());
                    Files.move(temporary, file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } finally {
                    Files.deleteIfExists(temporary);
                }
            } catch (IOException ex) {
                getLogger().warning("Could not save updated " + file.getName() + ": " + ex.getMessage());
            }
        }
        return settings;
    }

    public FileConfiguration getWeaponsConfig() {
        if (weaponsConfig == null) {
            reloadWeaponsConfig();
        }
        return weaponsConfig;
    }

    public void saveDefaultItemsConfig() {
        itemsFile = new File(getDataFolder(), "items.yml");
        if (!itemsFile.exists()) {
            saveResource("items.yml", false);
        }
        reloadItemsConfig();
    }

    public void reloadItemsConfig() {
        if (itemsFile == null) {
            itemsFile = new File(getDataFolder(), "items.yml");
        }
        itemsConfig = loadSettings(itemsFile, itemsConfig);
        ItemUtils.loadCraftingModels();
    }

    public FileConfiguration getItemsConfig() {
        if (itemsConfig == null) {
            reloadItemsConfig();
        }
        return itemsConfig;
    }

    private Material resolveMaterial(String configuredName, Material fallback) {
        if (configuredName == null || configuredName.isBlank()) {
            return fallback;
        }

        Material material = Material.matchMaterial(configuredName.toUpperCase(Locale.ROOT));
        return material != null ? material : fallback;
    }

    @Override
    public void onDisable() {
        dev.whersss.altarLegendaryWH.utils.OrbitalCraterTask.releaseTickets(this);
        if (nukeRemoteListener != null) nukeRemoteListener.cleanup();
        if (wandOfIllusionManager != null) wandOfIllusionManager.cleanup();
        if (visibilityManager != null) visibilityManager.cleanup();
        if (boneCooldownManager != null) boneCooldownManager.removeAllBars();
        if (bloodBossBarManager != null) bloodBossBarManager.clearAll();
        if (bloodAbilityManager != null) bloodAbilityManager.cleanup();
        if (nightHealthManager != null) nightHealthManager.revertAll();
        NightBossBarCooldown.clearAll();
        if (pureBossBarManager != null) pureBossBarManager.clearAll();
        if (frostBossBarManager != null) frostBossBarManager.clearAll();
        if (paleGunAbilityManager != null) paleGunAbilityManager.clearAll();
        if (windWeaverListener != null) windWeaverListener.removeAllBars();
        if (knightfallManager != null) knightfallManager.clearAllBars();
        if (shadowBladeManager != null) shadowBladeManager.clearAllBars();
        if (witherManager != null) witherManager.clearAllBars();
        if (earthGauntletManager != null) earthGauntletManager.cleanupAll();
        if (friendManager != null) friendManager.saveFriends();
        if (cutlassManager != null) cutlassManager.cleanupAll();
        if (visualCleanupManager != null) visualCleanupManager.cleanupAll();
        if (paladinsBattleAxeManager != null) paladinsBattleAxeManager.clearAllBars();
        if (crazySlotsManager != null) crazySlotsManager.forceRevertAll();

        if (cleanDamageManager != null) cleanDamageManager.clear();
        if (copperArmorTask != null) copperArmorTask.cleanup();
        dev.whersss.altarLegendaryWH.utils.SpeedBuffUtils.cleanupAll();
        TextUtils.clearBossBars();

        VulcanCooldownManager.clearAllBars();
        VulcanChargeManager.cancelAll();

        HyperionCooldownManager.clearAllBars();

        if (altarManager != null) {
            altarManager.saveAltars();
            altarManager.cleanupEntities();
        }

        getLogger().info("AltarLegendaryWH disabled.");
    }

    public static AltarLegendaryWH getInstance() { return instance; }
    public NamespacedKey getKillsKey() { return killsKey; }
    public NamespacedKey getVulcanKey() { return vulcanKey; }
    public NamespacedKey getArrowKey() { return arrowKey; }
    public NamespacedKey getPaleGunKey() { return paleGunKey; }
    public NamespacedKey getHyperionKey() { return hyperionKey; }
    public NamespacedKey getWitherKey() { return witherKey; }
    public NamespacedKey getKnightfallTierKey() { return knightfallTierKey; }

    public FriendManager getFriendManager() { return friendManager; }
    public CleanDamageManager getCleanDamageManager() { return cleanDamageManager; }
    public EarthGauntletManager getEarthGauntletManager() { return earthGauntletManager; }
    public CutlassManager getCutlassManager() { return cutlassManager; }

    public BoneCooldownManager getBoneCooldownManager() { return boneCooldownManager; }
    public BloodAbilityManager getBloodAbilityManager() { return bloodAbilityManager; }
    public BloodBossBarManager getBloodBossBarManager() { return bloodBossBarManager; }
    public NightAbilityListener getNightAbilityListener() { return nightAbilityListener; }
    public NightHealthStealManager getNightHealthManager() { return nightHealthManager; }
    public PureBladeManager getPureBladeManager() { return pureBladeManager; }
    public WindWeaverListener getWindWeaverListener() { return windWeaverListener; }

    public boolean isEnglish() {
        return "en_US".equalsIgnoreCase(getConfig().getString("lang", "en_US"));
    }

    public String tr(String ru, String en) {
        return isEnglish() ? en : ru;
    }

    public boolean isLimitsEnabled() {
        return getConfig().getBoolean("limits.enabled", false);
    }

    public double getLegendaryMaxY() {
        return getConfig().getDouble("limits.max-y-height", 200.0);
    }

    public boolean isAboveLegendaryHeight(Player player) {
        return isLimitsEnabled() && player.getLocation().getY() > getLegendaryMaxY();
    }
    public void resetAllCooldowns(Player player) {
        if (echoManager != null) echoManager.resetCooldowns(player);
        if (eclipseManager != null) eclipseManager.resetCooldowns(player);
        if (wandOfIllusionManager != null) wandOfIllusionManager.resetCooldowns(player);
        if (strikerListener != null) strikerListener.resetCooldowns(player);
        if (nukeRemoteListener != null) nukeRemoteListener.resetCooldowns(player);
        if (boneCooldownManager != null) boneCooldownManager.resetPlayer(player);
        if (bloodBossBarManager != null) bloodBossBarManager.resetPlayer(player);
        if (nightAbilityListener != null) nightAbilityListener.resetCooldowns(player);
        NightBossBarCooldown.resetPlayer(player);
        if (frostBossBarManager != null) frostBossBarManager.resetPlayer(player);
        if (paleGunAbilityManager != null) paleGunAbilityManager.resetPlayer(player);
        if (pureBladeManager != null) pureBladeManager.resetCooldowns(player);
        if (knightfallManager != null) knightfallManager.resetCooldowns(player);
        if (shadowBladeManager != null) shadowBladeManager.resetCooldowns(player);
        if (witherManager != null) witherManager.resetCooldowns(player);
        if (earthGauntletManager != null) earthGauntletManager.resetCooldowns(player);
        if (cutlassManager != null) cutlassManager.resetCooldowns(player);
        if (windWeaverListener != null) windWeaverListener.resetPlayer(player);
        VulcanCooldownManager.resetPlayer(player);
        HyperionCooldownManager.resetPlayer(player);
        if (paladinsBattleAxeManager != null) paladinsBattleAxeManager.resetCooldowns(player);
        if (crazySlotsManager != null) crazySlotsManager.resetPlayer(player);
        TextUtils.removePlayerFromAllBossBars(player);
    }

    private void handleAltarCooldownEnd(Altar altar) {
        if (altar.getResultItem() == null || altar.getLocation() == null) return;

        org.bukkit.Location loc = altar.getLocation();
        String coordsText = loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ();

        Component msg = altarLanguageManager.component("altar.ready_prefix")
                .append(Component.text(coordsText))
                .append(altarLanguageManager.component("altar.ready_suffix"));

        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                p.playSound(p.getLocation(), org.bukkit.Sound.ITEM_GOAT_HORN_SOUND_1, 1.0f, 1.0f);
            } catch (Throwable t) {
                p.playSound(p.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_BELL, 1.0f, 1.0f);
            }
            p.sendMessage(msg);
        }
    }

    public void saveDefaultAltarsConfig() {
        altarsConfigFile = new File(getDataFolder(), "altars.yml");
        if (!altarsConfigFile.exists()) {
            saveResource("altars.yml", false);
        }
        altarsConfig = YamlConfiguration.loadConfiguration(altarsConfigFile);
    }

    public void reloadAltarsConfig() {
        if (altarsConfigFile == null) {
            altarsConfigFile = new File(getDataFolder(), "altars.yml");
        }
        altarsConfig = YamlConfiguration.loadConfiguration(altarsConfigFile);
    }

    public void saveAltarsConfig() {
        try {
            if (altarsConfig != null && altarsConfigFile != null) {
                altarsConfig.save(altarsConfigFile);
            }
        } catch (Exception e) {
            getLogger().severe("Could not save altars.yml: " + e.getMessage());
        }
    }

    public FileConfiguration getAltarsConfig() {
        if (altarsConfig == null) {
            reloadAltarsConfig();
        }
        return altarsConfig;
    }

    public void saveDefaultModelsConfig() {
        modelsFile = new File(getDataFolder(), "models.yml");
        if (!modelsFile.exists()) {
            saveResource("models.yml", false);
        }
        reloadModelsConfig();
    }

    public void reloadModelsConfig() {
        if (modelsFile == null) {
            modelsFile = new File(getDataFolder(), "models.yml");
        }
        modelsConfig = loadSettings(modelsFile, modelsConfig);
    }

    private boolean migrateModels(FileConfiguration settings, FileConfiguration defaults) {
        boolean changed = false;
        if (settings.getInt("tooltip-revision") < 2) {
            migrateTooltip(settings, "wand_of_illusion", "pure", "gold");
            migrateTooltip(settings, "echo", "earth", "ancient");
            migrateTooltip(settings, "eclipse", "gold", "eclipse");
            settings.set("tooltip-revision", 2);
            changed = true;
        }
        if (settings.getInt("model-revision") >= 1) return changed;
        for (String path : defaults.getKeys(true)) {
            if (!path.endsWith(".item-model")) continue;
            String section = path.substring(0, path.lastIndexOf('.'));
            String cmd = section + ".custom-model-data";
            String material = section.startsWith("weapons.knightfall.") ? "weapons.knightfall.material" : section + ".material";
            String model = settings.getString(path, "");
            boolean oldScythe = section.equals("weapons.frost_scythe") && model.equals("minecraft:netherite_sword");
            if (!model.isBlank() && !oldScythe) continue;
            if (settings.getInt(cmd, defaults.getInt(cmd)) == defaults.getInt(cmd)
                    && defaults.getString(material).equalsIgnoreCase(settings.getString(material, defaults.getString(material)))) {
                settings.set(path, defaults.get(path));
            } else if (!settings.contains(path)) {
                settings.set(path, "");
            }
        }
        settings.set("model-revision", 1);
        return true;
    }

    private void migrateTooltip(FileConfiguration settings, String id, String previous, String updated) {
        String path = "weapons." + id + ".tooltip-style";
        if (("minecraft:" + previous).equals(settings.getString(path))) settings.set(path, "minecraft:" + updated);
    }

    public FileConfiguration getModelsConfig() {
        if (modelsConfig == null) {
            reloadModelsConfig();
        }
        return modelsConfig;
    }

        public NamespacedKey getPaladinsBattleAxeKey() { return paladinsBattleAxeKey; }
    public PaladinsBattleAxeManager getPaladinsBattleAxeManager() { return paladinsBattleAxeManager; }
    public CrazySlotsManager getCrazySlotsManager() { return crazySlotsManager; }
    public WorldGuardManager getWorldGuardManager() { return worldGuardManager; }
    public VisualCleanupManager getVisualCleanupManager() { return visualCleanupManager; }
    public PaleGunAbilityManager getPaleGunAbilityManager() { return paleGunAbilityManager; }
    public EditAltarCommand getEditAltarCommand() { return editAltarCommand; }

    public AltarManager getAltarManager() { return altarManager; }
    public AltarLanguageManager getAltarLanguageManager() { return altarLanguageManager; }
}
