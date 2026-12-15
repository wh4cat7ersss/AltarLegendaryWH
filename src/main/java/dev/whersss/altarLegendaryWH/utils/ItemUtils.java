package dev.whersss.altarLegendaryWH.utils;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.items.illusioncore.IllusionCoreItem;
import dev.whersss.altarLegendaryWH.items.shards.hyperionshard.HyperionShardItem;
import dev.whersss.altarLegendaryWH.items.shards.paleshard.PaleShardItem;
import dev.whersss.altarLegendaryWH.items.shards.vampireshard.VampireShardItem;
import dev.whersss.altarLegendaryWH.items.vulcanskull.VulcanSkullItem;
import dev.whersss.altarLegendaryWH.items.wardenheart.WardenHeartItem;
import dev.whersss.altarLegendaryWH.items.weaponshandle.WeaponsHandleItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ItemUtils {

    private static final boolean HAS_COMPONENT_META;
    private static final Map<ItemStack, NamespacedKey> LEGACY_MATERIALS = new HashMap<>();

    static {
        boolean has = false;
        try {
            ItemMeta.class.getMethod("displayName", Component.class);
            has = true;
        } catch (Throwable ignored) {
        }
        HAS_COMPONENT_META = has;
    }

    private ItemUtils() {
    }

    public static void loadCraftingModels() {
        LEGACY_MATERIALS.clear();
        for (var item : List.of(WeaponsHandleItem.create(), IllusionCoreItem.create(), VulcanSkullItem.create(),
                WardenHeartItem.create(), VampireShardItem.create(), PaleShardItem.create(), HyperionShardItem.create())) {
            var model = item.getItemMeta().getItemModel();
            item.editMeta(meta -> meta.setItemModel(null));
            LEGACY_MATERIALS.put(item, model);
        }
    }

    // Before named models, these materials had no identifying tag. Compare their complete metadata.
    public static NamespacedKey pendingItemModel(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        if (item.getType() != Material.PAPER && item.getType() != Material.CLAY_BALL && item.getType() != Material.FEATHER) {
            return WeaponFactory.pendingItemModel(item);
        }
        var meta = item.getItemMeta();
        if (meta.hasItemModel()) return null;
        if (meta.hasDisplayName() && meta.hasLore() && meta.hasCustomModelData()) {
            var sample = item.asOne();
            if (item.getType() == Material.CLAY_BALL) {
                sample.editMeta(m -> m.getPersistentDataContainer().remove(skullId()));
            }
            var model = LEGACY_MATERIALS.get(sample);
            if (model != null) return model;
        }
        return WeaponFactory.pendingItemModel(item);
    }

    private static NamespacedKey skullId() {
        return new NamespacedKey(AltarLegendaryWH.getInstance(), "unique_uuid");
    }

    public static boolean upgradeItemModel(ItemStack item) {
        NamespacedKey model = pendingItemModel(item);
        if (model == null) return false;
        return item.editMeta(meta -> {
            meta.setItemModel(model);
            // A random UUID made every previous Vulcan's Skull recipe incompatible after restart.
            if (model.equals(new NamespacedKey("altar", "vulcan_skull"))) meta.getPersistentDataContainer().remove(skullId());
        });
    }

    public static void setDisplayName(ItemMeta meta, Component component) {
        if (meta == null || component == null) return;
        if (HAS_COMPONENT_META) {
            try {
                meta.displayName(component);
                return;
            } catch (Throwable ignored) {
            }
        }
        meta.setDisplayName(TextUtils.toLegacy(component));
    }

    public static void setLore(ItemMeta meta, List<Component> lore) {
        if (meta == null) return;
        if (HAS_COMPONENT_META) {
            try {
                meta.lore(lore);
                return;
            } catch (Throwable ignored) {
            }
        }
        if (lore == null) {
            meta.setLore(null);
        } else {
            List<String> list = new ArrayList<>(lore.size());
            for (Component c : lore) {
                list.add(TextUtils.toLegacy(c));
            }
            meta.setLore(list);
        }
    }
}
