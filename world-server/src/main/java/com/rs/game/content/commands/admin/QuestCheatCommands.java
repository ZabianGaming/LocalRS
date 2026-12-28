package com.rs.game.content.commands.admin;

import com.rs.db.WorldDB;
import com.rs.engine.command.Commands;
import com.rs.engine.miniquest.Miniquest;
import com.rs.engine.quest.Quest;
import com.rs.game.model.entity.player.Player;
import com.rs.lib.game.Rights;
import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.annotations.ServerStartupEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@PluginEventHandler
public class QuestCheatCommands {

    @ServerStartupEvent
    public static void load() {
        Commands.addPersonal("completequest [quest name/ID]", "Completes a quest and its prerequisite quests on your character.", QuestCheatCommands::completeQuest);
        Commands.addPersonal("completeallquests,completequests,quests", "Completes every quest on your character.", QuestCheatCommands::completeAllQuests);
    }

    /** Keep the same quest cheats available to player accounts in debug worlds. */
    public static void loadDebug() {
        Commands.add(Rights.PLAYER, "completequest [quest name/ID]", "Completes a quest and its prerequisite quests on your character.", QuestCheatCommands::completeQuest);
        Commands.add(Rights.PLAYER, "completeallquests,completequests,quests", "Completes every quest on your character.", QuestCheatCommands::completeAllQuests);
    }

    private static void completeQuest(Player player, String[] args) {
        String query = normalize(String.join(" ", args));
        if (query.isEmpty()) {
            player.sendMessage("Use ::completequest Summer's End or enter another quest name.");
            return;
        }

        List<Quest> matches = Arrays.stream(Quest.values())
                .filter(quest -> normalize(quest.getDefs().name).equals(query)
                        || normalize(quest.name()).equals(query) || Integer.toString(quest.getId()).equals(query))
                .toList();
        if (matches.isEmpty())
            matches = Arrays.stream(Quest.values()).filter(quest -> normalize(quest.getDefs().name).contains(query)
                    || normalize(quest.name()).contains(query)).toList();

        if (matches.size() > 1) {
            player.sendMessage("Several quests match. Enter the full quest name:");
            for (Quest quest : matches)
                player.sendMessage(quest.getDefs().name);
            return;
        }
        if (matches.isEmpty()) {
            completeMatchingMiniquest(player, query);
            return;
        }

        Quest quest = matches.getFirst();
        List<Quest> completed = player.getQuestManager().completeQuestsForCheat(List.of(quest));
        WorldDB.getPlayers().save(player);
        if (completed.isEmpty()) {
            player.sendMessage(quest.getDefs().name + " and its prerequisites are already complete.");
            return;
        }
        for (Quest finished : completed)
            player.sendMessage("Completed: " + finished.getDefs().name);
    }

    private static void completeAllQuests(Player player, String[] args) {
        if (args.length != 0) {
            player.sendMessage("Use ::completequests or ::completequest [quest name].");
            return;
        }
        List<Quest> completed = player.getQuestManager().completeQuestsForCheat(Arrays.asList(Quest.values()));
        for (Miniquest miniquest : Miniquest.values())
            if (miniquest.isImplemented())
                player.getMiniquestManager().complete(miniquest);
        WorldDB.getPlayers().save(player);
        player.sendMessage("All quests are complete. Newly completed: " + completed.size() + ".");
    }

    private static void completeMatchingMiniquest(Player player, String query) {
        List<Miniquest> matches = Arrays.stream(Miniquest.values())
                .filter(quest -> normalize(quest.getName()).equals(query) || normalize(quest.name()).equals(query))
                .toList();
        if (matches.isEmpty())
            matches = Arrays.stream(Miniquest.values()).filter(quest -> normalize(quest.getName()).contains(query)
                    || normalize(quest.name()).contains(query)).toList();
        if (matches.size() > 1) {
            player.sendMessage("Several miniquests match. Enter the full miniquest name.");
            return;
        }
        if (matches.isEmpty() || !matches.getFirst().isImplemented()) {
            player.sendMessage("Quest not found. Enter its full name or quest ID.");
            return;
        }
        Miniquest quest = matches.getFirst();
        player.getMiniquestManager().complete(quest);
        WorldDB.getPlayers().save(player);
        player.sendMessage("Completed: " + quest.getName());
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
