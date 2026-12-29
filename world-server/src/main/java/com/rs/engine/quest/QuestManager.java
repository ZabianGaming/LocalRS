// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <http://www.gnu.org/licenses/>.
//
//  Copyright (C) 2021 Trenton Kress
//  This file is part of project: Darkan
//
package com.rs.engine.quest;

import com.rs.cache.loaders.NPCDefinitions;
import com.rs.cache.loaders.interfaces.IComponentDefinitions;
import com.rs.cache.loaders.interfaces.IFEvents;
import com.rs.engine.quest.data.QuestInformation;
import com.rs.game.model.entity.player.Player;
import com.rs.game.model.entity.player.Skills;
import com.rs.lib.util.GenericAttribMap;
import com.rs.lib.util.Utils;
import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.handlers.ButtonClickHandler;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static com.rs.engine.variables.VarBitPlayer.ql4_perm_donefilter;
import static com.rs.engine.variables.VarBitPlayer.ql4_perm_filter;
import static com.rs.engine.variables.VarBitPlayer.ql4_perm_sort;
import static com.rs.engine.variables.VarPlayer.qp;

@PluginEventHandler
public class QuestManager {
    public static int MAX_QUESTPOINTS = 0;
    // Persist explicit completion of quests which do not yet have a quest handler.
    private static final int CHEAT_COMPLETED_STAGE = -1;
    private static final Set<Quest> RECIPE_FOR_DISASTER_PARTS = EnumSet.of(
            Quest.ANOTHER_COOKS_QUEST, Quest.FREEING_GOBLIN_GENERALS, Quest.FREEING_MOUNTAIN_DWARF,
            Quest.FREEING_EVIL_DAVE, Quest.FREEING_LUMBRIDGE_SAGE, Quest.FREEING_PIRATE_PETE,
            Quest.FREEING_SKRACH_UGLOGWEE, Quest.FREEING_SIR_AMIK_VARZE, Quest.FREEING_KING_AWOWOGEI,
            Quest.DEFEATING_THE_CULINAROMANCER);
    public static ButtonClickHandler handleQuestTabButtons = new ButtonClickHandler(190, e -> {
        if (e.getComponentId() == 38)
            e.getPlayer().getQuestManager().setSort(e.getSlotId());
        else if (e.getComponentId() == 3)
            e.getPlayer().getQuestManager().toggleFilter();
        else if (e.getComponentId() == 7)
            e.getPlayer().getQuestManager().toggleHideDone();
        else if (e.getComponentId() == 15) {
            Quest quest = Quest.forSlot(e.getSlotId());
            e.getPlayer().getQuestManager().showQuestDetailInterface(quest);
        }
    });

    private transient Player player;
    private int sort;
    private boolean filter;
    private boolean hideDone;
    private final Map<Integer, Integer> questStages;
    private final Map<Integer, GenericAttribMap> questAttribs;

    public QuestManager() {
        questStages = new HashMap<>();
        questAttribs = new HashMap<>();
    }

    public void showQuestDetailInterface(Quest quest) {
        if (quest != null) {
            if (!player.isQuestStarted(quest) || player.isQuestComplete(quest)) {
                quest.openQuestInfo(player, false);
                return;
            }
            QuestInformation info = quest.getDefs().getExtraInfo();
            ArrayList<String> journalLines = new ArrayList<>();
            if (player.getQuestManager().getStage(quest) > 0) {
                for (int i = 0; i < player.getQuestManager().getStage(quest); i++) {
                    for (String line : quest.getHandler().getJournalLines(player, i)) {
                        for (String subLine : Utils.splitTextIntoLines(line, IComponentDefinitions.getInterfaceComponent(275, 10).fontId, 380))
                            journalLines.add("<str>" + subLine);
                    }
                }
            }
            for (String line : quest.getHandler().getJournalLines(player, player.getQuestManager().getStage(quest)))
                journalLines.addAll(Arrays.asList(Utils.splitTextIntoLines(line, IComponentDefinitions.getInterfaceComponent(275, 10).fontId, 380)));
            player.getInterfaceManager().sendInterface(275);
            player.getPackets().sendRunScriptReverse(1207, journalLines.size());
            player.getPackets().setIFText(275, 1, info.getName());
            for (int i = 10; i < 289; i++)
                player.getPackets().setIFText(275, i, ((i - 10) >= journalLines.size() ? " " : journalLines.get(i - 10)));
        }
    }

    public void unlockQuestTabOptions() {
        player.getPackets().setIFRightClickOps(190, 15, 0, 201, 0, 1, 2, 3);
        player.getPackets().setIFEvents(new IFEvents(190, 38, 0, 3).enableRightClickOption(0));
        player.getPackets().sendVarc(234, 0);
        updateOptions();
    }

    public int getStage(Quest quest) {
        int stage = questStages.getOrDefault(quest.getId(), 0);
        if (stage == CHEAT_COMPLETED_STAGE)
            return quest.isImplemented() ? quest.getHandler().getCompletedStage() : 1;
        return stage;
    }

    public void setStage(Quest quest, int stage) {
        if (!quest.isImplemented())
            return;
        questStages.put(quest.getId(), stage);
        sendQuestStage(quest);
    }

    public void completeQuest(Quest quest) {
        if (!quest.isImplemented())
            return;
        if (!isComplete(quest)) {
            setStage(quest, quest.getHandler().getCompletedStage());
            clearQuestAttributes(quest);
            quest.getHandler().complete(player);
            sendQuestStage(quest);
            sendQuestPoints();
            refreshUnimplementedQuestStages();
        }
    }

    /** Completes each requested quest and its prerequisites, in dependency order. */
    public List<Quest> completeQuestsForCheat(Collection<Quest> quests) {
        Set<Quest> visited = EnumSet.noneOf(Quest.class);
        List<Quest> completed = new ArrayList<>();
        for (Quest quest : quests)
            completeQuestForCheat(quest, visited, completed);
        refreshUnimplementedQuestStages();
        sendQuestPoints();
        return completed;
    }

    private void completeQuestForCheat(Quest quest, Set<Quest> visited, List<Quest> completed) {
        if (!visited.add(quest))
            return;
        Set<Quest> prerequisites = EnumSet.noneOf(Quest.class);
        prerequisites.addAll(quest.getDefs().getExtraInfo().getPreReqs());
        // The cache lists only the introductory requirements of this multi-part quest.
        if (quest == Quest.RECIPE_FOR_DISASTER)
            prerequisites.add(Quest.DEFEATING_THE_CULINAROMANCER);
        else if (quest == Quest.DEFEATING_THE_CULINAROMANCER) {
            prerequisites.addAll(RECIPE_FOR_DISASTER_PARTS);
            prerequisites.remove(quest);
        } else if (RECIPE_FOR_DISASTER_PARTS.contains(quest) && quest != Quest.ANOTHER_COOKS_QUEST)
            prerequisites.add(Quest.ANOTHER_COOKS_QUEST);
        for (Quest prerequisite : prerequisites)
            completeQuestForCheat(prerequisite, visited, completed);

        if (quest.isImplemented()) {
            if (isComplete(quest))
                return;
            completeQuest(quest);
        } else {
            if (hasCheatCompletion(quest))
                return;
            questStages.put(quest.getId(), CHEAT_COMPLETED_STAGE);
            clearQuestAttributes(quest);
            sendQuestStage(quest);
        }
        completed.add(quest);
    }

    private boolean hasCheatCompletion(Quest quest) {
        return questStages.getOrDefault(quest.getId(), 0) == CHEAT_COMPLETED_STAGE;
    }

    public void resetQuest(Quest quest) {
        if (!quest.isImplemented() && !hasCheatCompletion(quest))
            return;
        clearQuestAttributes(quest);
        questStages.remove(quest.getId());
        sendQuestStage(quest);
        refreshUnimplementedQuestStages();
        sendQuestPoints();
    }

    private void clearQuestAttributes(Quest quest) {
        questAttribs.remove(quest.getId());
    }

    public GenericAttribMap getAttribs(Quest quest) {
        GenericAttribMap map = questAttribs.computeIfAbsent(quest.getId(), k -> new GenericAttribMap());
        return map;
    }

    public boolean completedAllQuests() {
        for (Quest quest : Quest.values()) {
            if (!quest.isImplemented())
                continue;
            if (!isComplete(quest))
                return false;
        }
        return true;
    }

    public boolean isComplete(Quest quest, String actionForUnimplemented) {
        if (hasCheatCompletion(quest))
            return true;
        if (!quest.isImplemented())
            return quest.meetsReqs(player, actionForUnimplemented);
        if (getStage(quest) == quest.getHandler().getCompletedStage())
            return true;
        if (actionForUnimplemented != null)
            player.sendMessage("You must have completed " + quest.getDefs().name + " " + actionForUnimplemented);
        return false;
    }

    public boolean isComplete(Quest quest) {
        return isComplete(quest, null);
    }

    public int getQuestPoints() {
        int points = 0;
        for (Quest quest : Quest.values()) {
            if (!quest.isImplemented() && !hasCheatCompletion(quest))
                continue;
            if (isComplete(quest))
                points += quest.getDefs().questpointReward;
        }
        return points;
    }

    public void sendQuestPoints() {
        player.getVars().setVar(qp, getQuestPoints());
        player.getVars().setVar(904, MAX_QUESTPOINTS);
    }

    public void updateAllQuestStages() {
        for (Quest quest : Quest.values())
            sendQuestStage(quest);
    }

    public void refreshUnimplementedQuestStages() {
        for (Quest quest : Quest.values())
            if (!quest.isImplemented())
                sendQuestStage(quest);
    }

    public void sendQuestStage(Quest quest) {
        if (isComplete(quest))
            quest.getDefs().sendCompleted(player);
        else if (getStage(quest) > 0)
            quest.getDefs().sendStarted(player);
        else
            quest.getDefs().sendNotStarted(player);
        if (quest.isImplemented())
            quest.getHandler().updateStage(player, getStage(quest));
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
        if (MAX_QUESTPOINTS == 0)
            MAX_QUESTPOINTS = Arrays.stream(Quest.values()).mapToInt(quest -> quest.getDefs().questpointReward).sum();
    }

    public void updateOptions() {
        //4538 = free/members toggle which is first?
        player.getVars().setVarBit(ql4_perm_sort, sort);
        player.getVars().setVarBit(ql4_perm_filter, filter ? 0 : 1);
        player.getVars().setVarBit(ql4_perm_donefilter, hideDone ? 0 : 1);
        player.getVars().syncVarsToClient();
        player.getPackets().sendRunScript(2160, 0);
    }

    public void setSort(int sort) {
        this.sort = sort;
        updateOptions();
    }

    public void toggleFilter() {
        filter = !filter;
        updateOptions();
    }

    public void toggleHideDone() {
        hideDone = !hideDone;
        updateOptions();
    }
}
