package dev.whersss.altarLegendaryWH.menus;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.altars.Altar;
import dev.whersss.altarLegendaryWH.altars.AltarPreset;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class AltarRecipeBook {
    public static void open(Player player, AltarLegendaryWH plugin, String altarId) {
        List<Component> pages = new ArrayList<>();
        if (altarId == null) {
            pages.add(Component.text(plugin.tr("Рецепты алтаря", "Altar recipes"), NamedTextColor.DARK_PURPLE)
                    .append(Component.text("\n\n" + plugin.tr(
                            "Собери ингредиенты и нажми ПКМ по алтарю. Для рецепта конкретного алтаря введи /al recipes <ID>.",
                            "Bring the ingredients to an altar and right-click it. For a placed altar, use /al recipes <ID>."), NamedTextColor.BLACK)));
            for (var preset : AltarPreset.values()) addPages(pages, preset.createResult(), preset.recipe());
        } else {
            Altar altar = null;
            try {
                altar = plugin.getAltarManager().getAltar(Integer.parseInt(altarId));
            } catch (NumberFormatException ignored) { }
            if (altar == null || altar.getResultItem() == null || altar.getRecipe().isEmpty()) {
                player.sendMessage(Component.text(plugin.tr("Для этого алтаря нет рецепта.", "This altar has no configured recipe.")));
                return;
            }
            addPages(pages, altar.getResultItem(), altar.getRecipe());
        }
        player.openBook(Book.book(Component.text("AltarLegendaryWH"), Component.text("WHersss"), pages));
    }

    private static void addPages(List<Component> pages, ItemStack result, List<ItemStack> ingredients) {
        for (int first = 0; first < ingredients.size(); first += 4) {
            Component page = Altar.getItemDisplayName(result).append(Component.newline());
            for (ItemStack item : ingredients.subList(first, Math.min(first + 4, ingredients.size()))) {
                page = page.append(Component.newline()).append(Component.text(item.getAmount() + " × ", NamedTextColor.BLACK))
                        .append(Altar.getItemDisplayName(item));
            }
            pages.add(page);
        }
    }

    private AltarRecipeBook() {}
}
