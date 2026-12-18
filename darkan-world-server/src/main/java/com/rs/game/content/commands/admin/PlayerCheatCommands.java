package com.rs.game.content.commands.admin;

import com.rs.cache.loaders.ItemDefinitions;
import com.rs.engine.command.Command;
import com.rs.engine.command.Commands;
import com.rs.game.World;
import com.rs.game.model.entity.player.Player;
import com.rs.game.model.entity.player.Skills;
import com.rs.lib.game.Item;
import com.rs.lib.util.Utils;
import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.annotations.ServerStartupEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@PluginEventHandler
public class PlayerCheatCommands {

    private static final int COMMANDS_PER_PAGE = 75;
    private static final List<String> COMMON_COMMANDS = List.of(
            "setlevel", "spawnitem", "xprate", "item", "master", "heal", "god",
            "completequest", "completeallquests", "infspec", "infpray", "infrun", "infrunes", "boostlevel", "spec", "bank", "tele", "reset");

    @ServerStartupEvent
    public static void load() {
        Commands.addPersonal("admincommands [page]", "Opens this list of available commands.", PlayerCheatCommands::showCommands);
        Commands.addPersonal("spawnitem [itemId (amount)]", "Drops items at your feet with normal drop visibility.", PlayerCheatCommands::spawnItem);
        Commands.addPersonal("heal", "Restores your life points.", (player, args) -> {
            player.heal(player.getMaxHitpoints());
            player.sendMessage("Your life points have been restored.");
        });
    }

    private static void showCommands(Player player, String[] args) {
        Map<String, Command> available = Commands.getAvailableCommands(player);
        Map<Command, List<String>> aliases = new LinkedHashMap<>();
        available.keySet().stream().sorted().forEach(alias ->
                aliases.computeIfAbsent(available.get(alias), command -> new ArrayList<>()).add(alias));

        List<Command> commands = new ArrayList<>(aliases.keySet());
        commands.sort(Comparator.comparingInt((Command command) -> aliases.get(command).stream()
                .mapToInt(alias -> COMMON_COMMANDS.contains(alias) ? COMMON_COMMANDS.indexOf(alias) : COMMON_COMMANDS.size())
                .min().orElse(COMMON_COMMANDS.size())).thenComparing(Command::getUsage));

        int pages = Math.max(1, (commands.size() + COMMANDS_PER_PAGE - 1) / COMMANDS_PER_PAGE);
        int page = args.length == 0 ? 1 : Integer.parseInt(args[0]);
        if (args.length > 1 || page < 1 || page > pages) {
            player.sendMessage("Use ::admincommands with a page from 1 to " + pages + ".");
            return;
        }

        player.getPackets().setIFText(275, 1, "Admin Commands (" + page + "/" + pages + ")");
        int component = 10;
        player.getPackets().setIFText(275, component++, "Scroll to browse. Type ::admincommands [page] for more.");
        int start = (page - 1) * COMMANDS_PER_PAGE;
        for (Command command : commands.subList(start, Math.min(start + COMMANDS_PER_PAGE, commands.size()))) {
            String usage = command.getUsage();
            int argumentStart = usage.indexOf(' ');
            String arguments = argumentStart == -1 ? "" : usage.substring(argumentStart);
            String effectiveUsage = String.join(",", aliases.get(command)) + arguments;
            player.getPackets().setIFText(275, component++, "<col=800000>::" + effectiveUsage + "</col>");
            player.getPackets().setIFText(275, component++, command.getDescription());
        }
        player.getPackets().sendRunScript(1207, component - 10);
        player.getInterfaceManager().sendInterface(275);
    }

    public static void setLevel(Player player, String[] args) {
        if (args.length != 2) {
            player.sendMessage("Use ::setlevel <skill name or ID> <level>.");
            return;
        }
        int skill = -1;
        try {
            skill = Integer.parseInt(args[0]);
        } catch (NumberFormatException ignored) {
            String skillName = switch (args[0].toLowerCase(java.util.Locale.ROOT)) {
                case "hitpoints", "hp" -> "Constitution";
                case "defense" -> "Defence";
                default -> args[0];
            };
            for (int index = 0; index < Skills.SKILL_NAME.length; index++) {
                if (Skills.SKILL_NAME[index].equalsIgnoreCase(skillName)) {
                    skill = index;
                    break;
                }
            }
        }
        if (skill < 0 || skill >= Skills.SKILL_NAME.length) {
            player.sendMessage("Choose a valid skill name or ID.");
            return;
        }
        int level = Integer.parseInt(args[1]);
        int min = skill == Skills.HITPOINTS ? 10 : 1;
        int max = skill == Skills.DUNGEONEERING ? 120 : 99;
        if (level < min || level > max) {
            player.sendMessage("Choose a level from " + min + " to " + max + ".");
            return;
        }
        player.getSkills().setXp(skill, Skills.getXPForLevel(level));
        player.getSkills().set(skill, level);
        if (player.getHitpoints() > player.getMaxHitpoints()) {
            player.setHitpoints(player.getMaxHitpoints());
            player.refreshHitPoints();
        }
        player.getAppearance().generateAppearanceData();
        player.getQuestManager().refreshUnimplementedQuestStages();
        player.sendMessage("Your " + Skills.SKILL_NAME[skill] + " level is now " + level + ".");
    }

    public static void resetSkills(Player player, String[] args) {
        for (int skill = 0; skill < Skills.SKILL_NAME.length; skill++) {
            int level = skill == Skills.HITPOINTS ? 10 : 1;
            player.getSkills().setXp(skill, Skills.getXPForLevel(level));
        }
        player.getSkills().restoreSkills();
        player.setHitpoints(Math.min(player.getHitpoints(), player.getMaxHitpoints()));
        player.refreshHitPoints();
        player.getAppearance().generateAppearanceData();
        player.getQuestManager().refreshUnimplementedQuestStages();
        player.sendMessage("Your skills have been reset to their starting levels.");
    }

    private static void spawnItem(Player player, String[] args) {
        if (args.length < 1 || args.length > 2) {
            player.sendMessage("Use ::spawnitem <item ID> [amount].");
            return;
        }
        int id = Integer.parseInt(args[0]);
        int amount = args.length == 2 ? Integer.parseInt(args[1]) : 1;
        if (id < 0 || id >= Utils.getItemDefinitionsSize() || !Utils.itemExists(id)) {
            player.sendMessage("Choose a valid item ID.");
            return;
        }
        ItemDefinitions definition = ItemDefinitions.getDefs(id);
        if (amount < 1 || (!definition.isStackable() && amount > 100)) {
            player.sendMessage("Choose a positive amount (up to 100 for non-stackable items).");
            return;
        }
        if (World.spawnAdminGroundItem(new Item(id, amount), player) != null)
            player.sendMessage("Spawned " + amount + " x " + definition.getName() + " at your feet.");
    }
}
