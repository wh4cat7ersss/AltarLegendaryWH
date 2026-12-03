package dev.whersss.altarLegendaryWH.menus;

import dev.whersss.altarLegendaryWH.AltarLegendaryWH;
import dev.whersss.altarLegendaryWH.utils.TextUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class AltarHelpDialog {

    private static final boolean IS_DIALOG_SUPPORTED;

    static {
        boolean supported = false;
        try {
            Class.forName("io.papermc.paper.dialog.Dialog");
            supported = true;
        } catch (Throwable ignored) {
        }
        IS_DIALOG_SUPPORTED = supported;
    }

    public static void open(Player player, AltarLegendaryWH plugin) {
        boolean ru = !plugin.isEnglish();

        if (IS_DIALOG_SUPPORTED) {
            try {
                PaperDialogHolder.open(player, ru);
                return;
            } catch (Throwable ignored) {
            }
        }
        sendChatFallback(player, ru);
    }

    private static class PaperDialogHolder {
        static void open(Player player, boolean ru) {
            io.papermc.paper.dialog.Dialog dialog = io.papermc.paper.dialog.Dialog.create(factory -> {
                Component title = TextUtils.shadow(Component.text(
                        ru ? "AltarLegendaryWH — Руководство" : "AltarLegendaryWH — Tutorial Guide",
                        NamedTextColor.GOLD,
                        TextDecoration.BOLD
                ));

                List<io.papermc.paper.registry.data.dialog.body.DialogBody> bodies = new ArrayList<>();

                bodies.add(io.papermc.paper.registry.data.dialog.body.DialogBody.plainMessage(guide(ru)));

                io.papermc.paper.registry.data.dialog.DialogBase base = io.papermc.paper.registry.data.dialog.DialogBase.builder(title)
                        .externalTitle(title)
                        .canCloseWithEscape(true)
                        .body(bodies)
                        .build();

                List<io.papermc.paper.registry.data.dialog.ActionButton> actionButtons = new ArrayList<>();

                // Weapons Menu Button
                actionButtons.add(io.papermc.paper.registry.data.dialog.ActionButton.builder(
                                Component.text(ru ? "⚔ Оружия" : "⚔ Weapons", NamedTextColor.YELLOW, TextDecoration.BOLD))
                        .tooltip(Component.text(ru ? "Открыть меню легендарных оружий" : "Open legendary weapons menu", NamedTextColor.GRAY))
                        .action(io.papermc.paper.registry.data.dialog.action.DialogAction.staticAction(ClickEvent.runCommand("/al show weapons")))
                        .build());

                // Items Menu Button
                actionButtons.add(io.papermc.paper.registry.data.dialog.ActionButton.builder(
                                Component.text(ru ? "📦 Предметы" : "📦 Items", NamedTextColor.AQUA, TextDecoration.BOLD))
                        .tooltip(Component.text(ru ? "Открыть меню ядер и брони" : "Open items and armor menu", NamedTextColor.GRAY))
                        .action(io.papermc.paper.registry.data.dialog.action.DialogAction.staticAction(ClickEvent.runCommand("/al show items")))
                        .build());

                // Altars Help Button
                actionButtons.add(io.papermc.paper.registry.data.dialog.ActionButton.builder(
                                Component.text(ru ? "🏛 Алтари" : "🏛 Altars", NamedTextColor.GOLD, TextDecoration.BOLD))
                        .tooltip(Component.text(ru ? "Показать команды алтарей" : "Show altar commands", NamedTextColor.GRAY))
                        .action(io.papermc.paper.registry.data.dialog.action.DialogAction.staticAction(ClickEvent.runCommand("/al altar help")))
                        .build());

                // Discord Button
                actionButtons.add(io.papermc.paper.registry.data.dialog.ActionButton.builder(
                                Component.text("💬 Discord", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
                        .tooltip(Component.text(ru ? "Скачать актуальный ресурспак" : "Download latest resource pack", NamedTextColor.GRAY))
                        .action(io.papermc.paper.registry.data.dialog.action.DialogAction.staticAction(ClickEvent.openUrl("https://dsc.gg/WHersssDevNotes")))
                        .build());

                io.papermc.paper.registry.data.dialog.ActionButton exitButton = io.papermc.paper.registry.data.dialog.ActionButton.builder(
                                Component.text(ru ? "✖ Закрыть" : "✖ Close", NamedTextColor.RED))
                        .build();

                io.papermc.paper.registry.data.dialog.type.MultiActionType multiAction = io.papermc.paper.registry.data.dialog.type.DialogType.multiAction(actionButtons)
                        .exitAction(exitButton)
                        .columns(2)
                        .build();

                factory.empty().base(base).type(multiAction);
            });

            player.showDialog(dialog);
        }
    }

    public static void sendChatFallback(org.bukkit.command.CommandSender player, boolean ru) {
        TextUtils.sendMessage(player, guide(ru));
    }

    private static Component guide(boolean ru) {
        return TextUtils.legacy(ru ? """
                §e§lАлтари§r
                §7Прочитай рецепт над алтарём. Собери ингредиенты и нажми ПКМ по постаменту.
                §f/al altar create §7— создать алтарь на своём месте.
                §f/al altar set item <id> §7— взять награду в руку и назначить её алтарю.
                §f/al altar set recipe <id> §7— добавить ингредиент из руки. Размер стопки задаёт количество.
                §f/al altar help §7— все команды настройки алтаря.

                §e§lОружие и предметы§r
                §7Управление способностями указано в описании оружия.
                §f/al show weapons §7и §f/al show items §7— открыть меню администратора.
                §f/al give <предмет> <игрок> §7— выдать предмет.
                §f/al cooldown reset <игрок> §7— сбросить перезарядки.

                §e§lСоюзники и регионы§r
                §f/trust add <игрок> §7— защитить союзника от твоих способностей.
                §f/trust remove <игрок> §7— убрать союзника. §f/trust list §7— посмотреть список.
                §7Флаг WorldGuard §faltar-weapons §7управляет способностями в регионе.
                """ : """
                §e§lAltars§r
                §7Read the recipe above the altar. Bring the ingredients and right-click the pedestal.
                §f/al altar create §7— place an altar at your location.
                §f/al altar set item <id> §7— hold the reward and assign it to the altar.
                §f/al altar set recipe <id> §7— add the ingredient in your hand. The stack size sets the quantity.
                §f/al altar help §7— see all altar management commands.

                §e§lWeapons and items§r
                §7Each weapon lists its ability controls in its lore.
                §f/al show weapons §7and §f/al show items §7— open the admin menus.
                §f/al give <item> <player> §7— give an item.
                §f/al cooldown reset <player> §7— reset ability cooldowns.

                §e§lAllies and regions§r
                §f/trust add <player> §7— protect an ally from your abilities.
                §f/trust remove <player> §7— remove an ally. §f/trust list §7— show your allies.
                §7The §faltar-weapons §7WorldGuard flag controls abilities in a region.
                """);
    }
}
